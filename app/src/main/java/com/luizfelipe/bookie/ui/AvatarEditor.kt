package com.luizfelipe.bookie.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luizfelipe.bookie.BookieViewModel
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

private val AvatarSaver = listSaver<Avatar, String>(
    save = { avatar -> avatar.values.flatMap { listOf(it.key, it.value) } },
    restore = { list -> Avatar(list.chunked(2).associate { it[0] to it[1] }) },
)

@Composable
fun AvatarEditor(model: BookieViewModel, onClose: () -> Unit) {
    val original = remember { Avatar(model.profile.value?.avatar.orEmpty()) }
    var avatar by rememberSaveable(stateSaver = AvatarSaver) { mutableStateOf(original) }
    var groupIndex by rememberSaveable { mutableIntStateOf(0) }
    var part by rememberSaveable { mutableStateOf(Part.SKIN) }
    var askLeave by rememberSaveable { mutableStateOf(false) }

    fun save() {
        model.updateProfile { it.copy(avatar = avatar.values, usePhoto = false) }
        onClose()
    }

    fun leave() {
        if (avatar == original) onClose() else askLeave = true
    }
    BackHandler { leave() }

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
    val controls = @Composable { modifier: Modifier ->
        Column(modifier) {
            PrimaryScrollableTabRow(
                selectedTabIndex = groupIndex,
                edgePadding = 12.dp,
                containerColor = Color.Transparent,
                contentColor = Pink.Berry,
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
            if (group.parts.size > 1) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(group.parts) { item -> PinkChip(item.label, selected = item == part) { part = item } }
                }
            }
            Options(avatar, part) { avatar = it }
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(Pink.Blush)) {
        val wide = maxWidth > maxHeight
        Column {
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().padding(start = 4.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = ::leave) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Voltar", tint = Pink.Berry)
                }
                Text(
                    "Avatar",
                    style = MaterialTheme.typography.titleLarge,
                    color = Pink.Berry,
                    maxLines = 1,
                    autoSize = TextAutoSize.StepBased(minFontSize = 10.sp, maxFontSize = 22.sp),
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = { avatar = Avatar.random() }) { Text("Sortear") }
                Button(onClick = ::save) { Text("Salvar") }
            }
            if (wide) {
                Row {
                    preview(Modifier.fillMaxHeight().padding(12.dp))
                    controls(Modifier.weight(1f))
                }
            } else {
                Box(Modifier.fillMaxWidth().weight(0.46f), contentAlignment = Alignment.Center) {
                    preview(Modifier.fillMaxHeight())
                }
                controls(Modifier.fillMaxWidth().weight(0.54f))
            }
        }
    }

    if (askLeave) {
        AlertDialog(
            onDismissRequest = { askLeave = false },
            title = { Text("Salvar a bonequinha?") },
            text = { Text("Você fez mudanças que ainda não foram salvas.") },
            confirmButton = { Button(onClick = ::save) { Text("Salvar") } },
            dismissButton = { TextButton(onClick = onClose) { Text("Descartar") } },
        )
    }
}

@Composable
private fun Options(avatar: Avatar, part: Part, onChange: (Avatar) -> Unit) {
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
        FlowRow(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            part.colors.forEachIndexed { index, hex ->
                ColorDot(hex, index + 1, selected = avatar.colorHex(part) == hex, size = 56.dp) {
                    onChange(avatar.withColor(part, hex))
                }
            }
        }
        return
    }

    if (tinted) {
        key(part) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(part.colors) { hex ->
                    ColorDot(hex, part.colors.indexOf(hex) + 1, selected = avatar.colorHex(part) == hex) {
                        onChange(avatar.withColor(part, hex))
                    }
                }
            }
        }
    }
    if (part.hasPrint && chosen != null && !none) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(Prints) { print ->
                PinkChip(print.label, selected = avatar.print(part) == print.id) {
                    onChange(avatar.withPrint(part, print.id))
                }
            }
        }
    }
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    key(part) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(84.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = bottom + 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(part.choices, key = { it.id }) { choice ->
                val selected = choice.id == chosen
                Column(
                    Modifier
                        .clip(MaterialTheme.shapes.medium)
                        .selectable(selected, role = Role.RadioButton) { onChange(avatar.withChoice(part, choice.id)) },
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
            .selectable(selected, role = Role.RadioButton, onClick = onClick)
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
