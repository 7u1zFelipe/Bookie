package com.luizfelipe.bookie.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.luizfelipe.bookie.BookieViewModel
import com.luizfelipe.bookie.SyncState
import com.luizfelipe.bookie.UpdateState
import com.luizfelipe.bookie.data.Book
import com.luizfelipe.bookie.data.ReadingStatus
import com.luizfelipe.bookie.data.ShelfGroup
import com.luizfelipe.bookie.data.ShelfOrder
import com.luizfelipe.bookie.data.group

@Composable
fun ShelfScreen(
    model: BookieViewModel,
    books: List<Book>?,
    onAdd: () -> Unit,
    onProfile: () -> Unit,
    onOpen: (String) -> Unit,
) {
    var filter by rememberSaveable { mutableStateOf<ReadingStatus?>(null) }
    val update by model.update.collectAsStateWithLifecycle()
    val order by model.order.collectAsStateWithLifecycle()
    val profile by model.profile.collectAsStateWithLifecycle()
    val sync by model.sync.collectAsStateWithLifecycle()
    val syncProblem = sync is SyncState.Failed || sync is SyncState.NeedsConsent
    val hasUpdate = update is UpdateState.Available || update is UpdateState.Ready

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .gingham()
                    .statusBarsPadding()
                    .padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 30.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Mascot(60.dp)
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text("Bookie", style = MaterialTheme.typography.headlineLarge, color = Pink.Berry)
                    Text(
                        when (val count = books?.size) {
                            null, 0 -> "Sua estante de livros"
                            1 -> "1 livro na estante"
                            else -> "$count livros na estante"
                        },
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
                IconButton(onClick = onProfile) {
                    BadgedBox(badge = { if (syncProblem) Badge(containerColor = Pink.Berry) }) {
                        if (profile == null) {
                            Icon(Icons.Rounded.AccountCircle, "Seu perfil", tint = Pink.Berry)
                        } else {
                            ProfilePicture(model, profile, 40.dp, description = "Seu perfil")
                        }
                    }
                }
                IconButton(onClick = model::openUpdateDialog) {
                    BadgedBox(badge = { if (hasUpdate) Badge(containerColor = Pink.Berry) }) {
                        Icon(Icons.Rounded.Refresh, "Atualizações do app", tint = Pink.Berry)
                    }
                }
            }

            when {
                books == null -> Unit
                books.isEmpty() -> EmptyShelf(onAdd)
                else -> {
                    val visible = if (filter == null) books else books.filter { it.status == filter }
                    Filters(books, filter) { filter = it }
                    OrderMenu(order, model::setOrder)
                    if (visible.isEmpty()) {
                        Text(
                            "Nenhum livro marcado como “${filter?.label}” ainda.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Pink.Mauve,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                        )
                    } else {
                        BookGrid(model, order.group(visible), onOpen)
                    }
                }
            }
        }
        if (!books.isNullOrEmpty()) {
            ExtendedFloatingActionButton(
                onClick = onAdd,
                icon = { Icon(Icons.Rounded.Add, "Adicionar livro") },
                text = { Text("Adicionar livro") },
                containerColor = Pink.Berry,
                contentColor = Pink.Milk,
                shape = RoundedCornerShape(50),
                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 16.dp),
            )
        }
    }
}

@Composable
private fun Filters(books: List<Book>, selected: ReadingStatus?, onSelect: (ReadingStatus?) -> Unit) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        (listOf<ReadingStatus?>(null) + ReadingStatus.entries).forEach { status ->
            val count = if (status == null) books.size else books.count { it.status == status }
            PinkChip(
                label = "${status?.label ?: "Todos"} ($count)",
                selected = selected == status,
                onClick = { onSelect(status) },
            )
        }
    }
}

@Composable
private fun OrderMenu(order: ShelfOrder, onSelect: (ShelfOrder) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box(Modifier.padding(start = 8.dp)) {
        TextButton(onClick = { open = true }) {
            Text("Organizar: ${order.label}", style = MaterialTheme.typography.labelMedium)
            Icon(Icons.Rounded.ArrowDropDown, null)
        }
        DropdownMenu(open, onDismissRequest = { open = false }, containerColor = Pink.Milk) {
            ShelfOrder.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.label, style = MaterialTheme.typography.bodyLarge) },
                    trailingIcon = {
                        if (option == order) Icon(Icons.Rounded.Check, "Selecionado", tint = Pink.Berry)
                    },
                    onClick = {
                        open = false
                        onSelect(option)
                    },
                )
            }
        }
    }
}

@Composable
fun PinkChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
        shape = RoundedCornerShape(50),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = Pink.Milk,
            labelColor = Pink.Mauve,
            selectedContainerColor = Pink.Berry,
            selectedLabelColor = Pink.Milk,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = Pink.Candy,
        ),
    )
}

@Composable
private fun BookGrid(model: BookieViewModel, groups: List<ShelfGroup>, onOpen: (String) -> Unit) {
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    LazyVerticalGrid(
        columns = GridCells.Adaptive(100.dp),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = bottom + 96.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        groups.forEach { group ->
            group.title?.let { title ->
                item(key = "ano:$title", span = { GridItemSpan(maxLineSpan) }) {
                    Row(
                        Modifier.animateItem().fillMaxWidth().padding(top = 4.dp).semantics(mergeDescendants = true) { heading() },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(title, style = MaterialTheme.typography.titleLarge, color = Pink.Berry)
                        Text(
                            if (group.books.size == 1) "1 livro" else "${group.books.size} livros",
                            style = MaterialTheme.typography.bodySmall,
                            color = Pink.Mauve,
                            modifier = Modifier.padding(start = 10.dp),
                        )
                    }
                }
            }
            items(group.books, key = { it.id }) { book ->
                Column(
                    Modifier
                        .animateItem()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClickLabel = "Abrir livro") { onOpen(book.id) },
                ) {
                    Cover(model.coverModel(book), book.title, Modifier.fillMaxWidth().aspectRatio(2f / 3f))
                    Text(
                        book.title,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 7.dp, bottom = 2.dp),
                    )
                    if (book.rating > 0f) {
                        Hearts(book.rating, 16.dp)
                    } else {
                        Text(book.status.label, style = MaterialTheme.typography.bodySmall, color = Pink.Mauve)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyShelf(onAdd: () -> Unit) {
    Column(
        Modifier.fillMaxSize().navigationBarsPadding().padding(horizontal = 36.dp).padding(bottom = 60.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Mascot(150.dp)
        Text(
            "Sua estante está vazia",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(top = 16.dp),
        )
        Text(
            "Digite o nome de um livro e a capa aparece sozinha.",
            style = MaterialTheme.typography.bodyLarge,
            color = Pink.Mauve,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp, bottom = 20.dp),
        )
        Button(onClick = onAdd, contentPadding = PaddingValues(horizontal = 26.dp, vertical = 14.dp)) {
            Text("Adicionar primeiro livro")
        }
    }
}
