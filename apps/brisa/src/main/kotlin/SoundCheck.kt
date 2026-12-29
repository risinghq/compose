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
    val art = ImageBitmap.imageResource(R.drawable.vocabulary_storybook)

    LaunchedEffect(index, speaker) { speaker?.playSpanish(word.spanish) }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        BoxWithConstraints(Modifier.weight(1f)) {
            val promptAndLabels = 210.dp
            val pictureSize = ((maxHeight - promptAndLabels) / 2).coerceIn(86.dp, 144.dp)
            Column(Modifier.verticalScroll(rememberScrollState()).heightIn(min = maxHeight),
                verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically)) {
                Text("Find the picture", style = brisaType.headlineSmall)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(word.spanish, style = brisaType.titleLarge, color = teal, modifier = Modifier.weight(1f))
                    if (speaker != null) TextButton(onClick = { speaker.playSpanish(word.spanish, .72f) }) {
                        Text("Play slowly")
                    }
                }
                choices.toList().chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pair.forEach { id ->
                            val color = when {
                                checked && id == index -> Color(0xff00895e)
                                checked && id == selected -> Color(0xffd54c24)
                                id == selected -> teal
                                else -> lineColor
                            }
                            Surface(onClick = { if (!checked) selected = id },
                                color = Color(0xfffefaf4),
                                border = BorderStroke(if (id == selected) 3.dp else 2.dp, color),
                                shape = RoundedCornerShape(20.dp), modifier = Modifier.weight(1f)) {
                                Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Canvas(Modifier.size(pictureSize)) {
                                        val cell = IntSize(art.width / 4, art.height / 4)
                                        val side = size.minDimension.toInt()
                                        drawImage(art, IntOffset(id % 4 * cell.width, id / 4 * cell.height), cell,
                                            IntOffset((size.width.toInt() - side) / 2, 0), IntSize(side, side),
                                            filterQuality = FilterQuality.High)
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(vocabulary[id].english, style = brisaType.labelLarge)
                                }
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
