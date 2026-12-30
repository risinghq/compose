package com.risinghq.brisa

import com.risinghq.brisa.illustrations.VocabularyPicture

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.activity.compose.BackHandler
import android.content.SharedPreferences
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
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
private fun StationBanner(course: Course, current: Int, scene: Scene?, action: String, featured: Boolean, start: () -> Unit) {
    val navy = Color(0xff082643)
    Box(Modifier.fillMaxWidth().background(navy)) {
        Image(painterResource(R.drawable.coast), null, Modifier.matchParentSize(), contentScale = ContentScale.Crop)
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(
            listOf(Color.Transparent, navy.copy(alpha = .35f), navy, navy))))
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("●  RADIO MAR", color = Color.White, style = brisaType.labelLarge,
                    modifier = Modifier.background(navy, CircleShape).padding(14.dp, 7.dp))
                Maru(if (scene == null) Cue.Cheer else Cue.Listening, Modifier.size(128.dp))
            }
            Text(if (featured) "ARGENTINA   /   INTERMEDIATE" else if (scene == null) "SEASON FINALE" else
                "${course.name.uppercase()} LISTENING   /   ${current + 1} OF ${course.scenes.size}",
                style = brisaType.labelLarge, color = Color(0xffa6edff))
            Text(if (featured) "Wait, haven’t we done this?" else scene?.title ?: "Season complete!", style = brisaType.headlineLarge, color = Color.White)
            Text(when {
                featured -> "Hear Pez challenge a claim about their new album in a live interview."
                scene == null -> "Revisit the voices of Radio Mar."
                scene === spanish.scenes.first() -> "Two producers are planning a radio show in Lima. What do they agree to do next?"
                else -> scene.goal
            }, color = Color.White)
            Spacer(Modifier.height(4.dp))
            Action(action, onClick = start)
        }
    }
}

@Composable
fun Journey(course: Course, step: Int, prefs: SharedPreferences, play: (IntArray) -> Unit) {
    var interview by rememberSaveable { mutableIntStateOf(-1) }
    var finished by remember(prefs) { mutableStateOf(prefs.getStringSet("heard", emptySet()).orEmpty()) }
    if (interview in radioSeries.indices && course == spanish) {
        val recording = radioSeries[interview]
        BackHandler { interview = -1 }
        key(interview) {
            Interview(recording, complete = {
                finished = finished + recording.sourceSecond.toString()
                prefs.edit().putStringSet("heard", finished).apply()
            }, next = if (interview < radioSeries.lastIndex) ({ interview++ }) else null,
                close = { interview = -1 })
        }
        return
    }
    val starts = course.starts
    val scenes = course.scenes
    val current = starts.indexOfLast { it <= step }
    val scene = scenes.getOrNull(current)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        val action = when {
            scene == null -> "Mix all episodes"
            starts[current] == step -> "▶  Play episode"
            else -> "Continue practice"
        }
        val start: () -> Unit = {
            play(if (scene == null) course.tasks.indices.shuffled().take(24).toIntArray()
                else (step until starts[current + 1]).toList().toIntArray())
        }
        if (course == spanish) {
            StationBanner(course, current, scene, "▶  Play interview", true) { interview = 0 }
        } else {
            StationBanner(course, current, scene, action, false, start)
        }
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (course == spanish) {
                Text("Pez   ·   ${finished.size} of ${radioSeries.size} complete", style = brisaType.titleLarge)
                radioSeries.forEachIndexed { index, recording ->
                    val done = recording.sourceSecond.toString() in finished
                    Row(Modifier.fillMaxWidth().clickable { interview = index }.heightIn(min = 50.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Text(if (done) "✓" else "0${index + 1}", color = teal, style = brisaType.labelLarge)
                        Text(recording.title, Modifier.weight(1f).padding(horizontal = 14.dp), style = brisaType.titleMedium)
                        Text(if (done) "Replay" else "Play", color = teal)
                    }
                    HorizontalDivider(color = lineColor)
                }
                Text("Guided practice", style = brisaType.labelLarge, color = teal)
                Text(scene?.title ?: "Season complete", style = brisaType.titleLarge)
                if (scene != null) Text(scene.goal, color = quiet)
                OutlinedButton(onClick = start) { Text(action) }
            }
            if (scene != null && starts[current] < step) {
                EpisodeProgress(course.episodes[current], step - starts[current])
                TextButton(onClick = { play((starts[current] until starts[current + 1]).toList().toIntArray()) }) {
                    Text("Replay from the beginning")
                }
            }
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
