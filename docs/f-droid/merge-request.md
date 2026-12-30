# Merge request a fdroiddata

Repo: https://gitlab.com/fdroid/fdroiddata
Rama nueva sugerida: `com.freebuff.linkfix`
Archivo a añadir: `metadata/com.freebuff.linkfix.yml` (copia el contenido de `docs/f-droid/com.freebuff.linkfix.yml`)

## Título del MR

New app: LinkFixer (com.freebuff.linkfix)

## Descripción del MR

Adds LinkFixer, an Android app that converts links from social networks (X, Instagram, Bluesky, TikTok, Facebook, Reddit) into links that show video and previews directly in Discord.

- License: MIT
- Source code: https://github.com/VuloB1/linkfixer-android
- Version 2.1, versionCode 12, tag `v2.1`
- No internet permission, no ads, no tracking, no anti-features
- Native Kotlin, no runtime dependencies, Gradle Wrapper 8.9 (AGP 8.7.3, Kotlin 2.0.21)
- Builds with F-Droid's Gradle recipe: `subdir: app`, `gradle: - yes`
- Fastlane metadata included in the app repo (en-US and es): texts, icon and 2 phone screenshots
- Unit tests: `./gradlew testDebugUnitTest`

Note: the APK in the GitHub release is a debug build for direct testing; it does not need to be used.

## Checklist

- [ ] Pipeline de `fdroiddata` pasa (lint y build).
- [ ] `./gradlew assembleRelease` funciona con JDK 17 y SDK 35.
- [ ] Revisar que la receta no necesite `outputs` ni `prebuild` extra.
