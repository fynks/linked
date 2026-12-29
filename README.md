# linked

A small Android link saver for one person. Share an HTTP or HTTPS link to linked and it is saved on the device. If the same link is already saved, linked says `Already saved` and leaves the list unchanged.

## Features

- Share a URL from a browser or another app.
- Open the app to see all saved link cards.
- Search by title, description, site, or URL.
- Add a link manually with an optional title.
- Open a saved link in the system browser.
- Fetch Open Graph titles, descriptions, site names, and image URLs in the background without downloading images.
- Export every link as a self-contained HTML file with a copyable URL list through Android's file picker.
- Tap a link to open it, or long press to delete it after confirmation.
- Copy all saved URLs from Tools, one per line.
- Delete all links after a confirmation.
- Light and dark themes, edge-to-edge layout, and Android 15 support.

Links stay in app-private storage. linked has no account, analytics, or backup transfer. It fetches public page metadata for links you choose to save, over HTTP or HTTPS, but never downloads preview images.

## Build

Requires JDK 25 and Android SDK platform 37.2. The app still targets Android 15 and earlier, with minSdk 26.

```bash
./gradlew :app:testDebugUnitTest :app:lintRelease
./gradlew :app:assembleRelease
```

The release build is unsigned when no signing configuration is supplied. For a local signed build, set `LINKED_KEYSTORE_FILE`, `LINKED_KEYSTORE_PASSWORD`, `LINKED_KEY_ALIAS`, and `LINKED_KEY_PASSWORD`, or create an untracked `keystore.properties` file with `storeFile`, `storePassword`, `keyAlias`, and `keyPassword`.

## CI and releases

`.github/workflows/build.yml` runs unit tests and Android lint, builds release APK and AAB files, checks ZIP alignment and the APK signature, and uploads the artifacts. Gradle build caching and configuration caching are enabled, and pull request jobs restore caches read-only. Same-repository pull request builds also publish a `linked-verification` report to the PR Artifacts tab with a link to the `linked-apk` artifact. Pull request builds use an ephemeral signing key when no repository secrets are available, so the APK can be installed for testing. That key changes between runs.

Published releases require stable signing secrets:

| Secret | Value |
| --- | --- |
| `ANDROID_KEYSTORE_BASE64` | Base64-encoded release keystore |
| `ANDROID_KEYSTORE_PASSWORD` | Keystore password |
| `ANDROID_KEY_ALIAS` | Key alias |
| `ANDROID_KEY_PASSWORD` | Key password |

A tag named `v1.2.3` becomes version `1.2.3`. Manual releases can be started from the Actions tab with a `release_tag`. Release jobs refuse to publish with an ephemeral key.

## Design notes

The UI uses one spacing scale, one set of card and control shapes, hairline borders, and system fonts. The two screens are Links and Tools. Search stays on the library screen. Tap a card to open it and long press to delete it. Export uses the system document picker, so no storage permission is needed. The exported page includes a readonly URL textarea and an inline copy button, with no external resources. Launcher artwork uses a warm paper background, a navy and amber symbol, 108 dp adaptive layers, and density-specific legacy icons.
