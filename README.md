<div align="center">
  <table>
    <tr>
      <td width="112" align="center">
        <img src="https://raw.githubusercontent.com/kazwtto/DELTAFILES/refs/heads/main/app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" width="96" alt="DELTAFILES icon">
      </td>
      <td align="left">
        <h1>DELTAFILES</h1>
        <p>An unofficial DELTARUNE save manager and editor for Android.</p>
      </td>
    </tr>
  </table>

  <p>
    <a href="https://www.android.com/"><img src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&amp;logoColor=white" alt="Android 7.0+"></a>
    <a href="https://kotlinlang.org/"><img src="https://img.shields.io/badge/Kotlin-1.9.22-7F52FF?logo=kotlin&amp;logoColor=white" alt="Kotlin 1.9.22"></a>
    <a href="https://developer.android.com/compose"><img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&amp;logoColor=white" alt="Jetpack Compose with Material 3"></a>
    <a href="https://github.com/kazwtto/DELTAFILES/releases"><img src="https://img.shields.io/github/v/release/kazwtto/DELTAFILES?display_name=tag&amp;sort=semver" alt="Latest GitHub release"></a>
  </p>
  <p>
    <a href="#features">Features</a> ·
    <a href="#installation">Installation</a> ·
    <a href="#building">Building</a> ·
    <a href="#credits">Credits</a>
  </p>
</div>

---

## About

DELTAFILES started as a save manager for unofficial DELTARUNE ports on Android and grew into a complete, mobile-friendly save editor. It can also be used with saves from PC emulators and other compatible setups.

The project is inspired by [Tenna Editor](https://github.com/tennaproject/tenna-editor), with an interface designed specifically for Android using Jetpack Compose.

## Features

- Browse and manage DELTARUNE save files
- Create, restore, import and export backups
- Edit inventory, equipment, party members and character stats
- Explore story progress, flags, recruits and Light World data
- Navigate layouts adapted for phones and larger landscape screens
- Choose from multiple themes, accent colors and animation settings
- Use the app in English or Brazilian Portuguese
- Check GitHub Releases automatically or manually for new versions

## Installation

Download the latest APK from the [GitHub Releases](https://github.com/kazwtto/DELTAFILES/releases) page and install it on a device running Android 7.0 or newer.

> [!NOTE]
> Android may ask you to allow installation from your browser or file manager. Only install APKs downloaded from this repository's official Releases page.

## Updates

DELTAFILES can check this repository for new releases when the app starts. Automatic checks can be enabled or disabled in **Settings**, and a manual check is available from inside the editor.

Release tags should follow semantic versioning, such as `v1.1.0`, and must be newer than the app's current `versionName` to trigger an update notification.

## Building

### Requirements

- Android Studio with Android SDK 34
- JDK 17
- Git

### Build from source

```bash
git clone https://github.com/kazwtto/DELTAFILES.git
cd DELTAFILES
```

Open the project in Android Studio and sync Gradle, or build from the command line:

```bash
./gradlew assembleDebug
./gradlew assembleRelease
```

On Windows, use `gradlew.bat` instead of `./gradlew`. Generated APKs are written to `app/build/outputs/apk/`.

## Tech stack

| Area | Technology |
| --- | --- |
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Navigation | Navigation Compose |
| Images | Coil |
| File access | Android DocumentFile API |
| Build | Gradle Kotlin DSL |

## Project status

DELTAFILES is under active development. Save data is important, so keep an untouched backup before editing a file and report unexpected behavior through [GitHub Issues](https://github.com/kazwtto/DELTAFILES/issues).

## Credits

- [Tenna Editor](https://github.com/tennaproject/tenna-editor) — the project that inspired DELTAFILES
- [DELTARUNE](https://deltarune.com/) — created by [Toby Fox](https://toby.fangamer.com/)
- Pixel Operator font and other third-party acknowledgements are documented in the app's [`THIRD_PARTY_NOTICE.txt`](app/src/main/assets/THIRD_PARTY_NOTICE.txt)

## Disclaimer

DELTAFILES is an unofficial fan-made project. It is not affiliated with, endorsed by or associated with Toby Fox, the DELTARUNE team or the Tenna Editor project. DELTARUNE and its related assets belong to their respective owners.
