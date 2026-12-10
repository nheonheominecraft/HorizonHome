# HorizonHome

A Switch-inspired Android launcher designed to bring the console-style HOME experience to Android.

## Features

- Nintendo Switch-inspired HOME interface
- Horizontal game library
- Animated game selection
- Android application integration
- Custom application names and icons
- JSON-based game library
- Gamepad and touchscreen navigation
- Dark and light themes
- Optional Eden Emulator integration research

## Project Goals

HorizonHome aims to provide a console-like experience on Android, combining a customizable game library with a clean gaming-focused interface.

Future development aims to investigate integration with Eden's native emulation infrastructure to support launching the actual Horizon OS QLaunch environment.

## Tech Stack

- Kotlin
- Jetpack Compose
- Android SDK
- Gradle
- C++ / Android NDK (planned)
- JSON

## Build

The project uses GitHub Actions to build Android debug APKs.

1. Open the Actions tab.
2. Select Build Horizon Home.
3. Run the workflow.
4. Download the APK from the workflow artifacts.

## Development Status

| Component | Status |
|---|---|
| HOME interface | Initial implementation |
| Game tile navigation | Initial implementation |
| Bottom navigation dock | Initial implementation |
| Android app discovery | Planned |
| Application launching | Planned |
| JSON library | Planned |
| Custom icon editor | Planned |
| Eden QLaunch integration | Research stage |

**Note:** The current Phase 2 source has not yet been successfully compiled or tested.

## Project Structure

```text
HorizonHome/
├── app/
├── gradle/
├── .github/
│   └── workflows/
│       └── build.yml
├── build.gradle.kts
├── settings.gradle.kts
├── gradlew
└── README.md
```

## Disclaimer

HorizonHome is an independent community project and is not affiliated with Nintendo or Eden Emulator.

Nintendo Switch, Horizon OS and related trademarks belong to their respective owners.

No proprietary Nintendo firmware, encryption keys or copyrighted system assets are distributed with this project.

## Acknowledgements

Developed with assistance from **Claude by Anthropic**, supporting research, implementation, debugging, and development throughout HorizonHome.

## License

License to be determined.
