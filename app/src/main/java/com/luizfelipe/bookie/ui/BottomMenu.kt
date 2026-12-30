package com.luizfelipe.bookie.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.luizfelipe.bookie.BookieViewModel
import com.luizfelipe.bookie.R
import com.luizfelipe.bookie.SyncState

enum class MenuTab(val label: String) { SHELF("Estante"), AVATAR("Bonequinha"), PROFILE("Perfil") }

/** Altura do menu sem a margem do sistema; acompanha o tamanho de letra do celular. */
@Composable
fun bottomMenuHeight(): Dp = 50.dp + with(LocalDensity.current) { 16.sp.toDp() }

/** Laterais ocupadas pelo sistema quando o celular está deitado. */
val sideInsets: WindowInsets
    @Composable get() = WindowInsets.systemBars.union(WindowInsets.displayCutout).only(WindowInsetsSides.Horizontal)

@Composable
fun BottomMenu(
    model: BookieViewModel,
    loaded: Boolean,
    selected: MenuTab?,
    onSelect: (MenuTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth().background(Pink.Milk)) {
        HorizontalDivider(color = Pink.Candy)
        Row(
            Modifier
                .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Bottom))
                .windowInsetsPadding(sideInsets)
                .fillMaxWidth()
                .height(bottomMenuHeight() - 1.dp)
                .selectableGroup(),
        ) {
            MenuTab.entries.forEach { tab ->
                MenuItem(tab, tab == selected, { onSelect(tab) }, Modifier.weight(1f)) {
                    when (tab) {
                        MenuTab.SHELF -> MenuIcon(R.drawable.ic_shelf, tab == selected)
                        MenuTab.AVATAR -> MenuIcon(R.drawable.ic_dress, tab == selected)
                        MenuTab.PROFILE -> ProfileIcon(model, loaded)
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuItem(
    tab: MenuTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
    icon: @Composable () -> Unit,
) {
    Column(
        modifier.fillMaxHeight().selectable(selected, role = Role.Tab, onClick = onClick).padding(top = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(60.dp, 32.dp)
                .clip(CircleShape)
                .background(if (selected) Pink.Petal else Pink.Milk),
            contentAlignment = Alignment.Center,
        ) { icon() }
        Text(
            tab.label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) Pink.Berry else Pink.Mauve,
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = 8.sp, maxFontSize = 12.sp),
            modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 2.dp),
        )
    }
}

@Composable
private fun MenuIcon(drawable: Int, selected: Boolean) {
    Icon(painterResource(drawable), null, Modifier.size(24.dp), tint = if (selected) Pink.Berry else Pink.Mauve)
}

@Composable
private fun ProfileIcon(model: BookieViewModel, loaded: Boolean) {
    val profile by model.profile.collectAsStateWithLifecycle()
    val sync by model.sync.collectAsStateWithLifecycle()
    val syncProblem = sync is SyncState.Failed || sync is SyncState.NeedsConsent
    BadgedBox(
        badge = {
            if (syncProblem) {
                Badge(
                    Modifier.semantics { contentDescription = "Há um problema na sincronização" },
                    containerColor = Pink.Berry,
                )
            }
        },
    ) {
        // Antes de ler o perfil, a bonequinha padrão apareceria por um instante no lugar da pessoa.
        if (loaded) ProfilePicture(model, profile, 28.dp) else Box(Modifier.size(28.dp).background(Pink.Petal, CircleShape))
    }
}
