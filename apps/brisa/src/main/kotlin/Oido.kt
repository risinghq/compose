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
import androidx.compose.foundation.lazy.*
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
                Kicker("LATERAL   /   ${selected.level}")
            }
        }

        AnimatedContent(page, Modifier.weight(1f).fillMaxWidth(), transitionSpec = {
            (fadeIn() + slideInVertically { it / 16 }) togetherWith fadeOut()
        }, label = "Screen") { destination ->
            when (destination) {
                "home" -> Home(audio, classic, { item ->
                    id = item.id
                    navigate("intro")
                }, { item -> start(item, audio.prefs.getBoolean("guide.${item.id}", false)) })
                "intro" -> Intro(selected, audio.prefs.getInt(selected.id, 0)) { start(selected, it) }
                "listen" -> if (audio.story == selected) Listening(audio, selected) { navigate("study") }
                    else LaunchedEffect(selected) { page = "intro" }
                "study" -> if (audio.story == selected) Study(audio, selected) { navigate("progress") }
                    else LaunchedEffect(selected) { page = "intro" }
                "review" -> ReviewDeck(audio)
                "progress" -> Progress(audio)
            }
        }
        if (page in tabs) Stations(page, ::navigate)
    }
}

@Composable
private fun Home(audio: ListeningService, classic: () -> Unit, open: (Story) -> Unit, resume: (Story) -> Unit) {
    val scope = rememberCoroutineScope()
    var message by remember { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            message = "Importando…"
            val story = withContext(Dispatchers.IO) { runCatching { audio.importStory(uri) }.getOrNull() }
            if (story == null) message = "No se pudo añadir. Comprueba el archivo o si ya existe."
            else {
                audio.catalogue = (listOf(story) + audio.catalogue).distinctBy { it.id }
                message = "Añadida: " + story.title
            }
        }
    }
    val featured = audio.featured()
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(18.dp)) {
        item { StationHeader(audio) }
        item { Spotlight(audio, featured, open, resume) }
        item { Heading("Ruta de misterios") }
        itemsIndexed(audio.catalogue, key = { _, story -> story.id }) { index, story ->
            Episode(audio, story, index, featured, open)
        }
        item {
            TextButton({ picker.launch(arrayOf("application/zip")) }, Modifier.padding(horizontal = 14.dp)) {
                Text("Importar historia (.zip)")
            }
            if (message.isNotEmpty()) Text(message, Modifier.padding(horizontal = 20.dp))
            TextButton(classic, Modifier.padding(horizontal = 14.dp)) { Text("Cursos anteriores de Brisa  ↗") }
        }
    }
}

@Composable
private fun Intro(item: Story, progress: Int, start: (Boolean) -> Unit) {
    Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Cover(item, Modifier.fillMaxWidth().aspectRatio(2.5f).clip(curve))
        Heading(item.title)
        Text(item.setup, style = MaterialTheme.typography.bodyLarge)
        Column(Modifier.fillMaxWidth().background(soft, curve).padding(18.dp)) {
            Kicker("ANTES DE ESCUCHAR")
            Spacer(Modifier.height(8.dp))
            Text(item.vocabulary, lineHeight = 26.sp)
        }
        Primary(if (progress > 0) "Continuar desde ${clockText(progress)}" else "Escuchar de corrido") { start(false) }
        OutlinedButton({ start(true) }, Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Con guía  ·  2 pausas para pensar") }
        Text("Audio y subtítulos en inglés · Lateral with Tom Scott", style = MaterialTheme.typography.bodySmall)
    }
}
