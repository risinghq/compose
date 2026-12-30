package com.risinghq.brisa

import android.app.*
import android.content.*
import android.media.*
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.*
import androidx.compose.runtime.*
import java.io.File

class ListeningService : Service() {
    inner class Connection : Binder() {
        val service get() = this@ListeningService
    }

    override fun onBind(intent: Intent) = Connection()
    val prefs by lazy { getSharedPreferences("oido", MODE_PRIVATE) }
    var catalogue by mutableStateOf(mysteries)
    private val audio by lazy { getSystemService(AudioManager::class.java) }
    private val handler = Handler(Looper.getMainLooper())
    private val focus = AudioManager.OnAudioFocusChangeListener { if (it < 0) pause() }
    private lateinit var session: MediaSession
    private var player: MediaPlayer? = null
    var story by mutableStateOf<Story?>(null)
        private set
    var turns by mutableStateOf(emptyList<Turn>())
        private set
    var position by mutableIntStateOf(0)
        private set
    var duration by mutableIntStateOf(0)
        private set
    var playing by mutableStateOf(false)
        private set
    var guided by mutableStateOf(false)
    var question by mutableStateOf<Prompt?>(null)
    var finished by mutableStateOf(false)
    var fixedSpeed by mutableStateOf<Float?>(null)
        private set
    var speed by mutableFloatStateOf(listeningRate(0, null))
        private set
    private var until: Int? = null
    private var resumePoint = 0
    private var lastSave = 0
    private val unplugged = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = pause()
    }

    override fun onCreate() {
        super.onCreate()
        fixedSpeed = prefs.getFloat("fixedSpeed", 0f).takeIf { it > 0f }
        catalogue = (importedStories() + mysteries).distinctBy { it.id }
        if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel("stories", "Historias", NotificationManager.IMPORTANCE_LOW))
        }
        registerReceiver(unplugged, IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY))
        session = MediaSession(this, "Oído")
        session.setCallback(object : MediaSession.Callback() {
            override fun onPause() = pause()
            override fun onPlay() = play()
            override fun onSeekTo(pos: Long) = seek(pos.toInt())
        })
    }

    fun open(item: Story): Boolean {
        if (story == item) return true
        pause()
        val next = MediaPlayer()
        try {
            val dir = File(filesDir, "stories/" + item.id)
            val file = File(dir, "audio.m4a")
            val rows = if (file.exists()) {
                next.setDataSource(file.path)
                File(dir, "turns.tsv").readLines()
            } else {
                assets.openFd("oido/${item.id}.m4a").use {
                    next.setDataSource(it.fileDescriptor, it.startOffset, it.length)
                }
                assets.open("oido/${item.id}.tsv").bufferedReader().use { it.readLines() }
            }
            val captions = readTurns(rows)
            next.prepare()
            require(captions.last().start < next.duration)
            turns = captions
        } catch (_: Exception) {
            next.release()
            return false
        }
        player?.release()
        player = next
        story = item
        duration = next.duration
        next.setOnCompletionListener {
            if (until == null) {
                finished = true
                position = duration
                prefs.edit().putBoolean("done.${item.id}", true).apply()
            }
            pause()
        }
        prefs.edit().putString("last", item.id).apply()
        session.setMetadata(MediaMetadata.Builder()
            .putString(MediaMetadata.METADATA_KEY_TITLE, item.title)
            .putString(MediaMetadata.METADATA_KEY_ARTIST, "Lateral con Tom Scott")
            .putLong(MediaMetadata.METADATA_KEY_DURATION, duration.toLong()).build())
        seek(prefs.getInt(item.id, 0))
        return true
    }

    fun seek(time: Int) {
        position = time.coerceIn(0, duration)
        until = null
        question = null
        finished = false
        if (Build.VERSION.SDK_INT >= 26) player?.seekTo(position.toLong(), MediaPlayer.SEEK_CLOSEST)
        else player?.seekTo(position)
        save()
        updateSpeed()
    }

    fun sample(index: Int) {
        val cue = turns[index]
        if (until == null) resumePoint = position
        until = cue.end
        player?.seekTo(cue.start)
        position = cue.start
        updateSpeed()
        play()
    }

    fun changeSpeed(value: Float?) {
        fixedSpeed = value
        prefs.edit().putFloat("fixedSpeed", value ?: 0f).apply()
        updateSpeed()
    }

    private fun parameters() = PlaybackParams().setPitch(1f).setSpeed(speed)

    private fun updateSpeed() {
        val rate = listeningRate(position, fixedSpeed)
        if (speed == rate) return
        speed = rate

        if (playing) {
            player?.playbackParams = parameters()
            updateSession(true)
        }
    }

    private fun save() {
        if (until != null) return
        story?.let { prefs.edit().putInt(it.id, if (position >= duration) 0 else position).apply() }
        lastSave = position
    }

    private fun tick() {
        val now = player?.currentPosition ?: return
        if (!playing) return
        val prompt = if (guided && until == null) nextPrompt(story!!.prompts, position, now) else null
        position = now
        if (prompt != null || now >= (until ?: Int.MAX_VALUE)) {
            question = prompt
            pause()
            return
        }
        updateSpeed()
        if (now - lastSave >= 3000) save()
        handler.postDelayed(::tick, 70)
    }

    fun play() {
        val current = player ?: return
        if (playing || question != null) return
        if (position >= duration) seek(0)
        startService(Intent(this, ListeningService::class.java))
        publish(true)
        if (audio.requestAudioFocus(focus, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN)
            != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
            publish(false)
            return
        }
        current.playbackParams = parameters()
        current.start()
        playing = true
        handler.postDelayed(::tick, 70)
    }

    fun pause() {
        if (!playing) return
        handler.removeCallbacksAndMessages(null)
        player?.pause()
        playing = false
        if (until != null) {
            until = null
            position = resumePoint
            updateSpeed()
            player?.seekTo(position)
        }
        save()
        audio.abandonAudioFocus(focus)
        publish(false)
    }

    private fun updateSession(active: Boolean) {
        session.isActive = active
        session.setPlaybackState(PlaybackState.Builder()
            .setActions(PlaybackState.ACTION_PLAY or PlaybackState.ACTION_PAUSE or PlaybackState.ACTION_SEEK_TO)
            .setState(if (active) PlaybackState.STATE_PLAYING else PlaybackState.STATE_PAUSED,
                position.toLong(), speed).build())
    }

    private fun publish(active: Boolean) {
        updateSession(active)
        if (!active) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return
        }
        val launch = PendingIntent.getActivity(this, 0,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP), PendingIntent.FLAG_IMMUTABLE)
        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, "stories")
            else Notification.Builder(this)
        startForeground(42, builder.setContentTitle(story?.title).setContentText("Oído · Lateral")
            .setSmallIcon(android.R.drawable.ic_media_play).setContentIntent(launch)
            .setStyle(Notification.MediaStyle().setMediaSession(session.sessionToken)).build())
    }

    override fun onDestroy() {
        pause()
        unregisterReceiver(unplugged)
        session.release()
        player?.release()
        super.onDestroy()
    }
}
