# OsmAnd Strava patches

OsmAnd patches for use with Morphe. They add a Strava login screen to OsmAnd and send the resulting
cookies with Strava heatmap tile requests. This is not an official Morphe project, and it is not
affiliated with OsmAnd or Strava.

<a href="https://morphe.software/add-source?github=ursus-lv/osmand-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## Patches

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/ursus-lv/osmand-patches/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**6 patches** across **3 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**OsmAnd**](PATCHES.md#osmand-netosmand) | 2 | `5.4.11` | [`net.osmand`](https://play.google.com/store/apps/details?id=net.osmand) |
| 2 | [**OsmAnd Nightly**](PATCHES.md#osmand-nightly-netosmanddev) | 2 | — | [`net.osmand.dev`](https://play.google.com/store/apps/details?id=net.osmand.dev) |
| 3 | [**OsmAnd+**](PATCHES.md#osmand-netosmandplus) | 2 | — | [`net.osmand.plus`](https://play.google.com/store/apps/details?id=net.osmand.plus) |
<!-- PATCHES_END -->

## Use

1. In Morphe Manager or Morphe Desktop, add https://github.com/ursus-lv/osmand-patches as a patch source,
   or add the `.mpp` file of a release, and patch OsmAnd with "Strava heatmap login" and "SQLite storage by default".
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

- `StravaHeatmapPatch.kt` replaces one `getInputStream()` call in OsmAnd's tile downloader, adds the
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

Pushes to `dev` make a pre-release and pushes to `main` a release, if they contain `feat:` or `fix:` commits.

Based on the Morphe patches template. Licensed under GPLv3, see LICENSE and NOTICE.
