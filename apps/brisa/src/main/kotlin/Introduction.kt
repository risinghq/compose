package com.risinghq.brisa

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.saveable.rememberSaveable

@Composable
fun Introduction(scene: Scene, speaker: LessonAudio?, begin: (Boolean) -> Unit) {
    var explaining by rememberSaveable { mutableStateOf(false) }
    val pilot = scene === spanish.scenes.first()
    val scroll = rememberScrollState()
    LaunchedEffect(explaining) { scroll.scrollTo(0) }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Column(Modifier.weight(1f).verticalScroll(scroll),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(if (explaining) "Listen for intent" else scene.title, style = brisaType.headlineLarge)
                    Text(if (pilot) "What do Inés and Leo agree to do next?" else scene.goal, color = quiet)
                }
                Maru(if (explaining) Cue.Think else Cue.Welcome, Modifier.size(86.dp))
            }
            if (explaining) {
                if (pilot) {
                    Text("An invitation in disguise", style = brisaType.titleLarge)
                    Text("Inés offers to help. Leo says “Claro, vamos al mercado.” He accepts her offer and suggests going together.")
                    Text("Vamos or voy?", style = brisaType.titleLarge)
                    Text("Voy al mercado tells you my plan. Vamos al mercado can describe our plan or invite you along. The offer just before it gives you the clue.")
                    Text("Take the mic", style = brisaType.titleLarge)
                    Text("You’re producing the show. Accept the offer, suggest a different place and explain what you could record there.")
                } else {
                    Surface(color = mist, shape = MaterialTheme.shapes.large) {
                        Text(scene.hint, Modifier.padding(16.dp), style = brisaType.titleMedium)
                    }
                    Text("Notice the pattern", style = brisaType.titleLarge)
                    scene.lines.take(2).forEach { line ->
                        Text(line.display, style = brisaType.titleMedium)
                        Text(line.english, color = quiet)
                    }
                    Text("Try the exchange aloud. Switch roles and answer without looking at the translation.")
                }
                TextButton(onClick = { explaining = false }) { Text("Replay conversation") }
            } else {
                Conversation(scene.lines, speaker, autoPlay = true)
                if (pilot) ListeningQuestion()
            }
        }
        if (explaining) {
            TextButton(onClick = { begin(true) }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("Warm up with pictures")
            }
            Action("Practice the conversation") { begin(false) }
        } else {
            Action("Unpack the conversation") { speaker?.stop(); explaining = true }
        }
    }
}
