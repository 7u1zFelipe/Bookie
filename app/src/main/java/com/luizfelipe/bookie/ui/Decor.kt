package com.luizfelipe.bookie.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.luizfelipe.bookie.R
import kotlin.math.ceil
import kotlin.math.roundToInt

/** Toalhinha xadrez com barrado de renda embaixo. */
fun Modifier.gingham(scallop: Dp = 11.dp): Modifier = drawBehind {
    val cell = 14.dp.toPx()
    val count = (size.width / (scallop.toPx() * 2)).roundToInt().coerceAtLeast(1)
    val radius = size.width / count / 2
    val edge = size.height - radius
    val cloth = Path().apply {
        moveTo(0f, 0f)
        lineTo(size.width, 0f)
        lineTo(size.width, edge)
        for (i in count - 1 downTo 0) {
            arcTo(
                Rect(Offset((2 * i + 1) * radius, edge), radius),
                0f, 180f, false,
            )
        }
        close()
    }
    clipPath(cloth) {
        drawRect(Pink.Petal)
        val stripe = Pink.Candy.copy(alpha = 0.55f)
        var x = 0f
        while (x < size.width) {
            drawRect(stripe, Offset(x, 0f), Size(cell, size.height))
            x += cell * 2
        }
        var y = 0f
        while (y < size.height) {
            drawRect(stripe, Offset(0f, y), Size(size.width, cell))
            y += cell * 2
        }
    }
    for (i in 0 until count) {
        drawCircle(Pink.Blush, radius * 0.24f, Offset((2 * i + 1) * radius, edge + radius * 0.35f))
    }
}

/** O livrinho com rosto do ícone do app. */
@Composable
fun Mascot(size: Dp, modifier: Modifier = Modifier) {
    // O desenho do ícone tem margem grande; o zoom corta essa sobra.
    Image(
        painterResource(R.drawable.ic_launcher_foreground),
        contentDescription = null,
        modifier = modifier.size(size).clipToBounds().scale(1.8f),
    )
}

@Composable
private fun Heart(fill: Float, size: Dp) {
    Box(Modifier.size(size)) {
        Icon(Icons.Rounded.Favorite, null, Modifier.fillMaxSize(), tint = Pink.Candy)
        if (fill > 0f) {
            Icon(
                Icons.Rounded.Favorite, null,
                Modifier.fillMaxSize().drawWithContent {
                    clipRect(right = this.size.width * fill) { this@drawWithContent.drawContent() }
                },
                tint = Pink.Berry,
            )
        }
    }
}

fun ratingText(rating: Float): String = when (rating) {
    0f -> "Sem nota"
    1f -> "1 coração"
    else -> "${ratingNumber(rating)} corações"
}

fun ratingNumber(rating: Float): String =
    if (rating % 1f == 0f) rating.toInt().toString() else rating.toString().replace('.', ',')

@Composable
fun Hearts(rating: Float, size: Dp, modifier: Modifier = Modifier) {
    Row(modifier.clearAndSetSemantics { contentDescription = "Nota: ${ratingText(rating)}" }) {
        repeat(5) { Heart((rating - it).coerceIn(0f, 1f), size) }
    }
}

/** Toque ou arraste para dar a nota; tocar de novo na mesma nota a remove. */
@Composable
fun HeartsInput(rating: Float, onChange: (Float) -> Unit, heartSize: Dp = 48.dp) {
    val current by rememberUpdatedState(rating)
    val change by rememberUpdatedState(onChange)
    fun at(x: Float, width: Int) = (ceil(x / width * 10) / 2f).coerceIn(0.5f, 5f)
    Row(
        Modifier
            .clearAndSetSemantics {
                contentDescription = "Nota"
                stateDescription = ratingText(rating)
                progressBarRangeInfo = ProgressBarRangeInfo(rating, 0f..5f, 9)
                setProgress { value ->
                    onChange(((value * 2).roundToInt() / 2f).coerceIn(0f, 5f))
                    true
                }
            }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val value = at(offset.x, size.width)
                    change(if (value == current) 0f else value)
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { pointer, _ ->
                    pointer.consume()
                    val value = at(pointer.position.x, size.width)
                    if (value != current) change(value)
                }
            },
    ) {
        repeat(5) { Heart((rating - it).coerceIn(0f, 1f), heartSize) }
    }
}

/** Capa do livro; sem imagem, vira uma capinha com o título. */
@Composable
fun Cover(model: Any?, title: String, modifier: Modifier = Modifier, corner: Dp = 10.dp) {
    val shape = RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = corner, bottomEnd = corner)
    Box(modifier.clip(shape).background(Pink.Petal)) {
        if (model == null) {
            DrawnCover(title)
        } else {
            SubcomposeAsyncImage(
                model = model,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                error = { DrawnCover(title) },
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun DrawnCover(title: String) {
    Column(
        Modifier.fillMaxSize().background(Pink.Candy).padding(8.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            title,
            style = MaterialTheme.typography.labelMedium,
            color = Pink.Plum,
            textAlign = TextAlign.Center,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
