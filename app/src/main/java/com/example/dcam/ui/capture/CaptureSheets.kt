package com.example.dcam.ui.capture

import androidx.camera.video.Quality
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dcam.camera.CameraCaps
import com.example.dcam.camera.CameraProbe
import com.example.dcam.grade.GradeParams
import com.example.dcam.ui.AppViewModel
import com.example.dcam.ui.ISO_STOPS
import com.example.dcam.ui.SHUTTER_STOPS_NS
import com.example.dcam.ui.common.Guide
import com.example.dcam.ui.common.ParamRow
import com.example.dcam.ui.common.Pill
import com.example.dcam.ui.common.SectionLabel
import com.example.dcam.ui.theme.Bone
import com.example.dcam.ui.theme.Mist
import com.example.dcam.ui.theme.Amber
import kotlin.math.roundToInt

/** Content of the bottom sheet opened from the capture screen. */
@Composable
fun SheetBody(vm: AppViewModel, sheet: Sheet) {
    LazyColumn(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        when (sheet) {
            Sheet.FPS -> {
                item { SectionLabel("Frame rate") }
                item {
                    val fpsList = vm.caps.supportedFps()
                    if (fpsList.isEmpty()) {
                        Text("This camera did not report any frame rates.", color = Mist, fontSize = 13.sp)
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CameraCaps.ALL_FPS.forEach { f ->
                                val ok = f in fpsList
                                Pill("$f", selected = vm.fps == f, enabled = ok) { vm.fps = f }
                            }
                        }
                    }
                }
                item {
                    Text(
                        "Only frame rates the camera reports are enabled. 120 and 240 fps need a high-speed " +
                            "mode, which this phone ${if (vm.caps.highSpeedQualities.isEmpty()) "does not report" else "reports"}.",
                        color = Mist, fontSize = 12.sp,
                    )
                }
                item { SectionLabel("Resolution") }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        vm.caps.qualities.forEach { q ->
                            Pill(CameraProbe.qualityLabel(q), selected = vm.quality == q) { vm.quality = q }
                        }
                    }
                }
                item { SectionLabel("Aspect ratio") }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Pill("16:9", selected = !vm.ratio43) { vm.ratio43 = false }
                        Pill("4:3", selected = vm.ratio43) { vm.ratio43 = true }
                    }
                }
                item { SectionLabel("Effects") }
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Date stamp (optional)", color = Bone, modifier = Modifier.weight(1f))
                        Switch(
                            checked = vm.dateStamp,
                            onCheckedChange = { vm.applyDateStamp(it) },
                            colors = SwitchDefaults.colors(checkedTrackColor = Amber),
                        )
                    }
                }
                item { SectionLabel("Audio") }
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Record microphone audio", color = Bone, modifier = Modifier.weight(1f))
                        Switch(
                            checked = vm.audioOn,
                            onCheckedChange = { vm.audioOn = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = Amber),
                        )
                    }
                }
            }

            Sheet.SHUTTER -> {
                item { LockedSectionLabel("Shutter speed", vm.shutterLocked) { vm.shutterLocked = !vm.shutterLocked } }
                item {
                    val range = vm.caps.shutterRangeNs
                    if (range == null || !vm.caps.manualSensor) {
                        Text("Manual shutter is not available on this camera.", color = Mist, fontSize = 13.sp)
                    } else {
                        val stops = SHUTTER_STOPS_NS.indices.filter { SHUTTER_STOPS_NS[it] in range.lower..range.upper }
                        val current = stops.indexOf(vm.shutterIndex).takeIf { it >= 0 } ?: 0
                        ParamRow(
                            label = "Exposure time",
                            valueText = if (vm.shutterIndex < 0) "AUTO" else vm.shutterLabel(SHUTTER_STOPS_NS[vm.shutterIndex]),
                            value = current.toFloat(),
                            range = 0f..(stops.size - 1).coerceAtLeast(1).toFloat(),
                            steps = (stops.size - 2).coerceAtLeast(0),
                            onChange = { if (!vm.shutterLocked) vm.shutterIndex = stops[it.roundToInt().coerceIn(0, stops.size - 1)] },
                            onReset = { if (!vm.shutterLocked) vm.shutterIndex = -1 },
                        )
                        Text(
                            "Recommended for ${vm.fps} fps: 1/${2 * vm.fps} (180-degree rule). " +
                                "Tap to use it.",
                            color = Mist, fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                        Pill("Use recommended") {
                            if (!vm.shutterLocked) vm.shutterIndex = SHUTTER_STOPS_NS.indexOf(1_000_000_000L / (2 * vm.fps)).takeIf { it >= 0 } ?: vm.shutterIndex
                        }
                    }
                }
            }

            Sheet.ISO -> {
                item { LockedSectionLabel("ISO", vm.isoLocked) { vm.isoLocked = !vm.isoLocked } }
                item {
                    val range = vm.caps.isoRange
                    if (range == null || !vm.caps.manualSensor) {
                        Text("Manual ISO is not available on this camera.", color = Mist, fontSize = 13.sp)
                    } else {
                        val stops = ISO_STOPS.indices.filter { ISO_STOPS[it] in range.lower..range.upper }
                        if (stops.isEmpty()) {
                            Text("No standard ISO value fits this sensor's range (${range.lower}-${range.upper}).", color = Mist, fontSize = 13.sp)
                        } else {
                            val current = stops.indexOf(vm.isoIndex).takeIf { it >= 0 } ?: 0
                            ParamRow(
                                label = "Sensitivity",
                                valueText = if (vm.isoIndex < 0) "AUTO" else ISO_STOPS[vm.isoIndex].toString(),
                                value = current.toFloat(),
                                range = 0f..(stops.size - 1).coerceAtLeast(1).toFloat(),
                                steps = (stops.size - 2).coerceAtLeast(0),
                                onChange = { if (!vm.isoLocked) vm.isoIndex = stops[it.roundToInt().coerceIn(0, stops.size - 1)] },
                                onReset = { if (!vm.isoLocked) vm.isoIndex = -1 },
                            )
                        }
                    }
                }
            }

            Sheet.WB -> {
                item { LockedSectionLabel("White balance", vm.wbLocked) { vm.wbLocked = !vm.wbLocked } }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Pill("AUTO", selected = vm.wbKelvinAuto) {
                            vm.wbKelvinAuto = true
                            vm.editGrade { it.copy(temperature = 0f, tint = 0f) }
                        }
                        Pill("CUSTOM", selected = !vm.wbKelvinAuto) { if (!vm.wbLocked) vm.wbKelvinAuto = false }
                    }
                }
                item { SectionLabel("Presets") }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        WB_PRESETS.forEach { (name, k) ->
                            Pill(name) {
                                vm.wbKelvinAuto = false
                                vm.editGrade { it.copy(temperature = tempFromKelvin(k)) }
                            }
                        }
                    }
                }
                item {
                    ParamRow(
                        label = "Temperature (blue to amber)",
                        valueText = "${kelvin(vm.grade.temperature)} K",
                        value = vm.grade.temperature,
                        range = -1f..1f,
                        onChange = { v -> if (!vm.wbLocked) { vm.wbKelvinAuto = false; vm.editGrade { it.copy(temperature = v) } } },
                        onReset = { vm.editGrade { it.copy(temperature = 0f) } },
                    )
                }
                item {
                    ParamRow(
                        label = "Tint (green to magenta)",
                        valueText = "%+.2f".format(vm.grade.tint),
                        value = vm.grade.tint,
                        range = -1f..1f,
                        onChange = { v -> if (!vm.wbLocked) { vm.wbKelvinAuto = false; vm.editGrade { it.copy(tint = v) } } },
                        onReset = { vm.editGrade { it.copy(tint = 0f) } },
                    )
                }
                item {
                    Text(
                        "Temperature and tint are applied on the GPU to the image itself, so the preview, video and photos match. " +
                            "The camera's own auto white balance stays on.",
                        color = Mist, fontSize = 12.sp,
                    )
                }
            }

            Sheet.FOCUS -> {
                item { LockedSectionLabel("Focus", vm.focusLocked) { vm.focusLocked = !vm.focusLocked } }
                item {
                    if (vm.caps.minFocusDiopters <= 0f) {
                        Text("This lens has fixed focus. Manual focus is not available.", color = Mist, fontSize = 13.sp)
                    } else {
                        val pos = if (vm.focusPos < 0f) 0f else vm.focusPos
                        val metres = if (pos <= 0.001f) "infinity" else "%.2f m".format(1f / (pos * vm.caps.minFocusDiopters))
                        ParamRow(
                            label = "Focus distance",
                            valueText = if (vm.focusPos < 0f) "AUTO" else metres,
                            value = pos,
                            range = 0f..1f,
                            onChange = { if (!vm.focusLocked) vm.focusPos = it },
                            onReset = { if (!vm.focusLocked) vm.focusPos = -1f },
                        )
                        Pill("Continuous autofocus") { if (!vm.focusLocked) vm.focusPos = -1f }
                    }
                }
            }

            Sheet.EV -> {
                item { SectionLabel("Exposure compensation") }
                item {
                    val r = vm.caps.evRange
                    ParamRow(
                        label = "EV",
                        valueText = "%+.1f EV".format(vm.evStops(vm.evIndex)),
                        value = vm.evIndex.toFloat(),
                        range = r.lower.toFloat()..r.upper.toFloat().coerceAtLeast(r.lower.toFloat() + 1f),
                        steps = (r.upper - r.lower - 1).coerceAtLeast(0),
                        onChange = { vm.setEv(it.roundToInt()) },
                        onReset = { vm.setEv(0) },
                        enabled = r.upper > r.lower,
                        disabledReason = "Exposure compensation is not supported on this camera.",
                    )
                }
            }

            Sheet.ZOOM -> {
                item { SectionLabel("Zoom") }
                item {
                    ParamRow(
                        label = "Zoom",
                        valueText = "%.1fx".format(vm.zoom),
                        value = vm.zoom,
                        range = vm.caps.zoomMin..vm.caps.zoomMax.coerceAtLeast(vm.caps.zoomMin + 0.01f),
                        onChange = { vm.zoomTo(it) },
                        onReset = { vm.zoomTo(1f) },
                        enabled = vm.caps.zoomMax > vm.caps.zoomMin,
                        disabledReason = "This lens does not support digital zoom.",
                    )
                    Text("Pinch the preview or use this slider. Switch lenses to change focal length.", color = Mist, fontSize = 12.sp)
                }
            }

            Sheet.COLOUR -> colourSheet(vm)

            Sheet.GUIDE -> {
                item { SectionLabel("Composition guide (display only, never recorded)") }
                items(Guide.values().toList()) { g ->
                    Pill(g.label, selected = vm.guide == g) { vm.guide = g }
                }
                item {
                    ParamRow(
                        label = "Opacity",
                        valueText = "${(vm.guideOpacity * 100).roundToInt()}%",
                        value = vm.guideOpacity,
                        range = 0.2f..1f,
                        onChange = { vm.guideOpacity = it },
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Pill("Rotate guide (${vm.guideRotation * 90}°)") { vm.guideRotation = (vm.guideRotation + 1) % 4 }
                    }
                }
            }

            Sheet.SETTINGS -> {
                item { SectionLabel("Capture") }
                item {
                    SwitchRow("Save original alongside graded photo", vm.prefs.saveOriginal) {
                        vm.prefs.saveOriginal = it
                    }
                }
                item {
                    SwitchRow("Haptic feedback on capture", vm.prefs.hapticFeedback) { vm.prefs.hapticFeedback = it }
                }
                item { SectionLabel("About") }
                item {
                    Text(
                        "DCAM 0.1.0. Local only: no account, no watermark, no network. " +
                            "Grading is applied by a GPU shader in preview and video, and by the same maths on photos.",
                        color = Mist, fontSize = 12.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Bone, modifier = Modifier.weight(1f), fontSize = 14.sp)
        Switch(checked = checked, onCheckedChange = onChange, colors = SwitchDefaults.colors(checkedTrackColor = Amber))
    }
}

