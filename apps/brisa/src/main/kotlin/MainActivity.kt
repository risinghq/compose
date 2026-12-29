package com.risinghq.brisa

import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.risinghq.accounts.GoogleAccounts
import com.risinghq.accounts.LearnerAccount
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private const val clientId = "366344968940-at41uv710p3ajkm9lrpk73jpl5c7o8ka.apps.googleusercontent.com"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val accounts = GoogleAccounts(this, clientId)
        val preferences = getSharedPreferences("learners", MODE_PRIVATE)
        setContent {
            MaterialTheme(lightColorScheme(primary = Color(0xff00685c))) {
                Surface(color = Color(0xfffff8eb)) {
                    Column(
                        Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState())
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text("Brisa", style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black)
                        Learner(accounts, preferences)
                    }
                }
            }
        }
    }
}

@Composable
private fun Learner(accounts: GoogleAccounts, preferences: SharedPreferences) {
    var session by remember { mutableStateOf<LearnerAccount?>(null) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val account = session

    if (account == null) {
        Text("A little Spanish every day", style = MaterialTheme.typography.displaySmall)
        Text("Practice greetings, order a coffee and find your way around. Sign in to sync your progress across devices.")
    } else {
        Text(account.email)
        key(account.id) { Practice(preferences, account) }
    }

    OutlinedButton(enabled = !busy, onClick = {
        busy = true
        error = false
        scope.launch {
            try {
                if (account == null) {
                    session = accounts.signIn()
                } else {
                    accounts.signOut()
                    session = null
                }
            } catch (_: GetCredentialCancellationException) {
                // Closing the account picker leaves the learner on this screen.
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                error = true
            } finally {
                busy = false
            }
        }
    }) { Text(if (account == null) "Sign in with Google" else "Sign out") }
    if (error) Text("Google couldn’t complete that request. Try again.")
}

@Composable
private fun Practice(preferences: SharedPreferences, learner: LearnerAccount) {
    val account = learner.id
    val total = course.sumOf { it.size }
    var completed by remember { mutableIntStateOf(preferences.getInt(account, 0)) }
    var review by rememberSaveable { mutableIntStateOf(total) }
    var syncError by remember { mutableStateOf(false) }
    var retry by remember { mutableIntStateOf(0) }
    LaunchedEffect(completed, retry) {
        syncError = false
        val synced = syncProgress(learner.token, completed)
        if (synced == null) syncError = true
        else if (synced > completed) {
            completed = synced
            preferences.edit().putInt(account, completed).apply()
        }
    }
    if (syncError) {
        Text("Saved on this device. If sync keeps failing, sign out and sign in again.")
        TextButton(onClick = { retry++ }) { Text("Retry sync") }
    }
    val reviewing = completed >= total
    val step = if (reviewing) review else completed
    if (step >= total) {
        Text("Course complete!", style = MaterialTheme.typography.displaySmall)
        Text("You practiced all nine phrases in both directions.")
        Button(onClick = { review = 0 }) { Text("Practice again") }
        return
    }

    var index = step
    val lesson = course.first {
        if (index < it.size) true else {
            index -= it.size
            false
        }
    }
    val question = remember(step) { lesson.question(index) }
    var selected by remember(step) { mutableStateOf<String?>(null) }
    val correct = selected == question.answer

    Text("SPANISH   /   ${lesson.title}   ·   ${step + 1} of $total")
    LinearProgressIndicator(progress = { step.toFloat() / total }, modifier = Modifier.fillMaxWidth())
    Text("Choose the translation")
    Text(question.prompt, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
    question.choices.forEach { choice ->
        OutlinedButton(onClick = { selected = choice }, enabled = !correct, modifier = Modifier.fillMaxWidth()) {
            Text(choice, style = MaterialTheme.typography.titleMedium)
        }
    }
    if (correct) {
        Text("Correct!  ${question.answer}")
        Button(onClick = {
            if (reviewing) review = step + 1
            else {
                completed = step + 1
                preferences.edit().putInt(account, completed).apply()
                if (completed == total) review = total
            }
        }) { Text("Continue") }
    } else if (selected != null) {
        Text("Try again. “$selected” means something else.", color = MaterialTheme.colorScheme.error)
    }
}
