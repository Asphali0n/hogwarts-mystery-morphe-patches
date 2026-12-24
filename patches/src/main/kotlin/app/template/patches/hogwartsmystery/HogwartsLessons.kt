package app.template.patches.hogwartsmystery

@Suppress("unused")
val easierHogwartsLessonMinigames = hogwartsPatch(
    name = "Easier lesson minigames",
    description = "Experimental. Adds the skip button to the graded spell traces of lessons; skipping gives the best grade. Slows the Focus circle down and makes its target much wider. Includes Immediate spell skip.",
) {
    dependsOn(immediateHogwartsSpellSkip)

    execute {
        // GestureCheckVC: showSkip no longer hides the button for graded traces, and a skipped one gets the best grade.
        // FocusVC: each half of the circle's movement takes 8 s instead of 1.75 s, its line is thicker, and the radius
        // is graded by code that accepts a wider range. The added code is compiled from native/easy_lessons.c and sits
        // after that of "Immediate spell skip" in duDebugDrawTileCacheLayerRegions, a debug routine nothing refers to.
        editPotterLibraries(
            arm64 = listOf(
                PotterEdit(0x02c5709c, "b9196e94", "a9d76994"),
                PotterEdit(0x02c570e0, "a8196e94", "98d76994"),
                PotterEdit(0x02c57504, "9f186e94", "8fd66994"),
                PotterEdit(0x02c57670, "44186e94", "34d66994"),
                PotterEdit(0x02c5776c, "05186e94", "f5d56994"),
                PotterEdit(0x02ce5fc8, "0a066c94", "fe9b6794"),
                PotterEdit(0x02cde64c, "cd1b6c94", "65ba6794"),
                PotterEdit(0x02cdb8e8, "f7079f1a", "37008052"),
                PotterEdit(0x02c56b78, "00902f1e", "0010241e"),
                PotterEdit(0x02c56c20, "00902f1e", "0010241e"),
                PotterEdit(0x02c56aa4, "0190221e", "0110251e"),
                PotterEdit(
                    0x046ccf40,
                    "f0031faa6f651a538801084b1b188052e82f00b9a801094b3c109052e82b00b9c8010a4bfa010b4b" +
                        "e81f00b906000014e8c340a93903178b100600911f0208ebe00a00540e02221ef8031faaf00b00f9" +
                        "0400001418070091ff0218eba0feff54680a40f90801198b15697838bffe037120ffff54681640f9" +
                        "e11f80520801198b00697838a7f605940b7c1853091c00120a3c0853ed33452929311b1b0c5c1053" +
                        "a80600116b691b1b0003221e0101221e4a351b1bed1f40b9c41e40bd8c351b1b4d208052293d0012" +
                        "6b3d00122d00a072297d1c1b4a3d00126b7d0d1bcc11091fc28e422d4a7d1c1b8c3d0012e00314aa" +
                        "887d1c1b6b1d08120a08091f2b0c081f4a7d1753",
                    "a00300b409a841a93f010aeb40030054e8031faa2b0140f9a80000b4618940bd028940bd2020221e" +
                        "4d000054e8030baa292100913f010aebe1feff54c80100b40205432d04102c1e2328221e2820201e" +
                        "6308241e61cc221e0230371e0330271e2228221e2128231e4020201e2894201e4a0000549f12c417" +
                        "e00308aac0035fd628805ff8c80000b4296440b93f0500716100005409f0b75209d90bb9056a0414" +
                        "00d84bbd0820201ec502005408dc45f9680200b409a941a93f010aeb00020054e8031faa2b0140f9" +
                        "a80000b4608940bd018940bd0020211e4d000054e8030baa292100913f010aebe1feff541fd80bb9" +
                        "880000b4e00308aac0035fd61fd80bb9f91c9517",
                ),
            ),
            x64 = listOf(
                PotterEdit(0x02bb4d6b, "e870ccd501", "e8b03bc401"),
                PotterEdit(0x02bb4dab, "e830ccd501", "e8703bc401"),
                PotterEdit(0x02bb5228, "e8b3c7d501", "e8f336c401"),
                PotterEdit(0x02bb5430, "e8abc5d501", "e8eb34c401"),
                PotterEdit(0x02c53260, "e8cb87cc01", "e85657ba01"),
                PotterEdit(0x02c4b156, "e855e6cc01", "e886d8ba01"),
                PotterEdit(0x02c4823b, "0f95c3", "b30190"),
                PotterEdit(0x02bb4828, "f30f100550afcdfe", "f30f10053042c401"),
                PotterEdit(0x02bb48cb, "f30f1005adaecdfe", "f30f10058d41c401"),
                PotterEdit(0x02bb4750, "f30f100d80b3cdfe", "f30f100d0c43c401"),
                PotterEdit(
                    0x047f8920,
                    "100fb6d2c1eb1889cec1e60629ce8975a889c1c1e10629c1894dac89d0c1e00629d08945b089d8c1" +
                        "e00629d88945b431c931c0eb2066662e0f1f840000000000488b459048ffc048034db8483b45980f" +
                        "849b010000488945900f57c0f30f2ac0f30f5945d4f30f1145a431db48894d80eb1766666666662e" +
                        "0f1f84000000000048ffc348395db874b7498b45104801c8440fb624034181fcff00000074e2498b" +
                        "45284801c80fb63c03beff000000e83d6518000fb6c80fb6d489c6c1ee10400fb6f6c1e8188d0c49" +
                        "c1e106034da80fb7c969c981800000c1e9178d1452c1e2060355ac0fb7d269d2818000008d3476c1" +
                        "e6060375b00fb7f669f6818000008d0440c1e0060345b40fb7c0c1ea0f81e200ff0100c1ee0781e6" +
                        "0000ff014469f8020101004181e7000000ff0f57c0f30f2ac34109cff30f5945d4488b4588f30f58" +
                        "4014f30f1145d041",
                    "4885ff0f84e7a0fefe488b4f18488b57204839d10f84d6a0fefe31c0488b314885c07411f30f108e" +
                        "880000000f2e888800000076034889f04883c1084839d175db4885c00f84a6a0fefef30f105018f3" +
                        "0f10581c0f57c9f30fc2cb01f30f58daf30f591dd40000000f28e10f55e20f54cb0f56ccf30f1015" +
                        "b8000000f30f58d10f2ec20f8267a0fefef30f580da70000000f2ec80f8256a0fefec3488b46f848" +
                        "85c00f8468301200837e64010f855e301200c780080c0000000080bfe94f3012000f57c00f2e8708" +
                        "0c00000f866f4a37fe488b87e80b00004885c07448488b4818488b50204839d1743b31c0488b3148" +
                        "85c07411f30f1086880000000f2e808800000076034889f04883c1084839d175dbc787080c000000" +
                        "0000004885c00f841c4a37fec3c787080c000000000000e90c4a37fe0000c8c10000c8410000003f" +
                        "0000004100004041",
                ),
            ),
        )
    }
}
