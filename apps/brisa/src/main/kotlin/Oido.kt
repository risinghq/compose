package com.risinghq.brisa

import android.content.*
import android.os.IBinder
import androidx.compose.animation.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import kotlinx.coroutines.*
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.*

val forest = Color(0xff241c49)
val paper = Color(0xfffaf8ff)
val lime = Color(0xff93f0ce)
val soft = Color(0xffede9ff)
val purple = Color(0xff6940df)
val grape = Color(0xff4220ac)
val curve = RoundedCornerShape(22.dp)
fun clockText(ms: Int) = "%d:%02d".format(ms / 60000, ms / 1000 % 60)

@Composable
fun Oido(classic: () -> Unit) {
    val context = LocalContext.current
    var connection by remember { mutableStateOf<ListeningService?>(null) }
    DisposableEffect(context) {
        val binding = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName, binder: IBinder) {
                connection = (binder as ListeningService.Connection).service
            }
            override fun onServiceDisconnected(name: ComponentName) { connection = null }
        }
        context.bindService(Intent(context, ListeningService::class.java), binding, Context.BIND_AUTO_CREATE)
        onDispose { context.unbindService(binding) }
    }
    MaterialTheme(lightColorScheme(primary = purple, background = paper, surface = paper,
        onSurface = forest, onBackground = forest, onPrimary = Color.White), typography = brisaType) {
        Surface(Modifier.fillMaxSize()) {
            Box(Modifier.safeDrawingPadding()) {
                connection?.let { Library(it, classic) }
            }
        }
    }
}

@Composable
fun Heading(text: String) = Text(text, style = MaterialTheme.typography.headlineMedium)

@Composable
fun Kicker(text: String) = Text(text, style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp)

@Composable
fun Primary(text: String, click: () -> Unit) {
    Action(text, face = purple, edge = grape, onClick = click)
}

