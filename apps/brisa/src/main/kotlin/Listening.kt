package com.risinghq.brisa

import androidx.compose.animation.*
import java.util.Calendar
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.*

@Composable
fun Listening(audio: ListeningService, item: Story, study: () -> Unit) {
    val current = audio.turns.atTime(audio.position)
    var visible by rememberSaveable { mutableStateOf(true) }
    var options by rememberSaveable { mutableStateOf(false) }
    var transcript by rememberSaveable { mutableStateOf(false) }

    audio.question?.let { prompt ->
        ThinkingPause(prompt, { audio.question = null }) {
            audio.question = null
            audio.play()
        }
    }
    if (audio.finished) {
        Resolution(item, study) { audio.play() }
        return
    }

    Column(Modifier.padding(horizontal = 20.dp).fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(20.dp))
            if (!visible) Cover(item, Modifier.fillMaxWidth().aspectRatio(2f).clip(curve))
            Radio(if (audio.playing) Mood.Playing else Mood.Rest, Modifier.size(134.dp))
            if (visible) CurrentLine(audio, item, current)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(clockText(audio.position), style = brisaType.bodySmall)
            Slider(audio.position.toFloat(), { audio.seek(it.toInt()) },
                Modifier.weight(1f).padding(horizontal = 10.dp), valueRange = 0f..audio.duration.toFloat())
            Text(clockText(audio.duration), style = brisaType.bodySmall)
        }
        Transport(audio)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton({
                audio.pause()
                transcript = true
            }) { Text("Transcripción") }
            TextButton({ options = true }) { Text("Ajustes  ·  ${rateLabel(audio.speed)}") }
        }
        if (audio.prefs.getBoolean("done.${item.id}", false)) Primary("Practicar expresiones", study)
    }

    if (options) PlaybackOptions(audio, item, visible, { visible = it }) { options = false }
    if (transcript) Transcript(audio, current) { transcript = false }
}

@Composable
private fun CurrentLine(audio: ListeningService, story: Story, current: Int) {
    val speakers = remember(story) { audio.turns.map { it.speaker }.distinct() }
    AnimatedContent(current, transitionSpec = {
        (fadeIn() + slideInVertically { it / 8 }) togetherWith fadeOut()
    }, label = "Dialogue") { index ->
        val turn = audio.turns[index]
        val voice = speakers.indexOf(turn.speaker)
        val tint = listOf(soft, Color(0xffffe9d8), Color(0xffd4f8ea), Color(0xffdceffa))[voice % 4]
        Column(Modifier.fillMaxWidth().background(tint, curve).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(if (turn.text.startsWith("(")) "Ambiente" else "Voz ${voice + 1}", style = brisaType.labelMedium)
            Text(turn.text, style = brisaType.headlineSmall)
            story.phrases.find { it.time == turn.start }?.let { phrase ->
                var show by remember { mutableStateOf(false) }
                TextButton({ show = !show }) { Text(if (show) phrase.spanish else phrase.english + "   ·   Ver significado") }
                AnimatedVisibility(show) { Text(phrase.tip) }
            }
            TextButton({ audio.sample(index) }) { Text("↻   Repetir frase") }
        }
    }
}

@Composable
private fun Transport(audio: ListeningService) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly) {
        TextButton({ audio.seek(audio.position - 10000) }) { Text("−10 s") }
        Button({ if (audio.playing) audio.pause() else audio.play() },
            contentPadding = PaddingValues(0.dp), modifier = Modifier.size(64.dp)) {
            AnimatedContent(audio.playing, label = "Playback") { playing ->
                Text(if (playing) "Ⅱ" else "▶", fontSize = 24.sp)
            }
        }
        TextButton({ audio.seek(audio.position + 10000) }) { Text("+10 s") }
    }
}

private fun rateLabel(speed: Float) = speed.toString().removeSuffix(".0").replace('.', ',') + "×"

@Composable
private fun PlaybackOptions(audio: ListeningService, story: Story, visible: Boolean,
                            captions: (Boolean) -> Unit, close: () -> Unit) {
    AlertDialog(onDismissRequest = close, title = { Heading("Cómo escuchar") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("Velocidad", style = brisaType.titleMedium)
                TextButton({ audio.changeSpeed(null) }) {
                    Text((if (audio.fixedSpeed == null) "✓  " else "") + "Gradual  ·  0,9× → 1×")
                }
                Text("Aumenta durante los dos primeros minutos.", style = brisaType.bodySmall)
                for (row in listOf(listOf(.7f, .85f, .9f), listOf(1f, 1.15f))) {
                    Row(Modifier.fillMaxWidth()) {
                        for (speed in row) {
                            TextButton({ audio.changeSpeed(speed) }, Modifier.weight(1f)) {
                                Text((if (audio.fixedSpeed == speed) "✓ " else "") + rateLabel(speed))
                            }
                        }
                    }
                }
                HorizontalDivider()
                Option("Mostrar subtítulos", visible, captions)
                Option("Pausas para pensar", audio.guided) {
                    audio.guided = it
                    audio.prefs.edit().putBoolean("guide.${story.id}", it).apply()
                }
            }
        }, confirmButton = { TextButton(close) { Text("Listo") } })
}

@Composable
private fun Option(label: String, active: Boolean, change: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f))
        Switch(active, change)
    }
}

