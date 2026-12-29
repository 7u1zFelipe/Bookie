package com.luizfelipe.bookie.sync

import android.accounts.Account
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.content.edit
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.ClearTokenRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.AccountPicker
import com.google.android.gms.common.api.Scope
import com.google.android.gms.tasks.Task
import java.io.IOException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

sealed interface Access {
    data class Granted(val token: String) : Access
    data class Consent(val intent: PendingIntent) : Access
}

/** Conta Google escolhida. O app só recebe acesso à própria pasta oculta no Drive. */
class GoogleAccount(context: Context) {
    private val client = Identity.getAuthorizationClient(context)
    private val prefs = context.getSharedPreferences("account", Context.MODE_PRIVATE)

    var email: String?
        get() = prefs.getString("email", null)
        set(value) = prefs.edit { putString("email", value) }

    suspend fun authorize(email: String): Access {
        val request = AuthorizationRequest.builder()
            .setRequestedScopes(listOf(Scope("https://www.googleapis.com/auth/drive.appdata")))
            .setAccount(Account(email, GOOGLE))
            .build()
        val result = client.authorize(request).await()
        result.pendingIntent?.takeIf { result.hasResolution() }?.let { return Access.Consent(it) }
        return Access.Granted(result.accessToken ?: throw IOException("O Google não devolveu o acesso"))
    }

    suspend fun forgetToken(token: String) {
        client.clearToken(ClearTokenRequest.builder().setToken(token).build()).await()
    }

    companion object {
        private const val GOOGLE = "com.google"

        fun pickerIntent(): Intent = AccountPicker.newChooseAccountIntent(
            AccountPicker.AccountChooserOptions.Builder()
                .setAllowableAccountsTypes(listOf(GOOGLE))
                .setAlwaysShowAccountPicker(true)
                .build()
        )
    }
}

private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { continuation ->
    addOnCompleteListener { task ->
        val error = task.exception
        when {
            !continuation.isActive -> Unit
            error != null -> continuation.resumeWithException(error)
            task.isCanceled -> continuation.cancel()
            else -> continuation.resume(task.result)
        }
    }
}