private val WB_PRESETS = listOf(
    "Daylight" to 5500, "Cloudy" to 6500, "Shade" to 7500, "Tungsten" to 3200,
    "Fluorescent" to 4000, "Warm indoor" to 3000, "Cool indoor" to 5000,
)

private fun tempFromKelvin(k: Int): Float = ((k - 6500) / 3500f).coerceIn(-1f, 1f)

private fun kelvinLabel(k: Int) = "${k}K"

/** Every grade field: label, range, default and accessors. Used by the Colour sheet. */
private class GradeField(
    val label: String,
    val range: ClosedFloatingPointRange<Float>,
    val get: (GradeParams) -> Float,
    val set: (GradeParams, Float) -> GradeParams,
    val unit: String = "",
    val group: String,
)

private val GRADE_FIELDS = listOf(
    GradeField("Exposure", -2f..2f, { it.exposureEv }, { p, v -> p.copy(exposureEv = v) }, " EV", "Light"),
    GradeField("Brightness shadows", -1f..1f, { it.shadows }, { p, v -> p.copy(shadows = v) }, "", "Light"),
    GradeField("Brightness highlights", -1f..1f, { it.highlights }, { p, v -> p.copy(highlights = v) }, "", "Light"),
    GradeField("Contrast", -1f..1f, { it.contrast }, { p, v -> p.copy(contrast = v) }, "", "Light"),
    GradeField("Saturation", 0f..2f, { it.saturation }, { p, v -> p.copy(saturation = v) }, "", "Colour"),
    GradeField("Yellow", 0f..1f, { it.yellow }, { p, v -> p.copy(yellow = v) }, "", "Colour"),
    GradeField("Split-tone strength", 0f..1f, { it.toneStrength }, { p, v -> p.copy(toneStrength = v) }, "", "Colour"),
    GradeField("Fade", 0f..1f, { it.fade }, { p, v -> p.copy(fade = v) }, "", "Film"),
    GradeField("Soft glow / halation", 0f..1f, { it.bloom }, { p, v -> p.copy(bloom = v) }, "", "Film"),
    GradeField("Vignette", 0f..1f, { it.vignette }, { p, v -> p.copy(vignette = v) }, "", "Film"),
    GradeField("Film grain", 0f..1f, { it.grain }, { p, v -> p.copy(grain = v) }, "", "Film"),
    GradeField("Light leak", 0f..1f, { it.leak }, { p, v -> p.copy(leak = v) }, "", "Film"),
    GradeField("Scanlines", 0f..1f, { it.scanlines }, { p, v -> p.copy(scanlines = v) }, "", "Film"),
    GradeField("Flicker (video)", 0f..1f, { it.flicker }, { p, v -> p.copy(flicker = v) }, "", "Film"),
    GradeField("Look intensity", 0f..1f, { it.intensity }, { p, v -> p.copy(intensity = v) }, "", "Look"),
    GradeField("LUT strength", 0f..1f, { it.lutMix }, { p, v -> p.copy(lutMix = v) }, "", "Look"),
)

