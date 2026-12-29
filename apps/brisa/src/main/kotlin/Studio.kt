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
fun Studio(prefs: SharedPreferences, account: LearnerAccount?, message: String, busy: Boolean, login: () -> Unit) {
    var step by remember { mutableIntStateOf(prefs.getInt("step", 0)) }
    var misses by remember { mutableStateOf(prefs.getStringSet("misses", emptySet()).orEmpty().map(String::toInt).toSet()) }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var session by rememberSaveable { mutableStateOf<IntArray?>(null) }
    var syncing by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    var attempts by remember { mutableIntStateOf(0) }
    val current = starts.indexOfLast { it <= step }
    val tabs = listOf("Journey", "Review", "Profile")

    LaunchedEffect(account, step, attempts) {
        if (account == null) return@LaunchedEffect
        syncing = true
        val result = syncProgress(account.token, step)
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

    Column(Modifier.safeDrawingPadding().fillMaxSize()) {
        AnimatedContent(tab, Modifier.weight(1f).fillMaxWidth(), transitionSpec = {
            fadeIn(tween(200)) togetherWith fadeOut(tween(110))
        }) { page ->
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("BRISA    /    SPANISH                                       ${step * 10} XP",
                    style = MaterialTheme.typography.labelLarge, color = teal)
                when (page) {
                    0 -> {
                        Column(Modifier.clip(RoundedCornerShape(26.dp))) {
                            Skyline()
                            Surface(color = ink, contentColor = cream, modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("RADIO MAR     •     LIMA, PERU", style = MaterialTheme.typography.labelMedium)
                                    Text(scenes.getOrNull(current)?.title ?: "Season complete",
                                        style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                                    Text(scenes.getOrNull(current)?.goal ?: "All twelve episodes are on the air.")
                                    Button(onClick = {
                                        session = if (step == course.size) course.indices.shuffled().take(24).toIntArray()
                                            else (step until starts[current + 1]).toList().toIntArray()
                                    }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xffffcb79), contentColor = ink)) {
                                        Text(when {
                                            step == 0 -> "Start the story"
                                            step == course.size -> "Mix all episodes"
                                            else -> "Continue episode ${current + 1}"
                                        })
                                    }
                                }
                            }
                        }
                        Text("Season one", style = MaterialTheme.typography.titleLarge)
                        scenes.forEachIndexed { index, scene ->
                            val count = (step - starts[index]).coerceIn(0, episodes[index].size)
                            OutlinedCard(onClick = {
                                val from = if (index == current) step else starts[index]
                                session = (from until starts[index + 1]).toList().toIntArray()
                            }, enabled = index <= current, modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("${index + 1}    ${scene.title}", fontWeight = FontWeight.Bold)
                                    Text(scene.goal)
                                    Text(when {
                                        index < current -> "Completed   ·   Replay"
                                        index == current -> "$count of ${episodes[index].size} turns"
                                        else -> "Unlock after episode $index"
                                    }, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                    1 -> {
                        Text("Review studio", style = MaterialTheme.typography.headlineLarge)
                        Text("Missed lines stay here until you recall them without help.")
                        Button(enabled = misses.isNotEmpty(), onClick = { session = misses.shuffled().toIntArray() }) {
                            Text("Review mistakes  ·  ${misses.size}")
                        }
                        Mode.entries.forEach { mode ->
                            val pool = course.indices.filter { it < step && course[it].mode == mode }
                            OutlinedButton(enabled = pool.isNotEmpty(),
                                onClick = { session = pool.shuffled().take(24).toIntArray() }) {
                                Text("$mode   ·   ${pool.size} lines")
                            }
                        }
                    }
                    else -> {
                        Text(account?.email ?: "Guest", style = MaterialTheme.typography.headlineMedium)
                        Text("$current of ${scenes.size} episodes complete")
                        Text("$step of ${course.size} turns   ·   ${step * 10} XP")
                        Text(when {
                            account == null -> "Sign in to move your guest progress to Google. Review lists stay on this device."
                            syncing -> "Saving progress…"
                            failed -> "Saved locally. If retry fails, sign out and back in."
                            else -> "Progress synced"
                        })
                        if (failed) TextButton(onClick = { attempts++ }) { Text("Retry") }
                        Button(enabled = !busy, onClick = login) {
                            Text(if (account == null) "Sign in with Google" else "Sign out")
                        }
                        if (message.isNotEmpty()) Text(message)
                    }
                }
            }
        }
        PrimaryTabRow(selectedTabIndex = tab) {
            tabs.forEachIndexed { index, name ->
                Tab(selected = index == tab, onClick = { tab = index }, text = { Text(name) })
            }
        }
    }
}
