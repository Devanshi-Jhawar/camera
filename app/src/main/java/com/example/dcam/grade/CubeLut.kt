package com.example.dcam.grade

import java.io.BufferedReader
import java.io.InputStreamReader
import kotlin.math.floor

/**
 * A 3D LUT parsed from an Adobe/Resolve `.cube` file.
 * Data is stored with red varying fastest, which matches the layout GL uses for a 3D texture
 * (x = red, y = green, z = blue), so the same bytes can be uploaded directly to the GPU.
 */
class CubeLut(
    val size: Int,
    /** size^3 * 3 floats in 0..1, order: r fastest, then g, then b. */
    val data: FloatArray,
    val domainMin: FloatArray = floatArrayOf(0f, 0f, 0f),
    val domainMax: FloatArray = floatArrayOf(1f, 1f, 1f),
    val name: String = "LUT",
) {
    /** 8-bit copy used for the GPU texture (GL_RGB8 is filterable on every GLES 3 device). */
    fun toBytes(): ByteArray {
        val out = ByteArray(data.size)
        for (i in data.indices) out[i] = (data[i].coerceIn(0f, 1f) * 255f + 0.5f).toInt().toByte()
        return out
    }

    /** Trilinear lookup, same math as the GPU sampler. Input and output are 0..1 RGB. */
    fun sample(r0: Float, g0: Float, b0: Float, out: FloatArray) {
        val n = size
        val r = normalise(r0, 0).coerceIn(0f, 1f) * (n - 1)
        val g = normalise(g0, 1).coerceIn(0f, 1f) * (n - 1)
        val b = normalise(b0, 2).coerceIn(0f, 1f) * (n - 1)
        val r0i = floor(r).toInt().coerceIn(0, n - 1)
        val g0i = floor(g).toInt().coerceIn(0, n - 1)
        val b0i = floor(b).toInt().coerceIn(0, n - 1)
        val r1i = (r0i + 1).coerceAtMost(n - 1)
        val g1i = (g0i + 1).coerceAtMost(n - 1)
        val b1i = (b0i + 1).coerceAtMost(n - 1)
        val fr = r - r0i
        val fg = g - g0i
        val fb = b - b0i
        for (c in 0..2) {
            val c000 = at(r0i, g0i, b0i, c); val c100 = at(r1i, g0i, b0i, c)
            val c010 = at(r0i, g1i, b0i, c); val c110 = at(r1i, g1i, b0i, c)
            val c001 = at(r0i, g0i, b1i, c); val c101 = at(r1i, g0i, b1i, c)
            val c011 = at(r0i, g1i, b1i, c); val c111 = at(r1i, g1i, b1i, c)
            val c00 = c000 + (c100 - c000) * fr
            val c10 = c010 + (c110 - c010) * fr
            val c01 = c001 + (c101 - c001) * fr
            val c11 = c011 + (c111 - c011) * fr
            val c0 = c00 + (c10 - c00) * fg
            val c1 = c01 + (c11 - c01) * fg
            out[c] = c0 + (c1 - c0) * fb
        }
    }

    private fun normalise(v: Float, ch: Int): Float {
        val span = domainMax[ch] - domainMin[ch]
        return if (span == 0f) v else (v - domainMin[ch]) / span
    }

    private fun at(r: Int, g: Int, b: Int, c: Int): Float = data[((b * size + g) * size + r) * 3 + c]

    companion object {
        /** Parses a .cube file. Only 3D LUTs are supported; 1D LUTs raise a readable error. */
        fun parse(input: java.io.InputStream, name: String): CubeLut {
            var size = -1
            val dMin = floatArrayOf(0f, 0f, 0f)
            val dMax = floatArrayOf(1f, 1f, 1f)
            var values = FloatArray(0)
            var count = 0
            BufferedReader(InputStreamReader(input, Charsets.UTF_8)).useLines { lines ->
                lines.forEach { raw ->
                    val line = raw.substringBefore('#').trim()
                    if (line.isEmpty()) return@forEach
                    val parts = line.split(Regex("\\s+"))
                    when (parts[0].uppercase()) {
                        "TITLE" -> Unit
                        "LUT_1D_SIZE" -> throw IllegalArgumentException("1D LUTs are not supported; use a 3D .cube LUT")
                        "LUT_3D_SIZE" -> {
                            size = parts[1].toInt()
                            if (size < 2 || size > 65) throw IllegalArgumentException("Unsupported LUT size $size")
                            values = FloatArray(size * size * size * 3)
                        }
                        "DOMAIN_MIN" -> for (i in 0..2) dMin[i] = parts[i + 1].toFloat()
                        "DOMAIN_MAX" -> for (i in 0..2) dMax[i] = parts[i + 1].toFloat()
                        else -> {
                            if (size < 0) throw IllegalArgumentException("LUT_3D_SIZE missing before data")
                            if (parts.size >= 3 && count < size * size * size) {
                                values[count * 3] = parts[0].toFloat()
                                values[count * 3 + 1] = parts[1].toFloat()
                                values[count * 3 + 2] = parts[2].toFloat()
                                count++
                            }
                        }
                    }
                }
            }
            if (size < 0) throw IllegalArgumentException("Not a 3D .cube file")
            if (count != size * size * size) throw IllegalArgumentException("Expected ${size * size * size} rows, found $count")
            return CubeLut(size, values, dMin, dMax, name)
        }

        /** Built-in sample LUT: a warm S-curve with a slight teal shadow. Generated, not shipped as a file. */
        fun builtInWarmCurve(): CubeLut {
            val n = 17
            val data = FloatArray(n * n * n * 3)
            var i = 0
            for (b in 0 until n) for (g in 0 until n) for (r in 0 until n) {
                val rr = r / (n - 1f); val gg = g / (n - 1f); val bb = b / (n - 1f)
                val l = 0.2126f * rr + 0.7152f * gg + 0.0722f * bb
                val s = 0.5f - 0.5f * kotlin.math.cos(l * Math.PI.toFloat())   // S-curve on luminance
                val k = if (l > 0f) s / l else 1f
                data[i++] = (rr * k * 1.06f + 0.02f * (1 - l)).coerceIn(0f, 1f)
                data[i++] = (gg * k * 1.02f).coerceIn(0f, 1f)
                data[i++] = (bb * k * 0.92f + 0.03f * (1 - l)).coerceIn(0f, 1f)
            }
            return CubeLut(n, data, name = "Built-in: Warm S-curve")
        }
    }
}
