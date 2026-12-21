# UNEC Students Hub (Android)

Android application for **UNEC Students Hub**. The launcher opens the live website in a Trusted Web Activity, so the site and APK share the same layouts, themes, menus and web account.

[Download the Android 1.2.5 preview APK](https://unecstudentshub.com/downloads/unec-students-hub-1.2.5-preview.apk?build=9) (Android 8.0+).

**Upgrading from 1.2.4 or earlier** requires a one-time reinstall because the signing certificate changed. Check account sync and back up any local data before uninstalling. App-only data can be lost. Install the new APK after removing the old app.

Build 9 and future updates use the release certificate with SHA-256 fingerprint `A5:7A:8B:C4:E8:5A:2E:34:1C:D3:95:15:ED:D0:A4:13:14:75:47:F7:AD:00:4D:60:29:13:4E:D8:7F:FE:C9:05`. Keep the encrypted keystore and its password backed up separately.

Press and hold the launcher icon and choose **Oflayn alətlər** (**Offline tools**) to open the bundled tools and saved Android data. They also open automatically when Android has no active network. On devices whose browser cannot open a Trusted Web Activity, the site opens through a browser tab.

## Bundled tools
- **Functions and Games**: Open study tools, Unepoly, and website features from the Functions tab. Unepoly runs offline in the app. Discounts, career listings, the online wardrobe and Arena records open in the browser.
- **Course Materials & Subject Catalog**: Browse PDFs, study resources, and extra materials across Courses 1–4 and UNEC majors, filter by format/type/major, favorite items, rate materials, add study notes, open/download PDFs, and report issues.
- **Practice**: Opens the website's practice screen in the browser, where sign-in, results, written practice and daily limits are managed by the website. The native prototype's local quiz implementation is retained in the codebase but is not exposed as the main practice flow.
- **GPA Calculator & Predictor**: UNEC earned-credit (`score >= 51`) GPA calculation with animated ring indicator, snapshot history comparison, target GPA prediction, and sharing.
- **Curriculum (Major Plan)**: 8-semester study plans across 25 UNEC majors with credit completion tracking, subject codes toggle, absence limits, and direct links to matching materials.
- **Student Compass**: Bilingual (AZ/EN) guidance articles for students and applicants with category filters, search, bookmarks, collapsible table of contents, tables, action checklists, and official source links.
- **Pomodoro Timer & Exam Countdowns**: Timestamp-accurate Focus/Break Pomodoro intervals with optional completion notifications, plus exam date countdowns.
- **Dashboard & Material Requests**: Local XP rank progression, profile and a device-only request notebook. Use the link in Material Requests to post to the shared website board.
- **Themes & Localization**: Dynamic Azerbaijani / English switching and 11 color themes (`UNEC Blue`, `Arctic`, `Candy`, `Slate`, `Rainbow`, `Sakura`, `Neon`, `Forest`, `Midnight`, `Solar`, `Rose`).
- **Live Updates & Support**: Live Telegram news feed integration, Birbank and m10 support links with QR code previews.

## Data and account limitations

The bundled tools include a snapshot of the public material catalog, curricula and Student Compass. When you open them with an active network, they check `https://unecstudentshub.com/data/mobile-catalog.json` in the background. A valid snapshot takes effect on the next cold start.

The main screen uses website sign-in and website storage. Profiles, favorites, ratings, requests, quiz history and progress created in the bundled tools stay on the device.

## Build and test

Install JDK 21, Android SDK Platform 36 and Build Tools 36, then run:

```sh
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

On Windows, run `gradlew.bat :app:assembleDebug :app:testDebugUnitTest` instead. The debug APK is at `app/build/outputs/apk/debug/app-debug.apk`. It is signed with the machine's local debug key and is for testing, not distribution.

Release builds are unsigned by default. To sign a release with your privately managed upload key, set `UNEC_RELEASE_KEYSTORE`, `UNEC_RELEASE_STORE_PASSWORD`, `UNEC_RELEASE_KEY_ALIAS` and `UNEC_RELEASE_KEY_PASSWORD` in the build environment. Keep the keystore and passwords outside the repository and back them up securely. The website publishes the app package and preview signing certificate in `/.well-known/assetlinks.json`. Publish the fingerprint of any new distribution key there before distributing an APK signed with that key.

## Native catalog search

Build 8 indexes curriculum semesters once per catalog snapshot. The offline Materials and Student Compass screens normalize Azerbaijani and English text in Kotlin. Rust matches all query terms within each row via JNI. Kotlin handles searches when the native library is unavailable or the input exceeds the native path's limits. Both paths preserve ordering and screen filters.

Gradle packages the four libraries in `app/src/main/jniLibs`. To rebuild them on Linux x86-64, install Rust 1.91.1 and Android NDK r28c, then set `ANDROID_NDK_HOME` to the NDK directory. Run these commands from the repository root.

```sh
rustup target add aarch64-linux-android armv7-linux-androideabi i686-linux-android x86_64-linux-android
native/build.sh
cargo test --locked --manifest-path native/Cargo.toml
cargo build --release --locked --manifest-path native/Cargo.toml
LD_LIBRARY_PATH="$PWD/native/target/release:$LD_LIBRARY_PATH" UNEC_TEST_JNI=1 \
  ./gradlew :app:testDebugUnitTest --rerun-tasks
```

Commit the rebuilt libraries with native source changes. When dependencies change, update the notices in `app/src/main/assets/native-search-notices.txt` as well.

### 1.2.5 preview (build 9)

Includes 25 offline curricula and 24/36/48-round Unepoly games. The public download changes only after signature verification. From the website checkout run `node tools/build-site.mjs`, then from this checkout run `python3 tools/sync-curriculum.py` and `python3 tools/sync-curriculum.py --check`. Use `--site PATH` if the repositories are not siblings. The Android unit tests decode the actual asset and check all eight semesters and 240 credits per major.

The bundled Functions screen links to the website's bookmarks, flashcards and offline PDF library. These use the browser's account and storage. Download a public PDF using **Save offline** while connected. Android's native downloads are separate.

For a preview update, configure the release environment above and run `./gradlew :app:assembleRelease :app:testDebugUnitTest`. With the website checkout alongside this repo, run `python3 tools/stage-preview.py --check` then `python3 tools/stage-preview.py`. This checks the current APK signature, app links certificate, application ID and version before staging the new APK, download links and offline manifest for review. No signing material is stored in either repository.
