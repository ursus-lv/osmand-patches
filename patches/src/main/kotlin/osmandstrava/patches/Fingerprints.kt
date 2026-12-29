package osmandstrava.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/**
 * MapTileDownloader.DownloadMapWorker.run()
 *
 * OsmAnd releases are obfuscated, so this uses only a log message and Android's own classes.
 */
internal object DownloadTileFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        string("Start downloading tile : "),
        methodCall(
            name = "getInputStream",
            parameters = listOf(),
            returnType = "Ljava/io/InputStream;",
        ),
    ),
)

/** EditMapSourceDialogFragment.onSaveInstanceState(), which stores the chosen storage format. */
internal object SaveMapSourceFormFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        // Only this form has the zoom setting, the storage format menu uses the next key too.
        string("max_zoom_key"),
        string("sqlite_db_key"),
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, definingClass = "this", type = "Z"),
        methodCall(name = "putBoolean"),
    ),
)

/** PluginsFragment.onCreateView(), found by the screen name the class reports. */
internal object PluginsScreenFingerprint : Fingerprint(
    classFingerprint = Fingerprint(
        returnType = "Ljava/lang/String;",
        parameters = listOf(),
        filters = listOf(string("plugins")),
    ),
    returnType = "Landroid/view/View;",
    parameters = listOf(
        "Landroid/view/LayoutInflater;",
        "Landroid/view/ViewGroup;",
        "Landroid/os/Bundle;",
    ),
    filters = listOf(
        methodCall(definingClass = "Landroid/widget/ListView;", name = "setAdapter"),
    ),
)
