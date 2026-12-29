package me.weishu.kernelsu.ui.screen.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.komoui.components.Badge as KomoBadge
import com.komoui.components.Button as KomoButton
import com.komoui.components.ButtonVariant as KomoButtonVariant
import com.komoui.components.Card as KomoCard
import com.komoui.components.CardContent as KomoCardContent
import com.komoui.components.CardDescription as KomoCardDescription
import com.komoui.components.CardHeader as KomoCardHeader
import com.komoui.components.CardTitle as KomoCardTitle
import com.komoui.components.Separator as KomoSeparator
import com.komoui.themes.KomoTheme
import io.github.lingqiqi5211.meowui.component.MeowCard
import io.github.lingqiqi5211.meowui.core.MeowUiStyle
import io.github.lingqiqi5211.meowui.theme.MeowTheme
import me.weishu.kernelsu.Natives
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.LocalMainPagerState
import me.weishu.kernelsu.ui.UiStyle
import me.weishu.kernelsu.ui.theme.isInDarkTheme
import ui.feice.mochi.basic.MochiButton
import ui.feice.mochi.basic.MochiSurface
import ui.feice.mochi.basic.Text as MochiText
import ui.feice.mochi.theme.ColorSchemeMode
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.ThemeController

/**
 * QingSU v4: home screen rendered by the selected component library.
 * Functionality is identical to the Warm home; only layout/components
 * differ. Opuix is a warm-paper recreation (no public Maven artifact).
 */
@Composable
fun StyledHomePager(
    style: UiStyle,
    state: HomeUiState,
    actions: HomeActions,
    bottomInnerPadding: Dp,
) {
    val dark = isInDarkTheme()
    val data = rememberHomeData(state, actions)
    when (style) {
        UiStyle.Mochi -> MochiHome(data, dark, bottomInnerPadding)
        UiStyle.Meow -> MeowHome(data, dark, bottomInnerPadding)
        UiStyle.Komo -> KomoHome(data, dark, bottomInnerPadding)
        UiStyle.Opuix -> OpuixHome(data, dark, bottomInnerPadding)
        UiStyle.Warm -> Unit
    }
}

private class HomeData(
    val working: Boolean,
    val statusTitle: String,
    val statusSub: String,
    val warnings: List<Pair<String, (() -> Unit)?>>,
    val info: List<Pair<String, String>>,
    val quick: List<Triple<String, ImageVector, () -> Unit>>,
    val onInstall: () -> Unit,
)

@Composable
private fun rememberHomeData(state: HomeUiState, actions: HomeActions): HomeData {
    val pagerState = LocalMainPagerState.current
    val fullFeatured = Natives.isFullFeatured()
    val working = state.ksuVersion != null
    val statusTitle = if (working) {
        stringResource(R.string.home_working)
    } else {
        stringResource(R.string.home_not_installed)
    }
    val statusSub = if (working) {
        stringResource(
            R.string.home_working_version,
            "${state.ksuVersion}-${state.kernelUAPIVersion}",
        )
    } else {
        stringResource(R.string.home_click_to_install)
    }
    val warnings = buildList {
        if (state.showLkmUpdate) {
            add(stringResource(R.string.home_lkm_update_available) to actions.onInstallClick)
        }
        if (state.showManagerPrBuildWarning) {
            add(stringResource(R.string.home_pr_build_warning) to null)
        }
        if (state.showGkiWarning) {
            add(stringResource(R.string.home_gki_warning) to null)
        }
        if (state.showRootWarning) {
            add(stringResource(R.string.grant_root_failed) to null)
        }
    }
    val info = listOf(
        stringResource(R.string.home_kernel) to state.systemInfo.kernelVersion,
        stringResource(R.string.home_manager_version) to state.systemInfo.managerVersion,
        stringResource(R.string.home_device_model) to state.systemInfo.deviceModel,
        stringResource(R.string.home_selinux_status) to state.systemInfo.selinuxStatus,
        stringResource(R.string.home_fingerprint) to state.systemInfo.fingerprint,
    )
    val installLabel = stringResource(R.string.home_install)
    val superuserLabel = stringResource(R.string.superuser)
    val moduleLabel = stringResource(R.string.module)
    val settingsLabel = stringResource(R.string.settings)
    val quick = buildList {
        add(Triple(installLabel, Icons.Filled.SystemUpdate, actions.onInstallClick))
        if (fullFeatured) {
            add(Triple(superuserLabel, Icons.Filled.Shield) { pagerState.animateToPage(1) })
            add(Triple(moduleLabel, Icons.Filled.Extension) { pagerState.animateToPage(2) })
            add(Triple(settingsLabel, Icons.Filled.Settings) { pagerState.animateToPage(3) })
        }
    }
    return HomeData(working, statusTitle, statusSub, warnings, info, quick, actions.onInstallClick)
}

