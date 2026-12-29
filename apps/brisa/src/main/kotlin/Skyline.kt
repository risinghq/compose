package com.risinghq.brisa

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.sin

@Composable
fun Skyline() {
    val motion = rememberInfiniteTransition()
    val phase by motion.animateFloat(0f, 6.283185f, infiniteRepeatable(tween(5400, easing = LinearEasing)))
    Canvas(Modifier.fillMaxWidth().height(144.dp)) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(listOf(Color(0xffff9a7e), Color(0xffffda93))))
        drawCircle(cream, h * .26f, Offset(w * .72f, h * .45f + sin(phase) * h * .025f))
        repeat(18) { i ->
            val top = h * (.54f + (i * 7 % 11) * .028f)
            drawRect(Color(0xffb95d64), Offset(w * i / 18, top), Size(w / 17, h - top))
            repeat(2) { row ->
                drawRect(Color(0xffffcb87), Offset(w * i / 18 + 8, top + 10 + row * 16), Size(9f, 8f))
            }
        }
        val mast = Offset(w * .26f, h * .29f)
        for (side in listOf(-1, 1)) {
            drawLine(ink, mast, Offset(mast.x + side * h * .1f, h), 4.dp.toPx())
        }
        drawCircle(ink, 7.dp.toPx(), mast)
        repeat(3) { index ->
            val radius = h * (.10f + index * .07f + sin(phase - index) * .02f)
            for (start in listOf(-38f, 142f)) {
                drawArc(ink, start, 76f, false, mast - Offset(radius, radius),
                    Size(radius * 2, radius * 2), style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
            }
        }
        repeat(2) { layer ->
            val wave = Path().apply {
                moveTo(0f, h)
                for (i in 0..100) {
                    lineTo(w * i / 100, h * (.83f + layer * .08f + sin(i * .15f + phase + layer * 3) * .04f))
                }
                lineTo(w, h)
                close()
            }
            drawPath(wave, if (layer == 0) teal else ink)
        }
    }
}
