package com.risinghq.brisa

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

@Composable
fun PracticeChoice(
    selected: Boolean, checked: Boolean, correct: Boolean,
    modifier: Modifier, choose: () -> Unit, content: @Composable () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) .97f else 1f)
    val border by animateColorAsState(when {
        checked && correct -> Color(0xff42ad87)
        checked && selected -> Color(0xffee907a)
        selected -> Color(0xff72cafa)
        else -> Color(0xffdce2e7)
    })
    val text = when {
        checked && correct -> Color(0xff00684c)
        checked && selected -> Color(0xff9b341f)
        selected -> Color(0xff086399)
        else -> ink
    }
    val shape = RoundedCornerShape(16.dp)
    Box(modifier.scale(scale).clip(shape).background(border)
        .selectable(selected, interaction, null, !checked, Role.RadioButton, choose)
        .padding(bottom = 2.dp).background(Color.White, shape)
        .background(border.copy(alpha = if (selected || checked && correct) .19f else 0f), shape)
        .border(1.5.dp, border, shape).padding(10.dp)) {
        CompositionLocalProvider(LocalContentColor provides text, content = content)
    }
}
