package com.example.dcam.gl

import android.os.Handler
import android.os.HandlerThread
import androidx.camera.core.SurfaceOutput
import androidx.camera.core.SurfaceProcessor
import androidx.camera.core.SurfaceRequest
import androidx.camera.core.CameraEffect
import androidx.core.util.Consumer
import com.example.dcam.grade.GradeStore
import java.util.concurrent.Executor

/**
 * CameraX SurfaceProcessor: receives the camera stream and every output (preview, video encoder)
 * and forwards them to a [GlGradeRenderer]. All work happens on one dedicated GL thread.
 */
class GradeSurfaceProcessor(private val store: GradeStore) : SurfaceProcessor {

    private val thread = HandlerThread("DcamGL").apply { start() }
    private val handler = Handler(thread.looper)
    val executor: Executor = Executor { handler.post(it) }
    private var renderer: GlGradeRenderer? = null

    override fun onInputSurface(request: SurfaceRequest) {
        executor.execute {
            renderer?.release()
            val r = GlGradeRenderer(store, executor)
            renderer = r
            try {
                r.setupInput(request)
            } catch (e: Throwable) {
                // Anything that fails here means the GPU path is unusable on this device.
                android.util.Log.e("DcamGL", "GPU pipeline setup failed", e)
                request.willNotProvideSurface()
                r.release()
                renderer = null
            }
        }
    }

    override fun onOutputSurface(surfaceOutput: SurfaceOutput) {
        executor.execute {
            val r = renderer
            if (r == null) {
                surfaceOutput.close()
                return@execute
            }
            val surface = surfaceOutput.getSurface(executor, Consumer { event ->
                if (event.eventCode == SurfaceOutput.Event.EVENT_REQUEST_CLOSE) {
                    r.removeTarget(event.surfaceOutput)
                }
            })
            r.addTarget(surfaceOutput, surface)
        }
    }

    /** Stops the GL thread. Call when the camera is fully released. */
    fun shutdown() {
        executor.execute {
            renderer?.release()
            renderer = null
            thread.quitSafely()
        }
    }
}

/**
 * Public CameraX effect that routes the Preview and VideoCapture streams through [GradeSurfaceProcessor].
 * ImageCapture is intentionally not included: photos are graded on the CPU from the saved original
 * (see media/PhotoProcessor.kt), so the original JPEG is always preserved untouched.
 */
class GradeEffect(processor: GradeSurfaceProcessor) : CameraEffect(
    CameraEffect.PREVIEW or CameraEffect.VIDEO_CAPTURE,
    CameraEffect.TRANSFORMATION_ARBITRARY,
    processor.executor,
    processor,
    Consumer { throwable -> android.util.Log.e("DcamGL", "Effect error", throwable) },
)
