package com.luizfelipe.bookie.ui

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.luizfelipe.bookie.BookieViewModel
import com.luizfelipe.bookie.data.Book
import com.luizfelipe.bookie.data.Profile
import com.luizfelipe.bookie.data.Retrospective
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Tamanho dos stories. */
private val ImageSize = IntSize(1080, 1920)
private const val CARD_WIDTH = 360f
private const val PER_ROW = 4
private const val MAX_COVERS = PER_ROW * 2

/**
 * Cartão para compartilhar. É montado sempre em 360 x 640 dp e só depois ajustado à tela,
 * para a imagem gravada em [layer] sair igual em qualquer celular e tamanho de letra.
 */
@Composable
internal fun RetrospectiveCard(
    model: BookieViewModel,
    profile: Profile?,
    retro: Retrospective,
    layer: GraphicsLayer,
) {
    val name = profile?.name.orEmpty()
    val shape = MaterialTheme.shapes.large
    BoxWithConstraints(
        Modifier
            .aspectRatio(ImageSize.width / ImageSize.height.toFloat())
            .shadow(10.dp, shape, ambientColor = Pink.Berry, spotColor = Pink.Berry)
            .clip(shape)
            .clearAndSetSemantics {
                contentDescription = "Cartão da retrospectiva: ${bookCount(retro.books.size)} em ${retro.year}"
            },
    ) {
        CompositionLocalProvider(LocalDensity provides Density(constraints.maxWidth / CARD_WIDTH, fontScale = 1f)) {
            Column(
                Modifier
                    .fillMaxSize()
                    .drawWithContent {
                        val zoom = ImageSize.width / size.width
                        layer.record(size = ImageSize) {
                            scale(zoom, zoom, Offset.Zero) { this@drawWithContent.drawContent() }
                        }
                        drawContent()
                    }
                    .background(Pink.Candy)
                    .padding(bottom = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(Modifier.fillMaxWidth().height(306.dp), contentAlignment = Alignment.TopCenter) {
                    Box(Modifier.fillMaxWidth().height(210.dp).gingham())
                    Column(
                        Modifier.padding(top = 34.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            "Minha retrospectiva ${retro.year}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Pink.Berry,
                        )
                        Box(Modifier.padding(top = 14.dp).height(216.dp), contentAlignment = Alignment.Center) {
                            ProfileFigure(model, profile, 216.dp)
                        }
                    }
                }
                if (name.isNotBlank()) {
                    Text(
                        name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 4.dp),
                    )
                }
                Text(
                    if (retro.books.size == 1) "1 livro lido" else "${retro.books.size} livros lidos",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Pink.Berry,
                    textAlign = TextAlign.Center,
                )
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { CardCovers(model, retro.booksByRating) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Mascot(30.dp)
                    Spacer(Modifier.size(6.dp))
                    Text("Bookie", style = MaterialTheme.typography.titleMedium, color = Pink.Berry)
                }
            }
        }
    }
}

@Composable
private fun CardCovers(model: BookieViewModel, books: List<Book>) {
    // Quando não cabem todas, o último lugar diz quantas ficaram de fora.
    val shown = if (books.size > MAX_COVERS) books.take(MAX_COVERS - 1) else books
    val height = when {
        books.size > PER_ROW -> 92.dp
        books.size > 2 -> 112.dp
        else -> 170.dp
    }
    // A moldura branca separa do fundo as capinhas desenhadas, que são da mesma cor.
    val frame = MaterialTheme.shapes.small
    val tile = Modifier.size(height * 2f / 3f, height).clip(frame).background(Pink.Milk).padding(3.dp)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        // O nulo marca o lugar do contador.
        (if (shown.size < books.size) shown + null else shown).chunked(PER_ROW).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { book ->
                    if (book != null) {
                        Cover(model.savedCover(book), book.title, tile)
                    } else {
                        Box(
                            tile.clip(frame).background(Pink.Berry),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "+${books.size - shown.size}",
                                style = MaterialTheme.typography.titleLarge,
                                color = Pink.Milk,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Salva a imagem no cache e abre a lista de apps para compartilhar. */
internal suspend fun shareRetrospective(context: Context, image: ImageBitmap, year: Int) {
    val file = File(context.cacheDir, "shared/bookie-retrospectiva-$year.png")
    withContext(Dispatchers.IO) {
        file.parentFile?.mkdirs()
        file.outputStream().use {
            if (!image.asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it)) {
                throw IOException("Imagem não gravada")
            }
        }
    }
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val send = Intent(Intent.ACTION_SEND)
        .setType("image/png")
        .putExtra(Intent.EXTRA_STREAM, uri)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    // Sem o ClipData, a prévia na lista de apps não consegue ler a imagem.
    send.clipData = ClipData.newRawUri(null, uri)
    context.startActivity(Intent.createChooser(send, "Compartilhar retrospectiva"))
}
