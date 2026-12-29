package com.risinghq.accounts

import android.app.Activity
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

class LearnerAccount(val id: String, val email: String, val token: String)

class GoogleAccounts(private val activity: Activity, private val clientId: String) {
    private val manager = CredentialManager.create(activity)

    suspend fun signIn(): LearnerAccount {
        val option = GetSignInWithGoogleOption.Builder(clientId).build()
        val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
        val result = manager.getCredential(activity, request)
        val google = GoogleIdTokenCredential.createFrom(result.credential.data)
        return LearnerAccount(requireNotNull(google.uniqueId), google.email.orEmpty(), google.idToken)
    }

    suspend fun signOut() {
        manager.clearCredentialState(ClearCredentialStateRequest())
    }
}
