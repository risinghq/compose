package com.risinghq.brisa

import android.content.Context
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.Lifecycle
import java.util.Locale

@Composable
internal fun voice(tag: String): LessonAudio? {
    val context = LocalContext.current
    var ready by remember(tag) { mutableStateOf<LessonAudio?>(null) }
    DisposableEffect(context, tag) {
        val audio = LessonAudio(context, tag)
        audio.initialize { ready = audio }
        onDispose { audio.close() }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { ready?.stop() }
    return ready
}

class LessonAudio(private val context: Context, private val tag: String) {
    private val main = Handler(Looper.getMainLooper())
    private var engine: TextToSpeech? = null
    private var cast = emptyList<android.speech.tts.Voice>()
    private var player: MediaPlayer? = null
    private var closed = false
    private var sequence = 0
    private var advance: (() -> Unit)? = null
    private var highlight: ((Int) -> Unit)? = null
    private val clips = if (tag == "es-PE") {
        val names = context.assets.list("es-PE").orEmpty().toSet()
        (spanish.scenes.first().lines + spanish.vocabulary + studioVisit).mapIndexedNotNull { index, line ->
            val file = "$index.mp3"
            if (file in names) line.target to "es-PE/$file" else null
        }.toMap()
    } else emptyMap()

    fun initialize(ready: () -> Unit) {
        engine = TextToSpeech(context) { status ->
            main.post {
                if (closed) return@post
                val voice = engine ?: return@post
                if (status == TextToSpeech.SUCCESS && voice.setLanguage(Locale.forLanguageTag(tag)) >= 0) {
                    val locale = Locale.forLanguageTag(tag)
                    cast = voice.voices.orEmpty().filter {
                        it.locale.language == locale.language && !it.isNetworkConnectionRequired &&
                            "notInstalled" !in it.features.orEmpty()
                    }.sortedWith(compareByDescending<android.speech.tts.Voice> { it.locale.country == locale.country }
                        .thenByDescending { it.quality }.thenBy { it.name }).take(2)
                    voice.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(id: String) {}
                        override fun onDone(id: String) {
                            main.post { if (id == sequence.toString()) advance?.invoke() }
                        }
                        override fun onError(id: String) {
                            main.post { if (id == sequence.toString()) stop() }
                        }
                    })
                    ready()
                } else if (clips.isNotEmpty()) {
                    voice.shutdown()
                    engine = null
                    ready()
                }
            }
        }
    }

    fun available(text: String) = engine != null || text in clips

    fun playAll(lines: List<Line>, start: Int = 0, active: (Int) -> Unit) {
        stop()
        highlight = active
        fun play(index: Int) {
            if (index == lines.size) return stop()
            active(index)
            playClip(lines[index].target, 1f, index) {
                val completed = sequence
                main.postDelayed({ if (sequence == completed) play(index + 1) }, 320L)
            }
        }
        play(start)
    }

    fun playLine(text: String, speed: Float = 1f, turn: Int = 0) {
        stop()
        playClip(text, speed, turn) { stop() }
    }

    private fun playClip(text: String, speed: Float, turn: Int, next: () -> Unit) {
        val id = ++sequence
        val clip = clips[text]
        if (clip != null) {
            val media = MediaPlayer()
            player = media
            try {
                context.assets.openFd(clip).use { media.setDataSource(it.fileDescriptor, it.startOffset, it.length) }
                media.setOnPreparedListener {
                    if (sequence == id) {
                        it.playbackParams = it.playbackParams.setSpeed(speed)
                        it.start()
                    }
                }
                media.setOnCompletionListener {
                    if (sequence == id) {
                        it.release()
                        player = null
                        next()
                    }
                }
                media.setOnErrorListener { _, _, _ ->
                    if (sequence == id) stop()
                    true
                }
                media.prepareAsync()
                return
            } catch (_: java.io.IOException) {
                media.release()
                player = null
            }
        }
        advance = next
        val second = turn % 2 == 1
        cast.getOrNull(turn % 2)?.let { engine?.voice = it }
        engine?.setPitch(if (cast.size == 2) 1f else if (second) .85f else 1.08f)
        engine?.setSpeechRate(if (second) speed * .94f else speed)
        if (engine?.speak(text, TextToSpeech.QUEUE_FLUSH, null, id.toString()) != TextToSpeech.SUCCESS) stop()
    }

    fun stop() {
        sequence++
        advance = null
        highlight?.invoke(-1)
        highlight = null
        player?.release()
        player = null
        engine?.stop()
    }

    fun close() {
        closed = true
        stop()
        engine?.shutdown()
    }
}
