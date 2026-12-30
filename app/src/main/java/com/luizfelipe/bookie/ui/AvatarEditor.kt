package com.luizfelipe.bookie.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.luizfelipe.bookie.BookieViewModel
import com.luizfelipe.bookie.R
import com.luizfelipe.bookie.avatar.Avatar
import com.luizfelipe.bookie.avatar.Part
import com.luizfelipe.bookie.avatar.Prints
import com.luizfelipe.bookie.avatar.drawAvatar
import com.luizfelipe.bookie.avatar.hexColor

private enum class Group(val label: String, val parts: List<Part>) {
    FACE("Rosto", listOf(Part.SKIN, Part.EYES, Part.BROWS, Part.MOUTH, Part.DETAIL)),
    HAIR("Cabelo", listOf(Part.HAIR, Part.FRINGE)),
    CLOTHES("Roupas", listOf(Part.DRESS, Part.TOP, Part.SKIRT, Part.SHORTS, Part.PANTS, Part.COAT)),
    FEET("Pés", listOf(Part.SHOES, Part.SOCKS)),
    EXTRAS(
        "Acessórios",
        listOf(Part.HEADWEAR, Part.EARRINGS, Part.NECKLACE, Part.BRACELET, Part.GLASSES, Part.HELD, Part.WINGS),
    ),
    BACKGROUND("Fundo", listOf(Part.BACKGROUND)),
}

/** Fundos com cena própria não mudam de cor. */
private val TintedBackgrounds =
    setOf("xadrez", "liso", "degrade", "bolinhas", "coracoes", "estrelas", "flores", "raios", "quarto", "cafeteria", "castelo")

@Composable
fun AvatarEditor(model: BookieViewModel) {
    val profile by model.profile.collectAsStateWithLifecycle()
    val avatar = remember(profile?.avatar) { Avatar(profile?.avatar.orEmpty()) }
    val canUndo by model.canUndoAvatar.collectAsStateWithLifecycle()
    var groupIndex by rememberSaveable { mutableIntStateOf(0) }
    var part by rememberSaveable { mutableStateOf(Part.SKIN) }

    // Ao trocar de aba ou sair do app, o que mudou já pode ir para o Drive.
    LifecycleStartEffect(model) {
        model.setEditingAvatar(true)
        onStopOrDispose { model.setEditingAvatar(false) }
    }

    val group = Group.entries[groupIndex]
    val preview = @Composable { modifier: Modifier ->
        Canvas(
            modifier
                .aspectRatio(400f / 630f)
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .clip(MaterialTheme.shapes.extraLarge)
                .semantics { contentDescription = "Sua bonequinha" },
        ) { drawAvatar(avatar) }
    }
    val actions = @Composable {
        IconButton(onClick = model::undoAvatar, enabled = canUndo) {
            Icon(painterResource(R.drawable.ic_undo), "Desfazer", tint = if (canUndo) Pink.Berry else Pink.Candy)
        }
        TextButton(onClick = { model.editAvatar { Avatar.random() } }) { Text("Sortear") }
    }
    val controls = @Composable { modifier: Modifier, compact: Boolean, trailing: (@Composable () -> Unit)? ->
        Column(modifier) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PrimaryScrollableTabRow(
                    selectedTabIndex = groupIndex,
                    edgePadding = 12.dp,
                    containerColor = Color.Transparent,
                    contentColor = Pink.Berry,
                    modifier = Modifier.weight(1f),
                ) {
                    Group.entries.forEachIndexed { index, item ->
                        Tab(
                            selected = index == groupIndex,
                            onClick = {
                                groupIndex = index
                                part = item.parts.first()
                            },
                            text = { Text(item.label, style = MaterialTheme.typography.titleSmall) },
                            unselectedContentColor = Pink.Mauve,
                        )
                    }
                }
                trailing?.invoke()
            }
            if (group.parts.size > 1) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(group.parts) { item -> PinkChip(item.label, selected = item == part) { part = item } }
                }
            }
            Options(avatar, part, compact, model::editAvatar)
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(Pink.Blush)) {
        // Com pouca altura, a bonequinha encolhe e as cores rolam junto com as peças.
        val short = maxHeight < 640.dp
        if (maxWidth > maxHeight) {
            Row(Modifier.statusBarsPadding()) {
                preview(Modifier.fillMaxHeight().padding(12.dp))
                controls(Modifier.weight(1f), short, actions)
            }
            return@BoxWithConstraints
        }
        if (maxHeight < 480.dp) {
            // Sem espaço para o título: os botões vão para a linha das categorias.
            Column(Modifier.statusBarsPadding().padding(top = 8.dp)) {
                Box(Modifier.fillMaxWidth().weight(0.32f), contentAlignment = Alignment.Center) {
                    preview(Modifier.fillMaxHeight())
                }
                controls(Modifier.fillMaxWidth().weight(0.68f), true, actions)
            }
            return@BoxWithConstraints
        }
        Column {
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().padding(start = 20.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Bonequinha",
                    style = MaterialTheme.typography.titleLarge,
                    color = Pink.Berry,
                    maxLines = 1,
                    autoSize = TextAutoSize.StepBased(minFontSize = 10.sp, maxFontSize = 22.sp),
                    modifier = Modifier.weight(1f),
                )
                actions()
            }
            val dollShare = if (short) 0.36f else 0.44f
            Box(Modifier.fillMaxWidth().weight(dollShare), contentAlignment = Alignment.Center) {
                preview(Modifier.fillMaxHeight())
            }
            controls(Modifier.fillMaxWidth().weight(1f - dollShare), short, null)
        }
    }
}

