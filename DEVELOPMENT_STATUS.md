# DCAM – Development status

Last updated: 2026-12-22. Build: `assembleDebug` succeeds. Tested on a Pixel 9a (USB debugging) and a Pixel 10a emulator.

## Verified on device (Pixel 9a)
- App launches; camera permission flow; live preview runs through the GPU grading pipeline.
- Photo: original JPEG saved to `Pictures/DCAM/Originals`; graded copy saved to `Pictures/DCAM` (upright, look applied).
- Video: recording starts, encoder gets keyframe, muxer starts, status updates, finalise to `Movies/DCAM` (MP4, ~11.6 MB for 5 s at 1080p/30).
- Library tab lists photos and videos from MediaStore.
- Composition guides, horizon level, focus ring and pinch zoom are implemented (not yet timed on device).

## Implemented (built, not yet fully device-tested)
- AUTO / PRO / CINEMATIC modes on one engine.
- Lens list (labelled by relative focal length), flash, torch, timer (3/10 s), zoom, EV, AE lock, tap-to-focus.
- PRO manual ISO, shutter, focus distance (Camera2). Values only offered where the camera reports them.
- Frame rate, resolution and aspect options filtered by what the camera reports. 120/240 fps need a high-speed mode.
- Grade controls: exposure, temperature/tint (shader WB, shown in Kelvin), contrast, highlights/shadows, saturation, split-tone strength, fade, glow, vignette, grain, look intensity, LUT strength. Each has a reset.
- 15 looks shown as a strip of rendered previews on the camera screen; "My presets" (save, apply, delete) in the Colour sheet.
- 3D `.cube` LUT import (copied into app storage), applied on preview, video and photos. Built-in warm S-curve LUT. Both in the Colour sheet.
- 12 cinematic recipes: fps, look, guide, EV, temperature applied; unsupported fps falls back with a message.
- Composition guides: thirds, golden grid, golden spiral, leading lines, frame-in-frame, symmetry, diagonal, negative space, triangle, crosshair, safe zones, headroom, 2.39:1, custom grid. Opacity and rotation controls.
- Library: filter, open, share, delete (system confirmation). Opened from the LIBRARY button.

## Pending / not implemented
- RAW DNG capture.
- Burst capture; slow-motion and timelapse modes.
- Histogram, zebra stripes, focus peaking, false colour (removed from the app at the owner's request; can be re-added).
- Draggable leading-lines vanishing point; custom guide colour and thickness.
- Shadow/midtone/highlight colour wheels; separate R/G/B channel sliders; vibrance; sharpness/softness; diffusion.
- Light leaks, flicker, film border, timestamp overlay.
- Custom white-balance save slots.
- Microphone selection, audio gain, wind-noise reduction (CameraX's recorder uses the default microphone and has no gain control; these need a custom MediaCodec/AudioRecord pipeline).
- Frame extraction from video, contact sheets, shot planner, shot-movement guide.
- Preset rename/duplicate; full Settings screen (resolution and storage preferences, default mode).
- Stabilisation toggle and pause/resume tuning on all devices.
- Microphone level is not shown while recording: CameraX holds the microphone during a take.
- Portrait-only layout (orientation changes are not reflowed yet).

## Known limits
- Photos are graded on the CPU after capture (same maths as the shader, not bit-identical). Pixel gain-map/ultra-HDR data and most EXIF are not carried into the graded copy; the original keeps everything.
- Grain pattern differs between preview/video and photos.
- Manual shutter and ISO: Camera2 needs both when AE is off; when only one is set, the other uses a default (ISO 400, or 1/(2×fps)).
- White balance is applied as a GPU gain, not via Camera2 manual WB; camera auto WB stays on.
- Three simultaneous use cases (preview + photo + video) plus the GPU effect may not bind on every device; the app then shows the error on screen.
- Min SDK 29 (Android 10).

## Interface (2026-12-24 revision)
- Looks tab removed; looks and their previews are on the camera screen. LUT import and presets moved into the Colour sheet.
- Full-screen viewfinder with controls layered over the picture. Bottom navigation removed.
- Look test on Pixel 9a: a fixed reference tile per look was measured. Kodak-inspired, Teal and Orange, Golden Hour and 90s Camcorder had red/orange channels clipping heavily (16-22%) and were reduced (highlight red gain, contrast, warmth, glow). By luminance (>=245) every look now matches Natural at about 4% (the sun).
- Limit: the look tests used a reference scene and the phone's live feed. Live-feed comparisons were not made on a fixed scene.

## Audio (2026-12-24)
- Live microphone peak meter (dBFS, MIC bar at the top right). Shown only when audio is on, permission is granted and the camera is idle. The meter releases the microphone before a recording starts.
- Verified on Pixel 9a: meter moves with sound; a 6 s video saved to Movies/DCAM with a video track and an AAC audio track.
