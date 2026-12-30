package com.risinghq.brisa

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.risinghq.brisa.illustrations.SpeakerPortrait

@Composable
fun Conversation(lines: List<Line>, speaker: LessonAudio?, autoPlay: Boolean = false) {
    var cursor by rememberSaveable { mutableIntStateOf(0) }
    var playing by remember { mutableStateOf(false) }
    var captions by rememberSaveable { mutableStateOf(false) }
    var translated by rememberSaveable(cursor) { mutableStateOf(false) }
    var started by rememberSaveable { mutableStateOf(false) }

    fun play(from: Int) {
        started = true
        speaker?.playAll(lines, from) { index ->
            playing = index >= 0
            if (playing) cursor = index
        }
    }

    LaunchedEffect(speaker) {
        if (speaker != null && autoPlay && !started) play(0)
    }

    Surface(color = mist, shape = MaterialTheme.shapes.extraLarge) {
        Column(Modifier.fillMaxWidth().padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically) {
                Presenter(true, cursor % 2 == 0, playing)
                Text("${cursor + 1} / ${lines.size}", style = brisaType.labelLarge, color = quiet)
                Presenter(false, cursor % 2 == 1, playing)
            }
            if (speaker != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(enabled = cursor > 0, onClick = { play(cursor - 1) }) { Text("Back") }
                    Button(onClick = {
                        if (playing) speaker.stop()
                        else play(if (cursor == lines.lastIndex) 0 else cursor)
                    }) { Text(if (playing) "Pause" else if (cursor == lines.lastIndex) "Replay" else "Play") }
                    TextButton(enabled = cursor < lines.lastIndex, onClick = { play(cursor + 1) }) { Text("Next") }
                }
                TextButton(onClick = { captions = !captions }) {
                    Text(if (captions) "Turn off captions" else "Show captions")
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(enabled = cursor > 0, onClick = { started = true; cursor-- }) { Text("Back") }
                    Text("Read along", color = quiet)
                    TextButton(enabled = cursor < lines.lastIndex, onClick = { started = true; cursor++ }) { Text("Next") }
                }
            }
            AnimatedVisibility(captions || speaker == null) {
                AnimatedContent(cursor, transitionSpec = {
                    (fadeIn() + slideInHorizontally { if (targetState % 2 == 0) -it / 3 else it / 3 }) togetherWith fadeOut()
                }) { index ->
                    Surface(onClick = { translated = !translated }, color = Color.White,
                        shape = MaterialTheme.shapes.large) {
                        Column(Modifier.fillMaxWidth().padding(14.dp)) {
                            Text(lines[index].display, style = brisaType.titleMedium)
                            Text(if (translated && index == cursor) lines[index].english else "Tap for meaning", color = quiet)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Presenter(first: Boolean, current: Boolean, playing: Boolean) {
    val scale by animateFloatAsState(if (current) 1f else .74f, spring(stiffness = 190f))
    val color by animateColorAsState(if (current) Color(0xff83d5ff) else Color.Transparent)
    Box(Modifier.size(94.dp).scale(scale).background(color, CircleShape), contentAlignment = Alignment.Center) {
        SpeakerPortrait(first, current && playing, Modifier.size(82.dp))
    }
}

@Composable
fun ListeningQuestion() {
    var choice by rememberSaveable { mutableIntStateOf(-1) }
    val options = listOf("Finish the show in the studio", "Go to the market together", "Record separate interviews")
    options.forEachIndexed { index, option ->
        PracticeChoice(choice == index, choice == 1, index == 1, Modifier.fillMaxWidth(), { choice = index }) {
            Text(option, Modifier.padding(4.dp))
        }
    }
    if (choice >= 0) {
        Text(if (choice == 1) "Exactly. Leo includes Inés in the plan." else
            "Listen again to Leo’s last line. Is he speaking just for himself?", color = quiet)
    }
}
