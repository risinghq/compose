package com.risinghq.brisa.illustrations

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.unit.dp

@Composable
fun SpeakerPortrait(first: Boolean, speaking: Boolean, modifier: Modifier = Modifier) {
    val mouth = if (speaking) {
        val pulse = rememberInfiniteTransition()
        val height by pulse.animateFloat(4f, 13f, infiniteRepeatable(tween(170), RepeatMode.Reverse))
        height
    } else 0f
    Canvas(modifier.size(42.dp)) {
        val hair = if (first) Color(0xff472941) else Color(0xff242747)
        val skin = if (first) Color(0xffffb387) else Color(0xffcc7951)
        val shirt = if (first) Color(0xff008e9b) else Color(0xffde572c)
        val unit = size.minDimension / 100f
        scale(unit, unit, Offset.Zero) {
            drawCircle(if (first) Color(0xffbce9f9) else Color(0xffffd38e), 50f, Offset(50f, 50f))
            if (first) drawCircle(hair, 17f, Offset(30f, 18f))
            drawRoundRect(hair, Offset(15f, 12f), Size(70f, if (first) 73f else 52f), CornerRadius(29f))
            drawOval(shirt, Offset(22f, 71f), Size(56f, 29f))
            drawRoundRect(skin, Offset(22f, 28f), Size(56f, 54f), CornerRadius(24f))
            drawOval(hair, Offset(if (first) 14f else 39f, 16f), Size(45f, 21f))
            for (x in listOf(39f, 61f)) drawOval(hair, Offset(x - 3f, 45f), Size(6f, 10f))
            if (speaking) drawOval(hair, Offset(43f, 61f), Size(14f, mouth))
            else drawArc(hair, 15f, 150f, false, Offset(41f, 56f), Size(18f, 11f),
                style = Stroke(3f, cap = StrokeCap.Round))
        }
    }
}
