# Optional path: running the real QLaunch through Eden's core

Status: feasibility investigation only. Nothing here is implemented. The native launcher (Compose HOME, library, JSON DB, editor) stays the primary path.

Source inspected: the attached Eden snapshot (GPL-3.0-or-later). Paths below are relative to `src/`.

## How Eden does it today

| Step | Where |
|---|---|
| Keys loaded from `<user dir>/keys/prod.keys` (+ `title.keys`, `console.keys`) | `core/crypto/key_manager.cpp` `KeyManager::ReloadKeys`, `LoadFromFile`; JNI `NativeLibrary_reloadKeys`, `installKeys` in `android/app/src/main/jni/native.cpp`; copy/validate in `frontend_common/firmware_manager.cpp` `InstallKeys` |
| Firmware = system NCAs in the emulated NAND (`.../nand/system/Contents/registered`) | `frontend_common/firmware_manager.cpp` `CheckFirmwarePresence`, `VerifyFirmware`; version via `Service::Set::GetInstalledFirmwareVersion` |
| System init | JNI `initializeSystem` -> `System::Initialize()` + `EmulationSession::InitializeSystem` (`native.cpp`): sets VFS, `ContentProviderUnion`, `FileSystemController::CreateFactories` |
| Locate QLaunch | JNI `getAppletLaunchPath` (`native.cpp` ~L1480): `GetFileSystemController().GetSystemNANDContents()->GetEntry(0x0100000000001000, Program)`; id constants in `core/hle/service/am/am_types.h` (`AppletProgramId::QLaunch`) and `android/.../model/Applet.kt` (`AppletInfo.QLaunch`) |
| Select applet | JNI `setCurrentAppletId` -> `EmulationSession::SetAppletId` -> `FrontendAppletHolder::SetCurrentAppletId` |
| Boot | `NativeLibrary.run` -> `RunEmulation` -> `EmulationSession::InitializeEmulation` -> `System::Load(window, path, FrontendAppletParameters{applet_id = QLaunch})` |
| Applet startup | `core/hle/service/am/applet_manager.cpp` `AppletManager::CreateAndInsertByFrontendAppletParameters`: `PushInShowQlaunch`, `WindowSystem::TrackApplet`, `RequestHomeMenuToGetForeground` |
| Process creation | `core/hle/service/am/process_creation.cpp` `CreateProcess` (loads Program NCA from content provider) |
| Display | `core/hle/service/am/display_layer_manager.cpp` `GetLayerStackMask`; GPU output to an `ANativeWindow` via `android/.../jni/emu_window/emu_window.cpp` (Vulkan/OpenGL) |
| Android UI entry | `ui/GamesFragment.kt` `launchQLaunch()`, `adapters/AppletAdapter.kt`, `activities/EmulationActivity.kt`, `fragments/EmulationFragment.kt` (`SurfaceHolder.Callback` -> `emulationState.newSurface`, `run`) |

## Dependencies and size

- Native targets: `core`, `video_core`, `audio_core`, `input_common`, `common`, `frontend_common`, plus `dynarmic`, `shader_recompiler`, `jacinth`, FFmpeg, OpenSSL, Vulkan/Adreno driver support (`android/app/src/main/jni/CMakeLists.txt`).
- About 3,000 C++ sources in the snapshot; `core` alone is about 18 MB of source. Third-party packages come from `cpmfile.json` (43 entries) and `externals/`.
- The JNI layer (`native.cpp`, about 1,800 lines) is one `EmulationSession` singleton coupled to Eden's Java classes (`org.yuzu.yuzu_emu.NativeLibrary`, via `Common::Android::GetNativeLibraryClass`). It can't be called from a different package without keeping those class names or editing the JNI symbols.

## Feasibility verdict

- Technically feasible, because QLaunch is launched through the same `System::Load` path as a game. It needs Eden's full emulator core (CPU JIT, GPU, services), not a "minimal" native layer. There is no way to render QLaunch without the core.
- Performance: the real QLaunch is a full Switch system applet, so expect heavy CPU/GPU load, a long boot, and poor results on weaker phones.
- Licence: linking Eden's code makes the combined work GPL-3.0-or-later. Horizon Home would need to be GPL-3.0 and publish source if distributed. The Android launcher code on its own can be any licence only if it stays a separate app.
- Firmware and keys: used from the user's own files, copied at runtime into app-private storage, never bundled.

## Integration options (ranked)

1. **Companion-app bridge (recommended first step).** Horizon Home stays independent. A new `EdenQLaunchLauncher` (type `emulator`) starts the user's installed Eden through its exported `EmulationActivity` (`ACTION_VIEW` / `dev.eden.eden_emulator.LAUNCH_WITH_CUSTOM_CONFIG`, see Eden's `AndroidManifest.xml`). There is no native code in our APK, no licence change, and firmware/keys stay in Eden. Limit: Eden currently opens QLaunch from its own UI (`GamesFragment.launchQLaunch`), not from an external intent, so this would need an Eden-side change or a fork.
2. **In-process fork.** Vendor Eden's `src/` as a git submodule, build `yuzu-android` as a library, wrap `NativeLibrary` in a thin Kotlin service, and show the surface inside a Horizon Home activity. This is the only route to embed QLaunch, and also the largest (NDK build, Vulkan, GPL).
3. **Hybrid (long-term).** Keep the Compose HOME as the default and add an "Open real HOME" entry that picks option 1 or 2 when firmware and keys are found.

## Suggested first small task

Add `EntryLauncher` and the `emulator` entry type in Phase 4, then a stub `EdenQLaunchLauncher` that checks whether `dev.eden.eden_emulator` is installed and reports the unsupported-intent case clearly. Option 2 only after the native launcher is finished.
