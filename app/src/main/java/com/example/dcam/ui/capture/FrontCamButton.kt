package com.example.dcam.ui.capture

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.dcam.ui.theme.Bone

/** Round button with a camera-switch glyph: flips between the back and the front (selfie) camera. */
@Composable
fun FrontCamButton(enabled: Boolean, onClick: () -> Unit) {
    val tint = if (enabled) Bone else Bone.copy(alpha = 0.35f)
    Box(
        Modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.6f))
            .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(28.dp)) {
            val w = size.width
            val h = size.height
            val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            // Camera body with a lens dot in the middle.
            drawRoundRect(
                color = tint,
                topLeft = Offset(w * 0.10f, h * 0.30f),
                size = Size(w * 0.80f, h * 0.52f),
                cornerRadius = CornerRadius(w * 0.10f),
                style = stroke,
            )
            drawCircle(color = tint, radius = w * 0.12f, center = Offset(w * 0.5f, h * 0.56f), style = stroke)
            // Two curved arrows above the body: the "switch" part of the icon.
            drawArc(
                color = tint, startAngle = 200f, sweepAngle = 120f, useCenter = false,
                topLeft = Offset(w * 0.12f, h * 0.02f), size = Size(w * 0.76f, h * 0.44f), style = stroke,
            )
            drawArc(
                color = tint, startAngle = 20f, sweepAngle = 120f, useCenter = false,
                topLeft = Offset(w * 0.12f, h * 0.02f), size = Size(w * 0.76f, h * 0.44f), style = stroke,
            )
        }
    }
}
