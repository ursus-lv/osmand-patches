package osmandstrava.patches

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.registersUsed

private const val TILES_CLASS = "Losmandstrava/extension/StravaTiles;"
private const val LOGIN_ACTIVITY = "osmandstrava.extension.StravaLoginActivity"
private const val PLUGINS_MENU_CLASS = "Losmandstrava/extension/PluginsMenu;"

/** Adds the login screen. It is opened from OsmAnd's Plugins screen and has no launcher icon. */
private val loginScreenPatch = patch {
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").single()
            application.appendChild("activity") {
                setAttribute("android:name", LOGIN_ACTIVITY)
                setAttribute("android:label", "Strava heatmap")
                setAttribute("android:exported", "false")
                // Keeps onBackPressed() working, which goes back a page in the login.
                setAttribute("android:enableOnBackInvokedCallback", "false")
                setAttribute("android:theme", "@android:style/Theme.DeviceDefault.Light.NoActionBar")
                setAttribute("android:configChanges", "orientation|screenSize|smallestScreenSize|screenLayout|keyboardHidden|uiMode")
            }
        }
    }
}

@Suppress("unused")
val stravaHeatmapPatch = patch(
    name = "Strava heatmap login",
    description = "Adds a Strava login screen to the Plugins menu and sends its cookies with Strava heatmap tile requests.",
    default = true,
) {
    compatibleWith(OSMAND_NIGHTLY, OSMAND_PLUS, OSMAND_FREE)
    dependsOn(loginScreenPatch)
    extendWith("extensions/extension.mpe")

    execute {
        val call = DownloadTileFingerprint.instructionMatches.last()
        val connection = call.instruction.registersUsed.first()

        // Same argument, result and exceptions as the original call.
        DownloadTileFingerprint.method.replaceInstruction(
            call.index,
            "invoke-static/range { v$connection .. v$connection }, " +
                    "$TILES_CLASS->getInputStream(Ljava/net/HttpURLConnection;)Ljava/io/InputStream;",
        )

        // Adds the row that opens the login screen, then sets the adapter as before.
        val setAdapter = PluginsScreenFingerprint.instructionMatches.last()
        val (list, adapter) = setAdapter.instruction.registersUsed
        PluginsScreenFingerprint.method.replaceInstruction(
            setAdapter.index,
            "invoke-static { v$list, v$adapter }, " +
                    "$PLUGINS_MENU_CLASS->setAdapter(Landroid/widget/ListView;Landroid/widget/ListAdapter;)V",
        )
    }
}
