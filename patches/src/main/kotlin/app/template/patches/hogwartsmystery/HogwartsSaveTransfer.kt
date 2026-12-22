package app.template.patches.hogwartsmystery

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private const val PROVIDER = "io.github.asphali0n.extension.savetransfer.SaveTransferProvider"
private const val AUTHORITY = "com.tinyco.potter.savetransfer"

private val declareSaveTransferProvider = resourcePatch {
    dependsOn(verifyHogwartsBuild)

    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            application.appendChild(
                document.createElement("provider").apply {
                    setAttribute("android:name", PROVIDER)
                    setAttribute("android:authorities", AUTHORITY)
                    // The provider itself only accepts the HM Sauvegarde app, by package name and signing certificate.
                    setAttribute("android:exported", "true")
                },
            )
        }
    }
}

@Suppress("unused")
val hogwartsSaveTransfer = bytecodePatch(
    name = "Save export and import",
    description = "Lets the companion app HM Sauvegarde export the game's account to a file and import it back, without root.",
    default = false,
) {
    compatibleWith(hogwartsCompatibility)
    dependsOn(verifyHogwartsBuild, declareSaveTransferProvider)
    extendWith("extensions/savetransfer.mpe")
}
