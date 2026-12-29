package com.risinghq.brisa

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.*
import kotlin.math.*

enum class Cue(val left: Int, val top: Int, val width: Int, val height: Int) {
    Welcome(67, 0, 478, 588),
    Listening(712, 0, 449, 588),
    Cheer(14, 596, 599, 594),
    Think(725, 603, 413, 614)
}

@Composable
fun Maru(cue: Cue, modifier: Modifier) {
    val sheet = ImageBitmap.imageResource(R.drawable.maru)
    val arrival = remember { Animatable(0f) }
    LaunchedEffect(cue) {
        arrival.snapTo(0f)
        arrival.animateTo(1f, tween(if (cue == Cue.Cheer) 820 else 560, easing = LinearEasing))
    }
    val idle = rememberInfiniteTransition()
    val phase by idle.animateFloat(0f, 1f, infiniteRepeatable(tween(5800, easing = LinearEasing)))
    Canvas(modifier.semantics { contentDescription = "Maru, the Inca tern" }) {
        val time = arrival.value
        val beat = 2f * PI.toFloat() * phase
        val pose = cue
        val ground = size.height * .95f
        val fraction = if (cue == Cue.Cheer) .79f else .89f
        val height = min(size.height * fraction, size.width * pose.height / pose.width)
        val width = height * pose.width / pose.height
        val lift = when (cue) {
            Cue.Cheer -> {
                val t = (time / .78f).coerceAtMost(1f)
                4f * t * (1 - t) * height * .16f
            }
            Cue.Welcome -> height * .022f * abs(sin(beat * 2))
            else -> 0f
        }
        val shadow = width * .75f - lift
        drawOval(ink.copy(alpha = .15f), Offset(center.x - shadow / 2, ground - height * .045f),
            Size(shadow, height * .08f))
        val angle = when (pose) {
            Cue.Welcome -> 3f * sin(beat * 2)
            Cue.Listening -> 2f * sin(beat) - 7f * sin(time * PI).toFloat()
            Cue.Think -> 4f * cos(beat)
            Cue.Cheer -> -10f * sin(time * 2f * PI).toFloat() * (1 - time)
        }
        rotate(angle, Offset(center.x, ground - lift)) {
            drawImage(sheet, IntOffset(pose.left, pose.top), IntSize(pose.width, pose.height),
                IntOffset((center.x - width / 2).roundToInt(), (ground - height - lift).roundToInt()),
                IntSize(width.roundToInt(), height.roundToInt()), filterQuality = FilterQuality.High)
        }
        if (cue == Cue.Cheer) {
            repeat(12) { i ->
                val direction = i * PI.toFloat() / 6
                val x = center.x + cos(direction) * height * (.24f + .34f * time)
                val y = center.y + height * (sin(direction) * .34f - time + time * time)
                val point = Offset(x, y)
                rotate(time * 360f + i * 37f, point) {
                    val color = if (i % 2 == 0) Color(0xffffbb28) else Color(0xffff6446)
                    drawRoundRect(color.copy(alpha = 1f - time), point, Size(height * .036f, height * .073f),
                        CornerRadius(height * .015f))
                }
            }
        }
    }
}
