# DELTAFILES

An unofficial [DELTARUNE](https://deltarune.com/)'s save editor for Android, based on [Tenna Editor](https://github.com/tennaproject/tenna-editor).

## About

DELTAFILES was originally designed as a save manager for unofficial DELTARUNE ports on Android, but it has evolved into a full-featured save editor. It should also work well with PC emulators and similar tools.

## Features

- Manage, backup and edit DELTARUNE save files
- Easy and intuitive UI
- Localization support (only English and Brazilian Portuguese so far)

## Building

1. Clone the repository
2. Open the project in Android Studio
3. Sync Gradle and build

```bash
./gradlew assembleDebug   # Builds the debug APK
./gradlew assembleRelease # Builds the release APK
```

The APK will be generated at `app/build/outputs/apk/*`.

## Tech Stack

- Kotlin
- Jetpack Compose + Material 3
- Navigation Compose
- Coil (image loading)
- DocumentFile API
- Gradle (Kotlin DSL)

## Credits

- [Tenna Editor](https://github.com/tennaproject/tenna-editor) — the project that inspired DELTAFILES
- [DELTARUNE](https://deltarune.com/) by [Toby Fox](https://toby.fangamer.com/)

## License

This project is not affiliated with or endorsed by Toby Fox or the DELTARUNE team, also not related to the TENNA Editor project.
