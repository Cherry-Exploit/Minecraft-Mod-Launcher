# Minecraft-Mod-Launcher

A small Android app for selecting a Minecraft Bedrock `.mcpack` or `.mcaddon`
file and opening it with Minecraft.

The app uses Android's system document picker and passes the selected URI to
Minecraft with read permission. It does not request broad storage access and
does not copy, edit, or delete Minecraft files. Minecraft Bedrock must be
installed on the device.

## Build

Open this directory in Android Studio and let it install the Android Gradle
Plugin and Android SDK platform 35 if prompted. Then select **Build > Build
Bundle(s) / APK(s) > Build APK(s)**. The debug APK is written under
`app/build/outputs/apk/debug/`.

The project targets Android 15 (API 35) and supports Android 6.0 (API 23) and
newer.