private fun androidx.compose.foundation.lazy.LazyListScope.colourSheet(vm: AppViewModel) {
    item {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Colour and lighting", color = Bone, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Pill("RESET LOOK") { vm.resetGrade() }
        }
        Text(
            "These adjust the rendered image (look, colour, film). They do not change the room lighting.",
            color = Mist, fontSize = 12.sp,
        )
    }
    var lastGroup = ""
    GRADE_FIELDS.forEach { f ->
        if (f.group != lastGroup) {
            lastGroup = f.group
            item { SectionLabel(f.group) }
        }
        item {
            val lutOff = f.label == "LUT strength" && vm.lutName == null
            ParamRow(
                label = f.label,
                valueText = "%.2f%s".format(f.get(vm.grade), f.unit),
                value = f.get(vm.grade),
                range = f.range,
                enabled = !lutOff,
                disabledReason = if (lutOff) "Load a LUT under Lookup table to use this." else null,
                onChange = { v -> vm.editGrade { f.set(it, v) } },
                onReset = { vm.editGrade { p -> f.set(p, f.get(GradeParams.NEUTRAL)) } },
            )
        }
    }
    item { SectionLabel("Lookup table (LUT)") }
    item {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Pill("NONE", selected = vm.lutName == null) { vm.selectLut(null) }
            Pill("BUILT-IN WARM", selected = vm.lutName == "Built-in: Warm S-curve") { vm.selectBuiltInLut() }
        }
    }
    item { LutSection(vm) }
    item { SectionLabel("My presets") }
    item { PresetSection(vm) }
}

/** Section heading with a lock toggle. A locked setting ignores taps until it is unlocked. */
@Composable
private fun LockedSectionLabel(label: String, locked: Boolean, onToggle: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f)) { SectionLabel(label) }
        Pill(if (locked) "LOCKED" else "LOCK", selected = locked) { onToggle() }
    }
}
