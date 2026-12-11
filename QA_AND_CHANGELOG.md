# QR Studio — source update and QA notes

## Changes applied in this handoff

1. **Removed fake Pro purchase unlock.** The Pro CTA now clearly reports that Google Play Billing is not connected; Restore Purchase no longer grants entitlement without a verified purchase.
2. **Fixed returning-user startup flow.** Users who completed onboarding now land on Home rather than being forced through the paywall on every launch.
3. **Made scanner mode selection functional.** QR mode configures ML Kit for QR codes; Barcode mode configures the supported linear/2D barcode formats. The selected mode now affects actual detection, not only chip styling.
4. **Hardened scanned-link opening.** The Open action now accepts only explicit HTTP/HTTPS URLs with a host. It no longer prepends `https://` to arbitrary scanned content or tries to open non-web payloads as links.
5. **Improved scanner resource lifecycle.** The ML Kit scanner is closed and the camera analysis executor is shut down when the view is destroyed, and recreated if the fragment view is recreated.
6. **Project wrapper script marked executable.**

## Verification performed

- Parsed all 57 Android XML resource/layout files successfully; no XML parse errors were found.
- Inspected Kotlin source and project configuration.
- Attempted `./gradlew :app:assembleDebug :app:testDebugUnitTest --no-daemon`.
- **Build/tests could not run in this environment** because Gradle 9.6 was not cached and network access to `services.gradle.org` was unavailable (`UnknownHostException`). This is an environment limitation, not a successful build result.

## Important remaining work before production release

- Run Gradle sync/build in Android Studio with network access and resolve any compile/dependency issues reported there.
- Test camera scanning on physical Android devices, including permission denial, torch availability, rotation, background/foreground and gallery scans.
- Verify QR and barcode generation/export outputs with independent scanner apps and validate EAN/UPC checksums.
- Complete runtime QA of all screens, dialogs, navigation, Room persistence, settings, localization and accessibility.
- Implement Google Play Billing before enabling paid Pro entitlements.
- Dynamic QR, cloud sync and analytics require a backend; they must remain clearly unavailable until implemented.
- Review privacy policy, data safety declarations, release signing, backup behavior and accessibility before publishing.

This handoff is an improved development build, **not a certified production release**. Device-level verification remains necessary.
