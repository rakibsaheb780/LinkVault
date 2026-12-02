# LinkVault 1.0.0

LinkVault collects Facebook Reel / video / post links one by one, stores them on your device,
and lets you copy or export them all at once (for pasting on a computer).

Kotlin - Jetpack Compose - Material 3 - MVVM + Repository - Room - Navigation Compose.
Package `com.linkvault.app`, minSdk 26 (Android 8.0), target/compile SDK 35.

> **Build status:** the source was written without a local Android toolchain, so it has **not**
> been compiled or run yet. The GitHub Actions workflow below compiles it, runs the unit tests
> and produces the APK. If the first run reports an error, fix it from the log (or send me the log).

## How to use

1. **Auto-detect:** open Facebook > tap *Copy link* on a Reel/video > switch back to LinkVault.
   The link is saved automatically (a message confirms it). Repeat as often as you like.
2. **Share:** in Facebook tap *Share* > choose **LinkVault**. The link is saved even if LinkVault was closed.
3. **Links** tab: select links, *Copy All*, *Copy Selected*, *Delete Selected*, search.
4. **Export TXT** on the Dashboard: save `LinkVault_Export.txt` or share it.

Copy All / Copy Selected / Export put **one URL per line in the order you collected them** (oldest first).
The list on screen shows newest first.

## Android clipboard limitation (important)

Since Android 10, apps in the background cannot read the clipboard. LinkVault does **not** try to
bypass this (no Accessibility Service, no background service, no special permissions).
It reads the clipboard only while its screen is open and focused:

- while LinkVault is in front it reacts to clipboard changes immediately;
- when you return to LinkVault after copying in Facebook it checks the clipboard once and saves the link.

If you copy several links in Facebook without returning to LinkVault, only the **last** one is on the
clipboard, so only that one can be saved. Copy -> return -> copy -> return, or use Share > LinkVault.
Android 12+ may show a small "pasted from clipboard" notice; that is the system, not LinkVault.

## Build the APK with GitHub Actions (no Android Studio needed)

1. Create a new GitHub repository (e.g. `LinkVault`).
2. Upload everything in this folder (keep the `.github/workflows/android.yml` path), or push with git:
   ```
   git init
   git add .
   git commit -m "LinkVault 1.0.0"
   git branch -M main
   git remote add origin https://github.com/<you>/LinkVault.git
   git push -u origin main
   ```
3. Open the repo's **Actions** tab. The *Android CI* workflow starts automatically
   (or choose it and press **Run workflow**).
4. When it finishes (about 5-10 minutes), open the run and download **LinkVault-debug-apk** from
   the **Artifacts** section at the bottom. Unzip it to get `app-debug.apk`.

The workflow installs JDK 17 and Gradle 8.9, then runs
`gradle compileDebugKotlin testDebugUnitTest assembleDebug`. No Gradle wrapper is required.
(With Android Studio you can also open this folder directly and press Run.)

## Install on your phone

1. Copy `app-debug.apk` to the phone and open it.
2. Allow *Install unknown apps* for the app you opened it from (Files / Chrome) when asked.
3. Open LinkVault. It needs no permissions.

## Privacy

- All links stay in a local Room database on the device. There is no internet permission and no server.
- No Facebook login is requested; no Accessibility Service is used.
- Nothing is collected without your action (copying a link while LinkVault is open, or sharing to it).
- Tracking parameters (`fbclid`, `mibextid`, `utm_*`) are removed from saved links so the same video is not saved twice.

## Project layout

```
app/src/main/java/com/linkvault/app/
  data/{entity,dao,database,repository}   Room: LinkEntity, LinkDao, LinkDatabase, LinkRepository
  clipboard/ClipboardWatcher.kt           foreground clipboard detection
  share/ShareHandler.kt                   ACTION_SEND handling
  utils/{UrlUtils,Exporter,SettingsStore}.kt
  viewmodel/LinkViewModel.kt              StateFlow UI state, copy/delete/export logic
  ui/{theme,components,dashboard,settings}, ui/LinkVaultRoot.kt
  MainActivity.kt
app/src/test/.../UrlUtilsTest.kt          JVM unit tests for URL parsing
.github/workflows/android.yml
```
