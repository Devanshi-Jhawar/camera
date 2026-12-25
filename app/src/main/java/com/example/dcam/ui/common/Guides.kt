package com.example.dcam.ui.common

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.min
import kotlin.math.sin

/**
 * Composition guides. They are drawn as a separate layer above the camera preview.
 * They are never part of the recorded or captured media.
 */
enum class Guide(val label: String) {
    NONE("Off"),
    THIRDS("Rule of thirds"),
    GOLDEN_GRID("Golden ratio grid"),
    GOLDEN_SPIRAL("Golden spiral"),
    LEADING_LINES("Leading lines"),
    FRAME_IN_FRAME("Frame within a frame"),
    SYMMETRY("Symmetry"),
    DIAGONAL("Diagonal"),
    NEGATIVE_SPACE("Negative space"),
    TRIANGLE("Triangle"),
    CROSSHAIR("Centre crosshair"),
    SAFE_ZONES("Safe zones"),
    HEADROOM("Headroom and portrait"),
    CINE_239("Cinema 2.39:1 frame"),
    CUSTOM_GRID("Custom 4x4 grid"),
}

private val PHI = 1.6180339f

/**
 * Draws [guide] over an area of size [size]. [rotation] (0..3, quarter turns) changes the orientation
 * of directional guides (spiral, triangle, diagonal). Opacity and colour are set by the caller.
 */
