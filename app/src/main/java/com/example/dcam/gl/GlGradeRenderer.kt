package com.example.dcam.gl

import android.graphics.SurfaceTexture
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.EGLContext
import android.opengl.EGLDisplay
import android.opengl.EGLExt
import android.opengl.EGLSurface
import android.opengl.GLES11Ext
import android.opengl.GLES30
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.opengl.GLUtils
import android.util.Log
import android.util.Size
import android.view.Surface
import androidx.camera.core.SurfaceOutput
import androidx.camera.core.SurfaceRequest
import com.example.dcam.grade.GradeStore
import com.example.dcam.grade.GradeUniforms
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.Executor

/**
 * Owns one EGL/GLES 3.0 context and renders every camera frame into each output surface
 * (preview and video encoder) with the grading shader.
 *
 * Threading: every method here must run on the GL thread (the processor posts them there).
 *
 * Flow:
 *  camera frames -> SurfaceTexture (OES texture) -> onFrameAvailable -> updateTexImage ->
 *  for each output: makeCurrent(output EGLSurface) -> draw quad with CameraX transform -> swap.
 */
class GlGradeRenderer(
    private val store: GradeStore,
    private val glExecutor: Executor,
) {
    private var display: EGLDisplay = EGL14.EGL_NO_DISPLAY
    private var context: EGLContext = EGL14.EGL_NO_CONTEXT
    private var config: EGLConfig? = null
    private var pbuffer: EGLSurface = EGL14.EGL_NO_SURFACE

    private var program = 0
    private var oesTex = 0
    private var lutTex = 0
    private var vbo = 0
    private var lutUploadedVersion = -1
    private var lutSize = 2
    private var frameSeed = 0f
    private var stampProgram = 0
    private var stampTex = 0
    private var stampSecond = -1L


    private var surfaceTexture: SurfaceTexture? = null
    private var inputSurface: Surface? = null

    private class Target(val output: SurfaceOutput, val eglSurface: EGLSurface, val size: Size)
    private val targets = LinkedHashMap<SurfaceOutput, Target>()
    private val uniformLocations = HashMap<String, Int>()

    private val stMatrix = FloatArray(16)
    private val outMatrix = FloatArray(16)

    private val released = java.util.concurrent.atomic.AtomicBoolean(false)

    /** Creates the GL context and the input (camera) surface, then hands it to CameraX. */
    fun setupInput(request: SurfaceRequest) {
        initEgl()
        makeCurrent(pbuffer)
        initGl()

        val res = request.resolution
        val st = SurfaceTexture(oesTex)
        st.setDefaultBufferSize(res.width, res.height)
        // Callbacks arrive on the Looper of the thread that creates the SurfaceTexture: the GL thread.
        st.setOnFrameAvailableListener { onFrameAvailable() }
        surfaceTexture = st
        val surface = Surface(st)
        inputSurface = surface

        request.provideSurface(surface, glExecutor) {
            // CameraX no longer needs the camera input (unbind / close). Tear everything down.
            release()
        }
    }

    /** Wraps one CameraX output (preview or encoder) in an EGLSurface. */
    fun addTarget(output: SurfaceOutput, surface: Surface) {
        makeCurrent(pbuffer)
        val attribs = intArrayOf(EGL14.EGL_NONE)
        val eglSurface = EGL14.eglCreateWindowSurface(display, config, surface, attribs, 0)
        if (eglSurface == EGL14.EGL_NO_SURFACE) {
            Log.e(TAG, "eglCreateWindowSurface failed: 0x${Integer.toHexString(EGL14.eglGetError())}")
            output.close()
            return
        }
        targets[output] = Target(output, eglSurface, output.size)
    }

    fun removeTarget(output: SurfaceOutput) {
        val t = targets.remove(output) ?: return
        EGL14.eglDestroySurface(display, t.eglSurface)
        output.close()
    }

    private fun onFrameAvailable() {
        if (released.get()) return
        val st = surfaceTexture ?: return
        makeCurrent(pbuffer)
        try {
            st.updateTexImage()
        } catch (e: RuntimeException) {
            Log.w(TAG, "updateTexImage failed", e)
            return
        }
        st.getTransformMatrix(stMatrix)
        val timestamp = st.timestamp

        if (store.lutVersion != lutUploadedVersion) uploadLut()
        if (store.dateStamp) updateStamp()
        frameSeed = (frameSeed + 7.31f) % 1000f

        for (t in targets.values.toList()) drawTo(t, timestamp)
    }

    private fun drawTo(t: Target, timestampNs: Long) {
        if (!EGL14.eglMakeCurrent(display, t.eglSurface, t.eglSurface, context)) {
            Log.w(TAG, "eglMakeCurrent failed 0x${Integer.toHexString(EGL14.eglGetError())}")
            return
        }
        GLES30.glViewport(0, 0, t.size.width, t.size.height)

        // CameraX supplies the matrix for rotation, mirroring and crop of this specific output.
        t.output.updateTransformMatrix(outMatrix, stMatrix)
        drawQuad()
        if (store.dateStamp) drawStamp(t.size.width, t.size.height)

        EGLExt.eglPresentationTimeANDROID(display, t.eglSurface, timestampNs)
        if (!EGL14.eglSwapBuffers(display, t.eglSurface)) {
            Log.w(TAG, "eglSwapBuffers failed, output likely closed")
        }
    }

    /** Draws the graded quad into the currently bound framebuffer, using [outMatrix]. */
    private fun drawQuad() {
        GLES30.glUseProgram(program)
        GLES30.glActiveTexture(GLES30.GL_TEXTURE0)
        GLES30.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, oesTex)
        GLES30.glUniform1i(loc("uCamera"), 0)
        GLES30.glActiveTexture(GLES30.GL_TEXTURE1)
        GLES30.glBindTexture(GLES30.GL_TEXTURE_3D, lutTex)
        GLES30.glUniform1i(loc("uLut"), 1)
        GLES30.glUniformMatrix4fv(loc("uTexMatrix"), 1, false, outMatrix, 0)

        setUniforms()

        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, vbo)
        GLES30.glEnableVertexAttribArray(0)
        GLES30.glVertexAttribPointer(0, 2, GLES30.GL_FLOAT, false, 16, 0)
        GLES30.glEnableVertexAttribArray(1)
        GLES30.glVertexAttribPointer(1, 2, GLES30.GL_FLOAT, false, 16, 8)
        GLES30.glDrawArrays(GLES30.GL_TRIANGLE_STRIP, 0, 4)
        GLES30.glDisableVertexAttribArray(0)
        GLES30.glDisableVertexAttribArray(1)
    }

    private fun setUniforms() {
        val p = store.params
        val k = GradeUniforms.from(p)
        val lut = store.lut

        GLES30.glUniform1f(loc("uHasLut"), if (lut != null) 1f else 0f)
        GLES30.glUniform1f(loc("uLutSize"), lutSize.toFloat())
        if (lut != null) {
            GLES30.glUniform3f(loc("uLutMin"), lut.domainMin[0], lut.domainMin[1], lut.domainMin[2])
            GLES30.glUniform3f(
                loc("uLutInvRange"),
                1f / (lut.domainMax[0] - lut.domainMin[0]),
                1f / (lut.domainMax[1] - lut.domainMin[1]),
                1f / (lut.domainMax[2] - lut.domainMin[2]),
            )
        }
        GLES30.glUniform1f(loc("uLutMix"), k.lutMix)
        GLES30.glUniform1f(loc("uExposure"), k.exposure)
        GLES30.glUniform3fv(loc("uWb"), 1, k.wb, 0)
        GLES30.glUniform1f(loc("uContrastK"), k.contrastK)
        GLES30.glUniform1f(loc("uSaturation"), k.saturation)
        GLES30.glUniform1f(loc("uShadows"), k.shadows)
        GLES30.glUniform1f(loc("uHighlights"), k.highlights)
        GLES30.glUniform3fv(loc("uShadowTone"), 1, k.shadowTone, 0)
        GLES30.glUniform3fv(loc("uHighlightTone"), 1, k.highlightTone, 0)
        GLES30.glUniform1f(loc("uToneStrength"), k.toneStrength)
        GLES30.glUniform1f(loc("uFade"), k.fade)
        GLES30.glUniform1f(loc("uBloom"), k.bloom)
        GLES30.glUniform1f(loc("uVignette"), k.vignette)
        GLES30.glUniform1f(loc("uGrain"), k.grain)
        GLES30.glUniform1f(loc("uIntensity"), k.intensity)
        GLES30.glUniform1f(loc("uLeak"), k.leak)
        GLES30.glUniform1f(loc("uScanlines"), k.scanlines)
        GLES30.glUniform1f(loc("uFlicker"), k.flicker)
        GLES30.glUniform1f(loc("uSeed"), frameSeed)
    }

    private fun uploadLut() {
        val lut = store.lut
        val size: Int
        val bytes: ByteArray
        if (lut != null) {
            size = lut.size
            bytes = lut.toBytes()
        } else {
            size = 2
            bytes = ByteArray(2 * 2 * 2 * 3) { 0 }
        }
        lutSize = size
        val buf = ByteBuffer.allocateDirect(bytes.size).order(ByteOrder.nativeOrder())
        buf.put(bytes).position(0)
        GLES30.glBindTexture(GLES30.GL_TEXTURE_3D, lutTex)
        GLES30.glTexImage3D(
            GLES30.GL_TEXTURE_3D, 0, GLES30.GL_RGB8, size, size, size, 0,
            GLES30.GL_RGB, GLES30.GL_UNSIGNED_BYTE, buf,
        )
        lutUploadedVersion = store.lutVersion
        checkGl("uploadLut")
    }

    private fun initEgl() {
        display = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
        val version = IntArray(2)
        EGL14.eglInitialize(display, version, 0, version, 1)

        // Prefer a config usable by MediaCodec (EGL_RECORDABLE_ANDROID); fall back if the device lacks one.
        val recordable = intArrayOf(
            EGL14.EGL_RED_SIZE, 8, EGL14.EGL_GREEN_SIZE, 8, EGL14.EGL_BLUE_SIZE, 8, EGL14.EGL_ALPHA_SIZE, 8,
            EGL14.EGL_RENDERABLE_TYPE, EGL_OPENGL_ES3_BIT,
            EGL14.EGL_SURFACE_TYPE, EGL14.EGL_WINDOW_BIT or EGL14.EGL_PBUFFER_BIT,
            EGLExt.EGL_RECORDABLE_ANDROID, 1,
            EGL14.EGL_NONE,
        )
        val plain = intArrayOf(
            EGL14.EGL_RED_SIZE, 8, EGL14.EGL_GREEN_SIZE, 8, EGL14.EGL_BLUE_SIZE, 8, EGL14.EGL_ALPHA_SIZE, 8,
            EGL14.EGL_RENDERABLE_TYPE, EGL_OPENGL_ES3_BIT,
            EGL14.EGL_SURFACE_TYPE, EGL14.EGL_WINDOW_BIT or EGL14.EGL_PBUFFER_BIT,
            EGL14.EGL_NONE,
        )
        val configs = arrayOfNulls<EGLConfig>(1)
        val num = IntArray(1)
        if (!EGL14.eglChooseConfig(display, recordable, 0, configs, 0, 1, num, 0) || num[0] == 0) {
            EGL14.eglChooseConfig(display, plain, 0, configs, 0, 1, num, 0)
        }
        config = configs[0] ?: throw IllegalStateException("No GLES3 EGL config available")

        context = EGL14.eglCreateContext(
            display, config, EGL14.EGL_NO_CONTEXT,
            intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION, 3, EGL14.EGL_NONE), 0,
        )
        pbuffer = EGL14.eglCreatePbufferSurface(
            display, config, intArrayOf(EGL14.EGL_WIDTH, 1, EGL14.EGL_HEIGHT, 1, EGL14.EGL_NONE), 0,
        )
    }

    private fun initGl() {
        program = buildProgram(GradeShaders.VERTEX, GradeShaders.FRAGMENT)
        uniformLocations.clear()

        val tex = IntArray(2)
        GLES30.glGenTextures(2, tex, 0)
        oesTex = tex[0]
        lutTex = tex[1]

        GLES30.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, oesTex)
        GLES30.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES30.GL_TEXTURE_MIN_FILTER, GLES30.GL_LINEAR)
        GLES30.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES30.GL_TEXTURE_MAG_FILTER, GLES30.GL_LINEAR)
        GLES30.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES30.GL_TEXTURE_WRAP_S, GLES30.GL_CLAMP_TO_EDGE)
        GLES30.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES30.GL_TEXTURE_WRAP_T, GLES30.GL_CLAMP_TO_EDGE)

        GLES30.glBindTexture(GLES30.GL_TEXTURE_3D, lutTex)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_3D, GLES30.GL_TEXTURE_MIN_FILTER, GLES30.GL_LINEAR)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_3D, GLES30.GL_TEXTURE_MAG_FILTER, GLES30.GL_LINEAR)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_3D, GLES30.GL_TEXTURE_WRAP_S, GLES30.GL_CLAMP_TO_EDGE)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_3D, GLES30.GL_TEXTURE_WRAP_T, GLES30.GL_CLAMP_TO_EDGE)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_3D, GLES30.GL_TEXTURE_WRAP_R, GLES30.GL_CLAMP_TO_EDGE)
        lutUploadedVersion = -1

        // Full-screen quad as a triangle strip: x, y, u, v interleaved.
        val quad = floatArrayOf(
            -1f, -1f, 0f, 0f,
            1f, -1f, 1f, 0f,
            -1f, 1f, 0f, 1f,
            1f, 1f, 1f, 1f,
        )
        val qb = ByteBuffer.allocateDirect(quad.size * 4).order(ByteOrder.nativeOrder())
        qb.asFloatBuffer().put(quad)
        val buffers = IntArray(1)
        GLES30.glGenBuffers(1, buffers, 0)
        vbo = buffers[0]
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, vbo)
        GLES30.glBufferData(GLES30.GL_ARRAY_BUFFER, qb.capacity(), qb, GLES30.GL_STATIC_DRAW)
        stampProgram = buildProgram(StampShaders.VERTEX, StampShaders.FRAGMENT)
        val st = IntArray(1)
        GLES30.glGenTextures(1, st, 0)
        stampTex = st[0]
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, stampTex)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MIN_FILTER, GLES30.GL_LINEAR)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MAG_FILTER, GLES30.GL_LINEAR)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_S, GLES30.GL_CLAMP_TO_EDGE)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_T, GLES30.GL_CLAMP_TO_EDGE)
        stampSecond = -1L
        checkGl("initGl")
    }

    /** Re-renders the date text once per second into the stamp texture. */
    private fun updateStamp() {
        val second = System.currentTimeMillis() / 1000L
        if (second == stampSecond) return
        stampSecond = second
        val bmp = Bitmap.createBitmap(512, 64, Bitmap.Config.ARGB_8888)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFA020.toInt()
            textSize = 40f
            typeface = Typeface.MONOSPACE
            textAlign = Paint.Align.RIGHT
            setShadowLayer(4f, 0f, 0f, 0xAA000000.toInt())
        }
        Canvas(bmp).drawText(com.example.dcam.media.PhotoPipeline.stampText(), 500f, 48f, paint)
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, stampTex)
        GLUtils.texImage2D(GLES30.GL_TEXTURE_2D, 0, bmp, 0)
        checkGl("updateStamp")
        bmp.recycle()
    }

    /** Draws the stamp in the bottom-right corner of the current output, blended over the graded frame. */
    private fun drawStamp(width: Int, height: Int) {
        GLES30.glUseProgram(stampProgram)
        GLES30.glEnable(GLES30.GL_BLEND)
        GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA)
        GLES30.glActiveTexture(GLES30.GL_TEXTURE0)
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, stampTex)
        GLES30.glUniform1i(GLES30.glGetUniformLocation(stampProgram, "uStamp"), 0)
        GLES30.glUniform4f(GLES30.glGetUniformLocation(stampProgram, "uRect"), 0.915f, 0.47f, 0.955f, 0.82f)
        GLES30.glUniform2f(GLES30.glGetUniformLocation(stampProgram, "uRes"), width.toFloat(), height.toFloat())
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, vbo)
        GLES30.glEnableVertexAttribArray(0)
        GLES30.glVertexAttribPointer(0, 2, GLES30.GL_FLOAT, false, 16, 0)
        GLES30.glEnableVertexAttribArray(1)
        GLES30.glVertexAttribPointer(1, 2, GLES30.GL_FLOAT, false, 16, 8)
        GLES30.glDrawArrays(GLES30.GL_TRIANGLE_STRIP, 0, 4)
        GLES30.glDisableVertexAttribArray(0)
        GLES30.glDisableVertexAttribArray(1)
        GLES30.glDisable(GLES30.GL_BLEND)
        checkGl("drawStamp")
    }

    private fun buildProgram(vs: String, fs: String): Int {
        val v = compile(GLES30.GL_VERTEX_SHADER, vs)
        val f = compile(GLES30.GL_FRAGMENT_SHADER, fs)
        val p = GLES30.glCreateProgram()
        GLES30.glAttachShader(p, v)
        GLES30.glAttachShader(p, f)
        GLES30.glLinkProgram(p)
        val status = IntArray(1)
        GLES30.glGetProgramiv(p, GLES30.GL_LINK_STATUS, status, 0)
        if (status[0] == 0) throw RuntimeException("Program link failed: " + GLES30.glGetProgramInfoLog(p))
        GLES30.glDeleteShader(v)
        GLES30.glDeleteShader(f)
        return p
    }

    private fun compile(type: Int, src: String): Int {
        val s = GLES30.glCreateShader(type)
        GLES30.glShaderSource(s, src)
        GLES30.glCompileShader(s)
        val status = IntArray(1)
        GLES30.glGetShaderiv(s, GLES30.GL_COMPILE_STATUS, status, 0)
        if (status[0] == 0) throw RuntimeException("Shader compile failed: " + GLES30.glGetShaderInfoLog(s))
        return s
    }

    private fun loc(name: String): Int =
        uniformLocations.getOrPut(name) { GLES30.glGetUniformLocation(program, name) }

    private fun makeCurrent(surface: EGLSurface) {
        EGL14.eglMakeCurrent(display, surface, surface, context)
    }

    private fun checkGl(where: String) {
        val err = GLES30.glGetError()
        if (err != GLES30.GL_NO_ERROR) Log.w(TAG, "GL error 0x${Integer.toHexString(err)} at $where")
    }

    /** Releases every GL/EGL resource. Safe to call more than once. */
    fun release() {
        if (!released.compareAndSet(false, true)) return
        val outputs = targets.keys.toList()
        if (display != EGL14.EGL_NO_DISPLAY) {
            makeCurrent(pbuffer)
            for (out in outputs) removeTarget(out)
            if (vbo != 0) GLES30.glDeleteBuffers(1, intArrayOf(vbo), 0)
            if (oesTex != 0 || lutTex != 0) GLES30.glDeleteTextures(2, intArrayOf(oesTex, lutTex), 0)
            if (program != 0) GLES30.glDeleteProgram(program)
        }
        surfaceTexture?.setOnFrameAvailableListener(null)
        surfaceTexture?.release()
        inputSurface?.release()
        if (display != EGL14.EGL_NO_DISPLAY) {
            EGL14.eglMakeCurrent(display, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT)
            if (pbuffer != EGL14.EGL_NO_SURFACE) EGL14.eglDestroySurface(display, pbuffer)
            if (context != EGL14.EGL_NO_CONTEXT) EGL14.eglDestroyContext(display, context)
            EGL14.eglTerminate(display)
        }
        display = EGL14.EGL_NO_DISPLAY
        context = EGL14.EGL_NO_CONTEXT
        pbuffer = EGL14.EGL_NO_SURFACE
    }

    companion object {
        private const val TAG = "DcamGL"
        /** EGL_OPENGL_ES3_BIT (0x40): not exposed as a constant in EGL14. */
        private const val EGL_OPENGL_ES3_BIT = 0x40
    }
}
