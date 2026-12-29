package com.risinghq.brisa

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.unit.dp

@Composable
fun AnswerBar(
    enabled: Boolean,
    checked: Boolean,
    correct: Boolean,
    solution: String,
    detail: String,
    praise: String,
    check: () -> Unit,
    advance: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    AnimatedVisibility(checked, enter = expandVertically() + fadeIn()) {
        Surface(color = if (correct) Color(0xffccf6e8) else Color(0xffffe6da), shape = MaterialTheme.shapes.large) {
            Column(Modifier.fillMaxWidth().padding(14.dp)) {
                Text(if (correct) praise else "The answer is", style = brisaType.titleMedium)
                Text(solution, style = brisaType.labelLarge)
                if (detail.isNotEmpty()) Text(detail, style = brisaType.bodyMedium)
            }
        }
    }
    Action(if (!checked) "Check" else if (correct) "Continue" else "Try again", enabled) {
        if (!checked) {
            haptic.performHapticFeedback(if (correct) HapticFeedbackType.Confirm else HapticFeedbackType.Reject)
            check()
        } else advance()
    }
}
