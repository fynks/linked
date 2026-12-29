# linked

A small Android link saver for one person. Share an HTTP or HTTPS link to linked and it is saved on the device. If the same link is already saved, linked says `Already saved` and leaves the list unchanged.

## Features

- Share a URL from a browser or another app.
- Open the app to see all saved link cards.
- Search by title, description, site, or URL.
- Add a link manually with an optional title and keyboard Next and Done actions.
- Open a saved link in the system browser.
- Fetch Open Graph titles, descriptions, site names, and image URLs in the background without downloading images.
- Export every link as a self-contained HTML file with a copyable URL list through Android's file picker.
- Tap a link to open it, or long press to delete it after confirmation. Individual deletion can be undone from the snackbar.
- Delete all links after a confirmation.
- Light and dark themes, edge-to-edge layout, and Android 15 support.

Links stay in app-private storage. linked has no account, analytics, or backup transfer. It fetches public page metadata for links you choose to save, over HTTP or HTTPS, but never downloads preview images.

## Build

Requires JDK 25 and Android SDK platform 37.2. The app targets API 36 and supports Android 8.0 and later (minSdk 26).

```bash
./gradlew :app:testDebugUnitTest :app:lintRelease
./gradlew :app:assembleRelease
```

The release build is unsigned when no signing configuration is supplied. For a local signed build, set `LINKED_KEYSTORE_FILE`, `LINKED_KEYSTORE_PASSWORD`, `LINKED_KEY_ALIAS`, and `LINKED_KEY_PASSWORD`, or create an untracked `keystore.properties` file with `storeFile`, `storePassword`, `keyAlias`, and `keyPassword`.

## CI and releases

`.github/workflows/build.yml` runs unit tests and Android lint, builds release APK and AAB files, checks ZIP alignment and the APK signature, records the signer SHA-256 fingerprint, and uploads the artifacts. Gradle build caching and configuration caching are enabled, and pull request jobs restore caches read-only. Same-repository pull request builds also publish a `linked-verification` report to the PR Artifacts tab with a link to the `linked-apk` artifact. Pull request builds use an ephemeral signing key when no repository secrets are available, so the APK can be installed for testing. That key changes between runs.

### GitHub secrets

Add these under **Settings, Secrets and variables, Actions** in the repository. Do not paste real credentials into this repository or chat.

| Secret | Required | Value |
| --- | --- | --- |
| `ANDROID_KEYSTORE_BASE64` | Yes for releases | One-line Base64 contents of the release keystore |
| `ANDROID_KEYSTORE_PASSWORD` | Yes for releases | Keystore store password |
| `ANDROID_KEY_ALIAS` | Yes for releases | `linkedrelease` |
| `ANDROID_KEY_PASSWORD` | Yes for releases | Key password, or the same store password |
| `GRADLE_ENCRYPTION_KEY` | Optional, recommended | Output of `openssl rand -base64 16`; enables encrypted configuration-cache reuse |

The automatic `GITHUB_TOKEN` needs no manual secret. The release job uses it with `contents: write` to create tags and publish releases.

### Create and back up the signing key

Generate the keystore on your own machine, outside the repository. JDK 17 or newer is sufficient for `keytool`.

Linux or macOS:

```bash
keytool -genkeypair -keystore linked-release.keystore -alias linkedrelease \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -dname "CN=linked release, O=linked, C=PK"
base64 linked-release.keystore | tr -d '\n' > linked-keystore.b64.txt
```

Enter a strong store password when prompted. Enter the same password for the key password when using a PKCS12 keystore, or record both passwords separately. Add the contents of `linked-keystore.b64.txt` as `ANDROID_KEYSTORE_BASE64`, without quotes.

PowerShell:

```powershell
keytool -genkeypair -keystore linked-release.keystore -alias linkedrelease -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=linked release, O=linked, C=PK"
[Convert]::ToBase64String([IO.File]::ReadAllBytes("$PWD\linked-release.keystore")) | Set-Content -NoNewline linked-keystore.b64.txt
```

Back up `linked-release.keystore` and both passwords offline. Anyone holding them can sign updates. Losing them means future updates need a reinstall under a new key. Never commit the keystore, Base64 file, or passwords. The repository ignore rules already cover these file types.

For optional configuration-cache encryption, run `openssl rand -base64 16` on Linux or macOS and add the output as `GRADLE_ENCRYPTION_KEY`. Builds work without it, but the Gradle action can reuse configuration-cache data more completely when it is present.

### Manual release

1. Add the required secrets above.
2. Open **Actions, Android, Run workflow**.
3. Choose `main` for a release and enter a version such as `v1.2.3` in `release_tag`. Leave it empty for a build-only test run.
4. Optionally enable `prerelease`.
5. Start the workflow. A manual release creates the tag if it is missing, verifies that an existing tag points to the selected commit, builds and verifies the APK and AAB, and publishes a GitHub Release with both files and checksums.

A tag named `v1.2.3` becomes versionName `1.2.3` and versionCode `1002004` using major × 1000000 + minor × 1000 + patch + 1. Use a higher version for every release. Tag pushes use the same release path.

The run summary includes `Signer SHA-256`. Confirm that the fingerprint stays identical across releases so Android treats new builds as updates. Release artifacts are retained for 90 days; ordinary test artifacts are retained for 14 days.

## Design notes

The UI uses one spacing scale, one set of card and control shapes, hairline borders, and system fonts. The two screens are Links and Tools. Search stays on the library screen, and Android Back closes it. Tap a card to open it and long press to delete it. Export uses the system document picker, so no storage permission is needed. The exported page includes a readonly URL textarea and an inline copy button, with no external resources. The launcher, splash screen, and home toolbar share one paper, deep-navy, and warm-gold badge. Adaptive icons use 108 dp layers and density-specific legacy assets; navy primary actions and gold accents carry the same palette into the app.
