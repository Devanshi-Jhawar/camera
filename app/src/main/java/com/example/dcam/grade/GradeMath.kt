package com.example.dcam.grade

import kotlin.math.floor
import kotlin.math.sin

/**
 * CPU implementation of the exact same pipeline as `gl/GradeShaders.kt`.
 * Order of operations (keep both files in sync):
 *   exposure -> white balance -> contrast -> shadows/highlights -> saturation ->
 *   split-tone -> fade -> LUT -> bloom -> vignette -> grain -> intensity mix.
 */
object GradeMath {

    private fun smoothstep(e0: Float, e1: Float, x: Float): Float {
        val t = ((x - e0) / (e1 - e0)).coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }

    /** Pseudo-random 0..1 value per pixel, similar in spirit to the GLSL hash. */
    fun hash(x: Float, y: Float): Float {
        val s = sin(x * 12.9898f + y * 78.233f) * 43758.5453f
        return s - floor(s)
    }

    /**
     * Grades one pixel.
     * @param r,g,b input 0..1
     * @param u,v normalised position 0..1 (for vignette)
     * @param x,y pixel position (for grain)
     * @param out receives graded r,g,b 0..1
     */
    fun gradePixel(
        k: GradeUniforms,
        r: Float, g: Float, b: Float,
        u: Float, v: Float,
        x: Float, y: Float,
        seed: Float,
        lut: CubeLut?,
        out: FloatArray,
    ) {
        // Original (used for the final intensity mix).
        val or = r; val og = g; val ob = b

        var cr = r * k.exposure * k.wb[0]
        var cg = g * k.exposure * k.wb[1]
        var cb = b * k.exposure * k.wb[2]

        // Contrast around mid grey.
        cr = (cr - 0.5f) * k.contrastK + 0.5f
        cg = (cg - 0.5f) * k.contrastK + 0.5f
        cb = (cb - 0.5f) * k.contrastK + 0.5f

        // Luminance-driven shadow / highlight weights.
        val l = 0.2126f * cr + 0.7152f * cg + 0.0722f * cb
        val sw = (1f - l) * (1f - l)
        val hw = l * l
        val lift = k.shadows * 0.15f * sw + k.highlights * 0.15f * hw
        cr += lift; cg += lift; cb += lift

        // Saturation around luminance.
        cr = l + (cr - l) * k.saturation
        cg = l + (cg - l) * k.saturation
        cb = l + (cb - l) * k.saturation

        // Split toning (shadow colour and highlight colour multipliers).
        val ss = k.toneStrength * sw
        val hs = k.toneStrength * hw
        cr *= 1f + (k.shadowTone[0] - 1f) * ss
        cg *= 1f + (k.shadowTone[1] - 1f) * ss
        cb *= 1f + (k.shadowTone[2] - 1f) * ss
        cr *= 1f + (k.highlightTone[0] - 1f) * hs
        cg *= 1f + (k.highlightTone[1] - 1f) * hs
        cb *= 1f + (k.highlightTone[2] - 1f) * hs

        // Fade: compress range and lift blacks.
        val f = k.fade
        cr = cr * (1f - 0.5f * f) + 0.12f * f
        cg = cg * (1f - 0.5f * f) + 0.12f * f
        cb = cb * (1f - 0.5f * f) + 0.12f * f

        cr = cr.coerceIn(0f, 1f); cg = cg.coerceIn(0f, 1f); cb = cb.coerceIn(0f, 1f)

        // LUT (trilinear), blended by lutMix.
        if (lut != null && k.lutMix > 0f) {
            val tmp = lutTmp.get()!!
            lut.sample(cr, cg, cb, tmp)
            cr += (tmp[0] - cr) * k.lutMix
            cg += (tmp[1] - cg) * k.lutMix
            cb += (tmp[2] - cb) * k.lutMix
        }

        // Bloom / soft glow: brightens only the highest luminance.
        val glow = k.bloom * 0.25f * smoothstep(0.7f, 1f, 0.2126f * cr + 0.7152f * cg + 0.0722f * cb)
        cr += glow; cg += glow; cb += glow

        // Vignette.
        val dist = kotlin.math.sqrt((u - 0.5f) * (u - 0.5f) + (v - 0.5f) * (v - 0.5f)) * 1.414f
        val vig = 1f - k.vignette * 0.85f * smoothstep(0.35f, 1f, dist)
        cr *= vig; cg *= vig; cb *= vig

        // Light leak: warm bleed toward the edges (matches the shader).
        val leakA = k.leak * 0.5f * smoothstep(0.5f, 1f, dist)
        cr = 1f - (1f - cr) * (1f - leakA)
        cg = 1f - (1f - cg) * (1f - 0.45f * leakA)
        cb = 1f - (1f - cb) * (1f - 0.12f * leakA)

        // Scanlines: same row rule as the shader (fract(y * 0.5) >= 0.5). Flicker is video-only.
        val scanRow = if (y * 0.5f - kotlin.math.floor(y * 0.5f) >= 0.5f) 1f else 0f
        val scanMul = 1f - k.scanlines * 0.25f * scanRow
        cr *= scanMul; cg *= scanMul; cb *= scanMul

        // Grain (luminance-only noise).
        val n = (hash(x + seed, y + seed) - 0.5f) * k.grain * 0.10f
        cr += n; cg += n; cb += n

        cr = cr.coerceIn(0f, 1f); cg = cg.coerceIn(0f, 1f); cb = cb.coerceIn(0f, 1f)

        // Intensity: blend the whole graded result with the original.
        out[0] = (or + (cr - or) * k.intensity).coerceIn(0f, 1f)
        out[1] = (og + (cg - og) * k.intensity).coerceIn(0f, 1f)
        out[2] = (ob + (cb - ob) * k.intensity).coerceIn(0f, 1f)
    }

    private val lutTmp = ThreadLocal.withInitial { FloatArray(3) }
}
