package com.risinghq.brisa

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.lifecycle.ViewModel
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.risinghq.accounts.GoogleAccounts
import com.risinghq.accounts.LearnerAccount
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private const val clientId = "366344968940-at41uv710p3ajkm9lrpk73jpl5c7o8ka.apps.googleusercontent.com"
val ink = Color(0xff172e45)
val teal = Color(0xff00685c)
val cream = Color(0xfffff8eb)

class AccountState : ViewModel() {
    var learner by mutableStateOf<LearnerAccount?>(null)
}

class MainActivity : ComponentActivity() {
    private val state by viewModels<AccountState>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val accounts = GoogleAccounts(this, clientId)
        setContent {
            MaterialTheme(lightColorScheme(primary = teal, background = cream, surface = cream, onSurface = ink)) {
                Surface(Modifier.fillMaxSize()) {
                    val scope = rememberCoroutineScope()
                    var message by remember { mutableStateOf("") }
                    var busy by remember { mutableStateOf(false) }
                    val account = state.learner
                    val preferences = getSharedPreferences("radio-${account?.id ?: "guest"}", MODE_PRIVATE)
                    key(account?.id) {
                        Studio(preferences, account, message, busy) {
                            busy = true
                            scope.launch {
                                try {
                                    if (account == null) {
                                        val learner = accounts.signIn()
                                        val guest = getSharedPreferences("radio-guest", MODE_PRIVATE)
                                        val target = getSharedPreferences("radio-${learner.id}", MODE_PRIVATE)
                                        val progress = maxOf(guest.getInt("step", 0), target.getInt("step", 0))
                                        val misses = guest.getStringSet("misses", emptySet()).orEmpty() +
                                            target.getStringSet("misses", emptySet()).orEmpty()
                                        target.edit().putInt("step", progress).putStringSet("misses", misses).apply()
                                        guest.edit().remove("step").remove("misses").apply()
                                        state.learner = learner
                                    } else {
                                        accounts.signOut()
                                        state.learner = null
                                    }
                                    message = ""
                                } catch (cancelled: CancellationException) {
                                    throw cancelled
                                } catch (_: Exception) {
                                    message = "Google sign-in did not finish. Please try again."
                                } finally {
                                    busy = false
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
