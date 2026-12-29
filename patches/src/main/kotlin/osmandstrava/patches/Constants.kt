package osmandstrava.patches

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

private const val OSMAND_ORANGE = 0xFF8800

private fun osmand(name: String, packageName: String, vararg tested: String) = Compatibility(
    name = name,
    packageName = packageName,
    apkFileType = ApkFileType.APK,
    appIconColor = OSMAND_ORANGE,
    // Other versions can work too, but were not checked.
    targets = tested.map { AppTarget(version = it) } + AppTarget(version = null, isExperimental = true),
)

internal val OSMAND_NIGHTLY = osmand("OsmAnd Nightly", "net.osmand.dev")
internal val OSMAND_PLUS = osmand("OsmAnd+", "net.osmand.plus")
internal val OSMAND_FREE = osmand("OsmAnd", "net.osmand", "5.4.11")
