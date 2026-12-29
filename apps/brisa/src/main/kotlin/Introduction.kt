package com.risinghq.brisa

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun Introduction(scene: Scene, begin: () -> Unit) {
    val arrival = remember { Animatable(0f) }
    LaunchedEffect(scene) {
        arrival.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
    }
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text("RADIO MAR   /   FIELD NOTES", style = MaterialTheme.typography.labelLarge, color = teal)
        Text(scene.title, style = MaterialTheme.typography.headlineLarge)
        Maru(Cue.Welcome, Modifier.fillMaxWidth().height(214.dp).offset {
            androidx.compose.ui.unit.IntOffset(((1f - arrival.value) * 130.dp.toPx()).toInt(), 0)
        })
        AnimatedVisibility(arrival.value > .65f, enter = fadeIn() + slideInVertically { it / 4 }) {
            Surface(color = ink, contentColor = cream, shape = MaterialTheme.shapes.extraLarge) {
                Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("I’m Maru, your producer.", style = MaterialTheme.typography.titleMedium)
                    Text(scene.goal + ".")
                    Text(scene.hint)
                }
            }
        }
        Text("Read  •  Listen  •  Build  •  Write", textAlign = TextAlign.Center)
        Action("Go on air", onClick = begin)
    }
}
