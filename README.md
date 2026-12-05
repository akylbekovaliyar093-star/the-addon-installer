# Addon Installer

Android app for importing Minecraft Bedrock add-ons.

## Supported files
- .mcpack
- .mcaddon

## Build
Push to the main branch or run the **Android APK** workflow manually in GitHub Actions. Download the `Addon-Installer-APK` artifact from the completed workflow run.

The app uses Android's system file picker and passes the selected add-on to Minecraft for import. Android/Minecraft version behavior may vary.
