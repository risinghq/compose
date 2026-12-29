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

fun TextToSpeech.playSpanish(text: String, speed: Float = 1f) {
    setSpeechRate(speed)
    speak(text, TextToSpeech.QUEUE_FLUSH, null, "spanish")
}

@Composable
fun SoundCheck(index: Int, speaker: TextToSpeech?, next: () -> Unit) {
    val word = vocabulary[index]
    val choices = rememberSaveable(index) { pictureChoices(index).toIntArray() }
    var selected by rememberSaveable(index) { mutableIntStateOf(-1) }
    var checked by rememberSaveable(index) { mutableStateOf(false) }
    val art = ImageBitmap.imageResource(R.drawable.vocabulary_coast)

    LaunchedEffect(index, speaker) { speaker?.playSpanish(word.spanish) }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        BoxWithConstraints(Modifier.weight(1f)) {
            val promptAndLabels = 210.dp
            val pictureHeight = ((maxHeight - promptAndLabels) / 2).coerceIn(86.dp, 180.dp)
            Column(Modifier.verticalScroll(rememberScrollState()).heightIn(min = maxHeight),
                verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically)) {
                Text("Find the picture", style = brisaType.headlineSmall)
                WordPrompt(word.spanish, speaker)
                choices.toList().chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pair.forEach { id ->
                            PictureChoice(art, id, pictureHeight, selected = selected == id,
                                checked = checked, correct = id == index, modifier = Modifier.weight(1f)) {
                                selected = id
                            }
                        }
                    }
                }
            }
        }

        AnswerBar(selected >= 0, checked, selected == index, word.spanish + "  ·  " + word.english,
            if (selected >= 0 && selected != index) "You picked " + vocabulary[selected].spanish + "." else "",
            check = { checked = true }) {
            if (selected == index) next()
            else {
                checked = false
                selected = -1
                speaker?.playSpanish(word.spanish)
            }
        }
    }
}

@Composable
private fun WordPrompt(word: String, speaker: TextToSpeech?) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        if (speaker != null) {
            FilledIconButton(onClick = { speaker.playSpanish(word) }, modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(16.dp),
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = teal, contentColor = Color.White)) {
                Icon(painterResource(R.drawable.replay_word), contentDescription = "Play at normal speed")
            }
        }
        Text(word, style = brisaType.titleLarge, color = ink, modifier = Modifier.weight(1f, fill = false))
        if (speaker != null) {
            TextButton(onClick = { speaker.playSpanish(word, .72f) }) {
                Text("Play slowly", color = teal)
            }
        }
    }
}
