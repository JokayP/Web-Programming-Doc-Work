# SkillCheck Android

Jordan Sanchez Velarde retains WP-89 ownership. Darwin Toapanta implemented this emergency recovery for the Scrum team.

The Android app uses Capacitor 8.6.3 with application ID `edu.uce.skillcheck.mobile`, Java 21 and Android SDK 36. It packages the same `apps/web/dist` bundle used by SkillCheck web and desktop. The WebView origin is `https://localhost`, which must be included in the exact Gateway CORS allowlist.

```sh
pnpm install --frozen-lockfile
VITE_API_BASE_URL=https://approved-ingress.example pnpm --dir apps/web run build
pnpm --dir apps/mobile exec cap sync android
cd apps/mobile/android
bash gradlew --no-daemon assembleDebug
```

Use the approved DEV host HTTPS origin on physical devices, AWS Academy HTTPS ingress for QA and the approved HTTPS production origin for PROD. Replace the example URL at build time. The debug APK is produced at `android/app/build/outputs/apk/debug/app-debug.apk` relative to this directory. Use the project Gradle wrapper.

For an explicitly authorized synthetic-data emulator session, build React with `VITE_API_BASE_URL=http://10.0.2.2:8081`, sync, and pass `-PskillcheckEmulatorHttp=true` to `assembleDebug`. This opt-in allows mixed content only in that debug variant and limits cleartext network access to the Android emulator host alias. The default debug build and release variants require HTTPS. Physical-device testing requires an approved reachable HTTPS origin and does not use the emulator exception.

The generated native project is present. The shared React package is pending integration into `develop`. Sync, APK assembly and device verification require that frontend output. See the [product acceptance checklist](../../docs/sprint-2/product-acceptance.md).

## Microphone (WP-107)

Oral challenges record audio in the WebView with `getUserMedia` and `MediaRecorder`. The manifest declares:

- `android.permission.RECORD_AUDIO` (dangerous permission, granted by the user at runtime);
- `android.permission.MODIFY_AUDIO_SETTINGS` (normal permission, granted at install). Capacitor 8.6.3 `BridgeWebChromeClient.onPermissionRequest` requests it together with `RECORD_AUDIO` and grants the WebView microphone only when both are granted, so it is required;
- `android.hardware.microphone` with `required="false"`, so devices without a microphone can still install the app.

Runtime flow, verified on a Xiaomi 21121210G (Android 13, API 33): the first `getUserMedia` call shows the system dialog "Allow SkillCheck to record audio?" (While using the app / Only this time / Don't allow). Denying rejects `getUserMedia` with `NotAllowedError`; re-allowing from Settings > Apps > SkillCheck > Permissions > Microphone works without a new dialog. The WebView origin `https://localhost` is a secure context.

Notes for the recording screen:

- The Android WebView reports `navigator.permissions.query({ name: "microphone" })` as `prompt` even after the user granted the permission. Do not rely on it; call `getUserMedia` and handle the error.
- During a phone call recording continues without an error but only captures the user's side; Android does not give apps the call audio.

`python scripts/check_native_permissions.py` checks the manifest entries. The device procedure and evidence are in [native-mic-test.md](../../docs/sprint-3/native-mic-test.md).
