### Integrated assistant development

The `feature/integrated-assistant` branch is the integration workspace.

Planned work:
- Android UI and persistent chat history
- Voice input and text-to-speech lifecycle improvements
- Authenticated AI backend; never embed provider secrets in the APK
- Optional consent-based camera analysis
- Automated build and test checks

These upgrades are planned, not yet implemented or verified. Keep the local demo available until the backend is configured.

## Existing starter

A native Android starter app with a futuristic dark interface, chat UI, speech input, text-to-speech replies, and camera capture guarded by Android runtime permission prompts.

## Features
- Jetpack Compose dark sci-fi inspired interface
- Local demo chat flow
- Voice input through Android speech recognition
- Spoken assistant responses through Android TextToSpeech
- Camera preview through the system camera flow
- Runtime permission requests for microphone and camera
- No API key or paid service required for this starter

## Open in Android Studio
1. Clone or download this repository.
2. Open the project root (the folder containing `settings.gradle.kts`).
3. Use JDK 17 and allow Gradle to sync.
4. Run the `app` configuration on an Android device or emulator (Android 8.0+).

## AI backend
The current chat uses a small local demo responder. It is not connected to a large language model yet. Add a secure backend endpoint and call it from the app. Do not put private API keys in the Android app or commit secrets to GitHub.

## Permissions and privacy
- Microphone permission is requested only when the voice button is tapped.
- Camera permission is requested only when the camera button is tapped.
- Camera capture uses Android's system camera activity and displays the returned preview in the app.
- Captured preview is kept in app memory and is not uploaded.

## Build
Android Gradle Plugin 8.7.3, Kotlin 2.0.21, compile SDK 35, minimum SDK 26, JDK 17.
