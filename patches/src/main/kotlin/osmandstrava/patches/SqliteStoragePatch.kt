package osmandstrava.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

@Suppress("unused")
val sqliteStoragePatch = patch(
    name = "SQLite storage by default",
    description = "Preselects \"SQLiteDB file\" as the storage format when an online map source is added.",
    default = true,
) {
    compatibleWith(OSMAND_NIGHTLY, OSMAND_PLUS, OSMAND_FREE)

    execute {
        val field = SaveMapSourceFormFingerprint.instructionMatches[2].fieldReference
        val constructor = SaveMapSourceFormFingerprint.classDef.methods.single { it.name == "<init>" }

        // Editing an existing source sets the field again from that source, so this only changes new ones.
        constructor.addInstructions(
            constructor.implementation!!.instructions.size - 1,
            """
                const/4 t0, 0x1
                iput-boolean t0, p0, $field
            """,
        )
    }
}
