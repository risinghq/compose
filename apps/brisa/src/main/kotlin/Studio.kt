package com.risinghq.brisa

import android.content.SharedPreferences
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.risinghq.accounts.LearnerAccount

@Composable
fun Studio(prefs: SharedPreferences, account: LearnerAccount?, message: String, busy: Boolean, login: (Boolean) -> Unit) {
    var step by remember { mutableIntStateOf(prefs.getInt("step", 0)) }
    var misses by remember { mutableStateOf(prefs.getStringSet("misses", emptySet()).orEmpty().map(String::toInt).toSet()) }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var session by rememberSaveable { mutableStateOf<IntArray?>(null) }
    var syncing by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    var attempts by remember { mutableIntStateOf(0) }
    val current = starts.indexOfLast { it <= step }

    LaunchedEffect(account, step, attempts) {
        val token = account?.token ?: return@LaunchedEffect
        syncing = true
        val result = syncProgress(token, step)
        syncing = false
        failed = result == null
        if (result != null && result > step && result <= course.size) {
            step = result
            prefs.edit().putInt("step", result).apply()
        }
    }

    val queue = session
    if (queue != null) {
        BackHandler { session = null }
        Broadcast(queue, exit = { session = null }) { index, finished, firstTry ->
            misses = if (firstTry) misses - index else misses + index
            if (finished && index == step) step++
            prefs.edit().putInt("step", step)
                .putStringSet("misses", misses.map(Int::toString).toSet()).apply()
        }
        return
    }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        AnimatedContent(tab, Modifier.weight(1f).fillMaxWidth(), transitionSpec = {
            fadeIn(tween(200)) togetherWith fadeOut(tween(110))
        }) { page ->
            if (page == 0) {
                Journey(step) { session = it }
            } else {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(15.dp)) {
                    Text(if (page == 1) "Review studio" else "Your profile", style = brisaType.headlineLarge)
                    Box(Modifier.clip(RoundedCornerShape(24.dp))) {
                        Coast(if (page == 1) Cue.Think else Cue.Listening)
                    }
                    if (page == 1) {
                        Text(if (misses.isEmpty()) "No missed lines yet. Finish a few turns to unlock practice."
                            else "Try these lines again without looking at the script.", color = quiet)
                        if (misses.isNotEmpty()) Action("Review ${misses.size} missed turns") {
                            session = misses.shuffled().toIntArray()
                        }
                        Mode.entries.forEach { mode ->
                            val pool = course.indices.filter { it < step && course[it].mode == mode }
                            OutlinedButton(enabled = pool.isNotEmpty(), modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                onClick = { session = pool.shuffled().take(24).toIntArray() }) {
                                Text(mode.name, Modifier.weight(1f))
                                Text(if (pool.isEmpty()) "Locked" else "${pool.size} lines")
                            }
                        }
                    } else {
                        Text(account?.email ?: "Guest", style = brisaType.titleLarge)
                        Text("$current episodes   •   $step turns   •   ${step * 10} XP", color = teal, style = brisaType.labelLarge)
                        LinearProgressIndicator(progress = { step.toFloat() / course.size },
                            modifier = Modifier.fillMaxWidth().height(10.dp), trackColor = lineColor)
                        Text(when {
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
        }
        Navigation(tab) { tab = it }
    }
}
