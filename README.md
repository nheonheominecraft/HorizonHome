# HorizonHome

A Nintendo Switch-inspired Android launcher designed to bring a console-style HOME experience to Android.

## Features

- Switch-inspired HOME interface
- Horizontal application library
- Animated tile selection
- Android application discovery and launching
- Custom application names and icons
- Persistent application library
- Touchscreen and gamepad navigation
- Profile, Album, Controllers and Settings sections
- Light and dark themes
- Optional Eden Emulator integration research

## Eden Emulator Integration

HorizonHome explores the possibility of integrating Eden Emulator's real Nintendo Switch HOME environment.

Research has identified several relevant parts of Eden's architecture:

| Component | Relevant source |
|---|---|
| Key management | `core/crypto/key_manager.cpp` |
| Firmware management | `frontend_common/firmware_manager.cpp` |
| Android JNI | `jni/native.cpp` |
| System initialization | `System::Initialize()` |
| QLaunch identification | `getAppletLaunchPath` |
| Applet launching | `core/hle/service/am/applet_manager.cpp` |
| Android rendering | `EmuWindow_Android` |
| Existing QLaunch entry | `GamesFragment.launchQLaunch()` |

### What HorizonHome takes from Eden

The project uses Eden's open-source architecture as a technical reference for investigating real QLaunch integration.

The research covers:

- How Eden loads user-provided firmware and keys.
- How the Horizon OS environment is initialized.
- How QLaunch is identified through its program ID (`0x0100000000001000`).
- How the emulator launches system applets.
- How Android surfaces are connected to emulator rendering.
- How Eden's Android frontend communicates with its native emulator core.

**Important:** QLaunch is a Nintendo Switch system applet, not an Android application. It requires the emulator core and Horizon OS services to run. It cannot simply be copied into HorizonHome as a standalone launcher.

The current integration direction is a hybrid approach: HorizonHome remains an independent Android launcher while optional Eden integration is investigated for accessing the real Switch HOME environment.

No Nintendo firmware, prod.keys, QLaunch binaries, or proprietary system assets are distributed with this project.

## Technology Stack

- Kotlin
- Jetpack Compose
- Android SDK
- Gradle
- C++ / JNI research for potential emulator integration

## Building

HorizonHome is intended to be built using GitHub Actions.

1. Fork or clone this repository.
2. Open the **Actions** tab.
3. Run the **Build Horizon Home** workflow.
4. Download the `HorizonHome-debug` artifact.

The APK is expected at:

`app/build/outputs/apk/debug/app-debug.apk`

## Project Status

| Feature | Status |
|---|---|
| Switch-inspired HOME UI | Initial implementation |
| Game library interface | Initial implementation |
| Gamepad navigation | Initial implementation |
| Bottom dock | Initial implementation |
| Android app discovery | Planned |
| Android app launching | Planned |
| Custom icons and names | Planned |
| Persistent library | Planned |
| Eden integration | Research stage |
| Real QLaunch support | Under investigation |

This project is under active development. Features are not considered complete until tested.

## Acknowledgements

Developed with assistance from **Claude by Anthropic**, supporting research, implementation, debugging, and development throughout HorizonHome.

## Disclaimer

HorizonHome is an independent community project. It is not affiliated with, endorsed by, or associated with Nintendo or Eden Emulator.

Nintendo and Switch are trademarks of Nintendo. All respective trademarks and copyrights belong to their owners.

Users must provide their own legally obtained firmware and keys where required.

## License

License to be determined.
