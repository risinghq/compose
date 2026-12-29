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
    var activeId by remember { mutableStateOf(preferences.getString("account", null)) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val account = activeId

    if (account == null) {
        Text("A little Spanish every day", style = MaterialTheme.typography.displaySmall)
        Text("Practice greetings, order a coffee and find your way around. Your progress stays on this device.")
    } else {
        Text(preferences.getString("email", null) ?: "Signed in")
        key(account) { Practice(preferences, account) }
    }

    OutlinedButton(enabled = !busy, onClick = {
        busy = true
        error = false
        scope.launch {
            try {
                if (account == null) {
                    val learner = accounts.signIn()
                    preferences.edit().putString("email", learner.email)
                        .putString("account", learner.id).apply()
                    activeId = learner.id
                } else {
                    accounts.signOut()
                    preferences.edit().remove("email").remove("account").apply()
                    activeId = null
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
private fun Practice(preferences: SharedPreferences, account: String) {
    val total = course.sumOf { it.size }
    var completed by remember { mutableIntStateOf(preferences.getInt(account, 0)) }
    var review by rememberSaveable { mutableIntStateOf(total) }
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
