package com.risinghq.brisa

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.*

private fun ListeningService.completedStories() = catalogue.count { prefs.getBoolean("done.${it.id}", false) }

fun ListeningService.featured(): Story {
    val last = prefs.getString("last", null)
    return catalogue.nextStory(last) { prefs.getBoolean("done.${it.id}", false) }
}

@Composable
fun Stations(page: String, navigate: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().background(Color.White).padding(vertical = 6.dp)) {
        for ((route, title) in listOf("home" to "Historias", "review" to "Repasar", "progress" to "Mis logros")) {
            val selected = route == page
            val shade by animateColorAsState(if (selected) purple else quiet)
            val zoom by animateFloatAsState(if (selected) 1f else .86f, spring(.5f))
            Column(Modifier.weight(1f).selectable(selected, role = Role.Tab) { navigate(route) }.padding(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Canvas(Modifier.size(28.dp).scale(zoom)) {
                    val unit = size.width / 28
                    scale(unit, unit, Offset.Zero) {
                        when (route) {
                            "home" -> for ((i, height) in listOf(8, 17, 24, 13, 7).withIndex()) {
                                drawLine(shade, Offset(4f + i * 5, 14 - height / 2f),
                                    Offset(4f + i * 5, 14 + height / 2f), 3.5f, StrokeCap.Round)
                            }
                            "review" -> {
                                drawArc(shade, -160f, 285f, false, Offset(4f, 4f), Size(20f, 20f),
                                    style = Stroke(3.5f, cap = StrokeCap.Round))
                                drawLine(shade, Offset(4f, 4f), Offset(4f, 12f), 3.5f, StrokeCap.Round)
                                drawLine(shade, Offset(4f, 12f), Offset(12f, 12f), 3.5f, StrokeCap.Round)
                            }
                            else -> {
                                for (x in listOf(10f, 18f)) drawLine(shade, Offset(14f, 14f), Offset(x, 25f), 6f)
                                drawCircle(shade, 10f, Offset(14f, 11f))
                                drawCircle(if (selected) Color(0xffffcf55) else paper, 6f, Offset(14f, 11f))
                            }
                        }
                    }
                }
                Text(title, color = shade, style = brisaType.labelMedium)
            }
        }
    }
}

@Composable
fun Meter(value: Float) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(value) { progress.animateTo(value.coerceIn(0f, 1f), tween(420)) }

    Box(Modifier.fillMaxWidth().height(10.dp).background(Color(0x448577cc), CircleShape)) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(progress.value).background(Color(0xff2ccba4), CircleShape))
    }
}

@Composable
fun Progress(audio: ListeningService) {
    val learned = audio.catalogue.sumOf { story ->
        story.phrases.count { audio.prefs.getInt("wins" + story.id + it.time, 0) > 0 }
    }
    val total = audio.catalogue.sumOf { it.phrases.size }
    val daily = audio.practicedToday().size

    Column(Modifier.verticalScroll(rememberScrollState()).padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Heading("Mis logros")
        Radio(if (daily >= 3) Mood.Celebrate else Mood.Ready, Modifier.size(154.dp))
        Text(if (daily >= 3) "¡Meta del día lograda!" else "Practica 3 expresiones hoy", style = brisaType.titleLarge)
        Meter(daily / 3f)
        Text(if (daily < 3) "$daily de 3 hoy" else "$daily expresiones practicadas hoy")
        HorizontalDivider()
        Text("En total", style = brisaType.titleLarge)
        val finished = audio.completedStories()
        Text("$finished de ${audio.catalogue.size} historias completadas")
        Text("$learned de $total expresiones acertadas", style = brisaType.titleMedium)
    }
}
