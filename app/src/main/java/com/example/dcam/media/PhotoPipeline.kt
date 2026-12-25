package com.example.dcam.media

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.Matrix
import android.net.Uri
import android.provider.MediaStore
import com.example.dcam.grade.CubeLut
import com.example.dcam.grade.GradeMath
import com.example.dcam.grade.GradeParams
import com.example.dcam.grade.GradeUniforms
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Photo path. The original JPEG is always written untouched (when enabled). The graded copy is produced
 * on the CPU with [GradeMath], which mirrors the GPU shader, and is saved as a separate file.
 */
object PhotoPipeline {

    /** Returns the graded JPEG bytes, upright (rotation applied). */
    fun gradeJpeg(
        bytes: ByteArray, rotationDegrees: Int, params: GradeParams, lut: CubeLut?,
        dateStamp: Boolean = false,
    ): ByteArray {
        var bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            ?: throw IllegalStateException("Could not decode the captured photo")
        if (rotationDegrees != 0) {
            val m = Matrix().apply { postRotate(rotationDegrees.toFloat()) }
            bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, m, true)
        }
        val w = bmp.width
        val h = bmp.height
        val pixels = IntArray(w * h)
        bmp.getPixels(pixels, 0, w, 0, 0, w, h)

        val k = GradeUniforms.from(params)
        val out = FloatArray(3)
        for (y in 0 until h) {
            for (x in 0 until w) {
                val i = y * w + x
                val p = pixels[i]
                GradeMath.gradePixel(
                    k,
                    ((p shr 16) and 0xFF) / 255f,
                    ((p shr 8) and 0xFF) / 255f,
                    (p and 0xFF) / 255f,
                    (x + 0.5f) / w, (y + 0.5f) / h,
                    x + 0.5f, y + 0.5f, 0f,
                    lut, out,
                )
                val r = (out[0] * 255f + 0.5f).toInt()
                val g = (out[1] * 255f + 0.5f).toInt()
                val b = (out[2] * 255f + 0.5f).toInt()
                pixels[i] = (p and -0x1000000) or (r shl 16) or (g shl 8) or b
            }
        }
        bmp.setPixels(pixels, 0, w, 0, 0, w, h)
        if (dateStamp) {
            // Stamp on a mutable copy: decoded or rotated bitmaps may be immutable.
            val mutable = bmp.copy(Bitmap.Config.ARGB_8888, true)
            bmp.recycle()
            bmp = mutable
            drawDateStamp(bmp)
        }
        val os = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.JPEG, 95, os)
        bmp.recycle()
        return os.toByteArray()
    }


    /** Bottom-right stamp in the film style, for example "'25 12 24" in amber. */
    fun stampText(): String = SimpleDateFormat("''yy MM dd", Locale.US).format(Date())

    private fun drawDateStamp(bmp: Bitmap) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFA020.toInt()
            textSize = bmp.height * 0.035f
            typeface = Typeface.MONOSPACE
            setShadowLayer(4f, 0f, 0f, 0xAA000000.toInt())
        }
        val text = stampText()
        Canvas(bmp).drawText(text, bmp.width * 0.96f - paint.measureText(text), bmp.height * 0.94f, paint)
    }

    /** Writes a JPEG to MediaStore under [relativePath] (for example "Pictures/DCAM"). */
    fun saveJpeg(context: Context, bytes: ByteArray, displayName: String, relativePath: String): Uri {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, relativePath)
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: throw IllegalStateException("MediaStore refused to create $displayName (low storage?)")
        try {
            resolver.openOutputStream(uri)?.use { it.write(bytes) }
                ?: throw IllegalStateException("Could not open $displayName for writing")
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
            throw e
        }
        return uri
    }
}
