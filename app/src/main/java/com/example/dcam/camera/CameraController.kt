package com.example.dcam.camera

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.camera2.CaptureRequest
import android.provider.MediaStore
import android.util.Range
import android.util.Size
import androidx.camera.camera2.interop.Camera2CameraControl
import androidx.camera.camera2.interop.CaptureRequestOptions
import androidx.camera.core.AspectRatio
import androidx.camera.core.Camera
import androidx.camera.core.CameraInfo
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.UseCaseGroup
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.FallbackStrategy
import androidx.camera.video.MediaStoreOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.core.util.Consumer
import androidx.lifecycle.LifecycleOwner
import com.example.dcam.gl.GradeEffect
import com.example.dcam.gl.GradeSurfaceProcessor
import com.example.dcam.grade.GradeStore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executor
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

/** Settings that require re-binding the camera (use-case changes). */
data class BindConfig(
    val cameraId: String?,
    val fps: Int,
    val quality: Quality,
    val ratio43: Boolean,
    val flashOn: Boolean,
)

/** Manual exposure/focus. Null means "automatic" for that parameter. */
data class ManualSettings(
    val iso: Int?,
    val shutterNs: Long?,
    val focusDiopters: Float?,
    val aeLock: Boolean,
    val defaultFps: Int,
)

/**
 * Owns CameraX: binds Preview + ImageCapture + VideoCapture with the GPU grading effect,
 * applies Camera2 manual controls, and runs photo and video capture into MediaStore.
 */
class CameraController(private val appContext: Context, val store: GradeStore) {

    private val glProcessor = GradeSurfaceProcessor(store)
    private var provider: ProcessCameraProvider? = null
    private var camera: Camera? = null
    private var imageCapture: ImageCapture? = null
    private var videoCapture: VideoCapture<Recorder>? = null
    private var recording: Recording? = null

    val isRecording: Boolean get() = recording != null

    suspend fun provider(): ProcessCameraProvider {
        provider?.let { return it }
        val p = suspendCancellableCoroutine<ProcessCameraProvider> { cont ->
            val f = ProcessCameraProvider.getInstance(appContext)
            f.addListener({ cont.resume(f.get()) }, ContextCompat.getMainExecutor(appContext))
        }
        provider = p
        return p
    }

    fun cameraInfo(): CameraInfo? = camera?.cameraInfo

    /**
     * Binds the use cases. Returns null on success or a human-readable error.
     * Failures (e.g. a device that cannot run this use-case combination) are reported, never silent.
     */
    suspend fun bind(owner: LifecycleOwner, previewView: PreviewView, cfg: BindConfig): String? {
        return try {
            val p = provider()
            p.unbindAll()
            imageCapture = null
            videoCapture = null

            // Preview is capped at 1080p: the GPU grade runs on every frame, and full sensor resolution would waste power.
            val previewStrategy = ResolutionStrategy(Size(1920, 1080), ResolutionStrategy.FALLBACK_RULE_CLOSEST_LOWER_THEN_HIGHER)
            val preview = Preview.Builder()
                .setResolutionSelector(selector(cfg.ratio43, previewStrategy))
                .build()
                .also { it.surfaceProvider = previewView.surfaceProvider }

            val ic = ImageCapture.Builder()
                .setResolutionSelector(selector(cfg.ratio43, ResolutionStrategy.HIGHEST_AVAILABLE_STRATEGY))
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                .setFlashMode(if (cfg.flashOn) ImageCapture.FLASH_MODE_ON else ImageCapture.FLASH_MODE_OFF)
                .build()

            val recorder = Recorder.Builder()
                .setQualitySelector(
                    QualitySelector.from(cfg.quality, FallbackStrategy.higherQualityOrLowerThan(cfg.quality)),
                )
                .build()
            val vc = VideoCapture.Builder(recorder)
                .setTargetFrameRate(Range(cfg.fps, cfg.fps))
                .build()

            val group = UseCaseGroup.Builder()
                .addUseCase(preview)
                .addUseCase(ic)
                .addUseCase(vc)
                .addEffect(GradeEffect(glProcessor))
                .build()

            camera = p.bindToLifecycle(owner, CameraProbe.selectorFor(cfg.cameraId), group)
            imageCapture = ic
            videoCapture = vc
            null
        } catch (e: Exception) {
            android.util.Log.e(TAG, "bind failed", e)
            "Camera could not start with these settings: ${e.message ?: e.javaClass.simpleName}"
        }
    }

    private fun selector(ratio43: Boolean, strategy: ResolutionStrategy): ResolutionSelector =
        ResolutionSelector.Builder()
            .setAspectRatioStrategy(
                AspectRatioStrategy(
                    if (ratio43) AspectRatio.RATIO_4_3 else AspectRatio.RATIO_16_9,
                    AspectRatioStrategy.FALLBACK_RULE_AUTO,
                ),
            )
            .setResolutionStrategy(strategy)
            .build()

