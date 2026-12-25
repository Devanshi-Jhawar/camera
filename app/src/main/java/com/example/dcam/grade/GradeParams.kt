package com.example.dcam.grade

import kotlin.math.pow

/** Multiplicative RGB colour used for split-toning. (1,1,1) = no change. */
data class Tone(val r: Float, val g: Float, val b: Float)

/**
 * User-facing colour and film parameters. These are the single source of truth:
 * [GradeUniforms.from] converts them into the numbers used by BOTH the GLSL shader
 * (live preview and recorded video) and the CPU implementation (photos), so the look
 * matches between preview, video and stills.
 */
data class GradeParams(
    val exposureEv: Float = 0f,        // -2..+2 stops
    val temperature: Float = 0f,       // -1 cool/blue .. +1 warm/yellow-orange
    val tint: Float = 0f,              // -1 green .. +1 magenta
    val contrast: Float = 0f,          // -1..+1
    val saturation: Float = 1f,        // 0..2  (0 = monochrome)
    val highlights: Float = 0f,        // -1..+1
    val shadows: Float = 0f,           // -1..+1
    val shadowTone: Tone = Tone(1f, 1f, 1f),
    val highlightTone: Tone = Tone(1f, 1f, 1f),
    val toneStrength: Float = 0f,      // 0..1 split-tone amount
    val fade: Float = 0f,              // 0..1 lifted blacks / reduced range
    val bloom: Float = 0f,             // 0..1 soft glow / halation in highlights
    val vignette: Float = 0f,          // 0..1
    val grain: Float = 0f,             // 0..1
    val lutMix: Float = 1f,            // 0..1 LUT strength (only used when a LUT is loaded)
    val intensity: Float = 1f,         // 0..1 overall look strength (mix with original)
    val yellow: Float = 0f,            // 0..1 adds yellow: lifts red and green, cuts blue
    val leak: Float = 0f,              // 0..1 warm light leak at the frame edges
    val scanlines: Float = 0f,         // 0..1 darkens every second row (VHS / 8 mm)
    val flicker: Float = 0f,           // 0..1 frame-to-frame brightness flicker (video only)
) {
    companion object {
        val NEUTRAL = GradeParams()
    }
}

/** Derived, shader-ready values. Built once per parameter change. */
class GradeUniforms(
    val exposure: Float,
    val wb: FloatArray,          // r,g,b white-balance gains
    val contrastK: Float,
    val saturation: Float,
    val shadows: Float,
    val highlights: Float,
    val shadowTone: FloatArray,
    val highlightTone: FloatArray,
    val toneStrength: Float,
    val fade: Float,
    val bloom: Float,
    val vignette: Float,
    val grain: Float,
    val lutMix: Float,
    val intensity: Float,
    val leak: Float,
    val scanlines: Float,
    val flicker: Float,
) {
    companion object {
        fun from(p: GradeParams): GradeUniforms = GradeUniforms(
            exposure = 2f.pow(p.exposureEv.coerceIn(-2f, 2f)),
            wb = floatArrayOf(
                (1f + 0.30f * p.temperature + 0.10f * p.tint) * (1f + 0.12f * p.yellow.coerceIn(0f, 1f)),
                (1f - 0.20f * p.tint) * (1f + 0.06f * p.yellow.coerceIn(0f, 1f)),
                (1f - 0.30f * p.temperature + 0.10f * p.tint) * (1f - 0.25f * p.yellow.coerceIn(0f, 1f)),
            ),
            contrastK = 1f + p.contrast.coerceIn(-1f, 1f),
            saturation = p.saturation.coerceIn(0f, 2f),
            shadows = p.shadows.coerceIn(-1f, 1f),
            highlights = p.highlights.coerceIn(-1f, 1f),
            shadowTone = floatArrayOf(p.shadowTone.r, p.shadowTone.g, p.shadowTone.b),
            highlightTone = floatArrayOf(p.highlightTone.r, p.highlightTone.g, p.highlightTone.b),
            toneStrength = p.toneStrength.coerceIn(0f, 1f),
            fade = p.fade.coerceIn(0f, 1f),
            bloom = p.bloom.coerceIn(0f, 1f),
            vignette = p.vignette.coerceIn(0f, 1f),
            grain = p.grain.coerceIn(0f, 1f),
            lutMix = p.lutMix.coerceIn(0f, 1f),
            intensity = p.intensity.coerceIn(0f, 1f),
            leak = p.leak.coerceIn(0f, 1f),
            scanlines = p.scanlines.coerceIn(0f, 1f),
            flicker = p.flicker.coerceIn(0f, 1f),
        )
    }
}

/** Shared, thread-safe holder read by the GL thread every frame and by the photo pipeline. */
class GradeStore {
    @Volatile var params: GradeParams = GradeParams.NEUTRAL
    /** Optional date stamp drawn on preview and video. */
    @Volatile var dateStamp: Boolean = false
    @Volatile var lut: CubeLut? = null
    /** Incremented whenever [lut] changes so the GL thread knows to re-upload the 3D texture. */
    @Volatile var lutVersion: Int = 0

    fun replaceLut(newLut: CubeLut?) {
        lut = newLut
        lutVersion++
    }
}
