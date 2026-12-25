package com.example.dcam.camera

import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraMetadata
import android.util.Range
import androidx.camera.camera2.interop.Camera2CameraInfo
import androidx.camera.core.CameraInfo
import androidx.camera.core.CameraSelector
import androidx.camera.core.DynamicRange
import androidx.camera.video.Quality
import androidx.camera.video.Recorder
import androidx.camera.lifecycle.ProcessCameraProvider

/** One physical or logical camera the device exposes. */
data class LensInfo(
    val cameraId: String,
    val facingBack: Boolean,
    val focalMm: Float,
    val label: String,
)

/**
 * Everything the UI needs to know about a camera. Controls are only shown as functional when
 * the value here says the hardware supports them; otherwise the UI disables them and says why.
 */
data class CameraCaps(
    val isoRange: Range<Int>?,
    val shutterRangeNs: Range<Long>?,
    val minFocusDiopters: Float,        // 0 = fixed focus
    val manualSensor: Boolean,
    val hasFlash: Boolean,
    val hasOis: Boolean,
    val hasAwb: Boolean,
    val aeFpsRanges: List<Range<Int>>,
    val qualities: List<Quality>,        // SDR video qualities, best first
    val highSpeedQualities: List<Quality>,
    val evRange: Range<Int>,
    val evStepNumerator: Int,
    val evStepDenominator: Int,
    val zoomMin: Float,
    val zoomMax: Float,
) {
    /** Frame rates this camera can actually run. 120/240 additionally require a high-speed config. */
    fun supportedFps(): List<Int> = ALL_FPS.filter { fps ->
        val inAe = aeFpsRanges.any { it.lower <= fps && fps <= it.upper }
        if (fps >= 120) inAe && highSpeedQualities.isNotEmpty() else inAe
    }

    companion object {
        val ALL_FPS = listOf(24, 25, 30, 48, 50, 60, 120, 240)
        val EMPTY = CameraCaps(
            null, null, 0f, false, false, false, false, emptyList(), emptyList(), emptyList(),
            Range(0, 0), 1, 1, 1f, 1f,
        )
    }
}

object CameraProbe {

    /** Lists cameras, labelling back lenses relative to the widest one. */
    fun lenses(provider: ProcessCameraProvider): List<LensInfo> {
        val infos = provider.availableCameraInfos
        val rows = infos.mapNotNull { info ->
            val c2 = runCatching { Camera2CameraInfo.from(info) }.getOrNull() ?: return@mapNotNull null
            val focal = c2.getCameraCharacteristic(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)
                ?.minOrNull() ?: 0f
            val back = c2.getCameraCharacteristic(CameraCharacteristics.LENS_FACING) ==
                CameraCharacteristics.LENS_FACING_BACK
            Triple(c2.cameraId, back, focal)
        }
        val backs = rows.filter { it.second }.sortedBy { it.third }
        val baseFocal = backs.firstOrNull()?.third?.takeIf { it > 0f } ?: 1f
        return rows.sortedWith(compareBy({ !it.second }, { it.third })).map { (id, back, focal) ->
            val label = when {
                !back -> "Front"
                focal <= 0f -> "Back"
                else -> String.format("%.1fx", focal / baseFocal)
            }
            LensInfo(id, back, focal, label)
        }
    }

    /** CameraSelector for a specific camera id, falling back to the first back camera. */
    fun selectorFor(cameraId: String?): CameraSelector {
        val builder = CameraSelector.Builder()
        if (cameraId != null) {
            builder.addCameraFilter { infos ->
                infos.filter { runCatching { Camera2CameraInfo.from(it).cameraId == cameraId }.getOrDefault(false) }
                    .ifEmpty { infos.take(1) }
            }
        } else {
            builder.requireLensFacing(CameraSelector.LENS_FACING_BACK)
        }
        return builder.build()
    }

    fun caps(info: CameraInfo): CameraCaps {
        val c2 = runCatching { Camera2CameraInfo.from(info) }.getOrNull()
        val iso = c2?.getCameraCharacteristic(CameraCharacteristics.SENSOR_INFO_SENSITIVITY_RANGE)
        val shutter = c2?.getCameraCharacteristic(CameraCharacteristics.SENSOR_INFO_EXPOSURE_TIME_RANGE)
        val minFocus = c2?.getCameraCharacteristic(CameraCharacteristics.LENS_INFO_MINIMUM_FOCUS_DISTANCE) ?: 0f
        val caps = c2?.getCameraCharacteristic(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES)
        val flash = c2?.getCameraCharacteristic(CameraCharacteristics.FLASH_INFO_AVAILABLE) ?: false
        val ois = c2?.getCameraCharacteristic(CameraCharacteristics.LENS_INFO_AVAILABLE_OPTICAL_STABILIZATION)
        val awb = c2?.getCameraCharacteristic(CameraCharacteristics.CONTROL_AWB_AVAILABLE_MODES)
        val fps = c2?.getCameraCharacteristic(CameraCharacteristics.CONTROL_AE_AVAILABLE_TARGET_FPS_RANGES)

        val sdr = DynamicRange.SDR
        val qualities = runCatching {
            Recorder.getVideoCapabilities(info)?.getSupportedQualities(sdr)
        }.getOrNull() ?: emptyList()
        val highSpeed = runCatching {
            Recorder.getHighSpeedVideoCapabilities(info)?.getSupportedQualities(sdr)
        }.getOrNull() ?: emptyList()

        val exposure = info.exposureState
        val step = exposure.exposureCompensationStep
        val zoom = info.zoomState.value

        return CameraCaps(
            isoRange = iso,
            shutterRangeNs = shutter,
            minFocusDiopters = minFocus,
            manualSensor = caps?.contains(CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_MANUAL_SENSOR) == true,
            hasFlash = flash,
            hasOis = ois?.any { it == CameraMetadata.LENS_OPTICAL_STABILIZATION_MODE_ON } == true,
            hasAwb = awb?.isNotEmpty() == true,
            aeFpsRanges = fps?.toList() ?: emptyList(),
            qualities = qualities.sortedByDescending { qualityRank(it) },
            highSpeedQualities = highSpeed,
            evRange = exposure.exposureCompensationRange,
            evStepNumerator = step.numerator,
            evStepDenominator = step.denominator,
            zoomMin = zoom?.minZoomRatio ?: 1f,
            zoomMax = zoom?.maxZoomRatio ?: 1f,
        )
    }

    fun qualityRank(q: Quality): Int = when (q) {
        Quality.UHD -> 4
        Quality.FHD -> 3
        Quality.HD -> 2
        Quality.SD -> 1
        else -> 0
    }

    fun qualityLabel(q: Quality): String = when (q) {
        Quality.UHD -> "4K"
        Quality.FHD -> "1080p"
        Quality.HD -> "720p"
        Quality.SD -> "480p"
        else -> "Auto"
    }
}
