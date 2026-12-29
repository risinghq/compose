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
internal fun voice(tag: String): TextToSpeech? {
    val context = LocalContext.current
    var ready by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(context, tag) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.let { if (it.setLanguage(Locale.forLanguageTag(tag)) >= 0) ready = it }
            }
        }
        onDispose { engine.shutdown() }
    }
    return ready
}

@Composable
fun Broadcast(course: Course, queue: IntArray, exit: () -> Unit, grade: (Int, Boolean, Boolean) -> Unit) {
    val speaker = voice(course.tag)
    val words = remember(queue) { course.openingWords(queue) }
    var position by rememberSaveable { mutableIntStateOf(if (words.isEmpty()) 0 else -words.size - 1) }
    var errors by rememberSaveable { mutableIntStateOf(0) }
    var review by rememberSaveable { mutableStateOf(intArrayOf()) }
    val total = queue.size + review.size
    val progress by animateFloatAsState(position.coerceAtLeast(0).toFloat() / total, spring(stiffness = 220f))
    Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding().padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = exit) { Text("Close") }
            Text(when {
                position < -words.size -> "Radio Mar"
                position < 0 -> "Sound check  ${words.size + position + 1} / ${words.size}"
                position >= queue.size && position < total -> "Second take  ${position - queue.size + 1} / ${review.size}"
                else -> "${position.coerceAtMost(queue.size)} / ${queue.size}"
            }, Modifier.padding(12.dp))
        }
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(9.dp), trackColor = lineColor)
        AnimatedContent(position, Modifier.weight(1f), transitionSpec = {
            (slideInHorizontally { it / 3 } + fadeIn()) togetherWith
                (slideOutHorizontally { -it / 3 } + fadeOut())
        }) { cursor ->
            when {
                cursor < -words.size -> Column(Modifier.verticalScroll(rememberScrollState())) {
                    Introduction(course.tasks[queue.first()].episode) { position = -words.size }
                }
                cursor < 0 -> SoundCheck(course, words[words.size + cursor], speaker) {
                    if (cursor == position) position++
                }
                cursor == total -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Maru(Cue.Cheer, Modifier.fillMaxWidth().height(212.dp))
                    Text("That’s a wrap!", style = brisaType.displaySmall)
                    Text("${queue.size} turns complete   ·   $errors corrections")
                    if (review.isNotEmpty()) Text("${review.size} turns revisited in your second take.")
                    Action("Back to the studio", onClick = exit)
                }
                else -> {
                    val index = if (cursor < queue.size) queue[cursor] else review[cursor - queue.size]
                    Turn(course, course.tasks[index], speaker, onMiss = {
                        if (cursor == position) {
                            errors++
                            if (cursor < queue.size && index !in review) review += index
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
private fun Turn(course: Course, task: Task, speaker: TextToSpeech?, onMiss: () -> Unit, next: (Boolean) -> Unit) {
    var answer by rememberSaveable { mutableStateOf("") }
    var checked by rememberSaveable { mutableStateOf(false) }
    var helped by rememberSaveable { mutableStateOf(false) }
    var showScript by rememberSaveable { mutableStateOf(false) }
    val options = remember(task) { task.choices() }
    val words = rememberSaveable(task) { task.line.tiles.shuffled().toTypedArray() }
    var chosen by rememberSaveable { mutableStateOf(listOf<Int>()) }
    val separator = if (task.line.reading.isEmpty()) " " else ""
    val correct = task.accepts(answer)
    val scene = task.episode

    val keyboard = androidx.compose.ui.platform.LocalSoftwareKeyboardController.current
    LaunchedEffect(task, speaker) {
        if (task.mode == Mode.Listen || task.mode == Mode.Read) speaker?.playLine(task.line.target)
    }

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("${scene.title.uppercase()}    /    ${task.mode}", color = teal, style = MaterialTheme.typography.labelLarge)
            Text(when (task.mode) {
                Mode.Read -> "What does this mean?"
                Mode.Listen -> "Which line did you hear?"
                Mode.Build -> "Build the ${course.name} line"
                Mode.Write -> "Write it in ${course.name}"
            }, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Maru(if (checked && correct) Cue.Cheer else if (checked) Cue.Think else Cue.Listening, Modifier.size(94.dp))
                Surface(color = mist, shape = RoundedCornerShape(20.dp, 20.dp, 20.dp, 3.dp)) {
                    Text(when {
                        task.mode == Mode.Read -> task.line.display
                        task.mode == Mode.Listen && speaker != null -> "Listen to the recording"
                        else -> task.line.english
                    }, Modifier.padding(16.dp), style = brisaType.titleMedium)
                }
            }
            if (speaker != null && (task.mode == Mode.Listen || task.mode == Mode.Read || checked)) {
                Row {
                    listOf("Play" to 1f, "Slow" to .65f).forEach { (label, rate) ->
                        TextButton(onClick = {
                            speaker.playLine(task.line.target, rate)
                        }) { Text(label) }
                    }
                }
            } else if (task.mode == Mode.Listen) {
                Text("${course.name} audio unavailable. Match the translation instead.")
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
                    if (chosen.isEmpty()) Text("Tap words in order", color = quiet)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        chosen.forEach { index ->
                            FilledTonalButton(enabled = !checked, onClick = {
                                chosen = chosen - index
                                answer = chosen.joinToString(separator) { words[it] }
                            }) { Text(words[index]) }
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        words.forEachIndexed { index, word ->
                            OutlinedButton(enabled = !checked && index !in chosen, onClick = {
                                chosen = chosen + index
                                answer = chosen.joinToString(separator) { words[it] }
                            }) { Text(word) }
                        }
                    }
                    TextButton(enabled = !checked && chosen.isNotEmpty(), onClick = {
                        chosen = chosen.dropLast(1)
                        answer = chosen.joinToString(separator) { words[it] }
                    }) { Text("Undo word") }
                }
                Mode.Write -> OutlinedTextField(answer, { answer = it }, enabled = !checked,
                    label = { Text(course.name) }, modifier = Modifier.fillMaxWidth())
            }

            TextButton(onClick = { showScript = !showScript }) {
                Text(if (showScript) "Hide dialogue" else "Read the full dialogue")
            }
            AnimatedVisibility(showScript) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    scene.lines.forEachIndexed { i, line ->
                        Text("${if (i % 2 == 0) "A" else "B"}   ${line.display}\n      ${line.english}")
                    }
                }
            }
        }
        val translation = if (task.mode == Mode.Read) task.line.display else task.line.english
        AnswerBar(answer.isNotBlank(), checked, correct, task.answer, translation, course.praise, check = {
            keyboard?.hide()
            checked = true
            if (!correct) {
                helped = true
                onMiss()
            }
        }) {
            if (correct) next(!helped)
            else {
                answer = ""
                chosen = emptyList()
                checked = false
            }
        }
    }
}
