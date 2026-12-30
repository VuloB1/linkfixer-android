![LinkFixer](docs/banner.png)

# LinkFixer (Android)

App Android para compartir links de redes sociales convertidos a links que se ven con video directo en Discord.

Comparte un post desde X, Instagram, Bluesky, TikTok, Facebook o Reddit, elige **LinkFixer** y listo: el link se arregla, se copia al portapapeles y una notificación te avisa. Solo se guardan conteos por red, no links ni historial.

- Android 8.0 o superior (API 26+)
- Kotlin nativo, sin librerías externas
- Sin permiso de internet: funciona 100 % en el dispositivo
- Licencia MIT

## Capturas

| Pantalla inicial | Link convertido |
|---|---|
| ![Estado inicial](docs/screenshots/idle.png) | ![Link convertido](docs/screenshots/main.png) |

> Las imágenes son renders hechos con los valores reales del layout, no capturas de un dispositivo.

## Ejemplos

| Red | Antes | Después |
|---|---|---|
| X / Twitter | `https://x.com/usuario/status/1234567890` | `https://vxtwitter.com/usuario/status/1234567890` |
| X (móvil) | `https://mobile.twitter.com/usuario/status/1234567890` | `https://vxtwitter.com/usuario/status/1234567890` |
| Instagram | `https://www.instagram.com/reel/ABC123/?igsh=xyz` | `https://kkinstagram.com/reel/ABC123/?igsh=xyz` |
| Bluesky | `https://bsky.app/profile/usuario.bsky.social/post/3abcXYZ` | `https://fxbsky.app/profile/usuario.bsky.social/post/3abcXYZ` |
| TikTok | `https://www.tiktok.com/@usuario/video/7374281606946671904` | `https://www.tiktokfix.com/@usuario/video/7374281606946671904` |
| TikTok corto | `https://vm.tiktok.com/AbC123xY/` | `https://vm.tiktokfix.com/AbC123xY/` |
| Facebook | `https://www.facebook.com/reel/2507028169813716` | `https://embeds.now/facebook.com/reel/2507028169813716` |
| Reddit | `https://www.reddit.com/r/ArgenGaming/comments/1yj8m4q/lograron/` | `https://vxreddit.com/r/ArgenGaming/comments/1yj8m4q/lograron/` |

Los links de perfil, inicio o búsqueda no se tocan. Tampoco los links que ya están arreglados. El texto alrededor, las mayúsculas y los parámetros (`?igsh=...`, `?si=...`) se conservan.

## Cómo funciona

1. Abre un post en la red social y toca **Compartir**.
2. Elige **Arreglar link para Discord** en el menú de apps.
3. LinkFixer arregla el link sin abrirse, lo copia y muestra una notificación.
4. Pégalo en Discord. El video o la vista previa se ve solo.

También funciona al abrir la app:

- **Del portapapeles**: convierte un link que copiaste antes.
- Al volver a la app detecta si el portapapeles tiene un link que se puede arreglar y lo convierte.
- **Compartir en Discord**: manda el resultado al menú de compartir de Android.

## Redes y reglas

| Red | Host que se convierte | Reemplazo | Ruta que debe tener |
|---|---|---|---|
| X | `x.com`, `twitter.com`, `mobile.twitter.com`, `www.*` | `vxtwitter.com` | `/status/` |
| Instagram | `instagram.com`, `www.instagram.com` | `kkinstagram.com` | `/p/` o `/reel/` |
| Bluesky | `bsky.app` | `fxbsky.app` | `/profile/.../post/...` |
| TikTok | `tiktok.com`, `www.`, `m.` | `tiktokfix.com` | `/@usuario/video/...` o `/photo/...` |
| TikTok corto | `vm.tiktok.com`, `vt.tiktok.com` | `vm.tiktokfix.com`, `vt.tiktokfix.com` | código corto |
| Facebook | `facebook.com`, `m.`, `www.` | `embeds.now/facebook.com` | `/reel/`, `/videos/`, `/share/`, `/watch/?v=` |
| Reddit | `reddit.com`, `www.`, `old.`, `np.` | `vxreddit.com` | `/comments/...` o `/s/...` |

Se usan las mismas reglas que el proyecto de Windows [VuloB1/linkfixer](https://github.com/VuloB1/linkfixer), sin YouTube.

## Descargar

Descarga el APK firmado desde [LinkFixer.apk](LinkFixer.apk) (versión 2.1, debug). En el teléfono, permite instalar apps de origen desconocido y ábrelo.

También está la [última release](https://github.com/VuloB1/linkfixer-android/releases).

Para F-Droid: los textos, el icono y las capturas están en `fastlane/metadata/android/`, y el borrador de la receta y de la solicitud está en `docs/f-droid/`. La solicitud ([merge request !65018](https://gitlab.com/fdroid/fdroiddata/-/merge_requests/65018)) fue cerrada por antigüedad: F-Droid pide más de 6 meses de mantenimiento público de la app. Se puede reenviar más adelante, cuando la app cumpla ese plazo.

## Compilar

Requisitos: JDK 17, Android SDK con la plataforma 35 y build-tools 35.0.0. El proyecto trae Gradle Wrapper (Gradle 8.9).

```bash
export ANDROID_HOME=/ruta/al/android-sdk
./gradlew testDebugUnitTest assembleDebug
```

El APK queda en `app/build/outputs/apk/debug/app-debug.apk`.

Para una build de release, agrega tu keystore y corre `./gradlew assembleRelease`.

## Estructura

```
app/src/main/java/com/freebuff/linkfix/
  LinkFixer.kt     reglas de conversión (Kotlin puro, sin Android)
  MainActivity.kt  pantalla principal, portapapeles y compartir
  ShareActivity.kt destino del menú Compartir (sin ventana)
  Notifier.kt      notificación del resultado
  Stats.kt         conteos por red (SharedPreferences)
app/src/test/java/com/freebuff/linkfix/LinkFixerTest.kt
app/src/main/res/drawable/ic_logo.xml, ic_launcher_foreground.xml, ...
tools/logos/trace_mark.py   traza el logo desde una imagen y genera los vectores
docs/                       imágenes del README
```

## Tests

```bash
./gradlew testDebugUnitTest
```

Los tests cubren X/Twitter, Instagram, Bluesky, TikTok, Facebook, Reddit, links parecidos que no se deben tocar, mayúsculas y textos con varios links.

## Privacidad

- No usa internet ni pide permiso de red.
- No guarda links, historial, fechas ni apps de origen.
- Solo guarda el total de links arreglados y cuántos fueron de cada red, en el almacenamiento local de la app.

## Licencia

[MIT](LICENSE)
