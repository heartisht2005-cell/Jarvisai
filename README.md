# JARVIS AI — Android starter
Kotlin + Jetpack Compose Android assistant starter.

Included: dark chat UI, OpenAI chat API (`gpt-4o-mini`), AES-GCM API-key encryption using Android Keystore, tap-to-speak via Android speech recognition, TextToSpeech replies, and a GitHub Actions debug-APK workflow.

Not included yet: always-on “Hey JARVIS” wake phrase, background listening, phone-control automation, backend proxy, or a verified APK/device test.

Enter your own API key in the app Settings. API use may incur charges; prompts are sent to the API provider. Do not commit keys or secrets to GitHub. A key embedded in a client app may still be extracted; a backend proxy is safer for production.

After uploading, open Actions and run “Build JARVIS Android APK”. Download the `JARVIS-debug-apk` artifact only after the workflow succeeds.
