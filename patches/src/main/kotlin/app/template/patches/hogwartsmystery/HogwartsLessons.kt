package app.template.patches.hogwartsmystery

import app.morphe.patcher.patch.booleanOption

@Suppress("unused")
val easierHogwartsLessonMinigames = hogwartsPatch(
    name = "Easier lesson minigames",
    description = "Experimental. Adds the skip button to graded spell traces, slows the Focus circle down and widens its target, widens the green zone of the tapping bar, shows the best answer to questions in green, and makes card pairs, sorting and Quidditch targets much easier. Each part can be turned off.",
) {
    val skipSpells by booleanOption(
        key = "skipSpells",
        default = true,
        title = "Skip button on graded spells",
        description = "The skip button appears at once on every spell trace, including the graded ones of lessons. Skipping gives the best grade.",
        required = true,
    )
    val easyCircle by booleanOption(
        key = "easyCircle",
        default = true,
        title = "Slow circle, wide target",
        description = "The Focus circle is about 4.5 times slower. Its target is a wide green band: tap while the moving line is inside it.",
        required = true,
    )
    val wideGreenZone by booleanOption(
        key = "wideGreenZone",
        default = true,
        title = "Wide green zone on the tapping bar",
        description = "The green zone covers the top 85% of the bar. Tap quickly and the cursor stays in it.",
        required = true,
    )
    val easyCards by booleanOption(
        key = "easyCards",
        default = true,
        title = "Card pairs shown",
        description = "Every card keeps showing its picture, and the time is three times longer.",
        required = true,
    )
    val easySorting by booleanOption(
        key = "easySorting",
        default = true,
        title = "Sorting accepts any side",
        description = "An object counts as sorted in any of the areas, and the time is three times longer.",
        required = true,
    )
    val easyTargets by booleanOption(
        key = "easyTargets",
        default = true,
        title = "Easy Quidditch targets",
        description = "Any hit gets the best grade, from twice as far, in any order. Bludgers and barriers no longer count, and the time is twice as long.",
        required = true,
    )
    val showAnswers by booleanOption(
        key = "showAnswers",
        default = true,
        title = "Best answer in green",
        description = "Questions of lessons, dates and festivals, and choices of friendship activities.",
        required = true,
    )

    execute {
        if (skipSpells == true) {
            editPotterLibraries(immediateSpellSkip)
            editPotterLibraries(gradedSpellSkip)
        }
        if (easyCircle == true) editPotterLibraries(slowWideCircle)
        if (skipSpells == true || easyCircle == true) editPotterLibraries(lessonCode)
        if (wideGreenZone == true) editPotterLibraries(wideTappingZone)
        if (easyCards == true) editPotterLibraries(shownCards)
        if (easySorting == true) editPotterLibraries(sortingAnywhere)
        if (easyTargets == true) editPotterLibraries(easyFlyingTargets)
        if (easyCards == true || easySorting == true || easyTargets == true) editPotterLibraries(gamesCode)
        if (showAnswers == true) editPotterLibraries(bestAnswerInGreen)
    }
}

// GestureCheckVC: showSkip no longer hides the button for graded traces, and a skipped one gets the best grade.
private val gradedSpellSkip = PotterEdits(
    arm64 = listOf(
        PotterEdit(0x02ce5fc8, "0a066c94", "fe9b6794"),
        PotterEdit(0x02cde64c, "cd1b6c94", "65ba6794"),
        PotterEdit(0x02cdb8e8, "f7079f1a", "37008052"),
    ),
    x64 = listOf(
        PotterEdit(0x02c53260, "e8cb87cc01", "e85657ba01"),
        PotterEdit(0x02c4b156, "e855e6cc01", "e886d8ba01"),
        PotterEdit(0x02c4823b, "0f95c3", "b30190"),
    ),
)

