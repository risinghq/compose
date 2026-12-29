package com.risinghq.brisa

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun Introduction(scene: Scene, begin: () -> Unit) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)) {
            Text(scene.title, style = brisaType.headlineLarge, textAlign = TextAlign.Center)
            Text(scene.goal, color = quiet, textAlign = TextAlign.Center)
            Maru(Cue.Welcome, Modifier.fillMaxWidth().height(196.dp))
            Surface(color = mist, shape = MaterialTheme.shapes.extraLarge) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Maru’s tip", color = teal, style = brisaType.titleMedium)
                    Text(scene.hint, color = ink)
                }
            }
        }
        Action("Start with pictures", onClick = begin)
    }
}
