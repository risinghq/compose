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

@Composable
fun Interview(recording: Recording, complete: () -> Unit, next: (() -> Unit)?, close: () -> Unit) {
    val context = LocalContext.current
    val player = remember(context) { MediaPlayer.create(context, recording.audio) }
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
        Text(recording.title, style = brisaType.headlineLarge)
        Text(recording.introduction)
        Surface(color = Color(0xff082643), contentColor = Color.White, shape = MaterialTheme.shapes.extraLarge) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Pez   •   2011      ${position / 1000} s / ${duration / 1000} s", style = brisaType.labelMedium)
                Waveform(recording.amplitudes, position.toFloat() / duration)
                if (captions || player == null) {
                    AnimatedContent(recording.captionAt(position)) {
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
        InterviewQuestion(recording.prompts, ::play, complete, next, close)
        InterviewCredit(recording.sourceSecond)
    }
}

@Composable
private fun InterviewQuestion(prompts: List<ListeningPrompt>, replay: (Int) -> Unit,
    complete: () -> Unit, next: (() -> Unit)?, close: () -> Unit) {
    var round by rememberSaveable { mutableIntStateOf(0) }
    var choice by rememberSaveable(round) { mutableIntStateOf(-1) }
    val prompt = prompts[round]
    val solved = choice == prompt.correct

    Text(prompt.question, style = brisaType.titleLarge)
    prompt.answers.forEachIndexed { index, answer ->
        PracticeChoice(index == choice, solved, index == prompt.correct, Modifier.fillMaxWidth(), {
            choice = index
            if (index == prompt.correct && round == prompts.lastIndex) complete()
        }) { Text(answer, Modifier.padding(4.dp)) }
    }
    if (solved) {
        Text(prompt.explanation)
        if (round < prompts.lastIndex) Action("Listen again   ·   2 of 2") {
            round++
            replay(prompts[round].cue)
        } else if (next != null) Action("Next clip", onClick = next)
        else Action("Back to Radio Mar", onClick = close)
    } else if (choice >= 0) {
        Text(prompt.hint, color = quiet)
    }
    TextButton(onClick = { replay(prompt.cue) }) { Text("Replay the clue") }
}

@Composable
private fun InterviewCredit(second: Int) {
    val uri = LocalUriHandler.current
    Text("Pez Entrevista Inédita (2011) · Lean Falcón. Audio excerpt, trimmed and normalized. Captions abridged.",
        style = brisaType.bodySmall, color = quiet)
    Row {
        TextButton(onClick = { uri.openUri("https://www.youtube.com/watch?v=36o-FcV55q0&t=${second}s") }) { Text("Original interview") }
        TextButton(onClick = { uri.openUri("https://creativecommons.org/licenses/by/3.0/") }) { Text("CC BY 3.0") }
    }
}

@Composable
private fun Waveform(levels: IntArray, progress: Float) {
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
