package com.risinghq.brisa

import android.content.SharedPreferences
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.risinghq.accounts.LearnerAccount

@Composable
fun Studio(course: Course, prefs: SharedPreferences, account: LearnerAccount?, message: String, busy: Boolean,
    tab: Int, selectTab: (Int) -> Unit,
    completed: (Course) -> Int, switch: (Course) -> Unit, login: (Boolean) -> Unit) {
    var step by remember { mutableIntStateOf(prefs.getInt("step", 0)) }
    var misses by remember { mutableStateOf(prefs.getStringSet("misses", emptySet()).orEmpty().map(String::toInt).toSet()) }
    var recall by remember {
        mutableStateOf(course.tasks.indices.filter { prefs.contains("due-$it") }.associateWith {
            Recall(prefs.getInt("stage-$it", 0), prefs.getLong("due-$it", 0))
        })
    }
    var session by rememberSaveable { mutableStateOf<IntArray?>(null) }
    var practicing by rememberSaveable { mutableStateOf(false) }
    var syncing by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    var attempts by remember { mutableIntStateOf(0) }
    val current = course.starts.indexOfLast { it <= step }

    LaunchedEffect(account, step, attempts) {
        if (course != spanish) return@LaunchedEffect
        val token = account?.token ?: return@LaunchedEffect
        syncing = true
        val result = syncProgress(token, step)
        syncing = false
        failed = result == null
        if (result != null && result > step && result <= course.tasks.size) {
            step = result
            prefs.edit().putInt("step", result).apply()
        }
    }

    if (practicing) {
        PicturePractice(course) { practicing = false }
        return
    }

    val queue = session
    if (queue != null) {
        BackHandler { session = null }
        Broadcast(course, queue, exit = { session = null }) { index, finished, firstTry ->
            val record = (recall[index] ?: Recall()).after(firstTry, System.currentTimeMillis())
            recall = recall + (index to record)
            misses = if (record.stage > 0) misses - index else misses + index
            if (finished && index == step) step++
            prefs.edit().putInt("step", step)
                .putLong("due-$index", record.due).putInt("stage-$index", record.stage)
                .putStringSet("misses", misses.map(Int::toString).toSet()).apply()
        }
        return
    }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        CourseHeader(course, step, completed, switch)
        AnimatedContent(tab, Modifier.weight(1f).fillMaxWidth(), transitionSpec = {
            fadeIn(tween(200)) togetherWith fadeOut(tween(110))
        }) { page ->
            when (page) {
                0 -> Journey(course, step, prefs) { session = it }
                1 -> Review(course, step, misses, recall, pictures = { practicing = true }) { session = it }
                else -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Your profile", style = brisaType.headlineLarge)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Maru(Cue.Listening, Modifier.size(92.dp))
                        Text(account?.email ?: "Guest", Modifier.padding(start = 12.dp), style = brisaType.titleLarge)
                    }
                    ProfileProgress(course, current, step)
                    Text("Account", style = brisaType.titleLarge)
                    Text(when {
                        course != spanish -> "${course.name} progress is saved on this phone."
                        account == null -> "Sign in with Google to save your place across devices. Missed lines stay on this phone."
                        account.token == null -> "Reconnect Google to sync your progress."
                        syncing -> "Saving progress…"
                        failed -> "Saved locally. If retry fails, sign out and back in."
                        else -> "Progress synced"
                    }, color = quiet)
                    if (failed) TextButton(onClick = { attempts++ }) { Text("Retry") }
                    if (account != null && account.token == null) {
                        Action("Reconnect Google", !busy) { login(false) }
                    }
                    Action(if (account == null) "Sign in with Google" else "Sign out", !busy) { login(account != null) }
                    if (message.isNotEmpty()) Text(message)
                }
            }
        }
        Navigation(tab, selectTab)
    }
}

@Composable
private fun ProfileProgress(course: Course, episodes: Int, step: Int) {
    Column(Modifier.fillMaxWidth().background(mist, RoundedCornerShape(22.dp)).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("${course.name} progress", style = brisaType.titleLarge)
        Text("$episodes of ${course.scenes.size} episodes complete", color = quiet)
        LinearProgressIndicator(progress = { step.toFloat() / course.tasks.size },
            modifier = Modifier.fillMaxWidth().height(10.dp), trackColor = lineColor, drawStopIndicator = {})
        Text("$step of ${course.tasks.size} turns   ·   ${step * 10} XP", style = brisaType.labelLarge, color = teal)
    }
}
