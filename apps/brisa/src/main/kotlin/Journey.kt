package com.risinghq.brisa

import com.risinghq.brisa.illustrations.VocabularyPicture

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.dp

@Composable
fun CourseHeader(course: Course, step: Int, completed: (Course) -> Int, switch: (Course) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("brisa", color = teal, style = brisaType.headlineSmall)
        Box(Modifier.weight(1f)) { CoursePicker(course, completed, switch) }
        Text("★  ${step * 10} XP", style = brisaType.titleSmall, color = Color(0xff874500),
            modifier = Modifier.background(Color(0xffffedb9), CircleShape).padding(10.dp, 6.dp))
    }
    HorizontalDivider(color = lineColor)
}

@Composable
private fun Coast(cue: Cue) {
    Box(Modifier.padding(horizontal = 18.dp).padding(top = 16.dp).fillMaxWidth().heightIn(max = 196.dp).aspectRatio(2.35f).clip(RoundedCornerShape(22.dp))) {
        Image(painterResource(R.drawable.coast), null, Modifier.matchParentSize(), contentScale = ContentScale.Crop)
        Maru(cue, Modifier.align(Alignment.BottomCenter).fillMaxHeight(.94f).aspectRatio(1f))
    }
}

@Composable
fun Journey(course: Course, step: Int, play: (IntArray) -> Unit) {
    val starts = course.starts
    val scenes = course.scenes
    val current = starts.indexOfLast { it <= step }
    val scene = scenes.getOrNull(current)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Coast(if (scene == null) Cue.Cheer else Cue.Welcome)
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("RADIO MAR    •    " + if (scene == null) "FINALE" else "EPISODE ${current + 1} OF ${scenes.size}",
                color = teal, style = brisaType.labelMedium)
            Text(scene?.title ?: "Season complete!", style = brisaType.headlineLarge)
            Text(scene?.goal ?: "All twelve episodes are on the air.", color = quiet)
            if (scene != null) {
                EpisodeProgress(course.episodes[current], step - starts[current])
            }
            Action(when {
                scene == null -> "Mix all episodes"
                starts[current] == step -> "Start episode"
                else -> "Continue episode"
            }) {
                play(if (scene == null) course.tasks.indices.shuffled().take(24).toIntArray()
                    else (step until starts[current + 1]).toList().toIntArray())
            }
            Spacer(Modifier.height(8.dp))
            Text(if (current == 0) "Up next" else "Season one", style = brisaType.titleLarge)
            val art = ImageBitmap.imageResource(R.drawable.vocabulary_coast)
            scenes.forEachIndexed { index, item ->
                if (index != current) {
                    val unlocked = index < current
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = unlocked) { play((starts[index] until starts[index+1]).toList().toIntArray()) }
                        .padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Box(Modifier.size(56.dp).background(if (unlocked) Color(0xffd2f8eb) else mist, RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center) {
                            VocabularyPicture(art, soundChecks[index].first(), 46.dp)
                        }
                        Column(Modifier.weight(1f)) {
                            Text(if (unlocked) "✓  EPISODE ${index + 1}" else "EPISODE ${index + 1}", style = brisaType.labelSmall, color = quiet)
                            Text(item.title, style = brisaType.titleMedium)
                            Text(if (unlocked) "Replay episode" else item.goal, style = brisaType.bodyMedium, color = quiet)
                        }
                    }
                    HorizontalDivider(color = lineColor)
                }
            }
        }
    }
}

@Composable
private fun EpisodeProgress(tasks: List<Task>, completed: Int) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Mode.entries.forEach { mode ->
            val count = tasks.count { it.mode == mode }
            val done = tasks.take(completed).count { it.mode == mode }
            val active = tasks.getOrNull(completed)?.mode == mode
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(mode.name, color = if (active) teal else quiet, style = brisaType.labelMedium)
                LinearProgressIndicator(progress = { done.toFloat() / count }, color = teal,
                    modifier = Modifier.fillMaxWidth().height(8.dp), trackColor = lineColor, drawStopIndicator = {})
            }
        }
    }
}
