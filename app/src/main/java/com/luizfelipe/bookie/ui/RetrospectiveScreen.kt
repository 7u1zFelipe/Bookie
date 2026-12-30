package com.luizfelipe.bookie.ui

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.luizfelipe.bookie.BookieViewModel
import com.luizfelipe.bookie.avatar.Avatar
import com.luizfelipe.bookie.avatar.drawAvatar
import com.luizfelipe.bookie.data.Book
import com.luizfelipe.bookie.data.Profile
import com.luizfelipe.bookie.data.Retrospective
import com.luizfelipe.bookie.data.retrospective
import java.io.IOException
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

private enum class RetroPage { INTRO, MURAL, FAVORITE, AUTHORS, CARD }

/** Telas sem nada a mostrar, como a do favorito quando não há notas, ficam de fora. */
private fun Retrospective.pages(): List<RetroPage> = RetroPage.entries.filter {
    when (it) {
        RetroPage.FAVORITE -> favorite != null
        RetroPage.AUTHORS -> topAuthors.isNotEmpty() || averageRating != null
        else -> true
    }
}

internal fun bookCount(count: Int) = if (count == 1) "1 livro" else "$count livros"

@Composable
fun RetrospectiveScreen(model: BookieViewModel, books: List<Book>, year: Int, onClose: () -> Unit) {
    val retro = remember(books, year) { retrospective(books, year) }
    val profile by model.profile.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().gingham().statusBarsPadding()
                .padding(start = 20.dp, end = 4.dp, top = 4.dp, bottom = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Retrospectiva $year",
                style = MaterialTheme.typography.headlineSmall,
                color = Pink.Berry,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
            IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, "Fechar", tint = Pink.Berry) }
        }
        if (retro.books.isEmpty()) EmptyYear(year) else Pages(model, profile, retro)
    }
}

@Composable
private fun ColumnScope.Pages(model: BookieViewModel, profile: Profile?, retro: Retrospective) {
    val pages = retro.pages()
    val pager = rememberPagerState { pages.size }
    val current = pager.currentPage.coerceAtMost(pages.lastIndex)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val card = rememberGraphicsLayer()
    var sharing by remember { mutableStateOf(false) }

    fun share() {
        if (sharing) return
        sharing = true
        scope.launch {
            try {
                shareRetrospective(context, card.toImageBitmap(), retro.year)
            } catch (_: IOException) {
                Toast.makeText(context, "Não deu para criar a imagem. Veja se há espaço no celular.", Toast.LENGTH_LONG)
                    .show()
            } finally {
                sharing = false
            }
        }
    }

    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)
            .clearAndSetSemantics { contentDescription = "Tela ${current + 1} de ${pages.size}" },
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        repeat(pages.size) {
            Box(
                Modifier.weight(1f).height(5.dp).clip(CircleShape)
                    .background(if (it <= current) Pink.Berry else Pink.Candy),
            )
        }
    }
    // A vizinha já fica montada, para o cartão chegar com as capas carregadas.
    HorizontalPager(pager, Modifier.weight(1f), beyondViewportPageCount = 1, key = { pages[it] }) { index ->
        when (pages[index]) {
            RetroPage.INTRO -> Intro(model, profile, retro)
            RetroPage.MURAL -> Mural(model, retro)
            RetroPage.FAVORITE -> Favorite(model, retro)
            RetroPage.AUTHORS -> Authors(retro)
            RetroPage.CARD -> Box(
                Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) { RetrospectiveCard(model, profile, retro, card) }
        }
    }
    // Com letra grande em tela estreita, o segundo botão desce em vez de espremer o texto.
    FlowRow(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        if (current > 0) {
            TextButton(onClick = { scope.launch { pager.animateScrollToPage(current - 1) } }) { Text("Anterior") }
        } else {
            Spacer(Modifier)
        }
        if (current < pages.lastIndex) {
            Button(onClick = { scope.launch { pager.animateScrollToPage(current + 1) } }) { Text("Próxima") }
        } else {
            Button(onClick = ::share, enabled = !sharing) {
                Icon(Icons.Rounded.Share, null, Modifier.padding(end = 8.dp).size(20.dp))
                Text("Compartilhar", maxLines = 1, softWrap = false)
            }
        }
    }
}

