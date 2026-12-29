package com.risinghq.brisa

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PicturePractice(course: Course, exit: () -> Unit) {
    BackHandler(onBack = exit)
    val speaker = voice(course.tag)
    val words = rememberSaveable { course.vocabulary.indices.shuffled().take(5).toIntArray() }
    var position by rememberSaveable { mutableIntStateOf(0) }

    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (position == words.size) {
            Maru(Cue.Cheer, Modifier.fillMaxWidth().height(180.dp))
            Text(course.praise, style = brisaType.headlineMedium)
            Text("You practiced ${words.size} pictures in ${course.name}.")
            Action("Back to Review", onClick = exit)
            return@Column
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = exit) { Text("Close") }
            Text("${course.name}   ${position + 1} / ${words.size}", style = brisaType.labelLarge)
        }
        LinearProgressIndicator(progress = { position.toFloat() / words.size },
            modifier = Modifier.fillMaxWidth().height(9.dp), trackColor = lineColor, drawStopIndicator = {})
        key(position) {
            SoundCheck(course, words[position], speaker) {
                position++
            }
        }
    }
}
