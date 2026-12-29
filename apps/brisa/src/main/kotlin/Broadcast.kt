package com.risinghq.brisa

import android.speech.tts.TextToSpeech
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale

@Composable
private fun voice(): TextToSpeech? {
    val context = LocalContext.current
    var ready by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.let { if (it.setLanguage(Locale.forLanguageTag("es-PE")) >= 0) ready = it }
            }
        }
        onDispose { engine.shutdown() }
    }
    return ready
}

@Composable
fun Broadcast(queue: IntArray, exit: () -> Unit, grade: (Int, Boolean, Boolean) -> Unit) {
    val speaker = voice()
    var position by rememberSaveable {
        mutableIntStateOf(if (queue.size == 24 && queue.first() in starts && queue.last() == queue.first() + 23) -1 else 0)
    }
    var errors by rememberSaveable { mutableIntStateOf(0) }
    val progress by animateFloatAsState(position.coerceAtLeast(0).toFloat() / queue.size, spring(stiffness = 220f))
    Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = exit) { Text("Close") }
            Text("${position.coerceAtLeast(0)} / ${queue.size}", Modifier.padding(12.dp))
        }
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(9.dp), trackColor = lineColor)
        AnimatedContent(position, transitionSpec = {
            (slideInHorizontally { it / 3 } + fadeIn()) togetherWith
                (slideOutHorizontally { -it / 3 } + fadeOut())
        }) { cursor ->
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)) {
                if (cursor < 0) {
                    Introduction(course[queue.first()].episode) { position = 0 }
                } else if (cursor == queue.size) {
                    Maru(Cue.Cheer, Modifier.fillMaxWidth().height(212.dp))
                    Text("That’s a wrap!", style = MaterialTheme.typography.displaySmall)
                    Text("${queue.size} turns complete   ·   $errors corrections")
                    Action("Back to the studio", onClick = exit)
                } else {
                    val index = queue[cursor]
                    val task = course[index]
                    Turn(task, speaker, onMiss = {
                        if (cursor == position) {
                            errors++
                            grade(index, false, false)
                        }
                    }) { firstTry ->
                        if (cursor == position) {
                            speaker?.stop()
                            grade(index, true, firstTry)
                            position++
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Turn(task: Task, speaker: TextToSpeech?, onMiss: () -> Unit, next: (Boolean) -> Unit) {
    var answer by rememberSaveable { mutableStateOf("") }
    var checked by rememberSaveable { mutableStateOf(false) }
    var helped by rememberSaveable { mutableStateOf(false) }
    var showScript by rememberSaveable { mutableStateOf(false) }
    val options = remember(task) { task.choices() }
    val words = remember(task) { task.line.spanish.split(" ").shuffled() }
    var chosen by remember { mutableStateOf(listOf<Int>()) }
    val correct = task.accepts(answer)
    val scene = task.episode

    Text("${scene.title.uppercase()}    /    ${task.mode}", color = teal, style = MaterialTheme.typography.labelLarge)
    Text(when (task.mode) {
        Mode.Read -> "What does this mean?"
        Mode.Listen -> "Which line did you hear?"
        Mode.Build -> "Build the Spanish line"
        Mode.Write -> "Write it in Spanish"
    }, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        Maru(Cue.Listening, Modifier.size(94.dp))
        Surface(color = mist, shape = RoundedCornerShape(20.dp, 20.dp, 20.dp, 3.dp)) {
            Text(when {
                task.mode == Mode.Read -> task.line.spanish
                task.mode == Mode.Listen && speaker != null -> "Listen to the recording"
                else -> task.line.english
            }, Modifier.padding(16.dp), style = brisaType.titleMedium)
        }
    }
    if (speaker != null && (task.mode == Mode.Listen || task.mode == Mode.Read || checked)) {
        Row {
            listOf("Play" to 1f, "Slow" to .65f).forEach { (label, rate) ->
                TextButton(onClick = {
                    speaker.setSpeechRate(rate)
                    speaker.speak(task.line.spanish, TextToSpeech.QUEUE_FLUSH, null, "line")
                }) { Text(label) }
            }
        }
    } else if (task.mode == Mode.Listen) {
        Text("Spanish audio unavailable. Match the translation instead.")
    }

    when (task.mode) {
        Mode.Read, Mode.Listen -> options.forEach { option ->
            val selected = option == answer
            OutlinedButton(enabled = !checked, onClick = { answer = option },
                modifier = Modifier.fillMaxWidth().heightIn(min = 55.dp), shape = RoundedCornerShape(16.dp),
                border = BorderStroke(2.dp, if (selected) teal else lineColor),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = if (selected) teal else ink, disabledContentColor = quiet,
                    containerColor = if (selected) mist else Color.White)) {
                Text(option, Modifier.fillMaxWidth())
            }
        }
        Mode.Build -> {
            Text(answer.ifBlank { "Tap words in order" }, Modifier.animateContentSize())
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                words.forEachIndexed { index, word ->
                    OutlinedButton(enabled = !checked && index !in chosen, onClick = {
                        chosen = chosen + index
                        answer = chosen.joinToString(" ") { words[it] }
                    }) { Text(word) }
                }
            }
            TextButton(enabled = !checked && chosen.isNotEmpty(), onClick = {
                chosen = chosen.dropLast(1)
                answer = chosen.joinToString(" ") { words[it] }
            }) { Text("Undo word") }
        }
        Mode.Write -> OutlinedTextField(answer, { answer = it }, enabled = !checked,
            label = { Text("Spanish") }, modifier = Modifier.fillMaxWidth())
    }

    AnimatedVisibility(checked, enter = expandVertically() + fadeIn()) {
        Surface(color = if (correct) Color(0xffb9edda) else Color(0xffffdacb), shape = MaterialTheme.shapes.large) {
            Row(Modifier.fillMaxWidth().padding(12.dp)) {
                Maru(if (correct) Cue.Cheer else Cue.Think, Modifier.size(84.dp))
                Column(Modifier.weight(1f).padding(start = 8.dp)) {
                Text(if (correct) "¡Muy bien!" else "Look again", fontWeight = FontWeight.Bold)
                Text(task.answer)
                Text(scene.hint)
                }
            }
        }
    }
    Action(if (!checked) "Check" else if (correct) "Continue" else "Try again", answer.isNotBlank()) {
        when {
            !checked -> {
                checked = true
                if (!correct) {
                    helped = true
                    onMiss()
                }
            }
            correct -> next(!helped)
            else -> {
                answer = ""
                chosen = emptyList()
                checked = false
            }
        }
    }

    TextButton(onClick = { showScript = !showScript }) {
        Text(if (showScript) "Hide dialogue" else "Read the full dialogue")
    }
    AnimatedVisibility(showScript) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            scene.lines.forEachIndexed { i, line ->
                Text("${if (i % 2 == 0) "A" else "B"}   ${line.spanish}\n      ${line.english}")
            }
        }
    }
}
