package osmandstrava.extension;

import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;

/** Adds a "Strava heatmap" row on top of OsmAnd's Plugins screen. */
@SuppressWarnings("unused")
public final class PluginsMenu {

    private static final String TITLE = "Strava heatmap";
    private static final String DESCRIPTION = "Sign in to Strava and add its heatmaps as map sources.";

    private PluginsMenu() {
    }

    /** Injection point, in place of ListView.setAdapter(). */
    public static void setAdapter(ListView list, ListAdapter adapter) {
        try {
            // Selectable, because ListView draws no divider next to other headers.
            list.addHeaderView(row(list), null, true);
        } catch (RuntimeException e) {
            // The Plugins screen has to keep working without this row.
            Log.e("OsmAndStrava", "Could not add the Plugins row", e);
        }
        list.setAdapter(adapter);
    }

    private static View row(ListView list) {
        View row;
        try {
            row = osmAndRow(list);
        } catch (RuntimeException e) {
            // This row is the only way to the login, so it must not depend on OsmAnd's layout.
            Log.w("OsmAndStrava", "OsmAnd's plugin row was not found, using a plain one", e);
            row = plainRow(list.getContext());
        }
        row.setOnClickListener(v ->
                v.getContext().startActivity(new Intent(v.getContext(), StravaLoginActivity.class)));
        return row;
    }

    private static View osmAndRow(ListView list) {
        Context context = list.getContext();
        Resources res = context.getResources();
        // Differs from the app's package name in some builds.
        String pkg = res.getResourcePackageName(list.getId());

        // OsmAnd's own plugin row, so that size, font and theme match.
        View row = LayoutInflater.from(context)
                .inflate(id(res, pkg, "layout", "plugins_list_item"), list, false);
        TextView name = row.findViewById(id(res, pkg, "id", "plugin_name"));
        TextView description = row.findViewById(id(res, pkg, "id", "plugin_description"));
        ImageView logo = row.findViewById(id(res, pkg, "id", "plugin_logo"));
        View options = row.findViewById(id(res, pkg, "id", "plugin_options"));

        name.setText(TITLE);
        description.setText(DESCRIPTION);
        options.setVisibility(View.INVISIBLE);

        TypedValue background = new TypedValue();
        context.getTheme().resolveAttribute(
                id(res, pkg, "attr", "list_background_color"), background, true);
        int color = background.resourceId != 0
                ? context.getColor(background.resourceId) : background.data;
        boolean night = Color.luminance(color) < 0.5f;
        logo.setImageDrawable(new FlameDrawable(Math.round(24 * res.getDisplayMetrics().density)));
        logo.setColorFilter(color);
        logo.setBackgroundResource(id(res, pkg, "drawable",
                night ? "bg_plugin_logo_enabled_dark" : "bg_plugin_logo_enabled_light"));
        logo.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);

        // Otherwise the logo button takes the tap.
        logo.setOnClickListener(v -> row.performClick());
        return row;
    }

    /** Looks similar, but uses only Android's own resources. */
    private static View plainRow(Context context) {
        float density = context.getResources().getDisplayMetrics().density;
        int pad = Math.round(8 * density);

        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(pad, pad, pad, pad);

        ImageView logo = new ImageView(context);
        GradientDrawable background = new GradientDrawable();
        background.setColor(LoginHeader.ORANGE);
        background.setCornerRadius(2 * density);
        logo.setBackground(background);
        logo.setImageDrawable(new FlameDrawable(Math.round(24 * density)));
        logo.setScaleType(ImageView.ScaleType.CENTER);
        int size = Math.round(48 * density);
        row.addView(logo, new LinearLayout.LayoutParams(size, size));

        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(pad * 3 / 2, 0, 0, 0);
        texts.addView(text(context, TITLE, 18, android.R.attr.textColorPrimary));
        texts.addView(text(context, DESCRIPTION, 14, android.R.attr.textColorSecondary));
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return row;
    }

    private static TextView text(Context context, String value, int sp, int colorAttribute) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        TypedArray colors = context.obtainStyledAttributes(new int[]{colorAttribute});
        view.setTextColor(colors.getColor(0, Color.GRAY));
        colors.recycle();
        return view;
    }

    private static int id(Resources res, String pkg, String type, String name) {
        int id = res.getIdentifier(name, type, pkg);
        if (id == 0) throw new Resources.NotFoundException(type + "/" + name);
        return id;
    }
}
