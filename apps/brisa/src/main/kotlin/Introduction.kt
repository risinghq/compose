package com.risinghq.brisa

import com.risinghq.brisa.illustrations.SpeakerPortrait
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.saveable.rememberSaveable

@Composable
fun Introduction(scene: Scene, speaker: LessonAudio?, begin: (Boolean) -> Unit) {
    var explaining by rememberSaveable { mutableStateOf(false) }
    val scroll = rememberScrollState()
    LaunchedEffect(explaining) { scroll.scrollTo(0) }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Column(Modifier.weight(1f).verticalScroll(scroll),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(if (explaining) "How it works" else scene.title, style = brisaType.headlineLarge)
                    Text(scene.goal, color = quiet)
                }
                Maru(if (explaining) Cue.Think else Cue.Welcome, Modifier.size(86.dp))
            }
            if (explaining) {
                Surface(color = mist, shape = MaterialTheme.shapes.large) {
                    Text(scene.hint, Modifier.padding(16.dp), style = brisaType.titleMedium)
                }
                if (scene === spanish.scenes.first()) {
                    Text("Soy Inés  ·  I’m Inés", style = brisaType.titleLarge)
                    Text("Soy already tells us who is speaking. Yo soy Inés works too. Use yo to emphasize “I”.")
                    Text("¿Trabajas…?  ·  Do you work…?", style = brisaType.titleLarge)
                    Text("Listen for the ending. Trabajas and necesitas ask about you here. Grabo describes what I do.")
                    Text("Vamos al mercado", style = brisaType.titleLarge)
                    Text("Vamos invites someone along. Al combines a and el, so al mercado means “to the market”.")
                    Text("Your turn", style = brisaType.titleLarge)
                    Text("Say hello and introduce yourself with your own name. Then ask if I work at the radio station.")
                } else {
                    Text("Notice the pattern", style = brisaType.titleLarge)
                    scene.lines.take(2).forEach { line ->
                        Text(line.display, style = brisaType.titleMedium)
                        Text(line.english, color = quiet)
                    }
                    Text("Try the exchange aloud. Switch roles and answer without looking at the translation.")
                }
                TextButton(onClick = { explaining = false }) { Text("Replay conversation") }
            } else {
                Conversation(scene.lines, speaker)
            }
        }
        if (explaining) {
            TextButton(onClick = { begin(true) }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("Warm up with pictures")
            }
            Action("Practice the conversation") { begin(false) }
        } else {
            Action("Explore the language") { speaker?.stop(); explaining = true }
        }
    }
}

@Composable
fun Conversation(lines: List<Line>, speaker: LessonAudio?) {
    var active by remember { mutableIntStateOf(-1) }
    if (speaker != null) {
        OutlinedButton(onClick = {
            if (active >= 0) {
                speaker.stop()
                active = -1
            } else {
                speaker.playAll(lines) { active = it }
            }
        }) { Text(if (active >= 0) "Stop" else "Play conversation") }
    }
    lines.forEachIndexed { index, line ->
        var translated by rememberSaveable { mutableStateOf(false) }
        val left = index % 2 == 0
        Surface(onClick = { translated = !translated },
            modifier = Modifier.fillMaxWidth().padding(start = if (left) 0.dp else 28.dp, end = if (left) 28.dp else 0.dp),
            shape = MaterialTheme.shapes.large,
            color = if (active == index) Color(0xffc6e9ff)
                else if (left) mist else Color(0xfffff2d6)) {
            Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                SpeakerPortrait(left, active == index)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(line.display, style = brisaType.titleMedium)
                    Text(if (translated) line.english else "Tap for meaning", color = quiet, style = brisaType.bodyMedium)
                }
                if (speaker != null) TextButton(onClick = {
                    active = -1
                    speaker.playLine(line.target)
                }) { Text("Play") }
            }
        }
    }
}
