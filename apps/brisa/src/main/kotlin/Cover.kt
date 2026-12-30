package com.risinghq.brisa

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import kotlin.math.max

@Composable
fun Cover(story: Story, modifier: Modifier) {
    val scene = rememberInfiniteTransition(label = "Story artwork")
    val drift by scene.animateFloat(-1f, 1f, infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing),
        RepeatMode.Reverse), label = "Drift")
    Canvas(modifier.clipToBounds()) {
        val scale = max(size.width / 800, size.height / 400)
        translate(center.x, center.y) {
            scale(scale, scale, Offset.Zero) {
                translate(-400f, -200f) {
                    val art = mysteries.indexOfFirst { it.id == story.id }.coerceAtLeast(0)
                    val sky = listOf(0xff87cfc5, 0xffef9573, 0xff273757, 0xffb4abdc)
                    drawRect(Color(sky[art]), Offset.Zero, Size(800f,400f))
                    drawCircle(if (art == 2) paper else Color(0xffffda80), 122f, Offset(496f,158f))
                    for (i in 0..11) {
                        val x = (i * 173 % 800).toFloat()
                        val y = (i * 83 % 220).toFloat()
                        drawLine(paper, Offset(x-5,y), Offset(x+5,y), 2f)
                        drawLine(paper, Offset(x,y-5), Offset(x,y+5), 2f)
                    }
                    polygon(Color(0xff478b89), 0,270,140,175,330,300,610,190,800,265,800,400,0,400)
                    polygon(forest, 0,280,190,329,440,262,580,305,800,215,800,400,0,400)
                    when (art) {
                        0 -> translate(drift * 12f, -drift * 10f) { flight() }
                        1 -> rotate(-12f + drift * 5f, Offset(400f,200f)) {
                            drawRect(paper, Offset(255f,100f), Size(290f,200f))
                            polygon(Color(0xffffcc87),255,300,400,170,545,300)
                            polygon(Color(0xffffe6bb),255,100,400,241,545,100)
                            drawCircle(Color(0xffbd4931),32f,Offset(400f,216f))
                            drawCircle(paper,19f,Offset(400f,216f),style=Stroke(3f))
                        }
                        2 -> {
                            for (x in listOf(262f,376f,580f)) {
                                val y = if (x==376f) 80f else 175f
                                drawLine(forest, Offset(x,370f), Offset(x,y),14f)
                                drawLine(forest, Offset(x,y),Offset(x+62,y),14f)
                                drawCircle(Color(0xffff9a33).copy(alpha=.32f + drift * .09f),70f + drift * 9f,Offset(x+62,y+15))
                                drawCircle(Color(0xffffcc52),25f,Offset(x+62,y+15))
                            }
                        }
                        else -> rotate(-24f + drift * 5f, Offset(400f,200f)) {
                            drawRoundRect(paper, Offset(238f,132f), Size(312f,146f),CornerRadius(73f))
                            drawRoundRect(Color(0xffd15b36), Offset(238f,132f), Size(187f,146f),CornerRadius(73f))
                            drawOval(forest,Offset(358f,135f),Size(83f,140f))
                            drawCircle(lime,24f,Offset(312f,205f))
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.flight() {
    rotate(-15f, Offset(400f,200f)) {
        drawLine(paper, Offset(0f,181f),Offset(325f,181f),6f)
        drawLine(paper, Offset(0f,211f),Offset(325f,211f),3f)
        polygon(forest,344,176,272,64,340,64,474,179)
        polygon(forest,235,216,185,117,222,117,281,172,495,166,605,204,508,225)
        polygon(paper,242,191,495,166,605,204,273,206)
        polygon(Color(0xffde5935),286,202,475,197,320,320,253,320,360,224)
        drawOval(forest,Offset(419f,142f),Size(89f,35f))
        drawOval(paper,Offset(444f,147f),Size(37f,8f))
        drawCircle(Color(0xffde5935),14f,Offset(224f,151f))
    }
}

private fun DrawScope.polygon(color: Color, vararg points: Int) {
    val outline = Path()
    outline.moveTo(points[0].toFloat(), points[1].toFloat())
    for (i in 2 until points.size step 2) outline.lineTo(points[i].toFloat(), points[i+1].toFloat())
    outline.close()
    drawPath(outline, color)
}
