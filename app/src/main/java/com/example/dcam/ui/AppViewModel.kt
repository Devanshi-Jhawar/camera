package com.example.dcam.ui

import android.app.Application
import android.graphics.Bitmap
import android.hardware.camera2.CameraCharacteristics
import androidx.camera.core.ImageProxy
import androidx.camera.video.Quality
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.PreviewView
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.viewModelScope
import com.example.dcam.camera.BindConfig
import com.example.dcam.camera.CameraCaps
import com.example.dcam.camera.CameraController
import com.example.dcam.camera.CameraProbe
import com.example.dcam.camera.LensInfo
import com.example.dcam.camera.ManualSettings
import com.example.dcam.data.Preset
import com.example.dcam.data.Prefs
import com.example.dcam.grade.CubeLut
import com.example.dcam.grade.GradeParams
import com.example.dcam.grade.GradeStore
import com.example.dcam.grade.Look
import com.example.dcam.grade.Looks
import com.example.dcam.grade.Recipe
import com.example.dcam.media.LibraryRepository
import com.example.dcam.media.PhotoPipeline
import com.example.dcam.ui.common.Guide
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.core.content.ContextCompat

enum class Mode(val label: String) { AUTO("AUTO"), PRO("PRO"), CINEMATIC("CINEMATIC") }

/** Standard shutter speeds offered in PRO mode, as exposure time in nanoseconds. */
val SHUTTER_STOPS_NS: List<Long> = listOf(
    1_000_000_000L / 8000, 1_000_000_000L / 4000, 1_000_000_000L / 2000, 1_000_000_000L / 1000,
    1_000_000_000L / 500, 1_000_000_000L / 250, 1_000_000_000L / 125, 1_000_000_000L / 60,
    1_000_000_000L / 50, 1_000_000_000L / 48, 1_000_000_000L / 30, 1_000_000_000L / 25,
    1_000_000_000L / 15, 1_000_000_000L / 8, 1_000_000_000L / 4, 1_000_000_000L / 2,
)

val ISO_STOPS: List<Int> = listOf(50, 100, 200, 400, 800, 1600, 3200, 6400, 12800)

class AppViewModel(app: Application) : AndroidViewModel(app) {

    val store = GradeStore()
    val controller = CameraController(app, store)
    val prefs = Prefs(app)
    private val ioExecutor = Executors.newSingleThreadExecutor()

    // ---- Mode and capture type --------------------------------------------------------
    var mode by mutableStateOf(Mode.AUTO)
    var isVideo by mutableStateOf(false)

    // ---- Camera setup (changes here re-bind CameraX) ----------------------------------
    var lenses by mutableStateOf<List<LensInfo>>(emptyList())
    var lensId by mutableStateOf<String?>(null)
    var caps by mutableStateOf(CameraCaps.EMPTY)
    var fps by mutableIntStateOf(30)
    var quality by mutableStateOf(Quality.FHD)
    var ratio43 by mutableStateOf(false)
    var audioOn by mutableStateOf(true)

    // ---- Microphone level (idle only; see audio/AudioMeter.kt) -------------------------
    val audioMeter = com.example.dcam.audio.AudioMeter()
    private var meterJob: Job? = null

    /** Runs the level meter while audio is on, permitted and the camera is idle. */
    fun syncAudioMeter(permitted: Boolean) {
        val want = audioOn && permitted && !isRecording
        if (want && meterJob == null) {
            meterJob = viewModelScope.launch(Dispatchers.IO) { audioMeter.run() }
        } else if (!want && meterJob != null) {
            val j = meterJob
            meterJob = null
            viewModelScope.launch { j?.cancelAndJoin() }
        }
    }
    var bindError by mutableStateOf<String?>(null)

    // ---- Quick toggles ----------------------------------------------------------------
    var flashOn by mutableStateOf(false)
    var timerSec by mutableIntStateOf(0)
    var countdown by mutableIntStateOf(0)
    var zoom by mutableFloatStateOf(1f)

    // ---- Composition ------------------------------------------------------------------
    var guide by mutableStateOf(Guide.NONE)
    var guideOpacity by mutableFloatStateOf(0.85f)
    var guideRotation by mutableIntStateOf(0)
    var showGrid by mutableStateOf(false)


