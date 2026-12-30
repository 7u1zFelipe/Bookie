package com.luizfelipe.bookie.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.luizfelipe.bookie.BookieViewModel
import com.luizfelipe.bookie.avatar.Avatar
import com.luizfelipe.bookie.avatar.drawAvatar
import com.luizfelipe.bookie.data.Book
import com.luizfelipe.bookie.data.Profile
import com.luizfelipe.bookie.data.ReadingStatus
import com.luizfelipe.bookie.data.retrospectiveYears
import java.time.Year

private val Portrait = Rect(74f, -30f, 326f, 222f)

/** Foto ou rosto da bonequinha, em um círculo. */
@Composable
fun ProfilePicture(model: BookieViewModel, profile: Profile?, size: Dp, description: String? = null) {
    val avatar = remember(profile?.avatar) { Avatar(profile?.avatar.orEmpty()) }
    val shape = Modifier
        .size(size)
        .clip(CircleShape)
        .background(Pink.Petal)
        .border(2.dp, Pink.Milk, CircleShape)
    // Em um celular novo, a foto chega depois do perfil: até lá aparece a bonequinha.
    val sync by model.sync.collectAsStateWithLifecycle()
    val photo = remember(profile, sync) { model.profilePhoto(profile)?.takeIf { it.exists() } }
    if (photo != null) {
        AsyncImage(photo, description, shape, contentScale = ContentScale.Crop)
    } else {
        Canvas(shape.semantics { if (description != null) contentDescription = description }) {
            drawAvatar(avatar, Portrait, fillArea = true)
        }
    }
}

@Composable
fun ProfileScreen(
    model: BookieViewModel,
    books: List<Book>,
    onBack: () -> Unit,
    onEditAvatar: () -> Unit,
    onRetrospective: (year: Int) -> Unit,
) {
    val profile by model.profile.collectAsStateWithLifecycle()
    val avatar = remember(profile?.avatar) { Avatar(profile?.avatar.orEmpty()) }
    val usePhoto = profile?.usePhoto == true
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) {
        if (it != null) model.setPhoto(it)
    }
    fun pickPhoto() = picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))

    Column(
        Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.fillMaxWidth()) {
            Box(Modifier.fillMaxWidth().height(250.dp).gingham())
            Row(Modifier.statusBarsPadding().padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Voltar", tint = Pink.Berry)
                }
                Text("Seu perfil", style = MaterialTheme.typography.headlineSmall, color = Pink.Berry)
            }
            Box(
                Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 64.dp).height(300.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (usePhoto) {
                    ProfilePicture(model, profile, 210.dp, "Sua foto")
                } else {
                    val card = MaterialTheme.shapes.extraLarge
                    Canvas(
                        Modifier
                            .shadow(10.dp, card, ambientColor = Pink.Berry, spotColor = Pink.Berry)
                            .size(190.dp, 300.dp)
                            .clip(card)
                            .clickable(onClickLabel = "Montar bonequinha", onClick = onEditAvatar)
                            .semantics { contentDescription = "Sua bonequinha" },
                    ) { drawAvatar(avatar, fillArea = true) }
                }
            }
        }

        Row(Modifier.padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PinkChip("Bonequinha", selected = !usePhoto) { model.updateProfile { it.copy(usePhoto = false) } }
            PinkChip("Foto", selected = usePhoto) {
                if (model.hasPhoto(profile)) model.updateProfile { it.copy(usePhoto = true) } else pickPhoto()
            }
        }
        Button(
            onClick = { if (usePhoto) pickPhoto() else onEditAvatar() },
            modifier = Modifier.padding(top = 6.dp),
        ) { Text(if (usePhoto) "Trocar foto" else "Montar bonequinha") }

        Column(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // O texto fica aqui para o cursor não pular enquanto o perfil é salvo.
            var name by rememberSaveable { mutableStateOf(profile?.name.orEmpty()) }
            OutlinedTextField(
                value = name,
                onValueChange = { value ->
                    name = value.take(30)
                    model.updateProfile { it.copy(name = value.take(30).trim()) }
                },
                label = { Text("Seu nome") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Pink.Milk,
                    unfocusedContainerColor = Pink.Milk,
                    unfocusedBorderColor = Pink.Candy,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            ReadingSummary(books)
            RetrospectiveButtons(books, onRetrospective)
            AccountSection(model)
        }
    }
}

@Composable
private fun RetrospectiveButtons(books: List<Book>, onOpen: (year: Int) -> Unit) {
    val years = retrospectiveYears(books, Year.now().value)
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Button(onClick = { onOpen(years.first()) }, modifier = Modifier.fillMaxWidth()) {
            Text("Minha retrospectiva ${years.first()}", textAlign = TextAlign.Center)
        }
        years.drop(1).forEach { year ->
            TextButton(onClick = { onOpen(year) }) { Text("Ver a de $year") }
        }
    }
}

@Composable
private fun ReadingSummary(books: List<Book>) {
    val year = Year.now().value
    val read = books.count { it.status == ReadingStatus.READ }
    val thisYear = books.count { it.status == ReadingStatus.READ && it.readYear == year }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        listOf(books.size to "na estante", read to "lidos", thisYear to "lidos em $year").forEach { (count, label) ->
            Column(
                Modifier.semantics(mergeDescendants = true) {},
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("$count", style = MaterialTheme.typography.headlineMedium, color = Pink.Berry)
                Text(label, style = MaterialTheme.typography.bodySmall, color = Pink.Mauve)
            }
        }
    }
}
