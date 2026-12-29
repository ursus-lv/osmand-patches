package osmandstrava.extension;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Insets;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.webkit.CookieManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

/** Opens Strava's own login page. The cookies stay in this app's private WebView storage. */
public class StravaLoginActivity extends Activity {

    private static final String LOGIN = StravaCookies.SITE + "login";
    private static final String MAPS = StravaCookies.SITE + "maps";

    private WebView web;
    private LoginHeader header;
    private boolean mapsRequested;

    @Override
    @SuppressLint("SetJavaScriptEnabled")
    @SuppressWarnings("deprecation")
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        header = new LoginHeader(this, this::finish, this::chooseHeatmap, this::signOut);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);
        root.addView(header.bar);
        root.addView(header.actions);
        applyInsets(root, header.bar);

        web = new WebView(this);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        web.setWebViewClient(new Client());
        root.addView(web, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);
        // White icons on the orange status bar, dark ones on the white navigation bar.
        getWindow().setStatusBarColor(LoginHeader.ORANGE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        getWindow().setNavigationBarColor(Color.WHITE);

        updateStatus(null);
        web.loadUrl(StravaCookies.isSignedIn() ? MAPS : LOGIN);
    }

    /** Apps that target Android 15 or later draw behind the system bars and the keyboard. */
    @SuppressWarnings("deprecation")
    private static void applyInsets(View root, View bar) {
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            if (Build.VERSION.SDK_INT >= 30) {
                Insets i = insets.getInsets(WindowInsets.Type.systemBars()
                        | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                bar.setPadding(0, i.top, 0, 0);
                view.setPadding(i.left, 0, i.right, i.bottom);
                return WindowInsets.CONSUMED;
            }
            bar.setPadding(0, insets.getSystemWindowInsetTop(), 0, 0);
            view.setPadding(insets.getSystemWindowInsetLeft(), 0,
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets.consumeSystemWindowInsets();
        });
    }

    private void updateStatus(String url) {
        boolean signedIn = StravaCookies.isSignedIn();
        Uri uri = url == null ? null : Uri.parse(url);
        header.update(signedIn, uri == null || isStravaPage(uri) ? null : uri.getHost());
        if (signedIn) {
            CookieManager.getInstance().flush();
            StravaTiles.onSignedIn();
        }
    }

    private static boolean isStravaPage(Uri uri) {
        String host = uri.getHost();
        return host != null && (host.equals("strava.com") || host.endsWith(".strava.com"));
    }

    private static boolean isLoginStep(String path) {
        return path == null || path.startsWith("/login") || path.startsWith("/register")
                || path.startsWith("/session") || path.startsWith("/oauth")
                || path.startsWith("/password") || path.startsWith("/account")
                || path.startsWith("/auth") || path.startsWith("/two-factor");
    }

    /** Asks for activities and color, starting with the last choice. */
    private void chooseHeatmap() {
        SharedPreferences prefs = getSharedPreferences("osmandstrava", MODE_PRIVATE);
        int pad = Math.round(20 * getResources().getDisplayMetrics().density);
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(pad, pad / 2, pad, 0);
        Spinner sport = spinner(form, "Activities", HeatmapSource.Sport.values(), prefs.getInt("sport", 0));
        Spinner color = spinner(form, "Color", HeatmapSource.Color.values(), prefs.getInt("color", 0));

        new AlertDialog.Builder(this)
                .setTitle("Add heatmap")
                .setView(form)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Add", (dialog, which) -> {
                    prefs.edit()
                            .putInt("sport", sport.getSelectedItemPosition())
                            .putInt("color", color.getSelectedItemPosition())
                            .apply();
                    addHeatmapSource((HeatmapSource.Sport) sport.getSelectedItem(),
                            (HeatmapSource.Color) color.getSelectedItem());
                })
                .show();
    }

    private <T> Spinner spinner(LinearLayout parent, String label, T[] values, int selected) {
        TextView title = new TextView(this);
        title.setText(label);
        parent.addView(title);
        Spinner spinner = new Spinner(this);
        ArrayAdapter<T> adapter =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, values);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        spinner.setContentDescription(label);
        spinner.setMinimumHeight(Math.round(48 * getResources().getDisplayMetrics().density));
        if (selected >= 0 && selected < values.length) spinner.setSelection(selected);
        parent.addView(spinner);
        return spinner;
    }

    private void addHeatmapSource(HeatmapSource.Sport sport, HeatmapSource.Color color) {
        // OsmAnd opens its own "edit map source" dialog for this link, so nothing is added silently.
        Uri link = Uri.parse("http://osmand.net/add-tile-source").buildUpon()
                .appendQueryParameter("name", HeatmapSource.name(sport, color))
                .appendQueryParameter("url_template", HeatmapSource.urlTemplate(sport, color))
                .appendQueryParameter("ext", ".png")
                .appendQueryParameter("min_zoom", "1")
                .appendQueryParameter("max_zoom", "15")
                .appendQueryParameter("tile_size", "256")
                .build();
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, link)
                    .setPackage(getPackageName())
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            finish();
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "OsmAnd could not open the map source link", Toast.LENGTH_LONG).show();
        }
    }

    private void signOut() {
        // OsmAnd shares this WebView storage, so remove only what belongs to Strava.
        CookieManager manager = CookieManager.getInstance();
        String all = StravaCookies.stored();
        if (all != null) {
            for (String part : all.split(";")) {
                String name = part.split("=", 2)[0].trim();
                String expired = name + "=; Max-Age=0; Path=/; Secure";
                manager.setCookie(StravaCookies.SITE, expired);
                manager.setCookie(StravaCookies.SITE, expired + "; Domain=.strava.com");
            }
        }
        manager.flush();
        WebStorage.getInstance().deleteOrigin("https://www.strava.com");
        mapsRequested = false;
        updateStatus(null);
        web.loadUrl(LOGIN);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        web.destroy();
        super.onDestroy();
    }

    private final class Client extends WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            // Block links into other apps (strava://, intent://) and unencrypted pages.
            return !"https".equalsIgnoreCase(request.getUrl().getScheme());
        }

        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
            updateStatus(url);
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            updateStatus(url);
            Uri uri = Uri.parse(url);
            // After login Strava opens the dashboard. The maps page is what issues tile cookies.
            if (!StravaCookies.isSignedIn() && !mapsRequested
                    && isStravaPage(uri) && !isLoginStep(uri.getPath())) {
                mapsRequested = true;
                view.loadUrl(MAPS);
            }
        }
    }
}