// FocusVC: each half of the circle's movement takes 8 s instead of 1.75 s, the radius is graded by code that
// accepts a wider range, and that range is drawn as a green band (native/circle_target.c, placed after the code of
// native/easy_games.c).
private val slowWideCircle = PotterEdits(
    arm64 = listOf(
        PotterEdit(0x02c5709c, "b9196e94", "a9d76994"),
        PotterEdit(0x02c570e0, "a8196e94", "98d76994"),
        PotterEdit(0x02c57504, "9f186e94", "8fd66994"),
        PotterEdit(0x02c57670, "44186e94", "34d66994"),
        PotterEdit(0x02c5776c, "05186e94", "f5d56994"),
        PotterEdit(0x02c56b78, "00902f1e", "0010241e"),
        PotterEdit(0x02c56c20, "00902f1e", "0010241e"),
        PotterEdit(0x02c56ab8, "f2e06d94", "7e156a94"),
        PotterEdit(
            0x046dc0b0,
            "0a10a012091040f9eb0308aa4201271e0a10b0124101271eea0309aa434540bc2020231e214c231e" +
                "4020231e42cc231e6b0500f141ffff544338211e02102e1eea4d82526a50a7724501271e4418231e" +
                "6020251e83cc221e1f21007162000054ea031faa180000142404044e0a6d7d922b410091ec030aaa" +
                "65997fad8c2100f1a5d4a44ec6d4a44ea590834fc690834fa7e4a06ed0e4a06eb1e8a04e051ca76e" +
                "c7e8a04e061cb06ea51c714ec61c674e65993fad6b81009101feff545f0108ebc001005404e4002f" +
                "29090a8b0a010acb250140bda538211e6508251ea020221e46cc251ea820201e854c261e4a0500f1" +
                "254500bce1feff540a10a012091440f9eb0308aa4201271e0a10b0124101271eea0309aa434540bc" +
                "2020231e214c231e4020231e42cc231e6b0500f141ffff544338211e02102e1eea4d8252",
            "fd7bbda9e80301a9e11300f9e007052de10300aae00313aa0a000094e007452de11340f9e80341a9" +
                "fd7bc3a869cb0314e80300aae00301aae10302aa65cb0314ff8300d1fe4f01a909d440f9131840f9" +
                "ff0700f9690600b4530600b428a541a91f0109ebe0050054ea031faa0b0140f9aa0000b4608940bd" +
                "418940bd0020211e4d000054ea030baa082100911f0109ebe1feff546a0400b44101432d03102c1e" +
                "0849a8521f2003d522040010e02300910228211e0820201e4208231e40cc211e0101271edbffff97" +
                "e10740f9a10200b4680240f9e00313aa08e540f900013fd66c8be297e00740f9e007002de1030091" +
                "080040f9084940f900013fd6e00740f901108052080040f9081142f900013fd6e00740f9080040f9" +
                "080140f900013fd6fe4f41a9ff830091c0035fd60000803e6666663f3333b33e0000803f",
        ),
    ),
    x64 = listOf(
        PotterEdit(0x02bb4d6b, "e870ccd501", "e8b03bc401"),
        PotterEdit(0x02bb4dab, "e830ccd501", "e8703bc401"),
        PotterEdit(0x02bb5228, "e8b3c7d501", "e8f336c401"),
        PotterEdit(0x02bb5430, "e8abc5d501", "e8eb34c401"),
        PotterEdit(0x02bb4828, "f30f100550afcdfe", "f30f10053042c401"),
        PotterEdit(0x02bb48cb, "f30f1005adaecdfe", "f30f10058d41c401"),
        PotterEdit(0x02bb475b, "e8b0e9d401", "e82068c501"),
        PotterEdit(
            0x0480af80,
            "0f1034b10f107cb1100f5cf10f5cf90f59f30f59fb440f28c5440f5dc6440f28cd440f5dcf0fc2f4" +
                "05410f54f00fc2fc05410f54f90f1134b10f117cb1104883c6084839f275b94839c2743df30f100d" +
                "8c4608fd0f57db660f1f840000000000f30f102491f30f5ce0f30f59e20f28e9f30f5decf30fc2e3" +
                "010f55e5f30f11249148ffc24839d075d7488b4f2089c283e20383f8047314f30f100d0d4a08fdf3" +
                "0f1005554908fd31f6eb654189c04181e0fcffff7ff30f100def4908fdf30f1005374908fd31f666" +
                "0f1f840000000000f30f1014b1f30f105cb104f30f5dc2f30f5fcaf30f5dc3f30f5fcbf30f1054b1" +
                "08f30f5dc2f30f5fcaf30f1054b10cf30f5dc2f30f5fca4883c6044939f075c04885d27421488d34" +
                "b14531c00f1f4000f3420f101486f30f5dc2f30f5fca49ffc04c39c275eaf30f5cc8f30f10159e45" +
                "08fd0f2e0d8b4c08fd7604f30f5ed183f808730431d2eb7489c281e2f8ffff7f",
            "5756524883ec10f30f110424f30f114c24044889dfe81a000000f30f100424f30f104c24044883c4" +
                "105a5e5fe95f810f00cccccc4156534883ec18488b5f30488b8fa801000048c74424080000000048" +
                "85c90f84dc0000004885db0f84d3000000488b4118488b49204839c80f84c200000031d2488b3848" +
                "85d27411f30f1087880000000f2e828800000076034889fa4883c0084839c875db4885d20f849200" +
                "0000f30f104a18f30f10521c0f57c0f30fc2c201f30f58d1f30f5915800000000f28d80f55d90f54" +
                "c20f56c3488d157d0000004c8d742408f30f100d5c0000004c89f7e8a8800f00498b364885f67444" +
                "488b034889dfff90c8010000e89f187fff488d7424100f1306488b7c2408488b07ff909000000048" +
                "8b7c2408488b07be80000000ff9020040000488b7c2408488b07ff104883c4185b415ec300004842" +
                "0000003fcccccccccccccccccccccccc0000803e6666663f3333b33e0000803f",
        ),
    ),
)

