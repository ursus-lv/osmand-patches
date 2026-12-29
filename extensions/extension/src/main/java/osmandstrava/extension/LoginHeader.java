package osmandstrava.extension;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Title bar with the login status, and the buttons below it. Colors are those of OsmAnd's light theme. */
final class LoginHeader {

    static final int ORANGE = 0xFFFF8800;
    private static final int BLUE = 0xFF237BFF;
    private static final int LIGHT_BLUE = 0xFFE4EEFF;
    private static final int GREEN = 0xFF2E9E44;
    private static final int GRAY = 0xFF8A8A8A;
    private static final int TEXT = 0xFF212121;

    /** Orange, gets the status bar height as its top padding. */
    final LinearLayout bar;
    /** Everything below the bar. */
    final LinearLayout actions;

    private final Activity activity;
    private final TextView status;
    private final GradientDrawable dot;
    private final TextView site;
    private final View signOut;

    LoginHeader(Activity activity, Runnable close, Runnable add, Runnable signOutAction) {
        this.activity = activity;

        bar = new LinearLayout(activity);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(ORANGE);

        ImageView back = new ImageView(activity);
        back.setImageDrawable(icon("ic_arrow_back", Color.WHITE));
        back.setScaleType(ImageView.ScaleType.CENTER);
        back.setContentDescription("Close");
        back.setBackground(ripple(null, 0x40FFFFFF));
        back.setOnClickListener(v -> close.run());
        bar.addView(back, new LinearLayout.LayoutParams(dp(56), dp(56)));

        TextView title = text("Strava heatmap", 20, Color.WHITE);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        title.setPadding(dp(8), 0, dp(8), 0);
        bar.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        status = text("", 14, TEXT);
        status.setSingleLine(true);
        status.setPadding(dp(10), dp(5), dp(12), dp(5));
        status.setBackground(rounded(Color.WHITE, 16));
        dot = rounded(GRAY, 5);
        dot.setSize(dp(10), dp(10));
        status.setCompoundDrawablesRelativeWithIntrinsicBounds(dot, null, null, null);
        status.setCompoundDrawablePadding(dp(6));
        LinearLayout.LayoutParams chip = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        chip.setMarginEnd(dp(12));
        bar.addView(status, chip);

        actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.VERTICAL);
        actions.setBackgroundColor(Color.WHITE);
        actions.setPadding(dp(12), dp(12), dp(12), dp(12));

        LinearLayout buttons = new LinearLayout(activity);
        addButton(buttons, "Add heatmap", "ic_action_plus", BLUE, Color.WHITE, add);
        signOut = addButton(buttons, "Sign out", "ic_action_logout", LIGHT_BLUE, BLUE, signOutAction);
        ((LinearLayout.LayoutParams) signOut.getLayoutParams()).setMarginStart(dp(12));
        actions.addView(buttons);

        site = text("", 13, GRAY);
        site.setPadding(0, dp(8), 0, 0);
        site.setVisibility(View.GONE);
        actions.addView(site);
    }

    /** @param foreignHost the page's host if it is not Strava's, so the user sees who asks for a password */
    void update(boolean signedIn, String foreignHost) {
        status.setText(signedIn ? "Signed in" : "Signed out");
        dot.setColor(signedIn ? GREEN : GRAY);
        signOut.setVisibility(signedIn ? View.VISIBLE : View.GONE);
        site.setVisibility(foreignHost == null ? View.GONE : View.VISIBLE);
        site.setText(foreignHost == null ? "" : "You are now on " + foreignHost);
    }

    private View addButton(LinearLayout row, String label, String iconName, int color, int textColor, Runnable action) {
        LinearLayout button = new LinearLayout(activity);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(8), 0, dp(8), 0);
        button.setBackground(ripple(rounded(color, 8), 0x30000000));
        button.setOnClickListener(v -> action.run());
        button.setContentDescription(label);
        button.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Button.class.getName());
            }
        });

        ImageView image = new ImageView(activity);
        image.setImageDrawable(icon(iconName, textColor));
        button.addView(image, new LinearLayout.LayoutParams(dp(20), dp(20)));

        TextView text = text(label, 15, textColor);
        text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        text.setSingleLine(true);
        text.setEllipsize(TextUtils.TruncateAt.END);
        text.setPadding(dp(8), 0, 0, 0);
        text.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        button.addView(text);

        row.addView(button, new LinearLayout.LayoutParams(0, dp(48), 1f));
        return button;
    }

    private TextView text(String value, int sp, int color) {
        TextView view = new TextView(activity);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTextColor(color);
        return view;
    }

    /** One of OsmAnd's icons, or null if this version does not have it. */
    private Drawable icon(String name, int color) {
        Resources res = activity.getResources();
        // The package of the resources differs from the app's in some builds.
        String pkg = res.getResourcePackageName(activity.getApplicationInfo().icon);
        int id = res.getIdentifier(name, "drawable", pkg);
        if (id == 0) return null;
        Drawable icon = activity.getDrawable(id).mutate();
        icon.setTint(color);
        return icon;
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radius));
        return shape;
    }

    private static Drawable ripple(Drawable content, int color) {
        return new RippleDrawable(ColorStateList.valueOf(color), content, null);
    }

    private int dp(int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }
}
