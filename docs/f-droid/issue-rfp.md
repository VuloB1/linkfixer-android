# RFP: LinkFixer

**App name:** LinkFixer

**Description:** Android app that converts links from social networks into links that show video and previews directly in Discord. Share a post from X, Instagram, Bluesky, TikTok, Facebook or Reddit, pick LinkFixer, and the link is fixed and copied to the clipboard. No internet permission, no tracking.

**License:** MIT

**Source code:** https://github.com/VuloB1/linkfixer-android

**Issue tracker:** https://github.com/VuloB1/linkfixer-android/issues

**Website:** https://github.com/VuloB1/linkfixer-android (no separate site)

**Application ID:** `com.freebuff.linkfix`

**Categories:** Internet

**Anti-features:** None. The app has no internet permission, no ads, no tracking and no non-free dependencies.

**Version to package:** 2.1 (versionCode 12), tag `v2.1`

**Build instructions:**
- JDK 17, Android SDK platform 35, build-tools 35.0.0.
- Gradle Wrapper 8.9 is included; AGP 8.7.3 and Kotlin 2.0.21.
- Command: `./gradlew assembleRelease` in the repo root.
- Output: `app/build/outputs/apk/release/app-release-unsigned.apk`.
- No flavors, no native code, no external libraries at runtime. JUnit 4.13.2 is test-only.
- Unit tests: `./gradlew testDebugUnitTest`.

**Fastlane metadata:** Included in the repo under `fastlane/metadata/android/` (en-US and es): title, short and full description, changelog for versionCode 12, 512x512 icon and two phone screenshots. The screenshots are renders of the real layout, not photos of a device.

**Notes:** The APK in the GitHub release is a debug build for direct testing. F-Droid should build and sign from source.

**Draft fdroiddata recipe:** see `docs/f-droid/com.freebuff.linkfix.yml` in the repo.
