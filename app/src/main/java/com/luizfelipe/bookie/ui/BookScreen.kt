package com.luizfelipe.bookie.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.luizfelipe.bookie.BookieViewModel
import com.luizfelipe.bookie.data.Book
import com.luizfelipe.bookie.data.Comment
import com.luizfelipe.bookie.data.ReadingStatus
import java.text.DateFormat
import java.time.Year
import java.util.Date
import java.util.Locale

@Composable
fun BookScreen(model: BookieViewModel, book: Book, onBack: () -> Unit) {
    var askDelete by rememberSaveable { mutableStateOf(false) }
    var draft by rememberSaveable { mutableStateOf("") }
    var editing by remember { mutableStateOf<Comment?>(null) }
    var deleting by remember { mutableStateOf<Comment?>(null) }
    var editingYear by rememberSaveable { mutableStateOf(false) }
    val focus = LocalFocusManager.current

    Column(
        Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.fillMaxWidth()) {
            Box(Modifier.fillMaxWidth().height(230.dp).gingham())
            Row(Modifier.fillMaxWidth().statusBarsPadding().padding(4.dp)) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Voltar", tint = Pink.Berry)
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { askDelete = true }) {
                    Icon(Icons.Rounded.Delete, "Tirar da estante", tint = Pink.Berry)
                }
            }
            Cover(
                model.coverModel(book),
                book.title,
                Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 32.dp)
                    .shadow(10.dp, MaterialTheme.shapes.small, ambientColor = Pink.Berry, spotColor = Pink.Berry)
                    .size(160.dp, 240.dp),
                corner = 14.dp,
            )
        }

        Text(
            book.title,
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(start = 28.dp, end = 28.dp, top = 18.dp),
        )
        if (book.author.isNotBlank()) {
            Text(
                book.author,
                style = MaterialTheme.typography.bodyLarge,
                color = Pink.Mauve,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 2.dp),
            )
        }

        Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ReadingStatus.entries.forEach { status ->
                PinkChip(status.label, selected = book.status == status) {
                    model.setStatus(book.id, status)
                }
            }
        }

        if (book.status == ReadingStatus.READ) {
            TextButton(onClick = { editingYear = true }) {
                Text(book.readYear?.let { "Lido em $it" } ?: "Em que ano você leu?")
                Icon(Icons.Rounded.Edit, "Trocar ano", Modifier.padding(start = 6.dp).size(16.dp))
            }
        }

        Spacer(Modifier.height(10.dp))
        HeartsInput(book.rating, onChange = { rating -> model.updateBook(book.id) { it.copy(rating = rating) } })
        Text(
            if (book.rating == 0f) "Toque nos corações para dar sua nota" else ratingText(book.rating),
            style = MaterialTheme.typography.titleSmall,
            color = if (book.rating == 0f) Pink.Mauve else Pink.Berry,
            modifier = Modifier.padding(top = 4.dp),
        )

        Column(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Comentários", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text("O que você está achando?") },
                minLines = 2,
                shape = MaterialTheme.shapes.medium,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Pink.Milk,
                    unfocusedContainerColor = Pink.Milk,
                    unfocusedBorderColor = Pink.Candy,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = {
                    model.saveComment(book.id, null, draft)
                    draft = ""
                    focus.clearFocus()
                },
                enabled = draft.isNotBlank(),
                modifier = Modifier.align(Alignment.End),
            ) { Text("Comentar") }

            book.comments.forEach { comment ->
                CommentCard(comment, onEdit = { editing = comment }, onDelete = { deleting = comment })
            }
        }
    }

    if (askDelete) {
        ConfirmDialog(
            title = "Tirar da estante?",
            message = "A nota e os comentários de “${book.title}” também serão apagados.",
            confirm = "Tirar",
            onDismiss = { askDelete = false },
        ) {
            askDelete = false
            onBack()
            model.removeBook(book.id)
        }
    }
    deleting?.let { comment ->
        ConfirmDialog(
            title = "Apagar comentário?",
            message = "Não dá para recuperar depois.",
            confirm = "Apagar",
            onDismiss = { deleting = null },
        ) {
            model.removeComment(book.id, comment.id)
            deleting = null
        }
    }
    if (editingYear) {
        YearDialog(book.readYear ?: Year.now().value, onDismiss = { editingYear = false }) { year ->
            model.updateBook(book.id) { it.copy(readYear = year) }
            editingYear = false
        }
    }
    editing?.let { comment ->
        EditDialog(comment, onDismiss = { editing = null }) {
            model.saveComment(book.id, comment.id, it)
            editing = null
        }
    }
}

@Composable
private fun CommentCard(comment: Comment, onEdit: () -> Unit, onDelete: () -> Unit) {
    val date = remember(comment.createdAt) {
        DateFormat.getDateInstance(DateFormat.LONG, Locale.forLanguageTag("pt-BR")).format(Date(comment.createdAt))
    }
    Column(
        Modifier
            .fillMaxWidth()
            .background(Pink.Milk, MaterialTheme.shapes.medium)
            .padding(start = 16.dp, top = 14.dp, end = 6.dp, bottom = 4.dp),
    ) {
        SelectionContainer(Modifier.padding(end = 10.dp)) {
            Text(comment.text, style = MaterialTheme.typography.bodyLarge)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                date,
                style = MaterialTheme.typography.bodySmall,
                color = Pink.Mauve,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onEdit) {
                Icon(Icons.Rounded.Edit, "Editar comentário", Modifier.size(19.dp), tint = Pink.Mauve)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.Delete, "Apagar comentário", Modifier.size(19.dp), tint = Pink.Mauve)
            }
        }
    }
}

@Composable
private fun ConfirmDialog(
    title: String,
    message: String,
    confirm: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = { Button(onClick = onConfirm) { Text(confirm) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

@Composable
private fun YearDialog(initial: Int, onDismiss: () -> Unit, onSave: (Int) -> Unit) {
    var text by rememberSaveable { mutableStateOf(initial.toString()) }
    val year = text.toIntOrNull()?.takeIf { it in 1900..Year.now().value }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Lido em que ano?") },
        text = {
            OutlinedTextField(
                text, { value -> text = value.filter { it.isDigit() }.take(4) },
                label = { Text("Ano") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
        },
        confirmButton = { Button(onClick = { year?.let(onSave) }, enabled = year != null) { Text("Salvar") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

@Composable
private fun EditDialog(comment: Comment, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var text by rememberSaveable(comment.id) { mutableStateOf(comment.text) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar comentário") },
        text = {
            OutlinedTextField(
                text, { text = it },
                minLines = 3,
                shape = MaterialTheme.shapes.medium,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            )
        },
        confirmButton = { Button(onClick = { onSave(text) }, enabled = text.isNotBlank()) { Text("Salvar") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}