// Used by the two groups above. Compiled from native/easy_lessons.c, it sits after the code of "Immediate spell skip" in
// duDebugDrawTileCacheLayerRegions, a debug routine nothing refers to.
private val lessonCode = PotterEdits(
    arm64 = listOf(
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
                "4014f30f",
            "4885ff0f84e7a0fefe488b4f18488b57204839d10f84d6a0fefe31c0488b314885c07411f30f108e" +
                "880000000f2e888800000076034889f04883c1084839d175db4885c00f84a6a0fefef30f105018f3" +
                "0f10581c0f57c9f30fc2cb01f30f58daf30f591dd40000000f28e10f55e20f54cb0f56ccf30f1015" +
                "b8000000f30f58d10f2ec20f8267a0fefef30f580da70000000f2ec80f8256a0fefec3488b46f848" +
                "85c00f8468301200837e64010f855e301200c780080c0000000080bfe94f3012000f57c00f2e8708" +
                "0c00000f866f4a37fe488b87e80b00004885c07448488b4818488b50204839d1743b31c0488b3148" +
                "85c07411f30f1086880000000f2e808800000076034889f04883c1084839d175dbc787080c000000" +
                "0000004885c00f841c4a37fec3c787080c000000000000e90c4a37fe0000c8c10000c8410000003f" +
                "00000041",
        ),
    ),
)

