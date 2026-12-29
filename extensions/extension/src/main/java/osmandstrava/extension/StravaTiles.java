package osmandstrava.extension;

import android.annotation.SuppressLint;
import android.app.Application;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.webkit.CookieManager;
import android.webkit.WebSettings;
import android.widget.Toast;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.Map;

/** Called by the patched tile downloader in place of HttpURLConnection.getInputStream(). */
@SuppressWarnings("unused")
public final class StravaTiles {

    private static final String TAG = "OsmAndStrava";
    private static final int TIMEOUT_MS = 20_000;
    private static final long RETRY_AFTER_MS = 60_000;

    private static final Object REFRESH_LOCK = new Object();
    private static long lastRefreshAttempt;
    private static boolean hintShown;

    private StravaTiles() {
    }

    /** Injection point. Runs on a tile download thread. */
    public static InputStream getInputStream(HttpURLConnection connection) throws IOException {
        URL url = connection.getURL();
        if (!StravaCookies.isStravaTileHost(url.getProtocol(), url.getHost())) {
            return connection.getInputStream();
        }

        String cookies = StravaCookies.stored();
        if (!StravaCookies.isUsable(cookies, System.currentTimeMillis())) {
            cookies = refresh(cookies);
        }

        // Has to be read before connecting.
        String userAgent = connection.getRequestProperty("User-Agent");
        prepare(connection, cookies);
        int status = connection.getResponseCode();

        if (status == 401 || status == 403) {
            String renewed = refresh(cookies);
            if (!StravaCookies.tileHeader(renewed).equals(StravaCookies.tileHeader(cookies))) {
                connection.disconnect();
                connection = (HttpURLConnection) url.openConnection();
                connection.setConnectTimeout(TIMEOUT_MS);
                connection.setReadTimeout(TIMEOUT_MS);
                if (userAgent != null) connection.setRequestProperty("User-Agent", userAgent);
                prepare(connection, renewed);
                status = connection.getResponseCode();
            }
        }

        if (status != 200) {
            // Fail instead of letting an error or redirect page be saved as a tile.
            connection.disconnect();
            if (status == 401 || status == 403) showSignInHint();
            throw new IOException("Strava tile server answered " + status);
        }
        return connection.getInputStream();
    }

    private static void prepare(HttpURLConnection connection, String cookies) {
        // A redirect could lead to another server, which must not get the cookies.
        connection.setInstanceFollowRedirects(false);
        String header = StravaCookies.tileHeader(cookies);
        if (!header.isEmpty()) connection.setRequestProperty("Cookie", header);
    }

    /**
     * The tile cookies last about a day, the login much longer. Opening the maps page with the
     * login makes Strava issue new tile cookies.
     *
     * @param old the cookies that did not work
     * @return the newest cookies, which are the same as before if they could not be renewed
     */
    private static String refresh(String old) {
        synchronized (REFRESH_LOCK) {
            String current = StravaCookies.stored();
            boolean changed = !StravaCookies.tileHeader(current).equals(StravaCookies.tileHeader(old));
            if (changed && StravaCookies.isUsable(current, System.currentTimeMillis())) {
                return current; // Another thread renewed them while this one waited.
            }
            if (StravaCookies.value(current, "_strava4_session") == null) return current;

            long now = System.currentTimeMillis();
            if (Math.abs(now - lastRefreshAttempt) < RETRY_AFTER_MS) return current;
            lastRefreshAttempt = now;

            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) new URL(StravaCookies.SITE + "maps").openConnection();
                connection.setRequestMethod("HEAD");
                connection.setInstanceFollowRedirects(false);
                connection.setConnectTimeout(TIMEOUT_MS);
                connection.setReadTimeout(TIMEOUT_MS);
                connection.setRequestProperty("Cookie", current);
                Application app = application();
                if (app != null) {
                    connection.setRequestProperty("User-Agent", WebSettings.getDefaultUserAgent(app));
                }
                int status = connection.getResponseCode();
                if (status == 200) {
                    CookieManager manager = CookieManager.getInstance();
                    for (Map.Entry<String, List<String>> header : connection.getHeaderFields().entrySet()) {
                        if ("Set-Cookie".equalsIgnoreCase(header.getKey())) {
                            for (String cookie : header.getValue()) {
                                manager.setCookie(StravaCookies.SITE, cookie);
                            }
                        }
                    }
                    manager.flush();
                }
                Log.i(TAG, "Cookie refresh: HTTP " + status + ", usable: " + StravaCookies.isSignedIn());
            } catch (IOException e) {
                Log.w(TAG, "Cookie refresh failed: " + e.getClass().getSimpleName());
            } finally {
                if (connection != null) connection.disconnect();
            }
            return StravaCookies.stored();
        }
    }

    /** Lets tiles be tried again at once after the user signed in. */
    static void onSignedIn() {
        synchronized (REFRESH_LOCK) {
            lastRefreshAttempt = 0;
            hintShown = false;
        }
    }

    private static void showSignInHint() {
        synchronized (REFRESH_LOCK) {
            if (hintShown) return;
            hintShown = true;
        }
        Application app = application();
        if (app == null) return;
        new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(app,
                "Strava heatmap: sign in under Plugins > Strava heatmap",
                Toast.LENGTH_LONG).show());
    }

    @SuppressLint("PrivateApi")
    private static Application application() {
        try {
            return (Application) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
        } catch (Exception e) {
            return null;
        }
    }
}
