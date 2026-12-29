package com.risinghq.brisa

import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

@Composable
fun Navigation(tab: Int, choose: (Int) -> Unit) {
    HorizontalDivider(color = lineColor)
    Row(Modifier.fillMaxWidth().background(Color.White).navigationBarsPadding().padding(vertical = 6.dp)) {
        listOf("Journey", "Review", "Profile").forEachIndexed { index, title ->
            val active = tab == index
            val color = if (active) teal else quiet
            val interaction = remember { MutableInteractionSource() }
            val pressed by interaction.collectIsPressedAsState()
            Column(Modifier.weight(1f).selectable(active, interactionSource = interaction,
                indication = null, role = Role.Tab, onClick = { choose(index) }),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.background(if (active) mist else Color.Transparent, RoundedCornerShape(16.dp))
                    .padding(horizontal = 18.dp, vertical = 4.dp)) {
                    Canvas(Modifier.size(24.dp).graphicsLayer {
                        scaleX = if (pressed) .88f else 1f
                        scaleY = scaleX
                    }) {
                        val stroke = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        val w = size.width
                        when (index) {
                            0 -> {
                                drawCircle(color, w * .42f, style = stroke)
                                rotate(36f) {
                                    drawPath(Path().apply {
                                        moveTo(w*.5f, w*.17f)
                                        lineTo(w*.65f, w*.5f)
                                        lineTo(w*.5f, w*.83f)
                                        lineTo(w*.35f, w*.5f)
                                        close()
                                    }, color)
                                }
                            }
                            1 -> {
                                drawArc(color, -50f, 298f, false, Offset(w*.12f,w*.12f), Size(w*.76f,w*.76f), style = stroke)
                                drawLine(color, Offset(w*.29f,w*.34f), Offset(w*.4f,w*.12f), stroke.width, StrokeCap.Round)
                                drawLine(color, Offset(w*.4f,w*.12f), Offset(w*.17f,w*.06f), stroke.width, StrokeCap.Round)
                            }
                            else -> {
                                drawCircle(color, w*.18f, Offset(w*.5f,w*.28f), style = stroke)
                                drawArc(color, 180f, 180f, false, Offset(w*.13f,w*.57f), Size(w*.74f,w*.66f), style = stroke)
                            }
                        }
                    }
                }
                Text(title, style = brisaType.labelMedium, color = color)
            }
        }
    }
}