// QuizVC and SocialEncounterView: the call that fills an answer also gives the best one the green background the game uses
// for results. Compiled from native/show_answers.c, placed in dtNavMeshDataSwapEndian, which nothing refers to.
private val bestAnswerInGreen = PotterEdits(
    arm64 = listOf(
        PotterEdit(0x038493b4, "0fd33d94", "97613a94"),
        PotterEdit(0x03a1547c, "dda23694", "68313394"),
        PotterEdit(
            0x046e1a10,
            "c92a8852c989a8721f01096bc1020054080440b91f1d00716102005411a043290dc044290e1840b9" +
                "0805080b2106110b3f060071ca691b53af050d0b0b751e5329741e530ca04529ab0700543f040071" +
                "31c49f1a3f200071aa000054e1031faa2d000014e0031f2ac0035fd63f8000716a000054e1031faa" +
                "1800001421667b9202900291e30301aa440001d14400404c638000f18000404c701ca34e511ca24e" +
                "321ca14e131ca04ee01ca74ec11ca64ea21ca54e831ca44e9000004c4000004c4200029121feff54" +
                "3f0011eb800300543f067df200020054e30301aa216e7d920208038b630001cb429001914000400c" +
                "632000b16440601e4540601e2640601e0740601e44009f0c21ffff543f0011eb600100540208018b" +
                "310201cb42900191400040bd310600f100a4082f0008600e0018000e40809f0d41ffff541006100b" +
                "ef751e53297d4093df0500716b0200542e01008bed031faace050291c071de3cc1715ffcad050091" +
                "d1014039c1f15f380018204e2118200ed1f11f38c0719e3cc1711ffcc1050238111880b9bf0111eb" +
                "6bfeff540d2440b90e761e5390751e534c7d40936a7d4093bf050071ab0100548d010a8b3101008b" +
                "eb031faaad01118bad910191a00140fd6b0500910008202ea0c500fc112480b97f0111eb4bffff54" +
                "0d2840b9eb7d4093bf050071ab0200548f010b8b5101098bed031faaef01118bef01008bef9d0191" +
                "f1014039e1d15f38ad050091e2f15f38f1d11f38f1e15f38e1010039e2e11f38f1f11f38ef110091" +
                "112880b93106118bbf0111eb6bfeff540f3040b9ce7d40930d7e4093ff050071cb03005490010e8b" +
                "71010a8b21010d8b1002118b3100008bef031faa1002118b10920191000e40bd012240fcef050091" +
                "110640390102403900a4082f2118200e11020039112e403901060039012a40390008600e112a0039" +
                "012200fc012e00390018000e000e00bd10420091113080b9ff0111eb8bfdff540f3440b9ff050071" +
                "6b040054086d1c53cb010b8b4901",
            "e30315aae40314aa04000014e30314aae4031caa46000014fe57bea9f44f01a9f40304aaf50303aa" +
                "f30300aa6d710394a84a42f9a94e42f9290108cb9f0e89eb62000054087974f8880000b4f44f41a9" +
                "fe57c2a8c0035fd6e00313aaf44f41a9fe57c2a801000014ffc301d11f2003d501120010fe2b00f9" +
                "f44f06a9f40300aa76000094f30300aa0100009021283391e00314aa71000094330400b4f40300aa" +
                "e00300b409000090e8031faa202dc33d1f2003d569100070e92300f9e9030091e00f803d3f6928f8" +
                "082100911fc100f1a1ffff54680240f9e1c30091e2030091e00313aaa3008052e4031f2a082d43f9" +
                "00013fd6680240f9e00313aa2100805208ad40f900013fd6880240f9e00314aae1031f2a08ad40f9" +
                "00013fd6f44f46a9fe2b40f9ffc30191c0035fd6e80f1dfcfe0700f9f65701a9f60304aaf44f02a9" +
                "f30303aaf40300aa2671039475da45f9150400b4a88240f9c80300b4e00316aa919b8d9760030037" +
                "e00315aae10316aa1d00009476e645f968ea45f9df0208ebc00100540840201ec00240f9869b8d97" +
                "c0000037c10240f9e00315aa120000940020281e6c01005468ea45f9d6220091df0208eba1feff54" +
                "e00314aaf44f42a9f65741a9fe0740f9e80743fca7ffff17f44f42a9fe0740f9f65741a9e80743fc" +
                "c0035fd6e923bd6d080040f9028040f9fe5701a9f44f02a9f30300aaf40301aa084140f900013fd6" +
                "00000090002433910840201efce6ab97004044f98122019199617697f503002a81220191e00313aa" +
                "953f8e97a802004b0901221ecd008e97000040bdf44f42a9fe5741a92021001fe923c36cc0035fd6" +
                "ffc300d109028052e8031faafe1300f9e9230039e92300912a6868382b01088b080500911f2500f1" +
                "6a05003961ffff54e1230091e2031faa031e7197fe1340f9ffc30091c0035fd62100000000000000" +
                "1a000000000000006267526573756c74000062674163746976650068705f627574746f6e5f63686f" +
                "6963655f677265656e2e706e6700",
        ),
    ),
    x64 = listOf(
        PotterEdit(0x0386606d, "e85ec20801", "e8cecafa00"),
        PotterEdit(0x03a558d5, "e8f6c9e900", "e871d2db00"),
        PotterEdit(
            0x04812b40,
            "813f56414e447562837f0407755c554157415653448b4f188b5f1c8d049d000000008d1440448b5f" +
                "2041c1e302448b5724468d0495000000008b77288b472c8b4f3085db0f8ebf0000008d2c5b83fd02" +
                "41be01000000440f4df54489f383e30383fd047d084531ffeb6231c0c34181e6fcffff7f4531ff66" +
                "0f6e0551e9f8fc9066420f6e4cbf64660f3800c866420f6e54bf6c660f3800d066420f6e5cbf7066" +
                "0f3800d8660f62d366420f6e5cbf68660f3800d8660f62cb660f6ccaf3420f7f4cbf644983c7044d" +
                "39fe75b44885db74384e8d34bf4983c6644531ff660f6e05ece8f8fc6666662e0f1f840000000000" +
                "66430f6e0cbe660f3800c866430f7e0cbe49ffc74c39fb75e7c1e6024489cbc1e305478d1c5b4863" +
                "d24585c97e5e4c8d0c3a4981c1810000004531d2660f6f056ccff8fcf30f7e0d74f0f8fc0f1f4000" +
                "f3410f6f51e7660f3800d0f3410f7f51e7f3410f7e51f7660f3800d166410fd651f76641c141ff08" +
                "49ffc24c6377184983c1204d39f27cc8448b5724438d2c404c63c34d63cb4585d27e444f8d140849" +
                "01d24901fa4983c2644531dbf30f7e054cd1f8fc6666662e0f1f840000000000f3410f7e0a660f38" +
                "00c866410fd60a49ffc348635f244983c20c4939db7ce1448d1476c1e0024863f5837f28007e4c4d" +
                "8d1c104901f34d01cb4901fb4983c36731db66666666662e0f1f840000000000410fb66c9bfd450f" +
                "b6349b4588749bfd41882c9b6641c1449bfe0848ffc34c6377284f8d34764c39f37cd54d63da4c63" +
                "d0837f30007e6f4b8d04184801f0498d1c114c01d34801c3488d041f4883c07031dbf30f7e0556ef" +
                "f8fc660f6e0d6ee7f8fc66666666662e0f1f84000000000066c140f408f30f7e50f6660f3800d066" +
                "0fd650f666c140fe08660f",
            "4c89e14d89f8e915000000488b8d98fdffff4c8b8590fdffffe9ef000000cccc41574156534d89c6" +
                "4989cf4889fbe85df70d00498b8790040000498b8f980400004829c148c1f9034c39f176074a833c" +
                "f00074065b415e415fc34889df5b415e415feb004156534883ec484989fe488d35df010000e8ae01" +
                "00004889c3488d35da0100004c89f7e89c0100004885db74744989c64885c0746c48c70424210000" +
                "0048c74424081a000000488d05bf010000488944241031c048c744c4180000000048ffc04883f806" +
                "75ee488b034889e6488d5424184889dfb9050000004531c0ff9058060000488b034889dfbe010000" +
                "00ff9058010000498b064c89f731f6ff90580100004883c4485b415ec341574156415453504d89c4" +
                "4889cb4989fee86df60d004c8bbbc00b00004d85ff745d4983bf000100000074534c89e7e8ffb016" +
                "fea80175474c89ff4c89e6e85b000000f30f114424044c8ba3d80b00004c3ba3e00b00007432498b" +
                "3c24e8d1b016fea8017513498b34244c89ffe82c0000000f2e44240477064983c408ebd14883c408" +
                "5b415c415e415fc34c89f74883c4085b415c415e415fe9b9feffff554156534883ec104889f34989" +
                "fe488b07488b9700010000ff9080000000f30f1144240c488d3d87000000e8b56697fe488bb88008" +
                "00004883c3484889dee8c2ccb2fd89c54c89f74889dee8458419fe29c50f57c0f30f2ac5f30f1144" +
                "2408e8f16b18fef30f10442408f30f5900f30f5844240c4883c4105b415e5dc34883ec18c6042410" +
                "b8010000008a4c06ff880c0448ffc04883f80a75f04889e631d2e851739cfd4883c418c362675265" +
                "73756c740000626741637469766500cccccccccccccccccc68705f627574746f6e5f63686f696365" +
                "5f677265656e2e706e6700",
        ),
    ),
)

