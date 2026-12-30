package com.risinghq.brisa

import com.risinghq.brisa.illustrations.VocabularyPicture
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.dp

@Composable
fun Review(course: Course, step: Int, misses: Set<Int>, recall: Map<Int, Recall>, pictures: () -> Unit, play: (IntArray) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Review studio", style = brisaType.headlineLarge)
        var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
        LaunchedEffect(recall) {
            while (true) {
                now = System.currentTimeMillis()
                val next = recall.values.map { it.due }.filter { it > now }.minOrNull() ?: break
                kotlinx.coroutines.delay(next - now)
            }
        }
        val due = dueTurns(recall, now)
        if (due.isNotEmpty()) {
            Text("Ready to revisit", style = brisaType.titleLarge)
            Action("Practice ${due.size} due ${if (due.size == 1) "turn" else "turns"}") { play(due) }
        }
        if (misses.isNotEmpty()) {
            Action(if (misses.size == 1) "Review 1 missed turn" else "Review ${misses.size} missed turns") {
                play(misses.shuffled().toIntArray())
            }
        }
        Row(Modifier.fillMaxWidth().background(mist, RoundedCornerShape(22.dp)).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Picture practice", style = brisaType.titleLarge)
                Text("Match five ${course.name} words to their pictures.", color = quiet, style = brisaType.bodyMedium)
            }
            Maru(Cue.Think, Modifier.size(90.dp))
        }
        Action("Practice 5 pictures", onClick = pictures)
        if (step > 0) {
            Text("Practice by skill", style = brisaType.titleLarge)
            Mode.entries.forEach { mode ->
                val pool = course.tasks.indices.filter { it < step && course.tasks[it].mode == mode }
                if (pool.isNotEmpty()) {
                    OutlinedButton(modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                        shape = RoundedCornerShape(16.dp), onClick = { play(pool.shuffled().take(24).toIntArray()) }) {
                        Text(mode.name, Modifier.weight(1f))
                        Text(if (pool.size == 1) "1 turn" else "${pool.size.coerceAtMost(24)} turns")
                    }
                }
            }
        }
        PictureDictionary(course)
    }
}

@Composable
private fun PictureDictionary(course: Course) {
    val art = ImageBitmap.imageResource(R.drawable.vocabulary_coast)
    var selected by rememberSaveable { mutableIntStateOf(-1) }
    Text("Picture dictionary", style = brisaType.titleLarge)
    Text("Tap a picture to see the word in ${course.name}.", color = quiet, style = brisaType.bodyMedium)
    course.vocabulary.indices.chunked(2).forEach { pair ->
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            pair.forEach { index ->
                Surface(onClick = { selected = index }, modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp), color = Color.White, border = BorderStroke(2.dp, lineColor)) {
                    Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        VocabularyPicture(art, index, 96.dp)
                        Text(course.vocabulary[index].english, style = brisaType.labelLarge)
                    }
                }
            }
        }
    }
    if (selected >= 0) {
        val word = course.vocabulary[selected]
        val speaker = voice(course.tag)?.takeIf { it.available(word.target) }
        AlertDialog(onDismissRequest = { selected = -1 }, containerColor = Color.White,
            title = { Text(word.english, style = brisaType.headlineSmall) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    VocabularyPicture(art, selected, 154.dp)
                    Text(word.display, style = brisaType.titleLarge, color = ink)
                    Row(Modifier.heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (speaker == null) {
                            Text("Audio needs a ${course.name} voice on this device.", color = quiet, style = brisaType.bodySmall)
                        } else {
                            Button(onClick = { speaker.playLine(word.target) }) { Text("Play") }
                            TextButton(onClick = { speaker.playLine(word.target, .72f) }) { Text("Play slowly") }
                        }
                    }
                }
            }, dismissButton = { TextButton(onClick = { selected = -1 }) { Text("Close") } },
            confirmButton = {
                TextButton(onClick = { speaker?.stop(); selected = (selected + 1) % course.vocabulary.size }) { Text("Next word") }
            })
    }
}
