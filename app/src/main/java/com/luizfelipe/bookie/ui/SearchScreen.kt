package com.luizfelipe.bookie.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.luizfelipe.bookie.BookieViewModel
import com.luizfelipe.bookie.SearchState
import com.luizfelipe.bookie.data.Book
import com.luizfelipe.bookie.search.FoundBook
import com.luizfelipe.bookie.search.bookKey

@Composable
fun SearchScreen(
    model: BookieViewModel,
    books: List<Book>,
    onBack: () -> Unit,
    onOpen: (String) -> Unit,
) {
    val query by model.query.collectAsStateWithLifecycle()
    val state by model.search.collectAsStateWithLifecycle()
    // O texto fica aqui para o cursor nunca pular enquanto se digita.
    var text by rememberSaveable { mutableStateOf(query) }
    var manual by rememberSaveable { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val owned = remember(books) { books.associate { bookKey(it.title, it.author) to it.id } }

    LaunchedEffect(Unit) { focus.requestFocus() }
    LaunchedEffect(text) { model.setQuery(text) }

    Column(Modifier.fillMaxSize().imePadding()) {
        Column(Modifier.fillMaxWidth().gingham().statusBarsPadding().padding(bottom = 28.dp)) {
            Row(Modifier.padding(start = 4.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Voltar", tint = Pink.Berry)
                }
                Text("Adicionar livro", style = MaterialTheme.typography.headlineSmall, color = Pink.Berry)
            }
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text("Nome do livro") },
                leadingIcon = { Icon(Icons.Rounded.Search, null, tint = Pink.Berry) },
                trailingIcon = {
                    if (text.isNotEmpty()) {
                        IconButton(onClick = { text = "" }) { Icon(Icons.Rounded.Clear, "Limpar") }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(50),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Search,
                ),
                keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Pink.Milk,
                    unfocusedContainerColor = Pink.Milk,
                    unfocusedBorderColor = Pink.Candy,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 8.dp)
                    .focusRequester(focus),
            )
        }

        when (val current = state) {
            SearchState.Idle -> Hint("Pode ser só o título, ou o título com o nome de quem escreveu.") {
                TextButton(onClick = { manual = true }) { Text("Adicionar sem buscar") }
            }

            SearchState.Loading -> Hint("Procurando…", loading = true)

            SearchState.Failed -> Hint("Não consegui buscar. Confira sua internet.") {
                Button(onClick = model::retrySearch) { Text("Tentar de novo") }
                TextButton(onClick = { manual = true }) { Text("Adicionar sem buscar") }
            }

            is SearchState.Results -> if (current.books.isEmpty()) {
                Hint("Não achei nenhum livro com esse nome.") {
                    Button(onClick = { manual = true }) { Text("Adicionar por conta própria") }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 24.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(current.books, key = { it.key }) { found ->
                        ResultRow(found, inShelf = found.key in owned) {
                            keyboard?.hide()
                            onOpen(owned[found.key] ?: model.addFound(found))
                        }
                    }
                    item {
                        TextButton(
                            onClick = { manual = true },
                            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(top = 8.dp),
                        ) { Text("Não é nenhum desses") }
                    }
                }
            }
        }
    }

    if (manual) {
        ManualDialog(
            initialTitle = text,
            onDismiss = { manual = false },
            onSave = { title, author, cover ->
                manual = false
                onOpen(model.addManual(title, author, cover))
            },
        )
    }
}

@Composable
private fun Hint(message: String, loading: Boolean = false, actions: @Composable () -> Unit = {}) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 36.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (loading) CircularProgressIndicator(color = Pink.Gum, trackColor = Pink.Petal)
        Text(
            message,
            style = MaterialTheme.typography.bodyLarge,
            color = Pink.Mauve,
            textAlign = TextAlign.Center,
        )
        actions()
    }
}

@Composable
private fun ResultRow(found: FoundBook, inShelf: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClickLabel = if (inShelf) "Abrir livro" else "Adicionar à estante", onClick = onClick)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Cover(found.thumbUrl, found.title, Modifier.size(64.dp, 96.dp), corner = 8.dp)
        Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
            Text(
                found.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                listOfNotNull(found.author.ifBlank { null }, found.year).joinToString(", "),
                style = MaterialTheme.typography.bodySmall,
                color = Pink.Mauve,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (inShelf) {
                Text(
                    "Já está na estante",
                    style = MaterialTheme.typography.labelSmall,
                    color = Pink.Berry,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun ManualDialog(
    initialTitle: String,
    onDismiss: () -> Unit,
    onSave: (String, String, Uri?) -> Unit,
) {
    var title by rememberSaveable { mutableStateOf(initialTitle) }
    var author by rememberSaveable { mutableStateOf("") }
    var cover by rememberSaveable { mutableStateOf<Uri?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) {
        if (it != null) cover = it
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Novo livro") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    title, { title = it },
                    label = { Text("Título") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                )
                OutlinedTextField(
                    author, { author = it },
                    label = { Text("Autor(a)") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (cover != null) Cover(cover, title, Modifier.size(48.dp, 72.dp), corner = 8.dp)
                    TextButton(onClick = {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }) {
                        Text(if (cover == null) "Escolher capa da galeria" else "Trocar capa")
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(title, author, cover) }, enabled = title.isNotBlank()) { Text("Adicionar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}