// FastTapVC: a call made when the screen opens also moves the limits of the green zone, used both to draw it and to judge
// the cursor. Compiled from native/wide_green_zone.c, it sits after the code of the graded spells and of the circle.
private val wideTappingZone = PotterEdits(
    arm64 = listOf(
        PotterEdit(0x02bbef8c, "c1677094", "45386c94"),
        PotterEdit(
            0x046cd0a0,
            "a241201ee00314aae103152a081940f94041201e00013fd6880240f94041201e6141201e8241201e" +
                "e00314aae103152a081940f900013fd6afffff17",
            "e20313aa01000014489c40f90900009021d940bd001940bd0020211e8d0000544933935229c3a772" +
                "091900b909f0a752091d00b96f2f04149a99193e",
        ),
    ),
    x64 = listOf(
        PotterEdit(0x02b11dfe, "e8fdb2df01", "e87d6cce01"),
        PotterEdit(
            0x047f8a80,
            "0f114dcc4109f7f30f10501cf30f5855a4f30f1155c4498b064c89f74489feff5030f30f1055c4f3" +
                "0f5855d4f30f1155a0498b06",
            "4889dae900000000488b8238010000f30f1040180f2e05150000007607c740189a99193ec7401c00" +
                "00803fe9504611009a99193e",
        ),
    ),
)