@Composable
private fun HomeBanner(modifier: Modifier = Modifier, corner: Dp = 28.dp) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(21f / 9f)
            .clip(RoundedCornerShape(corner)),
    ) {
        Image(
            painter = painterResource(R.drawable.home_banner),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.35f)),
                    ),
                ),
        )
        Text(
            text = stringResource(R.string.home_brand_subtitle),
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            fontSize = 17.sp,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp),
        )
    }
}

private val WarmSeed = Color(0xFFC58A3A)

// ---------------------------------------------------------------- Mochi

@Composable
private fun MochiHome(data: HomeData, dark: Boolean, bottomInnerPadding: Dp) {
    val controller = remember(dark) {
        ThemeController(
            colorSchemeMode = if (dark) ColorSchemeMode.Dark else ColorSchemeMode.Light,
            keyColor = WarmSeed,
        )
    }
    MochiTheme(controller = controller) {
        val colors = MochiTheme.colorScheme
        val text = MochiTheme.textStyles
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 56.dp, bottom = bottomInnerPadding + 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            MochiText("QingSU", style = text.largeTitle, color = colors.onBackground)
            HomeBanner()
            MochiSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(32.dp),
                color = colors.primaryContainer.copy(alpha = 0.75f),
                contentColor = colors.onPrimaryContainer,
            ) {
                Column(
                    Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MochiText(data.statusTitle, style = text.titleLarge)
                    MochiText(data.statusSub, style = text.subhead)
                    Spacer(Modifier.height(4.dp))
                    MochiButton(onClick = data.onInstall) {
                        MochiText(stringResource(R.string.home_install))
                    }
                }
            }
            data.warnings.forEach { (msg, click) ->
                MochiSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = colors.errorContainer.copy(alpha = 0.8f),
                    contentColor = colors.onErrorContainer,
                    onClick = click,
                ) {
                    MochiText(msg, style = text.body, modifier = Modifier.padding(18.dp))
                }
            }
            MochiText(
                stringResource(R.string.home_quick_actions),
                style = text.headlineSmall,
                color = colors.onBackground,
            )
            data.quick.chunked(2).forEach { row ->
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    row.forEach { (label, icon, click) ->
                        MochiSurface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(28.dp),
                            color = colors.surfaceContainerHigh.copy(alpha = 0.8f),
                            contentColor = colors.onSurface,
                            onClick = click,
                        ) {
                            Column(
                                Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(icon, null, tint = colors.primary)
                                MochiText(label, style = text.titleSmall)
                            }
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            MochiSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = colors.surfaceContainer.copy(alpha = 0.85f),
                contentColor = colors.onSurface,
            ) {
                Column(Modifier.padding(vertical = 8.dp)) {
                    data.info.forEachIndexed { i, (k, v) ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            MochiText(k, style = text.subhead, color = colors.onSurfaceVariant)
                            MochiText(v, style = text.body, maxLines = 1)
                        }
                        if (i < data.info.lastIndex) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(start = 20.dp)
                                    .height(0.5.dp)
                                    .background(colors.outlineVariant),
                            )
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------------------- Meow

@Composable
private fun MeowHome(data: HomeData, dark: Boolean, bottomInnerPadding: Dp) {
    MeowTheme(
        style = MeowUiStyle.MaterialExpressive,
        darkTheme = dark,
        dynamicColor = false,
        seedColor = WarmSeed,
    ) {
        val colors = MeowTheme.colors
        val type = MeowTheme.typography
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 56.dp, bottom = bottomInnerPadding + 24.dp),
        ) {
            Text("QingSU", style = type.pageTitle, color = colors.onBackground)
            Spacer(Modifier.height(16.dp))
            HomeBanner()
            Spacer(Modifier.height(18.dp))
            MeowCard(modifier = Modifier.fillMaxWidth(), onClick = data.onInstall) {
                Text(data.statusTitle, style = type.title, color = colors.onSurface)
                Spacer(Modifier.height(6.dp))
                Text(data.statusSub, style = type.summary, color = colors.onSurfaceVariant)
            }
            data.warnings.forEachIndexed { i, (msg, click) ->
                MeowCard(
                    modifier = Modifier.fillMaxWidth(),
                    index = i,
                    count = data.warnings.size,
                    containerColor = colors.error.copy(alpha = 0.12f),
                    onClick = click,
                ) {
                    Text(msg, style = type.summary, color = colors.onSurface)
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(
                stringResource(R.string.home_quick_actions),
                style = type.sectionTitle,
                color = colors.onBackground,
            )
            Spacer(Modifier.height(10.dp))
            data.quick.chunked(2).forEach { row ->
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    row.forEach { (label, icon, click) ->
                        MeowCard(modifier = Modifier.weight(1f), onClick = click) {
                            Icon(icon, null, tint = colors.primary)
                            Spacer(Modifier.height(10.dp))
                            Text(label, style = type.title, color = colors.onSurface)
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
            }
            data.info.forEachIndexed { i, (k, v) ->
                MeowCard(
                    modifier = Modifier.fillMaxWidth(),
                    index = i,
                    count = data.info.size,
                ) {
                    Text(k, style = type.summary, color = colors.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    Text(v, style = type.value, color = colors.onSurface, maxLines = 1)
                }
            }
        }
    }
}

// ----------------------------------------------------------------- Komo

@Composable
private fun KomoHome(data: HomeData, dark: Boolean, bottomInnerPadding: Dp) {
    KomoTheme(isDarkTheme = dark) {
        val bg = if (dark) Color(0xFF0A0A0A) else Color(0xFFFFFFFF)
        val fg = if (dark) Color(0xFFFAFAFA) else Color(0xFF0A0A0A)
        val muted = if (dark) Color(0xFFA3A3A3) else Color(0xFF737373)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bg)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 56.dp, bottom = bottomInnerPadding + 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("QingSU", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = fg)
                KomoBadge { Text(data.statusTitle, fontSize = 12.sp) }
            }
            HomeBanner(corner = 12.dp)
            KomoCard(Modifier.fillMaxWidth()) {
                KomoCardHeader {
                    KomoCardTitle { Text(data.statusTitle, fontSize = 20.sp) }
                    KomoCardDescription { Text(data.statusSub) }
                }
                KomoCardContent {
                    KomoButton(onClick = data.onInstall, fullWidth = true) {
                        Text(stringResource(R.string.home_install))
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
            data.warnings.forEach { (msg, click) ->
                KomoCard(
                    Modifier
                        .fillMaxWidth()
                        .then(if (click != null) Modifier.clickable { click() } else Modifier),
                ) {
                    KomoCardContent {
                        Spacer(Modifier.height(14.dp))
                        Text(msg, color = fg, fontSize = 14.sp)
                        Spacer(Modifier.height(14.dp))
                    }
                }
            }
            Text(
                stringResource(R.string.home_quick_actions),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = fg,
            )
            data.quick.chunked(2).forEach { row ->
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    row.forEach { (label, icon, click) ->
                        KomoButton(
                            onClick = click,
                            variant = KomoButtonVariant.Outline,
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(icon, null)
                            Spacer(Modifier.width(8.dp))
                            Text(label)
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            KomoCard(Modifier.fillMaxWidth()) {
                KomoCardContent {
                    data.info.forEachIndexed { i, (k, v) ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(k, color = muted, fontSize = 13.sp)
                            Text(v, color = fg, fontSize = 13.sp, maxLines = 1)
                        }
                        if (i < data.info.lastIndex) KomoSeparator()
                    }
                }
            }
        }
    }
}

// ------------------------------------------------- Opuix (recreated)

@Composable
private fun OpuixHome(data: HomeData, dark: Boolean, bottomInnerPadding: Dp) {
    val bg = if (dark) Color(0xFF1C1712) else Color(0xFFF7F1E5)
    val sheet = if (dark) Color(0xFF26201A) else Color(0xFFFFFBF2)
    val ink = if (dark) Color(0xFFF0E6D6) else Color(0xFF3D2C1E)
    val sub = if (dark) Color(0xFFB8A88F) else Color(0xFF8A755C)
    val hairline = ink.copy(alpha = 0.14f)
    val accent = Color(0xFFC58A3A)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(top = 64.dp, bottom = bottomInnerPadding + 28.dp),
    ) {
        Text(
            "QingSU",
            fontFamily = FontFamily.Serif,
            fontSize = 34.sp,
            fontWeight = FontWeight.Medium,
            color = ink,
        )
        Text(
            stringResource(R.string.home_brand_subtitle),
            fontFamily = FontFamily.Serif,
            fontSize = 15.sp,
            color = sub,
            modifier = Modifier.padding(top = 6.dp, bottom = 24.dp),
        )
        HomeBanner(corner = 18.dp)
        Spacer(Modifier.height(24.dp))
        // Status sheet: warm paper, hairline seams, editorial type.
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(sheet)
                .border(0.75.dp, hairline, RoundedCornerShape(18.dp))
                .padding(24.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .height(8.dp)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (data.working) accent else sub),
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    data.statusTitle,
                    fontFamily = FontFamily.Serif,
                    fontSize = 24.sp,
                    color = ink,
                )
            }
            Text(data.statusSub, fontSize = 14.sp, color = sub, modifier = Modifier.padding(top = 8.dp))
            Spacer(Modifier.height(18.dp))
            Box(Modifier.fillMaxWidth().height(0.75.dp).background(hairline))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { data.onInstall() }
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(R.string.home_install), fontSize = 16.sp, color = ink)
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = sub)
            }
        }
        data.warnings.forEach { (msg, click) ->
            Text(
                msg,
                fontSize = 14.sp,
                color = accent,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp)
                    .then(if (click != null) Modifier.clickable { click() } else Modifier),
            )
        }
        Text(
            stringResource(R.string.home_quick_actions),
            fontFamily = FontFamily.Serif,
            fontSize = 19.sp,
            color = ink,
            modifier = Modifier.padding(top = 32.dp, bottom = 8.dp),
        )
        data.quick.forEachIndexed { i, (label, icon, click) ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { click() }
                    .padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "0${i + 1}",
                    fontFamily = FontFamily.Serif,
                    fontSize = 13.sp,
                    color = sub,
                )
                Spacer(Modifier.width(20.dp))
                Icon(icon, null, tint = accent)
                Spacer(Modifier.width(16.dp))
                Text(label, fontSize = 16.sp, color = ink, modifier = Modifier.weight(1f))
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = sub)
            }
            Box(Modifier.fillMaxWidth().height(0.75.dp).background(hairline))
        }
        Spacer(Modifier.height(28.dp))
        data.info.forEach { (k, v) ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(k, fontSize = 13.sp, color = sub)
                Text(v, fontSize = 13.sp, color = ink, maxLines = 1)
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Home, null, tint = sub)
            Spacer(Modifier.width(12.dp))
            Text("QingSU · ${stringResource(R.string.ui_style_opuix)}", fontSize = 12.sp, color = sub)
        }
    }
}