    // ---- Colour ----------------------------------------------------------------------
    var lookName by mutableStateOf("Natural")
    var lutName by mutableStateOf<String?>(null)
    var grade by mutableStateOf(GradeParams.NEUTRAL)
        private set
    var lutNames by mutableStateOf<List<String>>(emptyList())
    var favourites by mutableStateOf(prefs.favourites)
    var presets by mutableStateOf(prefs.presets())
    var recipe by mutableStateOf<Recipe?>(null)

    // ---- Manual (PRO) -----------------------------------------------------------------
    var isoIndex by mutableIntStateOf(-1)      // -1 = auto
    var shutterIndex by mutableIntStateOf(-1)  // -1 = auto
    var focusPos by mutableFloatStateOf(-1f)   // -1 = auto focus, else 0..1 of min focus distance
    var evIndex by mutableIntStateOf(0)
    var aeLock by mutableStateOf(false)
    var wbKelvinAuto by mutableStateOf(true)

    // Locks: a locked setting cannot be changed by taps until it is unlocked.
    var isoLocked by mutableStateOf(false)
    var shutterLocked by mutableStateOf(false)
    var focusLocked by mutableStateOf(false)
    var wbLocked by mutableStateOf(false)

    // ---- Recording and status --------------------------------------------------------
    var isRecording by mutableStateOf(false)
    var isPaused by mutableStateOf(false)
    var elapsedMs by mutableStateOf(0L)
    var message by mutableStateOf<String?>(null)
    var libraryVersion by mutableIntStateOf(0)
    var lastFocusX by mutableFloatStateOf(-1f)
    var lastFocusY by mutableFloatStateOf(-1f)
    var focusTick by mutableIntStateOf(0)

    val manualFpsList: List<Int> get() = caps.supportedFps()

    /** Optional overlays, stored in preferences and mirrored to the GL renderer. */
    var dateStamp by mutableStateOf(prefs.dateStamp)
        private set

    fun applyDateStamp(on: Boolean) {
        dateStamp = on
        prefs.dateStamp = on
        store.dateStamp = on
    }

    init {
        reloadLuts()
        store.dateStamp = dateStamp
    }

    // ---- Camera binding ---------------------------------------------------------------

    /** Called whenever a camera-setup value changes. Binds CameraX with the current configuration. */
    suspend fun bindCamera(owner: LifecycleOwner, previewView: PreviewView) {
        val p = controller.provider()
        lenses = CameraProbe.lenses(p)
        if (lensId == null || lenses.none { it.cameraId == lensId }) {
            lensId = lenses.firstOrNull { it.facingBack }?.cameraId ?: lenses.firstOrNull()?.cameraId
        }
        val err = controller.bind(
            owner, previewView,
            BindConfig(lensId, fps, quality, ratio43, flashOn),
        )
        bindError = err
        controller.cameraInfo()?.let { info ->
            caps = CameraProbe.caps(info)
            // Keep the chosen quality/fps valid on this device.
            if (!caps.supportedFps().contains(fps)) fps = caps.supportedFps().firstOrNull() ?: 30
            if (caps.qualities.isNotEmpty() && quality !in caps.qualities) quality = caps.qualities.first()
            zoom = zoom.coerceIn(caps.zoomMin, caps.zoomMax)
        }
    }

    fun switchLens() {
        if (lenses.size < 2) return
        val idx = lenses.indexOfFirst { it.cameraId == lensId }
        lensId = lenses[(idx + 1) % lenses.size].cameraId
    }

    /** Flips between the back and front camera (the selfie camera). */
    fun flipCamera() {
        val currentlyBack = lenses.firstOrNull { it.cameraId == lensId }?.facingBack ?: true
        lensId = lenses.firstOrNull { it.facingBack != currentlyBack }?.cameraId ?: return
    }

    fun setFlash(on: Boolean) {
        flashOn = on
        controller.setFlash(on)
        controller.setTorch(on && isVideo)
    }

    fun zoomTo(z: Float) {
        zoom = z.coerceIn(caps.zoomMin, caps.zoomMax)
        controller.setZoom(zoom)
    }

    fun setEv(index: Int) {
        val range = caps.evRange
        evIndex = index.coerceIn(range.lower, range.upper)
        controller.setExposureIndex(evIndex)
    }

    fun evStops(index: Int): Float {
        val step = if (caps.evStepDenominator == 0) 1f else caps.evStepNumerator.toFloat() / caps.evStepDenominator
        return index * step
    }