fun DrawScope.drawGuide(guide: Guide, rotation: Int, color: Color, alpha: Float) {
    val w = size.width
    val h = size.height
    val line = Stroke(width = 1.5f)
    val c = color.copy(alpha = alpha)
    val soft = color.copy(alpha = alpha * 0.45f)

    when (guide) {
        Guide.NONE -> Unit

        Guide.THIRDS -> {
            for (i in 1..2) {
                drawLine(c, Offset(w * i / 3, 0f), Offset(w * i / 3, h), strokeWidth = 1.5f)
                drawLine(c, Offset(0f, h * i / 3), Offset(w, h * i / 3), strokeWidth = 1.5f)
            }
            for (i in 1..2) for (j in 1..2) drawCircle(c, 6f, Offset(w * i / 3, h * j / 3))
        }

        Guide.GOLDEN_GRID -> {
            val a = 1f / PHI / PHI  // 0.382
            val b = 1f - a         // 0.618
            drawLine(c, Offset(w * a, 0f), Offset(w * a, h), strokeWidth = 1.5f)
            drawLine(c, Offset(w * b, 0f), Offset(w * b, h), strokeWidth = 1.5f)
            drawLine(c, Offset(0f, h * a), Offset(w, h * a), strokeWidth = 1.5f)
            drawLine(c, Offset(0f, h * b), Offset(w, h * b), strokeWidth = 1.5f)
        }

        Guide.GOLDEN_SPIRAL -> {
            // Logarithmic spiral with growth factor phi per quarter turn, centred on a golden intersection.
            val cx = w * (1f - 1f / PHI)
            val cy = h * (1f - 1f / PHI)
            val r0 = min(w, h) * 0.6f
            val b = ln(PHI) / (Math.PI.toFloat() / 2f)
            val path = Path()
            val steps = 240
            val base = rotation * Math.PI.toFloat() / 2f
            for (i in 0..steps) {
                val theta = 4f * Math.PI.toFloat() * i / steps  // 2 full turns
                val r = r0 * kotlin.math.exp(-b * theta)
                val ang = base + theta
                val x = cx + r * cos(ang)
                val y = cy + r * sin(ang)
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path, c, style = line)
            // Golden-ratio box outline behind the spiral for reference.
            drawRect(soft, Offset(w * (1f - 1f / PHI), 0f), Size(w / PHI, h), style = line)
        }

        Guide.LEADING_LINES -> {
            val vx = w * 0.5f
            val vy = h * 0.45f
            val starts = listOf(
                Offset(0f, h), Offset(w, h), Offset(0f, h * 0.6f), Offset(w, h * 0.6f),
            )
            for (s in starts) drawLine(c, s, Offset(vx, vy), strokeWidth = 1.5f)
            drawCircle(c, 10f, Offset(vx, vy), style = line)
        }

        Guide.FRAME_IN_FRAME -> {
            val left = w * 0.18f
            val top = h * 0.14f
            val fw = w * 0.64f
            val fh = h * 0.72f
            drawRect(c, Offset(left, top), Size(fw, fh), style = line)
            drawRect(soft, Offset(0f, 0f), Size(w, h), style = Stroke(width = 1f))
        }

        Guide.SYMMETRY -> {
            drawLine(c, Offset(w / 2, 0f), Offset(w / 2, h), strokeWidth = 1.5f)
            drawLine(c, Offset(0f, h / 2), Offset(w, h / 2), strokeWidth = 1.5f)
            // Tick marks on both axes make mirror alignment easier to judge.
            for (i in 1..4) {
                val d = 14f
                drawLine(c, Offset(w * i / 5f, h / 2 - d), Offset(w * i / 5f, h / 2 + d), strokeWidth = 1f)
                drawLine(c, Offset(w / 2 - d, h * i / 5f), Offset(w / 2 + d, h * i / 5f), strokeWidth = 1f)
            }
        }

        Guide.DIAGONAL -> {
            // Rotation 1 and 3 swap which diagonal is emphasised.
            drawLine(c, Offset(0f, 0f), Offset(w, h), strokeWidth = 1.5f)
            drawLine(if (rotation % 2 == 0) soft else c, Offset(w, 0f), Offset(0f, h), strokeWidth = 1.5f)
        }

        Guide.NEGATIVE_SPACE -> {
            // Shaded empty regions on both sides; the subject sits in the open centre.
            val shade = color.copy(alpha = alpha * 0.18f)
            drawRect(shade, Offset(0f, 0f), Size(w * 0.30f, h))
            drawRect(shade, Offset(w * 0.70f, 0f), Size(w * 0.30f, h))
            drawLine(c, Offset(w * 0.30f, 0f), Offset(w * 0.30f, h), strokeWidth = 1.5f)
            drawLine(c, Offset(w * 0.70f, 0f), Offset(w * 0.70f, h), strokeWidth = 1.5f)
        }

        Guide.TRIANGLE -> {
            // Triangle rotated in quarter turns: 0 = point up, 1 = point right, 2 = down, 3 = left.
            val pts = listOf(Offset(0.5f, 0.12f), Offset(0.12f, 0.88f), Offset(0.88f, 0.88f))
            val rotated = pts.map { rotateAbout(it, rotation) }
            val path = Path().apply {
                moveTo(rotated[0].x * w, rotated[0].y * h)
                lineTo(rotated[1].x * w, rotated[1].y * h)
                lineTo(rotated[2].x * w, rotated[2].y * h)
                close()
            }
            drawPath(path, c, style = line)
        }

        Guide.CROSSHAIR -> {
            drawLine(c, Offset(w / 2 - 30f, h / 2), Offset(w / 2 + 30f, h / 2), strokeWidth = 1.5f)
            drawLine(c, Offset(w / 2, h / 2 - 30f), Offset(w / 2, h / 2 + 30f), strokeWidth = 1.5f)
            drawCircle(c, 3f, Offset(w / 2, h / 2))
        }

        Guide.SAFE_ZONES -> {
            // Action-safe (90%) and title-safe (80%) boundaries.
            drawRect(soft, Offset(w * 0.05f, h * 0.05f), Size(w * 0.90f, h * 0.90f), style = line)
            drawRect(c, Offset(w * 0.10f, h * 0.10f), Size(w * 0.80f, h * 0.80f), style = line)
        }

        Guide.HEADROOM -> {
            // Eye line at one third, headroom line at about one tenth, centre column for portraits.
            drawLine(c, Offset(0f, h * 0.10f), Offset(w, h * 0.10f), strokeWidth = 1.5f)
            drawLine(c, Offset(0f, h / 3f), Offset(w, h / 3f), strokeWidth = 1.5f)
            drawLine(c, Offset(w / 2, 0f), Offset(w / 2, h), strokeWidth = 1f)
        }

        Guide.CINE_239 -> {
            // Letterbox preview of a 2.39:1 frame. Overlay only: it is not a true anamorphic capture.
            val frameH = w / 2.39f
            if (frameH < h) {
                val bar = (h - frameH) / 2f
                val mask = Color.Black.copy(alpha = alpha * 0.7f)
                drawRect(mask, Offset(0f, 0f), Size(w, bar))
                drawRect(mask, Offset(0f, h - bar), Size(w, bar))
                drawRect(c, Offset(0f, bar), Size(w, frameH), style = line)
            }
        }

        Guide.CUSTOM_GRID -> {
            for (i in 1..3) {
                drawLine(soft, Offset(w * i / 4, 0f), Offset(w * i / 4, h), strokeWidth = 1f)
                drawLine(soft, Offset(0f, h * i / 4), Offset(w, h * i / 4), strokeWidth = 1f)
            }
        }
    }
}

private fun rotateAbout(p: Offset, quarterTurns: Int): Offset {
    val cx = 0.5f
    val cy = 0.5f
    var x = p.x - cx
    var y = p.y - cy
    repeat(quarterTurns % 4) {
        val nx = -y
        val ny = x
        x = nx; y = ny
    }
    return Offset(x + cx, y + cy)
}
