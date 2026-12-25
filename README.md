# DCAM

Personal cinematic camera for Android. Local only: no account, no watermark, no network.

## Open and build
1. Android Studio (Ladybug or newer) → **Open** → select this folder.
2. Let Gradle sync (uses the included wrapper, Gradle 9.6, AGP 9.5.3, Kotlin 2.2.10).
3. Command line: `./gradlew assembleDebug`
   - APK: `app/build/outputs/apk/debug/app-debug.apk`

## Install on your phone
1. Phone: Settings → About phone → tap *Build number* 7×; then Developer options → enable **USB debugging**.
2. Connect with a data cable and accept the RSA prompt.
3. `adb install -r app/build/outputs/apk/debug/app-debug.apk`, or press Run in Android Studio.

## Requirements
Android 10 (API 29) or newer, a camera with Camera2 at least LIMITED level (manual controls need FULL or LEVEL_3 and MANUAL_SENSOR).

## Using it
- **Capture:** full-screen viewfinder. Top bar: flash, timer, aspect, guides, settings. Bottom: quick settings for the mode, the looks strip (15 looks with live previews), the mode selector (AUTO, PRO, CINEMATIC), and the shutter row.
- **Colour sheet (in the quick settings):** grade controls, `.cube` LUT import, and saved presets.
- **Library:** opened from the LIBRARY button; back returns to the camera. Photos and videos saved by the app, with open, share and delete.

Saved locations: `Pictures/DCAM` (graded photos), `Pictures/DCAM/Originals` (untouched originals), `Movies/DCAM` (videos).

## Architecture
- `camera/` CameraX binding, Camera2 interop for ISO/shutter/focus, capability probing.
- `gl/` GLES 3.0 renderer and CameraX `CameraEffect`: grades live preview and video frames on the GPU.
- `grade/` shared colour parameters; the same maths runs in the shader and on the CPU for photos.
- `media/` photo pipeline (original + graded copy) and MediaStore library queries.
- `ui/` Compose screens (`ui/capture` is the camera, `ui/library` the gallery); composition guides are a display-only layer and are never recorded.

See `DEVELOPMENT_STATUS.md` for what works, what is pending, and known limits.
