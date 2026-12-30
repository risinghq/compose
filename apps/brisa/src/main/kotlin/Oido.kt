package com.risinghq.brisa

import android.content.*
import android.os.IBinder
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import kotlinx.coroutines.*
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*

val forest = Color(0xff123e3b)
val paper = Color(0xfffff9ed)
val lime = Color(0xffe3fa85)
val soft = Color(0xffe7eddf)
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
    MaterialTheme(lightColorScheme(primary = forest, background = paper, surface = paper,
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
    Button(click, Modifier.fillMaxWidth().heightIn(min = 54.dp)) { Text(text) }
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
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp).heightIn(min = 60.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            if (page == "home") {
                Text("Oído", style = MaterialTheme.typography.displaySmall)
                TextButton({ navigate("review") }) { Text("Repasar  →") }
            } else {
                TextButton({ back() }) { Text("‹  Volver") }
                Kicker(if (page == "review") "MI INGLÉS" else "LATERAL   /   ${selected.level}")
            }
        }
        when (page) {
            "home" -> Home(audio, classic) { item ->
                id = item.id
                if (audio.open(item)) navigate("intro") else missing = true
            }
            "intro" -> Intro(selected, audio.prefs.getInt(selected.id, 0)) { guided ->
                if (audio.open(selected)) {
                    audio.guided = guided
                    audio.question = null
                    page = "listen"
                    audio.play()
                } else missing = true
            }
            "listen" -> if (audio.story == selected) Listening(audio, selected) { navigate("study") }
                else LaunchedEffect(selected) { page = "intro" }
            "study" -> if (audio.story == selected) Study(audio, selected) { navigate("home") }
                else LaunchedEffect(selected) { page = "intro" }
            "review" -> ReviewDeck(audio)
        }
    }
}

@Composable
private fun Home(audio: ListeningService, classic: () -> Unit, open: (Story) -> Unit) {
    val prefs = audio.prefs
    val featured = audio.catalogue.firstOrNull { it.id == prefs.getString("last", null) } ?: audio.catalogue.first()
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
    val progress = prefs.getInt(featured.id, 0)
    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp), contentPadding = PaddingValues(bottom = 32.dp)) {
        item {
            Column(Modifier.fillMaxWidth().background(forest).clickable { open(featured) }) {
                Cover(featured, Modifier.fillMaxWidth().aspectRatio(2f))
                Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CompositionLocalProvider(LocalContentColor provides Color.White) {
                        Kicker("MISTERIOS   /   ${featured.level}   ·   ${clockText(featured.length())}")
                        Text(featured.title, style = MaterialTheme.typography.headlineLarge)
                        Text("Lateral con Tom Scott", color = soft)
                    }
                    Text(if (progress > 0) "▶   Continuar desde ${clockText(progress)}" else "▶   Escuchar historia",
                        Modifier.background(lime, CircleShape).padding(horizontal = 20.dp, vertical = 13.dp),
                        style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        item { Box(Modifier.padding(horizontal = 20.dp)) { Heading("Más misterios") } }
        items(audio.catalogue.filter { it != featured }) { story ->
            Row(Modifier.fillMaxWidth().clickable { open(story) }.padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Cover(story, Modifier.size(94.dp, 82.dp).clip(RoundedCornerShape(16.dp)))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(story.title, style = MaterialTheme.typography.titleMedium)
                    val status = when {
                        prefs.getBoolean("done.${story.id}", false) -> "   ✓"
                        prefs.getInt(story.id, 0) > 0 -> "   ·   En curso"
                        else -> ""
                    }
                    Text(story.level + "   ·   " + clockText(story.length()) + status, color = quiet)
                }
            }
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

private fun Story.length() = duration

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
