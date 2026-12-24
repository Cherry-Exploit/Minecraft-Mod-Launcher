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

The shader section explains **Vibrant Visuals** and **Ray Tracing (RTX)** and
can pass a selected `.mcpack` shader/resource pack to Minecraft with read-only
access. It cannot root or inject into Minecraft, toggle Minecraft's internal
settings, or enable features unsupported by the device/platform. Activate an
imported pack in Minecraft's resource pack settings; check Minecraft's video
settings for Vibrant Visuals support. RTX availability depends on compatible
hardware and platform.

## Build

Open this directory in Android Studio and let it install the Android Gradle
Plugin and Android SDK platform 35 if prompted. Then select **Build > Build
Bundle(s) / APK(s) > Build APK(s)**. The debug APK is written under
`app/build/outputs/apk/debug/`.

The project targets Android 15 (API 35) and supports Android 6.0 (API 23) and
newer.