// MemoryMatchVC: the back of a card gets the picture of its front, and the clock is longer.
private val shownCards = PotterEdits(
    arm64 = listOf(
        PotterEdit(0x035d39d8, "3abc4794", "78214494"),
        PotterEdit(0x035cdc58, "02c10091", "02610091"),
    ),
    x64 = listOf(
        PotterEdit(0x035bc8bd, "e8dea43301", "e8c6e52401"),
        PotterEdit(0x035b62ba, "4883c230", "4883c218"),
    ),
)

// SwipeSortVC::checkVictory: an object in a wrong area takes the path of a right one. The clock is longer.
private val sortingAnywhere = PotterEdits(
    arm64 = listOf(
        PotterEdit(0x03a94920, "78f23494", "a91d3194"),
        PotterEdit(0x03a96824, "b7ea3494", "e8153194"),
        PotterEdit(0x03a97c98, "08576c39", "76ffff17"),
    ),
    x64 = listOf(
        PotterEdit(0x03ade276, "e81573e200", "e81accd200"),
        PotterEdit(0x03ae07d4, "e8b74de200", "e8bca6d200"),
        PotterEdit(0x03ae1daa, "4c8ba5b0feffff", "e9e1feffff6690"),
    ),
)

// DragFocusVC: best grade for any hit, no barrier, no Bludger, no order, a doubled reach, a keeper who waits for the ball,
// and longer clocks.
private val easyFlyingTargets = PotterEdits(
    arm64 = listOf(
        PotterEdit(0x02a0a800, "b0e07694", "f3457394"),
        PotterEdit(0x02a0c0e4, "6bda7694", "b33f7394"),
        PotterEdit(0x02a02a88, "3e6b7794", "57657394"),
        PotterEdit(0x02a05ce8, "a65e7794", "bf587394"),
        PotterEdit(0x02a05d3c, "915e7794", "aa587394"),
        PotterEdit(0x02a0f98c, "b5387794", "a8317394"),
        PotterEdit(0x02a0fa9c, "79387794", "00008052"),
        PotterEdit(0x02a0f130, "c43a7794", "1f2003d5"),
        PotterEdit(0x02a10458, "c1070054", "1f2003d5"),
        PotterEdit(0x02a1017c, "28eba772", "28fba772"),
    ),
    x64 = listOf(
        PotterEdit(0x0293a363, "e838cafb01", "e8360bed01"),
        PotterEdit(0x0293c2fa, "e871aafb01", "e881ebec01"),
        PotterEdit(0x02932007, "e8d4f9fd01", "e8b48eed01"),
        PotterEdit(0x02935496, "e845c5fd01", "e8255aed01"),
        PotterEdit(0x029354eb, "e8f0c4fd01", "e8d059ed01"),
        PotterEdit(0x0293ffbc, "e80f1ffd01", "e841afec01"),
        PotterEdit(0x029400c7, "e8241efd01", "31c00f1f00"),
        PotterEdit(0x0293f628, "e88328fd01", "0f1f440000"),
        PotterEdit(0x029409f3, "0f85fd000000", "660f1f440000"),
        PotterEdit(0x0294079c, "f30f5905d0f0f4fe", "0f1f840000000000"),
    ),
)

