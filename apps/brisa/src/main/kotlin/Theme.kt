package com.risinghq.brisa

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*

val ink = Color(0xff152e4e)
val teal = Color(0xff005fce)
val cream = Color(0xfffffcf5)
val quiet = Color(0xff516885)
val mist = Color(0xffedf5fc)
val lineColor = Color(0xffdbe6f0)

private val rounded = FontFamily(
    Font(R.font.body, FontWeight.Normal),
    Font(R.font.display, FontWeight.Bold)
)

private fun type(size: Int, bold: Boolean = false) = TextStyle(
    fontFamily = rounded, fontSize = size.sp, lineHeight = (size * 1.23f).sp,
    fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
)

val brisaType = Typography(
    displaySmall = type(36, true), headlineLarge = type(31, true),
    headlineMedium = type(27, true), headlineSmall = type(24, true),
    titleLarge = type(21, true), titleMedium = type(18, true), titleSmall = type(15, true),
    bodyLarge = type(17), bodyMedium = type(15), bodySmall = type(13),
    labelLarge = type(16, true), labelMedium = type(13, true), labelSmall = type(12, true)
)

@Composable
fun Action(label: String, enabled: Boolean = true, face: Color = teal,
           edge: Color = Color(0xff004698), onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val lift by animateDpAsState(if (pressed || !enabled) 0.dp else 4.dp, tween(85))
    val shape = RoundedCornerShape(18.dp)
    Box(Modifier.fillMaxWidth().background(if (enabled) edge else mist, shape)
        .clickable(interactionSource = interaction, indication = null, enabled = enabled,
            role = Role.Button, onClick = onClick)) {
        Box(Modifier.fillMaxWidth().padding(top = 4.dp - lift, bottom = lift)
            .background(if (enabled) face else mist, shape).heightIn(min = 56.dp).padding(12.dp),
            contentAlignment = Alignment.Center) {
            Text(label, style = brisaType.titleMedium, textAlign = TextAlign.Center,
                color = if (enabled) Color.White else quiet)
        }
    }
}
