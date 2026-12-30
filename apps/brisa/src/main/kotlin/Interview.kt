package com.risinghq.brisa

import android.media.MediaPlayer
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import kotlinx.coroutines.delay

private val excerpts = listOf(
    0 to "¿Se había hecho en algún disco eso?",
    2350 to "¿En qué disco se había hecho?",
    4350 to "Lo hiciste en el primer disco…",
    6200 to "¿En tu primer disco hicimos eso?",
    7540 to "Grabamos la base…",
    9200 to "[Several voices overlap]",
    11680 to "¿Qué te pasa?",
    12940 to "Yo grabé en vivo, querido."
)

@Composable
fun Interview(close: () -> Unit) {
    val context = LocalContext.current
    val player = remember(context) { MediaPlayer.create(context, R.raw.pez) }
    var position by rememberSaveable { mutableIntStateOf(0) }
    var playing by remember { mutableStateOf(false) }
    var captions by rememberSaveable { mutableStateOf(false) }
    var slow by rememberSaveable { mutableStateOf(false) }
    val duration = player?.duration ?: 14500

    fun play(start: Int) {
        if (player == null) return
        position = if (start >= duration) 0 else start
        player.seekTo(position)
        player.playbackParams = player.playbackParams.setSpeed(if (slow) .8f else 1f)
        player.start()
        playing = true
    }

    DisposableEffect(player) {
        player?.setOnCompletionListener {
            playing = false
            position = duration
        }
        if (position == 0) play(0)
        onDispose { player?.release() }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        player?.pause()
        playing = false
    }
    LaunchedEffect(playing) {
        while (playing && player != null) {
            position = player.currentPosition
            delay(50)
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Text("RADIO MAR   /   ARGENTINA", style = brisaType.labelMedium, color = teal)
            TextButton(onClick = close) { Text("Close") }
        }
        Text("Pez in the studio", style = brisaType.headlineLarge)
        Text("The interviewer thinks recording each instrument separately is a first for the band. Listen for the pushback.")
        Surface(color = Color(0xff082643), contentColor = Color.White, shape = MaterialTheme.shapes.extraLarge) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Pez   •   2011      ${position / 1000} s / 14 s", style = brisaType.labelMedium)
                Waveform(position.toFloat() / duration)
                if (captions || player == null) {
                    AnimatedContent(excerpts.last { position >= it.first }.second) {
                        Text(it, style = brisaType.titleMedium)
                    }
                }
                if (player == null) Text("Audio unavailable")
                else Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Button(onClick = {
                        if (playing) {
                            player.pause()
                            playing = false
                        } else play(position)
                    }) { Text(if (playing) "Pause" else if (position >= duration) "Replay" else "Play") }
                    TextButton(onClick = {
                        slow = !slow
                        if (playing) play(position)
                    }) { Text(if (slow) "0.8×" else "1×", color = Color.White) }
                    TextButton(onClick = { captions = !captions }) {
                        Text(if (captions) "CC on" else "CC off", color = Color.White)
                    }
                }
            }
        }
        InterviewQuestion(::play)
        InterviewCredit()
    }
}

@Composable
private fun InterviewQuestion(replay: (Int) -> Unit) {
    var round by rememberSaveable { mutableIntStateOf(0) }
    var choice by rememberSaveable(round) { mutableIntStateOf(-1) }
    val first = round == 0
    val correct = if (first) 1 else 0
    val cue = if (first) 2250 else 11500
    val answers = if (first) listOf("Which instrument to record first", "Whether they’ve recorded this way before",
        "Where to play their next concert") else listOf("He’s pushing back on a bandmate’s story",
        "He’s asking if someone feels ill", "He’s introducing the next song")

    Text(if (first) "What do they disagree about?" else "Why does he say “¿Qué te pasa?”",
        style = brisaType.titleLarge)
    answers.forEachIndexed { index, answer ->
        PracticeChoice(index == choice, choice == correct, index == correct, Modifier.fillMaxWidth(), {
            choice = index
        }) { Text(answer, Modifier.padding(4.dp)) }
    }
    if (choice == correct) {
        Text(if (first) "Exactly. He goes from asking whether it happened to asking which album it happened on."
            else "He’s challenging the other speaker. Listen to the emphasis on yo as he insists he recorded live.")
        Text(if (first) "Se había hecho means “it had been done”. The interviewer is asking about an earlier session."
            else "Try it aloud. Say “¿Qué te pasa?” once with concern and once in disbelief. What changes?", color = quiet)
        if (first) Action("Catch the tone   ·   2 of 2") {
            round = 1
            replay(11500)
        }
    } else if (choice >= 0) {
        Text(if (first) "Listen for algún disco, then qué disco. What changed between the questions?"
            else "Listen to the words just after the question. What is he insisting on?", color = quiet)
    }
    TextButton(onClick = { replay(cue) }) { Text(if (first) "Replay the follow-up" else "Replay the last 3 seconds") }
}

@Composable
private fun InterviewCredit() {
    val uri = LocalUriHandler.current
    Text("Pez Entrevista Inédita (2011) · Lean Falcón. Audio excerpt, trimmed and normalized. Captions abridged.",
        style = brisaType.bodySmall, color = quiet)
    Row {
        TextButton(onClick = { uri.openUri("https://www.youtube.com/watch?v=36o-FcV55q0&t=18s") }) { Text("Original interview") }
        TextButton(onClick = { uri.openUri("https://creativecommons.org/licenses/by/3.0/") }) { Text("CC BY 3.0") }
    }
}

// Mean absolute sample amplitudes across equal intervals of the Pez excerpt.
private val levels = intArrayOf(35,46,46,45,41,42,40,33,20,34,39,49,27,22,14,26,48,35,
    50,45,34,41,18,28,29,38,24,7,9,9,10,19,31,20,48,55,18,35,40,33,47,29,63,23,33,31,50,56,53,34,8,4)

@Composable
private fun Waveform(progress: Float) {
    Canvas(Modifier.fillMaxWidth().height(62.dp)) {
        val width = size.width / levels.size
        levels.forEachIndexed { index, level ->
            val x = width * (index + .5f)
            val height = size.height * level / 140f
            drawLine(if (x <= progress * size.width) Color(0xff63e7d9) else Color(0xff7394b2),
                Offset(x, center.y - height), Offset(x, center.y + height), width * .57f, StrokeCap.Round)
        }
    }
}
