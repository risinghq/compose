package com.risinghq.accounts

import android.app.Activity
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GetGoogleIdOption

class LearnerAccount(val id: String, val email: String, val token: String? = null)

class GoogleAccounts(private val activity: Activity, private val clientId: String) {
    private val manager = CredentialManager.create(activity)

    suspend fun signIn(restoring: Boolean = false): LearnerAccount {
        val option = if (restoring) {
            GetGoogleIdOption.Builder().setServerClientId(clientId)
                .setFilterByAuthorizedAccounts(true).setAutoSelectEnabled(true).build()
        } else GetSignInWithGoogleOption.Builder(clientId).build()
        val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
        val result = manager.getCredential(activity, request)
        val google = GoogleIdTokenCredential.createFrom(result.credential.data)
        return LearnerAccount(requireNotNull(google.uniqueId), google.email.orEmpty(), google.idToken)
    }

    suspend fun signOut() {
        manager.clearCredentialState(ClearCredentialStateRequest())
    }
}
