package com.example.dcam.ui.capture

import android.Manifest
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.LifecycleOwner
import com.example.dcam.grade.Looks
import com.example.dcam.grade.Recipes
import com.example.dcam.ui.AppViewModel
import com.example.dcam.ui.Mode
import com.example.dcam.ui.common.Guide
import com.example.dcam.ui.common.Pill
import com.example.dcam.ui.common.ShutterButton
import com.example.dcam.ui.common.drawGuide
import com.example.dcam.ui.theme.Amber
import com.example.dcam.ui.theme.Graphite
import com.example.dcam.ui.theme.Bone
import com.example.dcam.ui.theme.Charcoal
import com.example.dcam.ui.theme.Ink
import com.example.dcam.ui.theme.Mist
import com.example.dcam.ui.theme.RecRed
import kotlinx.coroutines.delay
import kotlin.math.atan2
import kotlin.math.roundToInt

/** Bottom sheets opened from the capture screen. */
enum class Sheet { FPS, SHUTTER, ISO, WB, FOCUS, EV, ZOOM, COLOUR, GUIDE, SETTINGS }

/**
 * Full-screen viewfinder. The picture fills the display and every control floats over it in three
 * layers: a top bar (status and camera settings), a bottom panel (quick settings, looks, modes and
 * the shutter row). Nothing sits in the picture itself except the composition guides, which are
 * never recorded.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaptureScreen(vm: AppViewModel, onOpenLibrary: () -> Unit) {
    val owner = LocalLifecycleOwner.current as LifecycleOwner
    val haptic = LocalHapticFeedback.current
    var previewView by remember { mutableStateOf<PreviewView?>(null) }
    var sheet by remember { mutableStateOf<Sheet?>(null) }

    // Re-bind CameraX whenever a use-case-level setting changes.
    LaunchedEffect(previewView, vm.lensId, vm.fps, vm.quality, vm.ratio43, vm.audioOn) {
        previewView?.let { vm.bindCamera(owner, it) }
    }
    // Camera2 manual values follow the UI; AUTO mode clears them.
    LaunchedEffect(vm.mode, vm.isoIndex, vm.shutterIndex, vm.focusPos, vm.aeLock, vm.caps) {
        vm.applyManual()
    }
    // Microphone level meter: runs only while idle and permitted (see audio/AudioMeter.kt).
    val micOk = ContextCompat.checkSelfPermission(LocalContext.current, Manifest.permission.RECORD_AUDIO) ==
        PackageManager.PERMISSION_GRANTED
    LaunchedEffect(vm.audioOn, vm.isRecording, micOk) { vm.syncAudioMeter(micOk) }
    DisposableEffect(Unit) { onDispose { vm.syncAudioMeter(false) } }
    val micLevel by vm.audioMeter.peakDb.collectAsState()

    LaunchedEffect(vm.message) {
        if (vm.message != null) {
            delay(3500)
            vm.message = null
        }
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        // ---- Layer 0: the picture, full bleed --------------------------------------------
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                PreviewView(ctx).apply {
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                    previewView = this
                }
            },
        )
        // Gestures: tap to focus, pinch to zoom.
        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures { off -> previewView?.let { vm.focusAt(it, off.x, off.y) } }
                }
                .pointerInput(Unit) {
                    detectTransformGestures { _, _, zoomChange, _ ->
                        if (zoomChange != 1f) vm.zoomTo(vm.zoom * zoomChange)
                    }
                },
        )

        // ---- Layer 1: composition and feedback (display only, never recorded) ------------
        Guides(vm)
        HorizonLevel()
        FocusRing(vm)

        if (vm.countdown > 0) {
            Text(
                vm.countdown.toString(),
                color = Bone,
                fontSize = 96.sp,
                fontWeight = FontWeight.Light,
                modifier = Modifier.align(Alignment.Center),
            )
        }

        val msg = vm.bindError ?: vm.message
        if (msg != null) {
            Text(
                msg,
                color = if (vm.bindError != null) RecRed else Bone,
                fontSize = 13.sp,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp)
                    .background(Charcoal.copy(alpha = 0.85f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            )
        }

        if (vm.isRecording) {
            RecIndicator(vm.isPaused, vm.elapsedMs, Modifier.align(Alignment.TopCenter).padding(top = 116.dp))
        }

        if (vm.audioOn && micOk && !vm.isRecording) {
            AudioMeterBar(micLevel, Modifier.align(Alignment.TopEnd).padding(top = 120.dp, end = 14.dp))
        }

        // ---- Layer 2: top bar ------------------------------------------------------------
        Row(
            Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent)))
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Pill(if (vm.flashOn) "FLASH ON" else "FLASH", selected = vm.flashOn) { vm.setFlash(!vm.flashOn) }
                Pill(if (vm.timerSec == 0) "TIMER" else "${vm.timerSec}S", selected = vm.timerSec > 0) {
                    vm.timerSec = when (vm.timerSec) { 0 -> 3; 3 -> 10; else -> 0 }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Pill(if (vm.ratio43) "4:3" else "16:9") { vm.ratio43 = !vm.ratio43 }
                Pill("GUIDE", selected = vm.guide != Guide.NONE) { sheet = Sheet.GUIDE }
                Pill("SET", selected = false) { sheet = Sheet.SETTINGS }
            }
        }

        // ---- Layer 3: bottom panel -------------------------------------------------------
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))))
                .navigationBarsPadding()
                .padding(bottom = 8.dp),
        ) {
            // Quick settings for the current mode.
            when (vm.mode) {
                Mode.AUTO -> QuickStripAuto(vm, onOpen = { sheet = it })
                Mode.PRO -> QuickStripPro(vm, onOpen = { sheet = it })
                Mode.CINEMATIC -> RecipeStrip(vm)
            }

            // Looks: real rendered previews of each grade, one tap to apply.
            if (vm.mode != Mode.CINEMATIC) {
                LookStrip(vm, onColour = { sheet = Sheet.COLOUR })
            }

            // Mode selector: text tabs, like a camera's own dial.
            Row(
                Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(28.dp, Alignment.CenterHorizontally),
            ) {
                Mode.values().forEach { m ->
                    Text(
                        m.label,
                        color = if (vm.mode == m) Amber else Mist,
                        fontSize = 13.sp,
                        fontWeight = if (vm.mode == m) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier
                            .clickable(enabled = !vm.isRecording) { vm.mode = m }
                            .padding(vertical = 6.dp, horizontal = 4.dp),
                    )
                }
            }

            // Shutter row: library on the left, shutter in the centre, lens on the right.
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Pill("LIBRARY") { onOpenLibrary() }
                ShutterButton(vm.isRecording, vm.isVideo) {
                    vm.shutterPressed(haptic = {
                        if (vm.prefs.hapticFeedback) {
                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                        }
                    })
                }
                FrontCamButton(enabled = !vm.isRecording) { vm.flipCamera() }
            }

            // Photo / video switch, and pause while recording.
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            ) {
                Pill("PHOTO", selected = !vm.isVideo, enabled = !vm.isRecording) { vm.isVideo = false }
                Pill("VIDEO", selected = vm.isVideo, enabled = !vm.isRecording) { vm.isVideo = true }
                if (vm.isRecording) {
                    Pill(if (vm.isPaused) "RESUME" else "PAUSE") { vm.togglePause() }
                }
            }
        }
    }

    if (sheet != null) {
        val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { sheet = null },
            sheetState = state,
            containerColor = Charcoal,
        ) {
            SheetBody(vm, sheet!!)
        }
    }
}

/** Vertical peak meter in dBFS: green below -12, amber to -3, red above. */
@Composable
private fun AudioMeterBar(peakDb: Float, modifier: Modifier = Modifier) {
    val fraction = ((peakDb + 60f) / 60f).coerceIn(0f, 1f)
    val color = when {
        peakDb > -3f -> RecRed
        peakDb > -12f -> Amber
        else -> Color(0xFF30D158)
    }
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("MIC", color = Mist, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
        Box(
            Modifier
                .padding(top = 4.dp)
                .size(width = 10.dp, height = 190.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(Graphite.copy(alpha = 0.7f)),
        ) {
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .fillMaxHeight(fraction)
                    .background(color),
            )
        }
        Text("${peakDb.roundToInt()} dB", color = Bone, fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun RecIndicator(paused: Boolean, elapsedMs: Long, modifier: Modifier = Modifier) {
    Row(
        modifier
            .clip(RoundedCornerShape(50))
            .background(Color.Black.copy(alpha = 0.5f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(Modifier.size(9.dp).clip(RoundedCornerShape(50)).background(if (paused) Mist else RecRed))
        Text(
            (if (paused) "PAUSED " else "REC ") + formatMs(elapsedMs),
            color = Bone,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun Guides(vm: AppViewModel) {
    androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
        drawGuide(vm.guide, vm.guideRotation, Bone, vm.guideOpacity)
    }
}

/** Live roll from the accelerometer. Turns green when the phone is level. */
@Composable
private fun HorizonLevel() {
    val context = LocalContext.current
    val roll = remember { mutableFloatStateOf(0f) }
    DisposableEffect(Unit) {
        val sm = context.getSystemService(SensorManager::class.java)
        val acc = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                roll.floatValue = Math.toDegrees(atan2(event.values[0].toDouble(), event.values[1].toDouble())).toFloat()
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        if (acc != null) sm.registerListener(listener, acc, SensorManager.SENSOR_DELAY_UI)
        onDispose { sm.unregisterListener(listener) }
    }
    val level = kotlin.math.abs(roll.floatValue) < 1.5f
    androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
        val c = Offset(size.width / 2, size.height / 2)
        val color = if (level) Color(0xFF30D158) else Amber
        rotate(-roll.floatValue, c) {
            drawLine(color, Offset(c.x - 60.dp.toPx(), c.y), Offset(c.x + 60.dp.toPx(), c.y), strokeWidth = 2f)
        }
    }
}

@Composable
private fun FocusRing(vm: AppViewModel) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(vm.focusTick) {
        if (vm.focusTick > 0) {
            visible = true
            delay(900)
            visible = false
        }
    }
    if (visible && vm.lastFocusX >= 0f) {
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
            drawCircle(Amber, radius = 36.dp.toPx(), center = Offset(vm.lastFocusX, vm.lastFocusY), style = Stroke(width = 2f))
        }
    }
}

/** Auto mode: exposure, zoom and the everyday settings. */
@Composable
private fun QuickStripAuto(vm: AppViewModel, onOpen: (Sheet) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item { Pill("EV ${"%+.1f".format(vm.evStops(vm.evIndex))}") { onOpen(Sheet.EV) } }
        item { Pill("ZOOM ${"%.1f".format(vm.zoom)}x") { onOpen(Sheet.ZOOM) } }
        item { Pill("AE LOCK", selected = vm.aeLock) { vm.aeLock = !vm.aeLock } }
        item { Pill("FPS ${vm.fps}") { onOpen(Sheet.FPS) } }
        item { Pill("COLOUR") { onOpen(Sheet.COLOUR) } }
    }
}

/** Pro mode: every manual control, each shown with its current value. */
@Composable
private fun QuickStripPro(vm: AppViewModel, onOpen: (Sheet) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Pill("SHUTTER " + if (vm.shutterIndex < 0) "AUTO" else vm.shutterLabel(com.example.dcam.ui.SHUTTER_STOPS_NS[vm.shutterIndex]),
                selected = vm.shutterIndex >= 0) { onOpen(Sheet.SHUTTER) }
        }
        item {
            Pill("ISO " + if (vm.isoIndex < 0) "AUTO" else com.example.dcam.ui.ISO_STOPS[vm.isoIndex].toString(),
                selected = vm.isoIndex >= 0) { onOpen(Sheet.ISO) }
        }
        item {
            Pill("WB " + if (vm.wbKelvinAuto) "AUTO" else "${kelvin(vm.grade.temperature)}K",
                selected = !vm.wbKelvinAuto) { onOpen(Sheet.WB) }
        }
        item {
            Pill("FOCUS " + if (vm.focusPos < 0f) "AUTO" else "MANUAL", selected = vm.focusPos >= 0f) { onOpen(Sheet.FOCUS) }
        }
        item { Pill("EV ${"%+.1f".format(vm.evStops(vm.evIndex))}") { onOpen(Sheet.EV) } }
        item { Pill("AE LOCK", selected = vm.aeLock) { vm.aeLock = !vm.aeLock } }
        item { Pill("ZOOM ${"%.1f".format(vm.zoom)}x") { onOpen(Sheet.ZOOM) } }
        item { Pill("FPS ${vm.fps}") { onOpen(Sheet.FPS) } }
        item { Pill("COLOUR") { onOpen(Sheet.COLOUR) } }
    }
}

/** Looks as a row of named chips. The selected look is filled. */
@Composable
private fun LookStrip(vm: AppViewModel, onColour: () -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // Saved colour presets first, so they are visible without scrolling. Tap applies the whole grade.
        items(vm.presets) { preset ->
            Pill("\u2605 ${preset.name}") { vm.applyPreset(preset) }
        }
        items(Looks.all) { look ->
            Pill(look.name, selected = vm.lookName == look.name) { vm.setLook(look) }
        }
    }
}

@Composable
private fun RecipeStrip(vm: AppViewModel) {
    Column(Modifier.fillMaxWidth()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(Recipes.all) { r ->
                Pill(r.name, selected = vm.recipe?.name == r.name) { vm.applyRecipe(r) }
            }
        }
        vm.recipe?.let { r ->
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
                Text(
                    "${r.fps} fps · shutter 1/${2 * r.fps} · ${r.guide.label} · look ${r.look}",
                    color = Bone, fontSize = 12.sp,
                )
                Text("ISO: ${r.isoBehaviour}", color = Mist, fontSize = 12.sp)
                Text(r.lighting, color = Mist, fontSize = 12.sp)
            }
        }
    }
}

private fun formatMs(ms: Long): String {
    val s = ms / 1000
    return "%02d:%02d".format(s / 60, s % 60)
}

/** Approximate colour temperature for the temperature slider: 0 = 6500K, +1 = 10000K, -1 = 3000K. */
fun kelvin(temperature: Float): Int = (6500 + 3500 * temperature).roundToInt()