// Used by the three groups above. Compiled from native/easy_games.c, placed in
// dtObstacleAvoidanceDebugData::normalizeSamples, which nothing refers to.
private val gamesCode = PotterEdits(
    arm64 = listOf(
        PotterEdit(
            0x046dbfb0,
            "0b2700540a10a012090c40f9eb0308aa4001271e0a10b0124101271eea0309aa424540bc2020221e" +
                "214c221e0020221e00cc221e6b0500f141ffff540038211e02102e1eea4d82526a50a7724401271e" +
                "4318201e0020241e00f6034f63cc221e1f21007162000054ea031faa180000142404044e0a6d7d92" +
                "2b410091ec030aaa65997fad8c2100f1a5d4a44ec6d4a44ea590834fc690834fa7e4a06ed0e4a06e" +
                "b1e8a04e051ca76ec7e8a04e061cb06ea51c714ec61c674e65993fad6b810091",
            "e30315aa080000140110211e0008211ec09a03142104018bced403140028201ebc9a0314602042bd" +
                "0028201e602002bdac9a031409a841a93f010aebe0010054e8031faa2b0140f9a80000b4618940bd" +
                "028940bd2020221e4d000054e8030baa292100913f010aebe1feff54680000b4e00308aac0035fd6" +
                "d6050414fe0f1ef8f44f01a9f30300aa002041f9400100b4f40301aa86528c9760000037e0031f2a" +
                "05000014e00313aae10314aa0107049400000012f44f41a9fe0742f8c0035fd6",
        ),
    ),
    x64 = listOf(
        PotterEdit(
            0x0480ae80,
            "4863074885c00f8e7d070000488b4f1889c283e20383f8047314f30f100d8a4b08fdf30f1005d24a" +
                "08fd31f6eb624189c04181e0fcffff7ff30f100d6c4b08fdf30f1005b44a08fd31f6660f1f440000" +
                "f30f1014b1f30f105cb104f30f5dc2f30f5fcaf30f5dc3f30f5fcbf30f1054b108f30f5dc2f30f5f" +
                "caf30f1054b10cf30f5dc2f30f5fca4883c6044939f075c04885d27421488d34b14531c00f1f4000" +
                "f3420f101486f30f5dc2f30f5fca49ffc04c39c275eaf30f5cc8f30f10151e47",
            "4c89f9e91f000000f30f5905ac000000e90bbf0e00488d3476e9f2a60f00f30f58c0e9f9be0e00f3" +
                "0f108120020000f30f58c0f30f118120020000e9b0be0e00488b4f18488b57204839d10f840f6b10" +
                "0031c0488b314885c07411f30f108e880000000f2e888800000076034889f04883c1084839d175db" +
                "4885c00f84df6a1000c341574156534989ff488bbf4002000031db4885ff741c4989f6e8504911fe" +
                "a80174104c89ff4c89f6e8a16f100089c383e30189d85b415e415fc300004040",
        ),
    ),
)
