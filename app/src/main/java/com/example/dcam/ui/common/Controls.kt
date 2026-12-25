package com.example.dcam.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dcam.ui.theme.Amber
import com.example.dcam.ui.theme.Bone
import com.example.dcam.ui.theme.Graphite
import com.example.dcam.ui.theme.Ink
import com.example.dcam.ui.theme.Mist
import com.example.dcam.ui.theme.Steel

/** Compact selectable pill. Used for mode, quick settings and every chip-style choice. */
@Composable
fun Pill(
    text: String,
    selected: Boolean = false,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val bg = when {
        selected -> Bone
        else -> Graphite
    }
    val fg = when {
        !enabled -> Mist.copy(alpha = 0.5f)
        selected -> Ink
        else -> Bone
    }
    Box(
        modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .border(1.dp, if (selected) Bone else Steel, RoundedCornerShape(50))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = fg, fontSize = 12.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium)
    }
}

/** Section heading inside a sheet. */
@Composable
fun SectionLabel(text: String) {
    Text(
        text.uppercase(),
        color = Mist,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 14.dp, bottom = 6.dp),
    )
}

/**
 * One adjustable value: name, live numeric readout, horizontal slider and a reset action.
 * When [enabled] is false the reason is shown instead of pretending the control works.
 */
@Composable
fun ParamRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
    onReset: (() -> Unit)? = null,
    enabled: Boolean = true,
    disabledReason: String? = null,
    steps: Int = 0,
) {
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = Bone, fontSize = 14.sp, modifier = Modifier.weight(1f))
            Text(valueText, color = if (enabled) Amber else Mist, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            if (onReset != null) {
                Spacer8()
                Text(
                    "RESET",
                    color = Mist,
                    fontSize = 11.sp,
                    modifier = Modifier.clickable(enabled = enabled, onClick = onReset).padding(4.dp),
                )
            }
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onChange,
            valueRange = range,
            steps = steps,
            enabled = enabled,
            colors = androidx.compose.material3.SliderDefaults.colors(
                thumbColor = Bone,
                activeTrackColor = Bone,
                inactiveTrackColor = Steel,
                disabledThumbColor = Steel,
                disabledActiveTrackColor = Steel,
                disabledInactiveTrackColor = Steel,
            ),
        )
        if (!enabled && disabledReason != null) {
            Text(disabledReason, color = Mist, fontSize = 12.sp, textAlign = TextAlign.Start)
        }
    }
}

@Composable
private fun Spacer8() = androidx.compose.foundation.layout.Spacer(Modifier.width(8.dp))

/** Circular shutter / record button. Red ring while recording video. */
@Composable
fun ShutterButton(recording: Boolean, video: Boolean, onClick: () -> Unit) {
    val inner = when {
        video && recording -> com.example.dcam.ui.theme.RecRed
        video -> com.example.dcam.ui.theme.RecRed
        else -> Bone
    }
    Box(
        Modifier
            .size(78.dp)
            .clip(CircleShape)
            .border(3.dp, Bone, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        val innerSize = if (video && recording) 30.dp else 62.dp
        Box(
            Modifier
                .size(innerSize)
                .clip(if (video && recording) RoundedCornerShape(6.dp) else CircleShape)
                .background(inner),
        )
    }
}