    fun focusAt(previewView: PreviewView, x: Float, y: Float) {
        controller.focusAt(previewView, x, y)
        lastFocusX = x
        lastFocusY = y
        focusTick++
    }

    /** Pushes the current PRO-mode manual values to Camera2. AUTO mode always clears them. */
    fun applyManual() {
        if (mode != Mode.PRO) {
            controller.clearManual()
            controller.setExposureIndex(evIndex)
            return
        }
        val iso = ISO_STOPS.getOrNull(isoIndex)?.takeIf { caps.isoRange != null }
        val shutter = SHUTTER_STOPS_NS.getOrNull(shutterIndex)?.takeIf { caps.manualSensor }
        val focus = if (focusPos >= 0f && caps.minFocusDiopters > 0f) focusPos * caps.minFocusDiopters else null
        if (iso == null && shutter == null && focus == null && !aeLock) {
            controller.clearManual()
        } else {
            controller.applyManual(ManualSettings(iso, shutter, focus, aeLock, fps))
        }
    }

    // ---- Colour ----------------------------------------------------------------------

    private fun pushGrade(p: GradeParams) {
        grade = p
        store.params = p
    }

    fun setLook(look: Look) {
        lookName = look.name
        pushGrade(look.params.copy(yellow = grade.yellow))
    }

    /** Lets the user tweak a parameter; the look name stays as a starting point. */
    fun editGrade(transform: (GradeParams) -> GradeParams) = pushGrade(transform(grade))

    fun resetGrade() {
        pushGrade((Looks.byName(lookName)?.params ?: GradeParams.NEUTRAL).copy(yellow = grade.yellow))
    }

    fun toggleFavourite(name: String) {
        val next = if (name in favourites) favourites - name else favourites + name
        favourites = next
        prefs.favourites = next
    }

