package com.luizfelipe.bookie.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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

private val Tabs = mapOf(SHELF to MenuTab.SHELF, AVATAR to MenuTab.AVATAR, PROFILE to MenuTab.PROFILE)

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

    BackHandler(enabled = screen != SHELF) {
        if (screen.startsWith(RETROSPECTIVE)) screen = PROFILE else goHome()
    }

    // Espaço do menu e da barra do sistema. Já descontado, o teclado não o soma de novo.
    val menuSpace = PaddingValues(
        bottom = bottomMenuHeight() + WindowInsets.systemBars.asPaddingValues().calculateBottomPadding(),
    )
    val aboveMenu = Modifier.padding(menuSpace).consumeWindowInsets(menuSpace).windowInsetsPadding(sideInsets)

    Box(Modifier.fillMaxSize().background(Pink.Blush)) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "tela",
        ) { target ->
            saved.SaveableStateProvider(target) {
                when {
                    target == SHELF -> Box(aboveMenu) {
                        ShelfScreen(
                            model = model,
                            books = books,
                            onAdd = { screen = SEARCH },
                            onOpen = { screen = BOOK + it },
                        )
                    }

                    target == AVATAR -> Box(aboveMenu.fillMaxSize()) {
                        if (books != null) AvatarEditor(model)
                    }

                    target == SEARCH -> SearchScreen(
                        model = model,
                        books = books.orEmpty(),
                        onBack = ::goHome,
                        onOpen = { screen = BOOK + it },
                    )

                    target == PROFILE -> Box(aboveMenu.fillMaxSize()) {
                        books?.let {
                            ProfileScreen(
                                model = model,
                                books = it,
                                onEditAvatar = { screen = AVATAR },
                                onRetrospective = { year ->
                                    // Abre sempre da primeira tela.
                                    saved.removeState(RETROSPECTIVE + year)
                                    screen = RETROSPECTIVE + year
                                },
                            )
                        }
                    }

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
        AnimatedVisibility(
            visible = screen in Tabs,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            BottomMenu(
                model = model,
                loaded = books != null,
                selected = Tabs[screen],
                onSelect = { tab ->
                    // O menu ainda recebe toques enquanto some.
                    if (screen in Tabs) screen = Tabs.entries.first { it.value == tab }.key
                },
            )
        }
        UpdateDialog(model)
    }
}