/** Conteúdo centralizado que rola quando a tela é baixa ou a letra é grande. */
@Composable
private fun CenteredPage(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 28.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content,
    )
}

@Composable
private fun CenteredText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = Pink.Plum,
    maxLines: Int = Int.MAX_VALUE,
) = Text(
    text, modifier, color = color, style = style, textAlign = TextAlign.Center,
    maxLines = maxLines, overflow = TextOverflow.Ellipsis,
)

@Composable
private fun EmptyYear(year: Int) = CenteredPage {
    Mascot(150.dp)
    CenteredText(
        "Nenhum livro lido em $year",
        MaterialTheme.typography.headlineSmall,
        Modifier.padding(top = 16.dp, bottom = 6.dp),
    )
    CenteredText(
        "Marque um livro como lido e escolha $year como ano de leitura para ele aparecer aqui.",
        MaterialTheme.typography.bodyLarge,
        color = Pink.Mauve,
    )
}

/** A bonequinha de corpo inteiro ou a foto, conforme a escolha no perfil. */
@Composable
internal fun ProfileFigure(model: BookieViewModel, profile: Profile?, height: Dp) {
    if (profile?.usePhoto == true) {
        ProfilePicture(model, profile, height * 0.85f, "Sua foto")
    } else {
        val avatar = remember(profile?.avatar) { Avatar(profile?.avatar.orEmpty()) }
        val shape = MaterialTheme.shapes.large
        Canvas(
            Modifier
                .shadow(8.dp, shape, ambientColor = Pink.Berry, spotColor = Pink.Berry)
                .size(height * 0.635f, height)
                .clip(shape)
                .border(3.dp, Pink.Milk, shape)
                .semantics { contentDescription = "Sua bonequinha" },
        ) { drawAvatar(avatar, fillArea = true) }
    }
}

@Composable
private fun Intro(model: BookieViewModel, profile: Profile?, retro: Retrospective) = CenteredPage {
    ProfileFigure(model, profile, 300.dp)
    profile?.name?.takeIf { it.isNotBlank() }?.let {
        CenteredText(
            it, MaterialTheme.typography.titleLarge, Modifier.padding(top = 22.dp),
            color = Pink.Mauve, maxLines = 2,
        )
    }
    CenteredText(
        "Você leu ${bookCount(retro.books.size)}\nem ${retro.year}",
        MaterialTheme.typography.headlineLarge,
        Modifier.padding(top = 10.dp),
        color = Pink.Berry,
    )
}

@Composable
private fun Mural(model: BookieViewModel, retro: Retrospective) {
    val count = retro.books.size
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyVerticalGrid(
            columns = when {
                count == 1 -> GridCells.Fixed(1)
                count <= 4 -> GridCells.Fixed(2)
                count <= 9 -> GridCells.Fixed(3)
                else -> GridCells.Adaptive(76.dp)
            },
            contentPadding = PaddingValues(horizontal = if (count == 1) 72.dp else 24.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.widthIn(max = 480.dp).fillMaxSize(),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                CenteredText(
                    if (count == 1) "O livro do seu ano" else "Os livros do seu ano",
                    MaterialTheme.typography.headlineMedium,
                    Modifier.padding(bottom = 6.dp),
                    color = Pink.Berry,
                )
            }
            items(retro.books, key = { it.id }) { book ->
                Cover(
                    model.savedCover(book), book.title,
                    Modifier.fillMaxWidth().aspectRatio(2f / 3f)
                        .clearAndSetSemantics { contentDescription = book.title },
                )
            }
        }
    }
}

