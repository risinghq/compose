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

    fun playAll(lines: List<Line>, active: (Int) -> Unit) {
        stop()
        highlight = active
        fun play(index: Int) {
            if (index == lines.size) return stop()
            active(index)
            playClip(lines[index].target, 1f) { play(index + 1) }
        }
        play(0)
    }

    fun playLine(text: String, speed: Float = 1f) {
        stop()
        playClip(text, speed) { stop() }
    }

    private fun playClip(text: String, speed: Float, next: () -> Unit) {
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
        engine?.setSpeechRate(speed)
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
