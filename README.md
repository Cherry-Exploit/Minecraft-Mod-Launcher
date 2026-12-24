# Minecraft-Mod-Launcher

A small Android app for selecting a `.mcpack`, `.mcaddon`, `.mcworld`, `.jar`,
or `.zip` file and choosing a Minecraft destination.

The app uses Android's system document picker and passes the selected URI to
Minecraft Bedrock/MCPE with read permission when the selected format is
supported. It does not request broad storage access and does not copy, edit,
or delete Minecraft files.

Bedrock/MCPE import supports `.mcpack`, `.mcaddon`, and `.mcworld`. `.jar` and
`.zip` files are recognized by the picker but are not installed. Minecraft
Java launcher integration and Java-to-Bedrock mod conversion are not
implemented; changing a file extension cannot convert a Java mod.

## Build

Open this directory in Android Studio and let it install the Android Gradle
Plugin and Android SDK platform 35 if prompted. Then select **Build > Build
Bundle(s) / APK(s) > Build APK(s)**. The debug APK is written under
`app/build/outputs/apk/debug/`.

The project targets Android 15 (API 35) and supports Android 6.0 (API 23) and
newer.