@Composable
private fun Favorite(model: BookieViewModel, retro: Retrospective) = CenteredPage {
    val book = retro.favorite ?: return@CenteredPage
    CenteredText("Seu favorito do ano", MaterialTheme.typography.headlineMedium, color = Pink.Berry)
    Cover(
        model.savedCover(book), book.title,
        Modifier.padding(vertical = 18.dp).size(150.dp, 225.dp).clearAndSetSemantics {},
        corner = 14.dp,
    )
    CenteredText(book.title, MaterialTheme.typography.titleLarge, maxLines = 3)
    if (book.author.isNotBlank()) {
        CenteredText(book.author, MaterialTheme.typography.bodyMedium, color = Pink.Mauve, maxLines = 2)
    }
    Hearts(book.rating, 34.dp, Modifier.padding(top = 10.dp))
    retro.favoriteComment?.let {
        CenteredText(
            "“$it”",
            MaterialTheme.typography.bodyLarge,
            Modifier.padding(top = 16.dp).widthIn(max = 480.dp).clip(MaterialTheme.shapes.medium)
                .background(Pink.Milk).padding(horizontal = 18.dp, vertical = 14.dp),
            maxLines = 8,
        )
    }
    val tied = retro.favorites.drop(1)
    if (tied.isNotEmpty()) {
        CenteredText(
            "Com a mesma nota: ${shortList(tied.map { it.title })}",
            MaterialTheme.typography.bodyMedium,
            Modifier.padding(top = 14.dp),
            color = Pink.Mauve,
            maxLines = 5,
        )
    }
}

@Composable
private fun Authors(retro: Retrospective) = CenteredPage {
    val authors = retro.topAuthors
    if (authors.isNotEmpty()) {
        val allDifferent = authors.size > 1 && retro.topAuthorBooks == 1
        CenteredText(
            when {
                allDifferent -> "Nenhuma autoria se repetiu"
                authors.size > 1 -> "Autorias mais lidas"
                else -> "Autoria mais lida"
            },
            MaterialTheme.typography.titleLarge,
            color = Pink.Mauve,
        )
        CenteredText(
            if (allDifferent) "${authors.size} nomes diferentes" else shortList(authors),
            MaterialTheme.typography.headlineLarge,
            Modifier.padding(vertical = 8.dp),
            color = Pink.Berry,
            maxLines = 6,
        )
        CenteredText(
            when {
                allDifferent -> shortList(authors)
                authors.size > 1 -> "${bookCount(retro.topAuthorBooks)} de cada"
                else -> bookCount(retro.topAuthorBooks)
            },
            MaterialTheme.typography.bodyLarge,
            maxLines = 5,
        )
    }
    retro.averageRating?.let { average ->
        // Uma casa decimal basta: 4,25 aparece como 4,3.
        val rounded = (average * 10).roundToInt() / 10f
        CenteredText(
            "Nota média",
            MaterialTheme.typography.titleLarge,
            Modifier.padding(top = if (authors.isEmpty()) 0.dp else 44.dp),
            color = Pink.Mauve,
        )
        CenteredText(ratingNumber(rounded), MaterialTheme.typography.headlineLarge, color = Pink.Berry)
        Hearts(rounded, 34.dp, Modifier.padding(vertical = 8.dp))
        CenteredText(
            if (retro.ratedBooks == 1) "1 livro com nota" else "${retro.ratedBooks} livros com nota",
            MaterialTheme.typography.bodyLarge,
        )
    }
}

/** "A, B, C e mais 4", para empates grandes não tomarem a tela. */
internal fun shortList(names: List<String>, max: Int = 3): String = when {
    names.size > max -> names.take(max).joinToString(", ") + " e mais ${names.size - max}"
    names.size > 1 -> names.dropLast(1).joinToString(", ") + " e " + names.last()
    else -> names.joinToString()
}
