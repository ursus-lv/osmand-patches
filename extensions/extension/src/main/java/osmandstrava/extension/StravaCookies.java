package osmandstrava.extension;

import android.webkit.CookieManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Cookie rules, kept free of Android calls where possible so they can be tested on a plain JVM. */
public final class StravaCookies {

    static final String SITE = "https://www.strava.com/";
    static final String TILES = "https://content-a.strava.com/";

    private static final String EXPIRES = "_strava_CloudFront-Expires";
    private static final String[] REQUIRED = {
            "_strava_idcf", "CloudFront-Key-Pair-Id", "CloudFront-Policy", "CloudFront-Signature"
    };

    private StravaCookies() {
    }

    /** Only HTTPS requests to Strava's tile servers may ever carry the cookies. */
    static boolean isStravaTileHost(String protocol, String host) {
        if (!"https".equalsIgnoreCase(protocol) || host == null) return false;
        String h = host.toLowerCase(Locale.ROOT);
        return h.matches("content-[a-z0-9]+\\.strava\\.com")
                || h.equals("personal-heatmaps-external.strava.com");
    }

    static String value(String cookieHeader, String name) {
        if (cookieHeader == null) return null;
        for (String part : cookieHeader.split(";")) {
            int eq = part.indexOf('=');
            if (eq > 0 && part.substring(0, eq).trim().equals(name)) {
                String value = part.substring(eq + 1).trim();
                return value.isEmpty() ? null : value;
            }
        }
        return null;
    }

    /** True if every cookie the tile servers need is there and has not expired. */
    static boolean isUsable(String cookieHeader, long nowMillis) {
        for (String name : REQUIRED) {
            if (value(cookieHeader, name) == null) return false;
        }
        String expires = value(cookieHeader, EXPIRES);
        if (expires == null) return true;
        try {
            return Long.parseLong(expires) > nowMillis;
        } catch (NumberFormatException e) {
            return true; // Unknown format. A 403 triggers a refresh if they are really expired.
        }
    }

    /** The cookies to send with a tile: only what the tile servers need, not the login session. */
    static String tileHeader(String cookieHeader) {
        List<String> parts = new ArrayList<>();
        for (String name : REQUIRED) {
            String value = value(cookieHeader, name);
            if (value != null) parts.add(name + "=" + value);
        }
        return String.join("; ", parts);
    }

    /** All strava.com cookies saved by the login screen, or null. */
    static String stored() {
        return CookieManager.getInstance().getCookie(SITE);
    }

    static boolean isSignedIn() {
        return isUsable(stored(), System.currentTimeMillis());
    }
}
