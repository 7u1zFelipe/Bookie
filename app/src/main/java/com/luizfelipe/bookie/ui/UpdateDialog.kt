package com.luizfelipe.bookie.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.luizfelipe.bookie.BookieViewModel
import com.luizfelipe.bookie.BuildConfig
import com.luizfelipe.bookie.UpdateState
import java.io.File

@Composable
fun UpdateDialog(model: BookieViewModel) {
    val open by model.updateDialogOpen.collectAsStateWithLifecycle()
    val state by model.update.collectAsStateWithLifecycle()
    if (!open) return

    val context = LocalContext.current
    val ready = state as? UpdateState.Ready
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        ready?.let { if (model.updater.canInstall()) context.startActivity(model.updater.installIntent(it.apk)) }
    }
    fun install(apk: File) {
        if (model.updater.canInstall()) {
            context.startActivity(model.updater.installIntent(apk))
        } else {
            permission.launch(model.updater.permissionIntent())
        }
    }
    // Com a permissão já dada, o instalador abre assim que o download termina.
    LaunchedEffect(ready?.apk) {
        if (ready != null && model.updater.canInstall()) install(ready.apk)
    }

    AlertDialog(
        onDismissRequest = model::closeUpdateDialog,
        title = {
            Text(
                when (state) {
                    UpdateState.Idle, UpdateState.Checking -> "Procurando atualização"
                    UpdateState.UpToDate -> "Tudo em dia"
                    UpdateState.CheckFailed -> "Não consegui verificar"
                    is UpdateState.Available -> "Tem versão nova!"
                    is UpdateState.Downloading -> "Baixando atualização"
                    is UpdateState.Ready -> "Pronta para instalar"
                }
            )
        },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 320.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                when (val current = state) {
                    UpdateState.Idle, UpdateState.Checking -> LinearProgressIndicator(Modifier.fillMaxWidth())
                    UpdateState.UpToDate ->
                        Text("Você já tem a versão mais recente, a ${BuildConfig.VERSION_NAME}.")
                    UpdateState.CheckFailed -> Text("Confira sua internet e tente de novo.")
                    is UpdateState.Available -> {
                        if (current.downloadFailed) {
                            Text("O download falhou. Tente de novo.", color = MaterialTheme.colorScheme.error)
                        }
                        Text("Bookie ${current.release.version}. Você está na ${BuildConfig.VERSION_NAME}.")
                        if (current.release.notes.isNotBlank()) Text(current.release.notes)
                    }
                    is UpdateState.Downloading -> {
                        LinearProgressIndicator(progress = { current.progress }, modifier = Modifier.fillMaxWidth())
                        Text("${(current.progress * 100).toInt()}%")
                    }
                    is UpdateState.Ready -> Text(
                        if (model.updater.canInstall()) {
                            "Seus livros continuam salvos depois de atualizar."
                        } else {
                            "O Android vai pedir para você permitir que o Bookie instale atualizações. " +
                                "Seus livros continuam salvos."
                        }
                    )
                }
            }
        },
        confirmButton = {
            when (val current = state) {
                is UpdateState.Available -> Button(onClick = model::downloadUpdate) { Text("Atualizar") }
                is UpdateState.Ready -> Button(onClick = { install(current.apk) }) { Text("Instalar") }
                UpdateState.CheckFailed ->
                    Button(onClick = { model.checkForUpdate(silent = false) }) { Text("Tentar de novo") }
                else -> TextButton(onClick = model::closeUpdateDialog) { Text("Fechar") }
            }
        },
        dismissButton = {
            if (state is UpdateState.Available || state is UpdateState.Ready || state is UpdateState.CheckFailed) {
                TextButton(onClick = model::closeUpdateDialog) { Text("Agora não") }
            }
        },
    )
}