@Composable
private fun Library(audio: ListeningService, classic: () -> Unit) {
    var page by rememberSaveable { mutableStateOf(if (audio.playing) "listen" else "home") }
    var id by rememberSaveable { mutableStateOf(audio.prefs.getString("last", null)) }
    val selected = audio.catalogue.firstOrNull { it.id == id } ?: audio.catalogue.first()
    var missing by remember { mutableStateOf(false) }
    fun navigate(target: String) {
        audio.pause()
        page = target
    }
    fun back() = navigate(when (page) {
        "study" -> "listen"
        else -> "home"
    })
    BackHandler(page != "home") { back() }
    if (missing) AlertDialog(onDismissRequest = { missing = false },
        title = { Text("Audio no disponible") },
        text = { Text("Esta edición no incluye la grabación. Puedes abrir la conversación original en YouTube.") },
        confirmButton = { TextButton({ missing = false
            audio.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://youtu.be/${selected.id}"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }) { Text("Abrir original") } },
        dismissButton = { TextButton({ missing = false }) { Text("Cerrar") } })
    fun start(item: Story, guided: Boolean) {
        id = item.id
        if (!audio.open(item)) {
            missing = true
            return
        }

        audio.prefs.edit().putBoolean("guide.${item.id}", guided).apply()
        audio.guided = guided
        audio.question = null
        page = "listen"
        audio.play()
    }

    val tabs = listOf("home", "review", "progress")
    Column(Modifier.fillMaxSize()) {
        if (page !in tabs) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp).heightIn(min = 54.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton({ back() }) { Text("‹  Volver") }
                Text(selected.title, Modifier.weight(1f), textAlign = TextAlign.End, style = brisaType.titleSmall)
            }
        }

        AnimatedContent(page, Modifier.weight(1f).fillMaxWidth(), transitionSpec = {
            (fadeIn() + slideInVertically { it / 16 }) togetherWith fadeOut()
        }, label = "Screen") { destination ->
            when (destination) {
                "home" -> Home(audio, classic, ::start)
                "listen" -> if (audio.story == selected) Listening(audio, selected) { navigate("study") }
                    else LaunchedEffect(selected) { page = "home" }
                "study" -> if (audio.story == selected) Study(audio, selected) { navigate("progress") }
                    else LaunchedEffect(selected) { page = "home" }
                "review" -> ReviewDeck(audio)
                "progress" -> Progress(audio)
            }
        }
        if (page in tabs) Stations(page, ::navigate)
    }
}

@Composable
private fun Home(audio: ListeningService, classic: () -> Unit, start: (Story, Boolean) -> Unit) {
    var options by rememberSaveable { mutableStateOf(false) }
    val pager = rememberPagerState(initialPage = audio.catalogue.indexOf(audio.featured())) { audio.catalogue.size }
    val scope = rememberCoroutineScope()
    var message by remember { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            message = "Importando…"
            val story = withContext(Dispatchers.IO) { runCatching { audio.importStory(uri) }.getOrNull() }
            if (story == null) message = "No se pudo añadir. Comprueba el archivo o si ya existe."
            else {
                audio.catalogue = (listOf(story) + audio.catalogue).distinctBy { it.id }
                pager.scrollToPage(0)
                options = false
            }
        }
    }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton({ scope.launch { pager.animateScrollToPage((pager.currentPage - 1).coerceAtLeast(0)) } },
                enabled = pager.currentPage > 0) { Text("‹", fontSize = 30.sp) }
            Text("Misterio ${pager.currentPage + 1} de ${pager.pageCount}", Modifier.weight(1f),
                textAlign = TextAlign.Center, style = brisaType.titleMedium)
            TextButton({ scope.launch { pager.animateScrollToPage((pager.currentPage + 1).coerceAtMost(pager.pageCount - 1)) } },
                enabled = pager.currentPage < pager.pageCount - 1) { Text("›", fontSize = 30.sp) }
        }
        HorizontalPager(pager, Modifier.weight(1f), key = { audio.catalogue[it].id }) { index ->
            Mystery(audio, audio.catalogue[index], start)
        }
        TextButton({ options = true }, Modifier.fillMaxWidth()) { Text("Biblioteca") }
    }

    if (options) AlertDialog(onDismissRequest = { options = false }, title = { Heading("Biblioteca") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                audio.catalogue.forEachIndexed { index, story ->
                    TextButton({
                        options = false
                        scope.launch { pager.scrollToPage(index) }
                    }) { Text(story.title + if (audio.prefs.getBoolean("done.${story.id}", false)) "  ✓" else "") }
                }
                HorizontalDivider()
                TextButton({ picker.launch(arrayOf("application/zip")) }) { Text("Importar historia (.zip)") }
                if (message.isNotEmpty()) Text(message)
                TextButton(classic) { Text("Cursos anteriores de Brisa  ↗") }
            }
        }, confirmButton = { TextButton({ options = false }) { Text("Cerrar") } })
}

@Composable
private fun Mystery(audio: ListeningService, item: Story, start: (Story, Boolean) -> Unit) {
    val position = audio.prefs.getInt(item.id, 0)
    var clues by rememberSaveable { mutableStateOf(false) }
    val guided = audio.prefs.getBoolean("guide.${item.id}", true)
    val label = when {
        position > 0 -> "Continuar desde ${clockText(position)}"
        audio.prefs.getBoolean("done.${item.id}", false) -> "Volver a escuchar"
        else -> "Escuchar el misterio"
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                Cover(item, Modifier.fillMaxWidth().aspectRatio(1.4f).clip(curve))
                Radio(Mood.Ready, Modifier.align(Alignment.BottomEnd).offset(y = 18.dp).size(100.dp))
            }
            Text("${item.level}   •   ${clockText(item.duration)}   •   Lateral", style = brisaType.labelMedium, color = purple)
            Text(item.title, style = brisaType.headlineLarge)
            Text(item.setup, fontSize = 19.sp, lineHeight = 27.sp)
            if (position > 0) Meter(position.toFloat() / item.duration)
            TextButton({ clues = true }) { Text("Ver palabras clave") }
        }
        Spacer(Modifier.height(8.dp))
        Primary("▶   $label") { start(item, guided) }
    }
    if (clues) AlertDialog(onDismissRequest = { clues = false },
        title = { Heading("Palabras clave") },
        text = { Text(item.vocabulary, lineHeight = 28.sp) },
        confirmButton = { TextButton({ clues = false }) { Text("Volver") } })
}
