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
fun StationHeader(audio: ListeningService) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text("Oído", Modifier.weight(1f), style = brisaType.displaySmall, color = purple)
        val count = audio.completedStories()
        Text("★   $count / ${audio.catalogue.size} historias", Modifier.background(soft, CircleShape)
            .padding(horizontal = 14.dp, vertical = 8.dp), style = brisaType.labelMedium, color = grape)
    }
}

@Composable
fun Spotlight(audio: ListeningService, story: Story, open: (Story) -> Unit, resume: (Story) -> Unit) {
    val position = audio.prefs.getInt(story.id, 0)
    val background = Brush.linearGradient(listOf(Color(0xff5538cb), Color(0xff302369)))
    Column(Modifier.fillMaxWidth().background(background, curve).padding(17.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(if (position > 0) "EN CURSO" else "TU MISIÓN", color = lime,
                    style = brisaType.labelMedium, letterSpacing = 1.sp)
                Text(story.title, color = Color.White, style = brisaType.headlineSmall)
                Text("${story.level}    •    ${clockText(story.duration)}", color = soft, style = brisaType.labelLarge)
            }
            Radio(Mood.Ready, Modifier.size(110.dp))
        }
        if (position > 0) Meter(position.toFloat() / story.duration)

        Action(if (position > 0) "▶   Continuar desde ${clockText(position)}" else "▶   Escuchar historia",
            face = Color(0xff04746b), edge = Color(0xff003f43)) { resume(story) }
        TextButton({ open(story) }, Modifier.fillMaxWidth()) {
            Text("Ver pistas y escuchar con guía   →", color = Color.White)
        }
    }
}

@Composable
fun Episode(audio: ListeningService, story: Story, index: Int, featured: Story, open: (Story) -> Unit) {
    val done = audio.prefs.getBoolean("done.${story.id}", false)
    val position = audio.prefs.getInt(story.id, 0)
    val active = story == featured
    val marker = if (active) purple else if (done) lime else soft

    Row(Modifier.fillMaxWidth().drawBehind {
        val start = if (index == 0) center.y else -6.dp.toPx()
        val end = if (index == audio.catalogue.lastIndex) center.y else size.height + 6.dp.toPx()
        val x = 17.dp.toPx()
        drawLine(soft, Offset(x, start), Offset(x, end), 5.dp.toPx())
    }.clip(curve).clickable { open(story) }.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.size(34.dp).background(marker, CircleShape), contentAlignment = Alignment.Center) {
            Text(if (done) "✓" else "${index + 1}", style = brisaType.titleMedium, color = if (active) Color.White else grape)
        }
        Cover(story, Modifier.size(78.dp, 74.dp).clip(RoundedCornerShape(18.dp)))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(story.title, style = brisaType.titleMedium)
            Text("${story.level}   •   ${clockText(story.duration)}", color = quiet, style = brisaType.labelMedium)
            if (position > 0) Meter(position.toFloat() / story.duration)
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
        Text(if (daily >= 3) "Expresiones practicadas hoy: $daily" else "$daily de 3 expresiones hoy")
        HorizontalDivider()
        Heading("Tu recorrido")
        val finished = audio.completedStories()
        Text("$finished de ${audio.catalogue.size} historias completadas")
        Meter(learned.toFloat() / total)
        Text("$learned de $total expresiones acertadas", style = brisaType.titleMedium)
    }
}