    fun setFlash(on: Boolean) {
        imageCapture?.flashMode = if (on) ImageCapture.FLASH_MODE_ON else ImageCapture.FLASH_MODE_OFF
    }

    fun setTorch(on: Boolean) {
        camera?.cameraControl?.enableTorch(on)
    }

    fun setZoom(ratio: Float) {
        camera?.cameraControl?.setZoomRatio(ratio)
    }

    fun setExposureIndex(index: Int) {
        camera?.cameraControl?.setExposureCompensationIndex(index)
    }

    /** Tap-to-focus. Coordinates are relative to the PreviewView. */
    fun focusAt(previewView: PreviewView, x: Float, y: Float) {
        val point = previewView.meteringPointFactory.createPoint(x, y)
        camera?.cameraControl?.startFocusAndMetering(FocusMeteringAction.Builder(point).build())
    }

    /**
     * Applies manual ISO / shutter / focus through Camera2 interop.
     * Camera2 needs ISO and shutter together when AE is off, so when only one is manual the other
     * uses a sensible default (ISO 400, or shutter 1/(2*fps) as the 180-degree rule suggests).
     */
    fun applyManual(m: ManualSettings) {
        val cc = camera?.cameraControl ?: return
        val b = CaptureRequestOptions.Builder()
        if (m.iso != null || m.shutterNs != null) {
            b.setCaptureRequestOption(CaptureRequest.CONTROL_AE_MODE, CaptureRequest.CONTROL_AE_MODE_OFF)
            b.setCaptureRequestOption(CaptureRequest.SENSOR_SENSITIVITY, m.iso ?: 400)
            b.setCaptureRequestOption(
                CaptureRequest.SENSOR_EXPOSURE_TIME,
                m.shutterNs ?: (1_000_000_000L / (2L * m.defaultFps)),
            )
        } else {
            b.setCaptureRequestOption(CaptureRequest.CONTROL_AE_MODE, CaptureRequest.CONTROL_AE_MODE_ON)
        }
        if (m.focusDiopters != null) {
            b.setCaptureRequestOption(CaptureRequest.CONTROL_AF_MODE, CaptureRequest.CONTROL_AF_MODE_OFF)
            b.setCaptureRequestOption(CaptureRequest.LENS_FOCUS_DISTANCE, m.focusDiopters)
        } else {
            b.setCaptureRequestOption(CaptureRequest.CONTROL_AF_MODE, CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE)
        }
        b.setCaptureRequestOption(CaptureRequest.CONTROL_AE_LOCK, m.aeLock)
        Camera2CameraControl.from(cc).setCaptureRequestOptions(b.build())
    }

    fun clearManual() {
        camera?.cameraControl?.let { Camera2CameraControl.from(it).clearCaptureRequestOptions() }
    }

    fun takePhoto(
        executor: Executor,
        onCaptured: (ImageProxy) -> Unit,
        onError: (String) -> Unit,
    ) {
        val ic = imageCapture ?: return onError("Camera is not ready")
        ic.takePicture(executor, object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(image: ImageProxy) = onCaptured(image)
            override fun onError(exception: ImageCaptureException) = onError(exception.message ?: "Capture failed")
        })
    }

    fun hasAudioPermission(): Boolean =
        ContextCompat.checkSelfPermission(appContext, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED

    /** Starts a graded video recording into Movies/DCAM. Returns an error message or null. */
    fun startRecording(enableAudio: Boolean, onEvent: (VideoRecordEvent) -> Unit): String? {
        val vc = videoCapture ?: return "Camera is not ready"
        if (recording != null) return "Already recording"
        val name = "DCAM_" + SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date()) + ".mp4"
        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, name)
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            put(MediaStore.Video.Media.RELATIVE_PATH, "Movies/DCAM")
        }
        val options = MediaStoreOutputOptions.Builder(
            appContext.contentResolver, MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
        ).setContentValues(values).build()

        var pending = vc.output.prepareRecording(appContext, options)
        if (enableAudio && hasAudioPermission()) pending = pending.withAudioEnabled()
        recording = pending.start(ContextCompat.getMainExecutor(appContext), Consumer { event ->
            if (event is VideoRecordEvent.Finalize) recording = null
            onEvent(event)
        })
        return null
    }

    fun pauseRecording() = recording?.pause()
    fun resumeRecording() = recording?.resume()
    fun stopRecording() = recording?.stop()

    /** Releases the camera and the GL thread. Call from ViewModel.onCleared. */
    fun shutdown() {
        recording?.stop()
        provider?.unbindAll()
        glProcessor.shutdown()
    }

    companion object {
        private const val TAG = "DcamCamera"
    }
}