@Composable
private fun Transcript(audio: ListeningService, current: Int, close: () -> Unit) {
    val list = rememberLazyListState(initialFirstVisibleItemIndex = current)
    AlertDialog(onDismissRequest = close, title = { Heading("Transcripción") },
        text = {
            LazyColumn(state = list, modifier = Modifier.heightIn(max = 360.dp)) {
                itemsIndexed(audio.turns.take(current + 1)) { index, turn ->
                    Text("↻   ${clockText(turn.start)}    ${turn.text}", Modifier.fillMaxWidth().clickable {
                        close()
                        audio.sample(index)
                    }.padding(vertical = 12.dp))
                }
            }
        }, confirmButton = { TextButton(close) { Text("Cerrar") } })
}

@Composable
private fun ThinkingPause(prompt: Prompt, close: () -> Unit, resume: () -> Unit) {
    var hint by remember(prompt) { mutableStateOf(false) }
    AlertDialog(onDismissRequest = close, title = { Heading(prompt.question) },
        text = {
            Column {
                Text("Prueba a responder en voz alta.")
                TextButton({ hint = !hint }) { Text(if (hint) "Ocultar pista" else "Dame una pista") }
                AnimatedVisibility(hint) { Text(prompt.hint) }
            }
        }, confirmButton = { TextButton(resume) { Text("Seguir escuchando") } })
}

@Composable
private fun Resolution(item: Story, study: () -> Unit, replay: () -> Unit) {
    Column(Modifier.verticalScroll(rememberScrollState()).padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Radio(Mood.Celebrate, Modifier.size(136.dp))
        Heading("¡Misterio resuelto!")
        Text(item.conclusion, style = brisaType.titleLarge)
        Primary("Practicar 3 expresiones", study)
        TextButton(replay) { Text("Escuchar otra vez") }
    }
}

private fun reviewDay() = System.currentTimeMillis() / 86400000L

private fun today(): String = Calendar.getInstance().run { "${get(Calendar.YEAR)}-${get(Calendar.DAY_OF_YEAR)}" }

fun ListeningService.practicedToday(day: String = today()): Set<String> {
    if (prefs.getString("practiceDay", null) != day) return emptySet()
    return prefs.getStringSet("practiced", emptySet()).orEmpty()
}

@Composable
fun Study(audio: ListeningService, item: Story, done: () -> Unit) {
    var index by rememberSaveable { mutableIntStateOf(0) }
    val phrase = item.phrases[index]
    var testing by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.verticalScroll(rememberScrollState()).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Kicker("EXPRESIÓN   ${index + 1} / ${item.phrases.size}")
        Meter((index + 1f) / item.phrases.size)
        AnimatedContent(phrase.english, label = "New expression") { Heading(it) }
        if (!testing) {
            Text(phrase.spanish, style = MaterialTheme.typography.titleLarge)
            Text(phrase.example, Modifier.fillMaxWidth().background(soft, curve).padding(20.dp))
            OutlinedButton({ audio.sample(audio.turns.atTime(phrase.time)) }) { Text("▶   Escuchar en contexto") }
            Primary("Practicar") { testing = true }
        } else key(index) {
            PracticePhrase(audio, item, phrase) {
                if (index == item.phrases.lastIndex) done()
                else { index++; testing = false }
            }
        }
    }
}

@Composable
private fun PracticePhrase(audio: ListeningService, item: Story, phrase: Phrase, next: () -> Unit) {
    var answer by rememberSaveable { mutableStateOf<String?>(null) }
    val choices = rememberSaveable { item.phrases.map { it.spanish }.shuffled().toTypedArray() }
    Text(phrase.example)
    Text("¿Qué significa la expresión aquí?")
    choices.forEach { choice ->
        val correct = answer != null && choice == phrase.spanish
        val selected = answer == choice
        val shade by animateColorAsState(when {
            correct -> lime
            selected -> Color(0xffffded1)
            else -> soft
        })
        Text(choice + if (correct) "   ✓" else "", Modifier.fillMaxWidth().clip(curve).background(shade)
            .clickable(enabled = answer == null) {
                answer = choice
                val key = item.id + phrase.time
                val streak = audio.prefs.getInt("wins$key", 0)
                val win = choice == phrase.spanish
                val day = today()
                val practiced = audio.practicedToday(day)
                audio.prefs.edit().putString("practiceDay", day).putStringSet("practiced", practiced + key)
                    .putInt("wins$key", if (win) streak + 1 else 0)
                    .putLong(key, if (win) nextReview(reviewDay(), streak) else reviewDay()).apply()
            }.padding(18.dp))
    }
    AnimatedVisibility(answer != null, enter = expandVertically() + fadeIn()) {
        val win = answer == phrase.spanish
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Radio(if (win) Mood.Celebrate else Mood.Encourage, Modifier.size(72.dp))
                Column(Modifier.padding(start = 10.dp)) {
                    Text(if (win) "¡Muy bien!" else "Vuelve a intentarlo en Repasar", style = brisaType.titleMedium)
                    Text(phrase.tip)
                }
            }
            Primary("Continuar", next)
        }
    }
}

@Composable
fun ReviewDeck(audio: ListeningService) {
    val cards = remember { audio.catalogue.flatMap { story ->
        story.phrases.filter { audio.prefs.getLong(story.id + it.time, Long.MAX_VALUE) <= reviewDay() }
            .map { story to it }
    } }
    var index by remember { mutableIntStateOf(0) }
    Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (index >= cards.size) {
            Radio(Mood.Celebrate, Modifier.size(128.dp))
            Heading("Todo al día")
            Text(if (cards.isNotEmpty()) "Terminaste el repaso de hoy." else "Termina una historia y practica sus expresiones. Aquí volverás a ver las que te cuesten más.")
        } else key(index) {
            val (story, phrase) = cards[index]
            Kicker(story.title)
            Heading(phrase.english)
            PracticePhrase(audio, story, phrase) { index++ }
        }
    }
}
