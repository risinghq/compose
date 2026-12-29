# RisingHQ Compose

[Watch Maru introduce the first episode](docs/brisa-preview.mp4) · [See the picture exercise](docs/sound-check.png)

[Brisa](apps/brisa) follows a community radio crew recording the sounds of Lima.
Tap the language on Journey to choose Spanish, Mandarin Chinese (simplified
characters with pinyin), German or Chanka Quechua. The prompts are in English.
Each of the twelve episodes opens with illustrated vocabulary practice.
Read, listen, assemble sentences and write from memory across 288 dialogue
turns. Missed lines return at the end of the episode. Install a voice for your course in
Android's text-to-speech settings for listening practice. Without a voice,
Brisa shows a translation prompt. In Review, practice five pictures at any time or revisit missed lines.

Brisa saves progress and missed lines on this device for each course.
Sign in from Profile to sync Spanish progress. Brisa sends your Google ID token and completed Spanish exercise count
to the [sync service](apps/api). The service verifies the token and stores
your Google subject ID and highest count. Sign in again to restore progress.

Android apps live in `apps/`. The shared [accounts module](packages/accounts)
opens the Google account picker through Android Credential Manager.

## Build Brisa

Install JDK 25 and Android SDK Platform 37.2. Set `ANDROID_HOME` to the SDK
directory and run the following commands from the repository root.

```sh
./gradlew :apps:brisa:testDebugUnitTest :apps:brisa:assembleDebug
./gradlew :apps:brisa:signingReport --no-configuration-cache
```

To sign in with your own debug key, register an Android OAuth client for
`com.risinghq.brisa` and the debug SHA-1 from the signing report. Create a web
client in the same Google Cloud project and set `clientId` in
[MainActivity.kt](apps/brisa/src/main/kotlin/MainActivity.kt) to its public
client ID. Keep client secrets out of the app.

Connect a device with Google Play services and run
`./gradlew :apps:brisa:installDebug`. Open Brisa and select Start episode.