    fun importLut(uri: android.net.Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val name = queryDisplayName(uri) ?: "lut_${System.currentTimeMillis()}.cube"
                val dest = prefs.lutFile(name.replace(Regex("[^A-Za-z0-9._-]"), "_"))
                getApplication<Application>().contentResolver.openInputStream(uri)?.use { input ->
                    dest.outputStream().use { input.copyTo(it) }
                } ?: error("Could not open the file")
                val lut = dest.inputStream().use { CubeLut.parse(it, dest.nameWithoutExtension) }
                withContext(Dispatchers.Main) {
                    reloadLuts()
                    selectLut(dest.name, lut)
                    message = "Imported ${lut.name} (${lut.size}^3)"
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) { message = "LUT import failed: ${e.message}" }
            }
        }
    }

    private fun queryDisplayName(uri: android.net.Uri): String? =
        getApplication<Application>().contentResolver.query(uri, null, null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(c.getColumnIndexOrThrow(android.provider.OpenableColumns.DISPLAY_NAME)) else null
        }

    fun reloadLuts() {
        lutNames = prefs.lutFiles().map { it.name }
    }

    fun selectLut(name: String?, preloaded: CubeLut? = null) {
        if (name == null) {
            lutName = null
            store.replaceLut(null)
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            val lut = preloaded ?: runCatching { prefs.lutFile(name).inputStream().use { CubeLut.parse(it, name) } }
                .getOrElse { withContext(Dispatchers.Main) { message = "Could not load $name" }; return@launch }
            withContext(Dispatchers.Main) {
                lutName = name
                store.replaceLut(lut)
            }
        }
    }

    fun selectBuiltInLut() {
        lutName = "Built-in: Warm S-curve"
        store.replaceLut(CubeLut.builtInWarmCurve())
    }

    // ---- Recipes ---------------------------------------------------------------------

    fun applyRecipe(r: Recipe) {
        recipe = r
        val look = Looks.byName(r.look)
        if (look != null) setLook(look)
        guide = r.guide
        if (r.fps in caps.supportedFps()) {
            fps = r.fps
        } else {
            message = "${r.fps} fps is not supported on this camera; using ${fps} fps"
        }
        pushGrade(grade.copy(exposureEv = r.exposureEv, temperature = r.temperature))
        setEv(evIndex) // keep current EV index valid for this camera
        isVideo = true
    }

    // ---- My Presets ------------------------------------------------------------------

    fun savePreset(name: String) {
        val clean = name.trim().ifEmpty { return }
        val p = Preset(clean, grade, guide, fps, lookName)
        presets = presets.filterNot { it.name == clean } + p
        prefs.savePresets(presets)
    }

    fun applyPreset(p: Preset) {
        lookName = p.lookName
        pushGrade(p.params)
        guide = p.guide
        if (p.fps in caps.supportedFps()) fps = p.fps
    }

    fun deletePreset(name: String) {
        presets = presets.filterNot { it.name == name }
        prefs.savePresets(presets)
    }

    // ---- Capture ---------------------------------------------------------------------

    fun shutterPressed(haptic: () -> Unit) {
        if (isVideo) {
            if (isRecording) controller.stopRecording() else startVideo()
            return
        }
        viewModelScope.launch {
            if (timerSec > 0) {
                for (s in timerSec downTo 1) {
                    countdown = s
                    delay(1000)
                }
                countdown = 0
            }
            haptic()
            takePhoto()
        }
    }

    private fun takePhoto() {
        controller.takePhoto(
            ContextCompat.getMainExecutor(getApplication()),
            onCaptured = { image -> handlePhoto(image) },
            onError = { msg -> message = "Photo failed: $msg" },
        )
    }

    private fun handlePhoto(image: ImageProxy) {
        val buffer = image.planes[0].buffer
        val bytes = ByteArray(buffer.remaining()).also { buffer.get(it) }
        val rotation = image.imageInfo.rotationDegrees
        image.close()
        val params = grade
        val lut = store.lut
        // Overlays (date stamp) need the graded path even when the look is neutral.
        val neutral = params == GradeParams.NEUTRAL && lut == null && !dateStamp
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val ctx = getApplication<Application>()
                // Originals are always written first, untouched, if the user keeps that option on.
                if (prefs.saveOriginal || neutral) {
                    val dir = if (neutral) "Pictures/DCAM" else "Pictures/DCAM/Originals"
                    PhotoPipeline.saveJpeg(ctx, bytes, "DCAM_${stamp}.jpg", dir)
                }
                if (!neutral) {
                    val graded = PhotoPipeline.gradeJpeg(bytes, rotation, params, lut, dateStamp)
                    PhotoPipeline.saveJpeg(ctx, graded, "DCAM_${stamp}_graded.jpg", "Pictures/DCAM")
                }
                withContext(Dispatchers.Main) {
                    message = if (neutral) "Photo saved" else "Saved graded photo and original"
                    libraryVersion++
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) { message = "Save failed: ${e.message}" }
            }
        }
    }

    private fun startVideo() {
        // The recorder needs the microphone: stop the meter and wait until it has released it.
        val j = meterJob
        meterJob = null
        viewModelScope.launch {
            j?.cancelAndJoin()
            beginRecording()
        }
    }

    private fun beginRecording() {
        val err = controller.startRecording(audioOn) { event ->
            when (event) {
                is VideoRecordEvent.Start -> {
                    isRecording = true
                    isPaused = false
                    elapsedMs = 0
                }
                is VideoRecordEvent.Status -> elapsedMs = event.recordingStats.recordedDurationNanos / 1_000_000
                is VideoRecordEvent.Pause -> isPaused = true
                is VideoRecordEvent.Resume -> isPaused = false
                is VideoRecordEvent.Finalize -> {
                    isRecording = false
                    isPaused = false
                    message = if (event.hasError()) "Recording failed (code ${event.error})" else "Video saved to Movies/DCAM"
                    libraryVersion++
                }
                else -> Unit
            }
        }
        if (err != null) message = err
    }

    fun togglePause() {
        if (!isRecording) return
        if (isPaused) controller.resumeRecording() else controller.pauseRecording()
    }

    fun refreshLibrary() {
        libraryVersion++
    }

    suspend fun loadLibrary() = withContext(Dispatchers.IO) { LibraryRepository.query(getApplication()) }

    /** Manual exposure readout for the UI (e.g. "1/48", "ISO 400"). */
    fun shutterLabel(ns: Long): String {
        val denom = Math.round(1_000_000_000.0 / ns)
        return "1/$denom"
    }

    override fun onCleared() {
        controller.shutdown()
        ioExecutor.shutdown()
        super.onCleared()
    }

    private val mediaFolders = listOf("Pictures/DCAM", "Movies/DCAM")
    fun folders(): List<String> = mediaFolders
}
