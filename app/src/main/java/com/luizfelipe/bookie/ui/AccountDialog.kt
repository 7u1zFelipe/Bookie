package com.luizfelipe.bookie.ui

import android.accounts.AccountManager
import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.luizfelipe.bookie.BookieViewModel
import com.luizfelipe.bookie.SyncState
import com.luizfelipe.bookie.sync.GoogleAccount

@Composable
fun AccountDialog(model: BookieViewModel) {
    val open by model.accountDialogOpen.collectAsStateWithLifecycle()
    val state by model.sync.collectAsStateWithLifecycle()
    val consent by model.consent.collectAsStateWithLifecycle()

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        result.data?.getStringExtra(AccountManager.KEY_ACCOUNT_NAME)?.let(model::signIn)
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {
        model.consentFinished(granted = it.resultCode == Activity.RESULT_OK)
    }
    LaunchedEffect(consent) {
        consent?.let {
            model.consentOpened()
            permission.launch(IntentSenderRequest.Builder(it.intentSender).build())
        }
    }
    if (!open) return

    val email = when (val current = state) {
        SyncState.SignedOut -> null
        is SyncState.Syncing -> current.email
        is SyncState.Synced -> current.email
        is SyncState.NeedsConsent -> current.email
        is SyncState.Failed -> current.email
    }

    AlertDialog(
        onDismissRequest = model::closeAccountDialog,
        title = { Text(if (email == null) "Salvar na sua conta" else "Sua conta") },
        text = {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (email != null) Text(email, style = MaterialTheme.typography.titleSmall, color = Pink.Plum)
                when (val current = state) {
                    SyncState.SignedOut -> Text(
                        "Entre com o Google para guardar livros, notas e comentários no seu Drive. " +
                            "Ao trocar de celular, é só entrar de novo."
                    )
                    is SyncState.Syncing -> {
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                        Text("Sincronizando…")
                    }
                    is SyncState.Synced -> Text("Estante salva no seu Drive. As próximas mudanças vão sozinhas.")
                    is SyncState.NeedsConsent ->
                        Text("Falta permitir que o Bookie guarde a estante no seu Drive.")
                    is SyncState.Failed -> Text(
                        if (current.refused) {
                            "O Google recusou o acesso. Seus livros continuam salvos neste celular."
                        } else {
                            "Não consegui sincronizar. Confira sua internet. " +
                                "Seus livros continuam salvos neste celular."
                        },
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            when (state) {
                SyncState.SignedOut ->
                    Button(onClick = { picker.launch(GoogleAccount.pickerIntent()) }) { Text("Entrar com Google") }
                is SyncState.Syncing -> TextButton(onClick = model::closeAccountDialog) { Text("Fechar") }
                else -> Button(onClick = { email?.let(model::signIn) }) {
                    Text(
                        when (state) {
                            is SyncState.NeedsConsent -> "Permitir"
                            is SyncState.Failed -> "Tentar de novo"
                            else -> "Sincronizar agora"
                        }
                    )
                }
            }
        },
        dismissButton = {
            when (state) {
                SyncState.SignedOut -> TextButton(onClick = model::closeAccountDialog) { Text("Agora não") }
                is SyncState.Syncing -> Unit
                else -> TextButton(onClick = model::signOut) { Text("Sair da conta") }
            }
        },
    )
}
