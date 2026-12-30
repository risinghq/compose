package com.risinghq.brisa

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import kotlin.math.*

enum class Mood { Ready, Playing, Celebrate, Encourage, Rest }

@Composable
fun Radio(mood: Mood, modifier: Modifier) {
    val cycle = rememberInfiniteTransition(label = "Radio")
    val phase by cycle.animateFloat(0f, 1f, infiniteRepeatable(tween(3200, easing = LinearEasing)), label = "Breath")
    val lift by animateFloatAsState(if (mood == Mood.Celebrate) 1f else 0f,
        spring(dampingRatio = .38f, stiffness = 290f), label = "Cheer")

    Canvas(modifier) {
        val angle = phase * 2f * PI.toFloat()
        val beat = if (mood == Mood.Rest) 0f else sin(angle)
        val scale = size.minDimension / 120f

        translate(center.x, center.y) {
            scale(scale, scale, Offset.Zero) {
                translate(-60f, -60f) {
                    drawOval(Color(0x33201848), Offset(25f, 107f), Size(74f, 9f))
                    translate(0f, beat * 3f - lift * 9f) {
                        rotate(beat * 3f - lift * 9f, Offset(60f, 65f)) {
                            cabinet()
                            expression(mood, phase in 0.72f..0.755f, angle)
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.cabinet() {
    val orange = Color(0xffff854b)
    val gold = Color(0xffffd15c)
    drawLine(forest, Offset(66f, 35f), Offset(86f, 10f), 5f)
    drawCircle(Color(0xffff658e), 7f, Offset(86f, 10f))
    drawRoundRect(forest, Offset(22f, 91f), Size(21f, 17f), CornerRadius(8f))
    drawRoundRect(forest, Offset(77f, 91f), Size(21f, 17f), CornerRadius(8f))

    drawRoundRect(Color(0xffd44c47), Offset(9f, 30f), Size(102f, 70f), CornerRadius(23f))
    drawRoundRect(orange, Offset(9f, 24f), Size(102f, 69f), CornerRadius(23f))
    drawRoundRect(gold, Offset(9f, 24f), Size(102f, 62f), CornerRadius(23f))
    drawRoundRect(forest, Offset(18f, 33f), Size(84f, 47f), CornerRadius(17f))

    for (x in listOf(3f, 101f)) {
        drawRoundRect(Color(0xff6743dc), Offset(x, 45f), Size(16f, 32f), CornerRadius(8f))
        drawRoundRect(Color(0xffad90ff), Offset(x, 45f), Size(16f, 24f), CornerRadius(8f))
    }
}

private fun DrawScope.expression(mood: Mood, blinking: Boolean, angle: Float) {
    for (x in listOf(40f, 80f)) {
        when {
            mood == Mood.Celebrate -> drawArc(lime, 190f, 160f, false,
                Offset(x - 7f, 46f), Size(14f, 14f), style = Stroke(4f, cap = StrokeCap.Round))
            blinking || mood == Mood.Rest -> drawLine(lime, Offset(x - 5f, 54f), Offset(x + 5f, 54f), 3f, StrokeCap.Round)
            else -> drawRoundRect(lime, Offset(x - 4f, 45f), Size(8f, 15f), CornerRadius(4f))
        }
        drawOval(Color(0xffff8396), Offset(x - 6f, 63f), Size(12f, 5f))
    }

    if (mood == Mood.Playing) {
        for (i in -2..2) {
            val height = 5f + sin(angle * 8 + i) * 3f
            drawLine(lime, Offset(60f + 4 * i, 62f - height), Offset(60f + 4 * i, 62f + height), 2f, StrokeCap.Round)
        }
    } else {
        drawArc(lime, 10f, 160f, mood == Mood.Celebrate, Offset(51f, 53f),
            Size(18f, if (mood == Mood.Encourage) 10f else 16f), style = Stroke(3f, cap = StrokeCap.Round))
    }
}
