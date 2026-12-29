package com.risinghq.brisa

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlin.math.*

enum class Cue { Welcome, Listening, Cheer, Think }

private val fur = Color(0xff366581)
private val cheek = Color(0xff98cdd2)
private val coral = Color(0xffff7057)
private val gold = Color(0xffffcb62)

@Composable
fun Maru(cue: Cue, modifier: Modifier) {
    val clock = rememberInfiniteTransition()
    val cycle by clock.animateFloat(0f, 1f, infiniteRepeatable(tween(4800, easing = LinearEasing)))
    val entrance = remember { Animatable(0f) }
    LaunchedEffect(cue) {
        entrance.snapTo(0f)
        entrance.animateTo(1f, spring(dampingRatio = .53f, stiffness = 155f))
    }
    Canvas(modifier.semantics { contentDescription = "Maru, the sea lion radio host" }) {
        val unit = min(size.width, size.height) / 200f
        val breath = sin(cycle * 4f * PI).toFloat()
        val blink = min(1f, abs(cycle - .68f) * 44f)
        val arrival = entrance.value
        val leap = if (cue == Cue.Cheer) sin(arrival.coerceIn(0f, 1f) * PI).toFloat() * 30 else 0f
        translate(center.x - 100 * unit, center.y - 100 * unit) {
            scale(unit, unit, Offset.Zero) {
                drawOval(ink.copy(alpha = .18f), Offset(22f, 174f), Size(155f, 18f))
                translate(0f, (1 - arrival) * 38f - leap) {
                    drawOval(ink, Offset(48f, 102f), Size(108f, 82f))
                    drawOval(fur, Offset(52f, 104f), Size(100f, 76f))
                    drawOval(cheek, Offset(75f, 118f), Size(60f, 60f))
                    val wave = when (cue) {
                        Cue.Welcome -> 114f + 18f * breath
                        Cue.Cheer -> 145f
                        else -> 15f
                    }
                    rotate(wave * arrival, Offset(64f, 130f)) {
                        drawOval(ink, Offset(42f, 123f), Size(32f, 62f))
                        drawOval(fur, Offset(46f, 125f), Size(24f, 55f))
                    }
                    rotate(-32f, Offset(135f, 135f)) {
                        drawOval(ink, Offset(126f, 124f), Size(29f, 55f))
                    }
                    translate(0f, breath * 2.4f) {
                        val tilt = if (cue == Cue.Think) -14f else breath * 3f
                        rotate(tilt + 16f * (1 - arrival), Offset(100f, 109f)) {
                            face(blink, cue)
                        }
                    }
                }
                microphone()
                if (cue == Cue.Cheer) {
                    repeat(8) { i ->
                        val angle = i * .78f
                        val radius = 64f + 29f * arrival
                        val point = Offset(100f + cos(angle) * radius, 95f + sin(angle) * radius)
                        rotate(45f + arrival * 90f, point) {
                            drawRect(if (i % 2 == 0) gold else coral, point, Size(6f, 10f))
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.face(blink: Float, cue: Cue) {
    drawArc(ink, 180f, 180f, false, Offset(39f, 15f), Size(122f, 135f), style = Stroke(12f))
    drawArc(gold, 184f, 172f, false, Offset(39f, 15f), Size(122f, 135f), style = Stroke(5f))
    drawOval(ink, Offset(40f, 25f), Size(120f, 114f))
    drawOval(fur, Offset(44f, 29f), Size(112f, 106f))
    for (side in listOf(-1, 1)) {
        val ear = Offset(100f + 57f * side, 85f)
        drawRoundRect(ink, ear - Offset(13f, 23f), Size(26f, 46f), CornerRadius(10f))
        drawRoundRect(coral, ear - Offset(9f, 19f), Size(18f, 38f), CornerRadius(7f))
        drawLine(gold, ear - Offset(1f, 8f), ear + Offset(1f, 8f), 5f, StrokeCap.Round)
        val eye = Offset(100f + 22f * side, 75f)
        if (cue == Cue.Cheer) {
            drawArc(ink, 180f, 180f, false, eye - Offset(9f, 4f), Size(18f, 15f), style = Stroke(5f, cap = StrokeCap.Round))
        } else {
            scale(1f, max(.09f, blink), eye) {
                drawCircle(cream, 12f, eye)
                drawCircle(ink, 8.5f, eye + Offset(1f, 1f))
                drawCircle(Color.White, 3f, eye + Offset(4f, -3f))
            }
        }
        drawCircle(cheek, 18f, Offset(100f + 12f * side, 103f))
        for (row in 0..2) {
            drawLine(cream, Offset(100f + 23f * side, 99f + row * 5f),
                Offset(100f + 48f * side, 93f + row * 10f), 2f, StrokeCap.Round)
        }
    }
    drawOval(ink, Offset(89f, 89f), Size(22f, 14f))
    drawOval(Color.White, Offset(94f, 92f), Size(7f, 3f))
    drawLine(ink, Offset(100f, 100f), Offset(100f, 109f), 3f)
    drawArc(ink, 10f, 160f, false, Offset(90f, 102f), Size(20f, 13f),
        style = Stroke(3f, cap = StrokeCap.Round))
}

private fun DrawScope.microphone() {
    drawLine(ink, Offset(163f, 143f), Offset(163f, 182f), 6f)
    drawLine(ink, Offset(148f, 182f), Offset(179f, 182f), 7f, StrokeCap.Round)
    drawRoundRect(ink, Offset(147f, 112f), Size(32f, 48f), CornerRadius(16f))
    drawRoundRect(gold, Offset(151f, 116f), Size(24f, 40f), CornerRadius(12f))
    repeat(4) { row ->
        drawLine(ink, Offset(152f, 126f + row * 6f), Offset(163f, 126f + row * 6f), 3f)
    }
}
