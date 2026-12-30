package com.risinghq.brisa

import androidx.compose.animation.*
import java.util.Calendar
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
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
    val list = rememberLazyListState()
    LaunchedEffect(current, visible) {
        if (visible && !list.isScrollInProgress) list.animateScrollToItem((current - 1).coerceAtLeast(0))
    }
    audio.question?.let { prompt ->
        AlertDialog(onDismissRequest = { audio.question = null },
            title = { Heading(prompt.question) },
            text = { Text("Prueba a responder en voz alta.\n\n" + prompt.hint) },
            confirmButton = { TextButton({ audio.question = null; audio.play() }) { Text("Seguir escuchando") } })
    }
    Column(Modifier.padding(horizontal = 18.dp).fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Radio(when {
                audio.finished -> Mood.Celebrate
                audio.playing -> Mood.Playing
                else -> Mood.Rest
            }, Modifier.size(74.dp))
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                Text(if (audio.playing) "AL AIRE" else if (audio.finished) "¡LO LOGRASTE!" else "EN PAUSA",
                    style = brisaType.labelMedium, color = purple)
                Text(item.title, style = brisaType.titleLarge)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(clockText(audio.position), style = MaterialTheme.typography.bodySmall)
            Slider(audio.position.toFloat(), { audio.seek(it.toInt()) },
                Modifier.weight(1f).padding(horizontal = 10.dp), valueRange = 0f..audio.duration.toFloat())
            Text(clockText(audio.duration), style = MaterialTheme.typography.bodySmall)
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly) {
            TextButton({ audio.changeSpeed(when (audio.speed) { 1f -> .85f; .85f -> .7f; .7f -> 1.15f; else -> 1f }) }) {
                Text("${audio.speed}×")
            }
            TextButton({ audio.seek(audio.position - 10000) }) { Text("−10") }
            Button({ if (audio.playing) audio.pause() else audio.play() },
                contentPadding = PaddingValues(0.dp), modifier = Modifier.size(56.dp)) {
                AnimatedContent(audio.playing, label = "Playback") { playing ->
                    Text(if (playing) "Ⅱ" else "▶", fontSize = 22.sp)
                }
            }
            TextButton({ audio.seek(audio.position + 10000) }) { Text("+10") }
            TextButton({ audio.sample(current) }) { Text("↻", fontSize = 24.sp) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton({ visible = !visible }) { Text(if (visible) "Ocultar texto" else "Mostrar texto") }
            TextButton({
                audio.guided = !audio.guided
                audio.prefs.edit().putBoolean("guide.${item.id}", audio.guided).apply()
            }) { Text(if (audio.guided) "Guía activa ✓" else "Activar guía") }
        }
        if (!visible) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Cover(item, Modifier.fillMaxWidth().aspectRatio(1.6f).clip(curve))
            }
        } else {
            val speakers = remember(item) { audio.turns.map { it.speaker }.distinct() }
            LazyColumn(Modifier.weight(1f), state = list, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                itemsIndexed(audio.turns.take(current + 1)) { index, turn ->
                    val active = index == current
                    val voice = speakers.indexOf(turn.speaker)
                    val tint = listOf(soft, Color(0xffffe9d8), Color(0xffd4f8ea), Color(0xffdceffa))[voice % 4]
                    val background by animateColorAsState(if (active) tint else paper)
                    val label = if (turn.text.startsWith("(") && turn.text.endsWith(")")) "Ambiente"
                        else "Voz ${voice + 1}"
                    Column(Modifier.animateItem().fillMaxWidth().clip(curve).background(background)
                        .clickable { audio.sample(index) }.padding(16.dp).animateContentSize()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(32.dp).background(forest, CircleShape), contentAlignment = Alignment.Center) {
                                Text(if (active && audio.playing) "♫" else "↻", color = lime, style = brisaType.titleMedium)
                            }
                            Text("$label    ·    ${clockText(turn.start)}", Modifier.padding(start = 10.dp),
                                style = MaterialTheme.typography.labelMedium)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(turn.text, style = if (active) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyLarge)
                        val phrase = item.phrases.find { it.time == turn.start }
                        if (phrase != null) {
                            var show by rememberSaveable { mutableStateOf(false) }
                            TextButton({ show = !show }) { Text(if (show) phrase.spanish else phrase.english + "   ·   Ver significado") }
                            AnimatedVisibility(show) { Text(phrase.tip) }
                        }
                    }
                }
            }
        }
        if (audio.finished) Text(item.conclusion, Modifier.padding(vertical = 8.dp))
        if (audio.finished || audio.prefs.getBoolean("done.${item.id}", false)) {
            Primary("Practicar 3 expresiones", study)
        } else {
            Text("Toca una frase para volver a escucharla.", Modifier.padding(vertical = 12.dp),
                style = MaterialTheme.typography.bodySmall)
        }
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
        Kicker("EXPRESIÓN   ${index + 1} / 3")
        Meter((index + 1f) / item.phrases.size)
        AnimatedContent(phrase.english, label = "New expression") { Heading(it) }
        if (!testing) {
            Text(phrase.spanish, style = MaterialTheme.typography.titleLarge)
            Text(phrase.tip)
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
