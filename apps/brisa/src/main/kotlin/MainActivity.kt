package com.risinghq.brisa

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.lifecycle.ViewModel
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.risinghq.accounts.GoogleAccounts
import com.risinghq.accounts.LearnerAccount
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private const val clientId = "366344968940-at41uv710p3ajkm9lrpk73jpl5c7o8ka.apps.googleusercontent.com"

class AccountState : ViewModel() {
    var learner by mutableStateOf<LearnerAccount?>(null)
}

class MainActivity : ComponentActivity() {
    private val state by viewModels<AccountState>()

    private fun transferGuestProgress(course: Course, owner: String) {
        val guest = getSharedPreferences(course.progressFile("guest"), MODE_PRIVATE)
        val target = getSharedPreferences(course.progressFile(owner), MODE_PRIVATE)
        val progress = maxOf(guest.getInt("step", 0), target.getInt("step", 0))
        val misses = guest.getStringSet("misses", emptySet()).orEmpty() +
            target.getStringSet("misses", emptySet()).orEmpty()
        target.edit().putInt("step", progress).putStringSet("misses", misses).apply()
        guest.edit().remove("step").remove("misses").apply()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val accounts = GoogleAccounts(this, clientId)
        val profile = getSharedPreferences("active-profile", MODE_PRIVATE)
        if (state.learner == null) {
            profile.getString("id", null)?.let { id ->
                state.learner = LearnerAccount(id, profile.getString("email", null).orEmpty())
            }
        }
        setContent {
            var classic by rememberSaveable { mutableStateOf(false) }
            if (!classic) {
                Oido { classic = true }
                return@setContent
            }
            androidx.activity.compose.BackHandler { classic = false }
            MaterialTheme(lightColorScheme(primary = teal, background = Color.White, surface = Color.White, onSurface = ink), typography = brisaType) {
                Surface(Modifier.fillMaxSize()) {
                    val scope = rememberCoroutineScope()
                    var message by remember { mutableStateOf("") }
                    var busy by remember { mutableStateOf(false) }
                    val account = state.learner
                    LaunchedEffect(account?.id) {
                        if (account == null || account.token != null) return@LaunchedEffect
                        busy = true
                        try {
                            val fresh = accounts.signIn(restoring = true)
                            if (fresh.id == account.id) state.learner = fresh
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (_: Exception) {
                            message = "Your progress is available offline."
                        } finally {
                            busy = false
                        }
                    }
                    val settings = getSharedPreferences("courses", MODE_PRIVATE)
                    var tag by remember { mutableStateOf(settings.getString("language", spanish.tag)) }
                    val course = courses.firstOrNull { it.tag == tag } ?: spanish
                    val owner = account?.id ?: "guest"
                    fun progress(item: Course) = getSharedPreferences(item.progressFile(owner), MODE_PRIVATE)
                    var tab by rememberSaveable(owner) { mutableIntStateOf(0) }
                    key(owner, course.tag) {
                        Studio(course, progress(course), account, message, busy, tab, { tab = it },
                            completed = { progress(it).getInt("step", 0) },
                            switch = {
                                tag = it.tag
                                settings.edit().putString("language", it.tag).apply()
                            }) { signOut ->
                            busy = true
                            scope.launch {
                                try {
                                    if (!signOut) {
                                        val learner = accounts.signIn()
                                        require(account == null || learner.id == account.id)
                                        courses.forEach { transferGuestProgress(it, learner.id) }
                                        profile.edit().putString("id", learner.id).putString("email", learner.email).apply()
                                        state.learner = learner
                                    } else {
                                        accounts.signOut()
                                        profile.edit().clear().apply()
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
