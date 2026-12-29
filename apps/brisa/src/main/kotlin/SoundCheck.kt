package com.risinghq.brisa

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.*

fun TextToSpeech.playLine(text: String, speed: Float = 1f) {
    setSpeechRate(speed)
    speak(text, TextToSpeech.QUEUE_FLUSH, null, "lesson")
}

@Composable
fun SoundCheck(course: Course, index: Int, speaker: TextToSpeech?, next: () -> Unit) {
    val vocabulary = course.vocabulary
    val word = vocabulary[index]
    val choices = rememberSaveable(index) { course.pictureChoices(index).toIntArray() }
    var selected by rememberSaveable(index) { mutableIntStateOf(-1) }
    var checked by rememberSaveable(index) { mutableStateOf(false) }
    val art = ImageBitmap.imageResource(R.drawable.vocabulary_coast)

    LaunchedEffect(index, speaker) { speaker?.playLine(word.target) }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        BoxWithConstraints(Modifier.weight(1f)) {
            val promptAndLabels = 210.dp
            val pictureHeight = ((maxHeight - promptAndLabels) / 2).coerceIn(86.dp, 180.dp)
            Column(Modifier.verticalScroll(rememberScrollState()).heightIn(min = maxHeight),
                verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically)) {
                Text("Find the picture", style = brisaType.headlineSmall)
                WordPrompt(word, speaker)
                choices.toList().chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pair.forEach { id ->
                            PictureChoice(art, id, vocabulary[id].english, pictureHeight, selected = selected == id,
                                checked = checked, correct = id == index, modifier = Modifier.weight(1f)) {
                                selected = id
                            }
                        }
                    }
                }
            }
        }

        AnswerBar(selected >= 0, checked, selected == index, word.target + "  ·  " + word.english,
            if (selected >= 0 && selected != index) "You picked " + vocabulary[selected].target + "." else "",
            praise = course.praise, check = { checked = true }) {
            if (selected == index) next()
            else {
                checked = false
                selected = -1
                speaker?.playLine(word.target)
            }
        }
    }
}

@Composable
private fun WordPrompt(word: Line, speaker: TextToSpeech?) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        if (speaker != null) {
            FilledIconButton(onClick = { speaker.playLine(word.target) }, modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(16.dp),
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = teal, contentColor = Color.White)) {
                Icon(painterResource(R.drawable.replay_word), contentDescription = "Play at normal speed")
            }
        }
        Column(Modifier.weight(1f, fill = false)) {
            Text(word.target, style = brisaType.titleLarge, color = ink)
            if (word.reading.isNotEmpty()) Text(word.reading, style = brisaType.bodyMedium, color = quiet)
        }
        if (speaker != null) {
            TextButton(onClick = { speaker.playLine(word.target, .72f) }) {
                Text("Play slowly", color = teal)
            }
        }
    }
}
