package com.luizfelipe.bookie.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.luizfelipe.bookie.BookieViewModel

private const val SHELF = "shelf"
private const val SEARCH = "search"
private const val PROFILE = "profile"
private const val AVATAR = "avatar"
private const val BOOK = "book:"
private const val RETROSPECTIVE = "retrospective:"

@Composable
fun BookieApp(model: BookieViewModel = viewModel()) {
    var screen by rememberSaveable { mutableStateOf(SHELF) }
    val books by model.books.collectAsStateWithLifecycle()
    val saved = rememberSaveableStateHolder()

    fun goHome() {
        screen = SHELF
        // A próxima busca começa do zero.
        saved.removeState(SEARCH)
        model.clearSearch()
    }

    BackHandler(enabled = screen != SHELF && screen != AVATAR) {
        if (screen.startsWith(RETROSPECTIVE)) screen = PROFILE else goHome()
    }

    Box(Modifier.fillMaxSize().background(Pink.Blush)) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "tela",
        ) { target ->
            saved.SaveableStateProvider(target) {
                when {
                    target == SHELF -> ShelfScreen(
                        model = model,
                        books = books,
                        onAdd = { screen = SEARCH },
                        onProfile = { screen = PROFILE },
                        onOpen = { screen = BOOK + it },
                    )

                    target == SEARCH -> SearchScreen(
                        model = model,
                        books = books.orEmpty(),
                        onBack = ::goHome,
                        onOpen = { screen = BOOK + it },
                    )

                    target == PROFILE -> ProfileScreen(
                        model = model,
                        books = books.orEmpty(),
                        onBack = ::goHome,
                        onEditAvatar = {
                            // O rascunho anterior não volta: o editor abre com o que está salvo.
                            saved.removeState(AVATAR)
                            screen = AVATAR
                        },
                        onRetrospective = { year ->
                            // Abre sempre da primeira tela.
                            saved.removeState(RETROSPECTIVE + year)
                            screen = RETROSPECTIVE + year
                        },
                    )

                    target == AVATAR -> AvatarEditor(model = model, onClose = { screen = PROFILE })

                    target.startsWith(RETROSPECTIVE) -> books?.let {
                        RetrospectiveScreen(
                            model = model,
                            books = it,
                            year = target.removePrefix(RETROSPECTIVE).toInt(),
                            onClose = { screen = PROFILE },
                        )
                    }

                    else -> books?.find { it.id == target.removePrefix(BOOK) }?.let { book ->
                        BookScreen(model = model, book = book, onBack = ::goHome)
                    }
                }
            }
        }
        UpdateDialog(model)
    }
}
