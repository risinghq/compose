package com.risinghq.brisa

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
import androidx.compose.ui.unit.dp

@Composable
fun Coast(cue: Cue) {
    Box(Modifier.fillMaxWidth().aspectRatio(1.85f)) {
        Image(painterResource(R.drawable.coast), null, Modifier.matchParentSize(), contentScale = ContentScale.Crop)
        Maru(cue, Modifier.align(Alignment.BottomCenter).fillMaxHeight(.94f).aspectRatio(1f))
    }
}

@Composable
fun Journey(course: Course, step: Int, completed: (Course) -> Int, switch: (Course) -> Unit, play: (IntArray) -> Unit) {
    val starts = course.starts
    val scenes = course.scenes
    val current = starts.indexOfLast { it <= step }
    val scene = scenes.getOrNull(current)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text("brisa", color = teal, style = brisaType.headlineMedium)
            Box(Modifier.weight(1f).padding(horizontal = 8.dp)) { CoursePicker(course, completed, switch) }
            Text("★  ${step * 10} XP", style = brisaType.titleSmall, color = Color(0xff874500),
                modifier = Modifier.background(Color(0xffffedb9), CircleShape).padding(12.dp, 6.dp))
        }
        Coast(Cue.Welcome)
        Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("RADIO MAR    •    " + if (scene == null) "FINALE" else "EPISODE ${current + 1} OF 12",
                color = teal, style = brisaType.labelMedium)
            Text(scene?.title ?: "Season complete!", style = brisaType.headlineLarge)
            Text(scene?.goal ?: "All twelve episodes are on the air.", color = quiet)
            if (scene != null) {
                val turns = step - starts[current]
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    LinearProgressIndicator(progress = { turns / 24f }, modifier = Modifier.weight(1f).height(9.dp),
                        trackColor = lineColor, drawStopIndicator = {})
                    Text("$turns / 24", color = quiet, style = brisaType.labelMedium)
                }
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
            scenes.forEachIndexed { index, item ->
                if (index != current) {
                    val unlocked = index < current
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = unlocked) { play((starts[index] until starts[index+1]).toList().toIntArray()) }
                        .padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Box(Modifier.size(42.dp).background(if (unlocked) Color(0xffacf1dc) else mist, CircleShape),
                            contentAlignment = Alignment.Center) {
                            Text(if (unlocked) "✓" else (index + 1).toString(), color = quiet, style = brisaType.titleMedium)
                        }
                        Column(Modifier.weight(1f)) {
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