@Composable
private fun Options(avatar: Avatar, part: Part, compact: Boolean, onEdit: ((Avatar) -> Avatar) -> Unit) {
    val chosen = avatar.choice(part).takeIf { avatar.isWorn(part) }
    val none = chosen == "nenhum" || chosen == "nenhuma" || chosen == "descalca"
    val tinted = part.colors.isNotEmpty() && !none && (part != Part.BACKGROUND || chosen in TintedBackgrounds)
    // Nas miniaturas o cenário atrapalharia ver a peça.
    val sample = if (part == Part.BACKGROUND) {
        avatar
    } else {
        avatar.withChoice(Part.BACKGROUND, "liso").withColor(Part.BACKGROUND, "FFD6E2")
    }

    if (part.choices.isEmpty()) {
        FlowRow(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            part.colors.forEachIndexed { index, hex ->
                ColorDot(hex, index + 1, selected = avatar.colorHex(part) == hex, size = 56.dp) {
                    onEdit { it.withColor(part, hex) }
                }
            }
        }
        return
    }

    val printed = part.hasPrint && chosen != null && !none
    val colors = @Composable { side: Dp ->
        LazyRow(
            contentPadding = PaddingValues(horizontal = side, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            items(part.colors) { hex ->
                ColorDot(hex, part.colors.indexOf(hex) + 1, selected = avatar.colorHex(part) == hex) {
                    onEdit { it.withColor(part, hex) }
                }
            }
        }
    }
    val prints = @Composable { side: Dp ->
        LazyRow(
            contentPadding = PaddingValues(horizontal = side),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(Prints) { print ->
                val selected = avatar.print(part) == print.id
                PinkChip(print.label, selected) {
                    if (!selected) onEdit { it.withPrint(part, print.id) }
                }
            }
        }
    }
    key(part) {
        if (!compact) {
            if (tinted) colors(16.dp)
            if (printed) prints(16.dp)
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(84.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            if (compact && tinted) item("cores", span = { GridItemSpan(maxLineSpan) }) { colors(0.dp) }
            if (compact && printed) item("estampas", span = { GridItemSpan(maxLineSpan) }) { prints(0.dp) }
            items(part.choices, key = { "peca:${it.id}" }) { choice ->
                val selected = choice.id == chosen
                Column(
                    Modifier
                        .clip(MaterialTheme.shapes.medium)
                        .selectable(selected, role = Role.RadioButton) {
                            if (!selected) onEdit { it.withChoice(part, choice.id) }
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    val option = remember(sample, choice) { sample.withChoice(part, choice.id) }
                    Canvas(
                        Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            // Guarda o desenho pronto: sem isso, rolar redesenharia todas as bonecas.
                            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                            .clip(MaterialTheme.shapes.medium)
                            .background(Pink.Petal)
                            .border(
                                if (selected) 3.dp else 1.dp,
                                if (selected) Pink.Berry else Pink.Candy,
                                MaterialTheme.shapes.medium,
                            ),
                    ) { drawAvatar(option, part.focus, fillArea = part == Part.BACKGROUND) }
                    Text(
                        choice.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) Pink.Berry else Pink.Mauve,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ColorDot(hex: String, number: Int, selected: Boolean, size: Dp = 44.dp, onClick: () -> Unit) {
    val color = hexColor(hex)
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .selectable(selected, role = Role.RadioButton) { if (!selected) onClick() }
            .semantics { contentDescription = "Cor $number" },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(size - 10.dp).background(color, CircleShape)
                .border(if (selected) 3.dp else 1.dp, if (selected) Pink.Berry else Pink.Candy, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Icon(Icons.Rounded.Check, null, Modifier.size(18.dp), tint = if (color.luminance() > 0.5f) Pink.Plum else Color.White)
            }
        }
    }
}
