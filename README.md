# OsmAnd Strava patches

A patch bundle for use with Morphe. It adds a Strava login screen to OsmAnd and sends the
resulting cookies with Strava heatmap tile requests.

## Use

1. In Morphe Desktop or Morphe Manager, add `osmand-strava-1.0.0.mpp` as a patch file and patch OsmAnd
   with "Strava heatmap login" and "SQLite storage by default".
2. Install the patched app. If the installed OsmAnd is signed with another key, it has to be uninstalled
   first. Export your OsmAnd data before that.
3. In OsmAnd, open Menu > Plugins > Strava heatmap and sign in with your Strava email.
4. When the badge at the top says "Signed in", tap "Add heatmap", choose activities and color, and save the source in OsmAnd.
   Repeat this for each combination you want. They become separate map sources.
5. In OsmAnd, enable the Online maps plugin and choose Configure map > Overlay map > Strava Heatmap (...).

Activities: all, ride, run/walk/hike, water, winter. Colors: hot, blue, purple, gray, blue-red, orange.

To update from an earlier version, patch OsmAnd again and install it over the old one. This keeps your data
and login if it is signed with the same key.

## Supported versions

Tested with OsmAnd 5.4.11. Other versions, OsmAnd Nightly and OsmAnd+ are marked experimental: the patches
find their places by what rarely changes, and patching stops with an error if one is not found.

## How it works

- `StravaHeatmapPatch.kt` replaces one `getInputStream()` call in OsmAnd's tile downloader adds the
  login activity to the manifest, and adds the "Strava heatmap" row to the Plugins screen.
- `PluginsMenu.java` builds that row. It opens the login screen and cannot be switched off like a real plugin.
  If OsmAnd's own row layout is not found, it uses a plain one.
- `SqliteStoragePatch.kt` preselects "SQLiteDB file" as the storage format of new online map sources.
- `StravaTiles.java` adds the cookies, renews them with the saved login when they expire (about daily),
  and shows a message when a new sign-in is needed.
- `StravaCookies.java` limits them to HTTPS requests to `content-*.strava.com` and
  `personal-heatmaps-external.strava.com`. The login session itself only goes to `www.strava.com`.
- `StravaLoginActivity.java` shows Strava's own login page. The cookies stay in the app's private storage.
- `LoginHeader.java` is the bar above it. It names the website only when the page is not Strava's, such as
  Google or Apple sign-in.
- `FlameDrawable.java` is the plugin icon, from Google's Material icons (Apache License 2.0).

## Build

Set `ANDROID_HOME`, then run `./gradlew :patches:buildAndroid`. The bundle is written to `patches/build/libs`.

Based on the Morphe patches template. Licensed under GPLv3, see LICENSE and NOTICE.
