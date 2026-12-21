SAMEJA AI ASSISTANT — STARTER PROJECT

This is an Android Studio Kotlin starter source project, not a compiled APK.

Current demo commands (speech recognizer must support Urdu):
- Say “Sameja YouTube kholo” / “Sameja یوٹیوب کھولو”
- Say “Sameja WhatsApp kholo” / “Sameja واٹس ایپ کھولو”
- Say “Sameja torch on karo” / “Sameja ٹارچ آن کرو”

Important limits:
1. Android SpeechRecognizer may use the network and Urdu/offline availability depends on the phone's speech services.
2. Continuous recognition is restarted after each result and may be interrupted by Android battery/background restrictions. Keep the app's persistent notification and allow background activity/autostart if Huawei settings offer them.
3. This prototype does NOT verify the speaker's identity. Any voice saying the wake phrase may trigger it. Voice biometrics need a separate speaker-verification model and are not a secure lock.
4. Call-by-contact, screen lock, and more commands need additional permissions/APIs and careful testing.
5. The app cannot power on a fully shut-down phone or bypass the lock screen.

Build:
- Install Android Studio on a computer.
- Open this folder as a project.
- Let Gradle sync.
- Build > Build APK(s).
- Install the debug APK on your Huawei P20 Pro and grant microphone permission.

This prototype uses Android's built-in SpeechRecognizer and TextToSpeech; it does not send commands to a custom cloud AI.


GitHub Actions build:
- Upload the complete extracted project directory contents to the repository root, preserving folders.
- The workflow at .github/workflows/build-apk.yml builds app-debug.apk.
- In GitHub, open Actions and select "Build Sameja AI Assistant APK".
- Download the artifact named Sameja-AI-Assistant-debug-apk after a green successful run.
