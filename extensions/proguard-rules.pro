# R8 rules shared by all extensions (applied in settings.gradle.kts).
# The Hogwarts Mystery patches edit native code only and ship no extension today.

-dontobfuscate
-dontoptimize
-keep class io.github.asphali0n.extension.** { *; }
