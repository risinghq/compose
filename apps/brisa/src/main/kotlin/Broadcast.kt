package com.risinghq.brisa

import android.speech.tts.TextToSpeech
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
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
    var position by rememberSaveable { mutableIntStateOf(0) }
    var errors by rememberSaveable { mutableIntStateOf(0) }
    val progress by animateFloatAsState(position.toFloat() / queue.size, spring(stiffness = 220f))
    Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = exit) { Text("Close") }
            Text("$position / ${queue.size}", Modifier.padding(12.dp))
        }
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(8.dp))
        AnimatedContent(position, transitionSpec = {
            (slideInHorizontally { it / 3 } + fadeIn()) togetherWith
                (slideOutHorizontally { -it / 3 } + fadeOut())
        }) { cursor ->
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)) {
                if (cursor == queue.size) {
                    Skyline()
                    Text("That’s a wrap!", style = MaterialTheme.typography.displaySmall)
                    Text("${queue.size} turns complete   ·   $errors corrections")
                    Button(onClick = exit) { Text("Back to the studio") }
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

    if (task.mode != Mode.Listen || speaker == null) {
        Text(if (task.mode == Mode.Read) task.line.spanish else task.line.english,
            style = MaterialTheme.typography.titleLarge)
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
            OutlinedButton(enabled = !checked, onClick = { answer = option },
                modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (option == answer) Color(0xffb9edda) else cream)) {
                Text(option)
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
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text(if (correct) "¡Muy bien!" else "Look again", fontWeight = FontWeight.Bold)
                Text(task.answer)
                Text(scene.hint)
            }
        }
    }
    Button(enabled = answer.isNotBlank(), modifier = Modifier.fillMaxWidth(), onClick = {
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
    }) { Text(if (!checked) "Check" else if (correct) "Continue" else "Try again") }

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
