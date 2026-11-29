# Dipesh AI Assistant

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
2. Open the project root (the folder containing `settings.gradle.kts`) in Android Studio.
3. Use JDK 17 and allow Gradle to sync.
4. Run the `app` configuration on an Android device or emulator (Android 8.0+).

## Important: AI backend
The current chat uses a small local demo responder. It is not connected to a large language model yet. To enable real AI answers, add a secure backend endpoint and call it from the app. Do not put private API keys in the Android app or commit secrets to GitHub.

## Permissions and privacy
- Microphone permission is requested only when the voice button is tapped.
- Camera permission is requested only when the camera button is tapped.
- Camera capture uses Android's system camera activity and displays the returned preview in the app.
- Captured preview is kept in app memory and is not uploaded.

## Build
Android Gradle Plugin 8.7.3, Kotlin 2.0.21, compile SDK 35, minimum SDK 26, JDK 17.
