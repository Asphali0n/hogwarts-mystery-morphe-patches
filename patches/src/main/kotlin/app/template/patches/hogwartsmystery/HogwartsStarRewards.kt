package app.template.patches.hogwartsmystery

import app.morphe.patcher.patch.intOption

@Suppress("unused")
val multiplyHogwartsStarRewards = hogwartsPatch(
    name = "Star rewards multiplier",
    description = "Experimental. Multiplies the reward you choose after each star of an activity by a whole number from 1 to 1000, on the choice screen and when it is granted. Gems are not multiplied.",
) {
    val multiplier = intOption(
        key = "multiplier",
        default = 10,
        title = "Multiplier",
        description = "Whole number from 1 to 1000. With 10, 1 courage point becomes 10. 1 keeps the original rewards.",
        required = true,
    ) { it != null && it in 1..1000 }

    execute {
        // The compiled code ends with its multiplier, a little-endian float.
        val multiplierBytes = "%08x".format(Integer.reverseBytes(multiplier.value!!.toFloat().toRawBits()))

        // Two calls are redirected to code compiled from native/star_rewards.c:
        // - InteractionActionState::afterCompleteScript, where the chosen reward is appended to the granted Reward;
        // - ActivityRewardVC::onViewLoaded, where the three buttons read their amounts. Other screens sharing this
        //   controller are recognised by their callback and keep the original amounts.
        // The code takes the place of duDebugDrawTileCachePolyMesh, a debug routine nothing refers to.
        editPotterLibraries(
            arm64 = listOf(
                PotterEdit(0x03428f50, "14644e94", "56914a94"),
                PotterEdit(0x02324e78, "ea639294", "b3a18e94"),
                PotterEdit(
                    0x046cd4a8,
                    "001100b4ff0303d1ed33036deb2b046de923056dfd7b06a9fc6f07a9fa6708a9f85f09a9f6570aa9" +
                        "f44f0ba9fd830191080040f90940201e00102e1ef50301aa370040b941008052081140f92840201e" +
                        "f40302aaf30300aa00013fd6a80a40b9f87a1f53f71300f91f050071f81f00b96b0f0054ff0a0071" +
                        "6d0d0054f9031f2afa031faae80a00d1dc008052e80300f909000014fae740a9a80a80b9f81f40b9" +
                        "f71340f95a0700913903180b5f0308eb6a0d0054a81640f900697a38a80e40f91ffc0071e81700f9" +
                        "80000054c00000351600a8520700001416009852f61fa87204000014e11f805234f50594f603002a" +
                        "287f7f93e91740f9187f1a1bfae700a9f90340f92801088b",
                    "fe4fbfa9f30300aa2456c797681240f900a10ed1fe4fc1a823000014fd0f1ef8fe4f01a9ffc30ed1" +
                        "2ad040f9e90300aaf30308aaca0000b4480140f98a1500904ac134911f010aebe0000054e80313aa" +
                        "e00309aaffc30e91fe4f41a9fd0742f89d2ac717e0030091e10309aa3c827597e00300910c000094" +
                        "e0030091e80313aa952ac797e0030091c4057397ffc30e91fe4f41a9fd0742f8c0035fd6e10314aa" +
                        "dfffff17fe57bea9951b00d0f44f01a9f30300aaa1d646f90080019122008052bc13df9708000090" +
                        "f40300aae00313aa00ad45bda52fc797140100b460820191e20314aaa1d646f9f44f41a923008052" +
                        "fe57c2a83910df17f44f41a9fe57c2a8c0035fd6" +
                        multiplierBytes,
                ),
            ),
            x64 = listOf(
                PotterEdit(0x033eb54e, "e82dad5001", "e8fdd94001"),
                PotterEdit(0x021d565d, "e87eca7102", "e86e396202"),
                PotterEdit(
                    0x047f8f50,
                    "554889e54157415641554154534881ec880000004885ff0f84780200004989f54889fb48899578ff" +
                        "fffff30f1145d4f30f114dd08b06488945b0488b07f30f1005cb6609fdbe02000000ff5020418b45" +
                        "0885c04c896db80f8e80020000488b4db083f9020f8e3d020000448d340989c8488945904531ff45" +
                        "31e4448975cceb234c8b65a049ffc44c8b6db849634508448b75cc4c8b7d984501f74939c40f8d3a" +
                        "020000498b4518488945a8498b4528420fb63c2083ff3f741785ff7523c745c000000040eb27662e" +
                        "0f1f840000000000c745c000c0ff40eb140f1f8000000000beff000000e8d65e18008945c04c897d" +
                        "984d63c7",
                    "534889fbe817020dff48c7c758fcffff48037b205be97a000000cccc4156534881ecb80300004889" +
                        "fb488b82a00100004885c0740c488d0df4972b00483908740a4889dfe8f7310cffeb264989e64c89" +
                        "f7e82a51affd4c89f7e8360000004889df4c89f6e8d7310cff4c89f7e82f85a4fd4889d84881c4b8" +
                        "0300005b415ec3cc488b9540feffff4881ea58010000e989ffffffcc41574156534989ff488d5f60" +
                        "488b35d1b137004889dfba01000000e82cc070ff4989c6f30f1005310000004c89ffe839470cff4d" +
                        "85f6741c488b35a5b137004889df4c89f2b9010000005b415e415fe9f8b170ff5b415e415fc3cccc" +
                        multiplierBytes,
                ),
            ),
        )
    }
}
