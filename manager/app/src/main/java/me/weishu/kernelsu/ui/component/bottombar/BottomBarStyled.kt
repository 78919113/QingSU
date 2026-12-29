package me.weishu.kernelsu.ui.component.bottombar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.komoui.components.Button as KomoButton
import com.komoui.components.ButtonVariant as KomoButtonVariant
import com.komoui.themes.KomoTheme
import io.github.lingqiqi5211.meowui.component.MeowNavigationBar
import io.github.lingqiqi5211.meowui.component.MeowNavigationBarStyle
import io.github.lingqiqi5211.meowui.component.MeowNavigationItem
import io.github.lingqiqi5211.meowui.core.MeowUiStyle
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import kotlinx.collections.immutable.toImmutableList
import me.weishu.kernelsu.Natives
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.LocalMainPagerState
import me.weishu.kernelsu.ui.UiStyle
import me.weishu.kernelsu.ui.component.mochi.MochiQingTheme
import me.weishu.kernelsu.ui.theme.isInDarkTheme
import ui.feice.mochi.basic.MochiTabBar
import ui.feice.mochi.basic.MochiTabItem

private data class StyledNavItem(val label: String, val icon: ImageVector, val badge: String?)

@Composable
private fun styledNavItems(navigationBadge: NavigationBadgeState): List<StyledNavItem> {
    val labels = listOf(
        stringResource(R.string.home),
        stringResource(R.string.superuser),
        stringResource(R.string.module),
        stringResource(R.string.settings),
    )
    val icons = listOf(
        Icons.Filled.Home,
        Icons.Filled.Shield,
        Icons.Filled.Extension,
        Icons.Filled.Settings,
    )
    return labels.indices.map { i ->
        StyledNavItem(labels[i], icons[i], badgeFor(i, navigationBadge)?.count?.toString())
    }
}

/** QingSU v4 bottom bar rendered by the selected component library. */
@Composable
fun BottomBarStyled(style: UiStyle, navigationBadge: NavigationBadgeState) {
    if (!Natives.isFullFeatured()) return
    val pagerState = LocalMainPagerState.current
    val items = styledNavItems(navigationBadge)
    val selected = pagerState.selectedPage
    val dark = isInDarkTheme()
    when (style) {
        UiStyle.Mochi -> {
            // Explicit scheme via MochiQingTheme; seed generation crashes
            // against material-color-utilities 6.1.0 (see MochiKit).
            MochiQingTheme {
                // Floating capsule: page margins + nav-bar clearance so
                // the glass bar hovers like iOS instead of hugging edges.
                Box(
                    Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                ) {
                    MochiTabBar(
                    selectedIndex = selected,
                    onSelect = { pagerState.animateToPage(it) },
                    items = items.map { item ->
                        MochiTabItem(label = item.label, badge = item.badge) { tint ->
                            Icon(item.icon, item.label, tint = tint)
                        }
                    }.toImmutableList(),
                    )
                }
            }
        }

        UiStyle.Meow -> {
            // Miuix branch: see MeowHome for why MaterialExpressive crashes.
            MeowTheme(
                style = MeowUiStyle.Miuix,
                darkTheme = dark,
                dynamicColor = false,
                seedColor = Color(0xFFC58A3A),
            ) {
                MeowNavigationBar(
                    items = items.map {
                        MeowNavigationItem(label = it.label, icon = it.icon, badge = it.badge)
                    },
                    selectedIndex = selected,
                    onItemSelected = { pagerState.animateToPage(it) },
                    style = MeowNavigationBarStyle.Floating,
                )
            }
        }

        UiStyle.Komo -> {
            KomoTheme(isDarkTheme = dark) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(if (dark) Color(0xFF0A0A0A) else Color.White)
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items.forEachIndexed { i, item ->
                        KomoButton(
                            onClick = { pagerState.animateToPage(i) },
                            variant = if (i == selected) {
                                KomoButtonVariant.Default
                            } else {
                                KomoButtonVariant.Ghost
                            },
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(item.icon, item.label)
                                Text(item.label, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        UiStyle.Opuix -> {
            // Warm-paper capsule bar (recreated; see UiStyle docs).
            val sheet = if (dark) Color(0xFF26201A) else Color(0xFFFFFBF2)
            val ink = if (dark) Color(0xFFF0E6D6) else Color(0xFF3D2C1E)
            val sub = if (dark) Color(0xFFB8A88F) else Color(0xFF8A755C)
            val accent = Color(0xFFC58A3A)
            Box(
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(sheet)
                        .border(0.75.dp, ink.copy(alpha = 0.14f), RoundedCornerShape(28.dp))
                        .padding(6.dp),
                ) {
                    items.forEachIndexed { i, item ->
                        val isSelected = i == selected
                        Column(
                            Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(22.dp))
                                .background(
                                    if (isSelected) accent.copy(alpha = 0.18f) else Color.Transparent,
                                )
                                .clickable { pagerState.animateToPage(i) }
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(item.icon, item.label, tint = if (isSelected) accent else sub)
                            Text(
                                item.label,
                                fontFamily = FontFamily.Serif,
                                fontSize = 11.sp,
                                color = if (isSelected) ink else sub,
                            )
                        }
                    }
                }
            }
        }

        UiStyle.Warm -> Unit
    }
}
