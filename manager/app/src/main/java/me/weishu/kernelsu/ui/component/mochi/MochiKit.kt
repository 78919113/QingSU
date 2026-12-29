package me.weishu.kernelsu.ui.component.mochi

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.collections.immutable.toImmutableList
import me.weishu.kernelsu.ui.theme.WarmMoodPalette
import me.weishu.kernelsu.ui.theme.isInDarkTheme
import ui.feice.mochi.basic.MochiButton
import ui.feice.mochi.basic.MochiButtonStyle
import ui.feice.mochi.basic.MochiChip
import ui.feice.mochi.basic.MochiIconButton
import ui.feice.mochi.basic.MochiSegmentedControl
import ui.feice.mochi.basic.MochiSurface
import ui.feice.mochi.basic.MochiSwitch
import ui.feice.mochi.basic.MochiSwitchDefaults
import ui.feice.mochi.basic.MochiTextField
import ui.feice.mochi.basic.Text as MochiText
import ui.feice.mochi.list.MochiListRow
import ui.feice.mochi.theme.MochiColorScheme
import ui.feice.mochi.theme.MochiTheme

/**
 * QingSU v5: shared Mochi (liquid glass) building blocks used by every
 * screen when UiStyle.Mochi is selected.
 *
 * Safety note (ColorOS / Dimensity GPU): only plain translucent surfaces
 * are used here. No backdrop source / layer capture modifiers are applied
 * anywhere in the Mochi UI; that class of effect crashed the sister app
 * on the Find X8. MochiSurface/MochiButton defaults are the safe path
 * already shipped in v4.
 */

/** Mahiru caramel-amber seed: keeps the warm after-rain brand accent. */
val QingWarmSeed = Color(0xFFC58A3A)

/**
 * iOS-refined layout tokens (v6): one rhythm for every Mochi page.
 * 20dp page margins, 24dp between groups, 28dp grouped-card radius.
 * Glass is faked safely: translucent fill + hairline border + soft
 * shadow. Never backdrop blur / layer capture (ColorOS GPU crash).
 */
object QingLayout {
    val pagePadding = 20.dp
    val sectionGap = 24.dp
    val cardRadius = 28.dp
    val tileRadius = 24.dp
    val rowInset = 20.dp
    val headerInset = 16.dp
}

/** Translucent glass card: fill + hairline border + soft shadow. */
@Composable
fun MochiGlassCard(
    modifier: Modifier = Modifier,
    radius: Dp = QingLayout.cardRadius,
    color: Color? = null,
    contentColor: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MochiTheme.colorScheme
    val shape = RoundedCornerShape(radius)
    MochiSurface(
        modifier = modifier
            .shadow(10.dp, shape, clip = false)
            .border(0.75.dp, colors.outlineVariant.copy(alpha = 0.55f), shape),
        shape = shape,
        color = color ?: colors.surfaceContainer.copy(alpha = 0.78f),
        contentColor = contentColor ?: colors.onSurface,
        onClick = onClick,
    ) {
        Column(content = content)
    }
}

/** Small caps-style section label above a group (iOS grouped header). */
@Composable
fun MochiSectionHeader(title: String, modifier: Modifier = Modifier) {
    val colors = MochiTheme.colorScheme
    Text(
        text = title,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.6.sp,
        color = colors.onSurfaceVariant,
        modifier = modifier.padding(start = QingLayout.headerInset),
    )
}

/**
 * Explicit warm scheme for Mochi. Do NOT go back to
 * ThemeController(keyColor = ...): Mochi 0.8.5 generates schemes via
 * material-color-utilities 4.1.1 (com.materialkolor.scheme.DynamicScheme),
 * but QingSU/miuix ship 6.1.0 where that class moved to dynamiccolor, so
 * seed generation dies with NoClassDefFoundError on device (v5 crash).
 * Handing MochiTheme a ready-made scheme never loads that code path.
 */
private fun qingWarmMochiScheme(dark: Boolean): MochiColorScheme = with(WarmMoodPalette) {
    if (!dark) {
        MochiColorScheme(
            isDark = false,
            primary = lightPrimary,
            onPrimary = lightOnPrimary,
            primaryContainer = lightPrimaryContainer,
            onPrimaryContainer = lightOnPrimaryContainer,
            inversePrimary = lightInversePrimary,
            secondary = lightSecondary,
            onSecondary = lightOnSecondary,
            secondaryContainer = lightSecondaryContainer,
            onSecondaryContainer = lightOnSecondaryContainer,
            tertiary = lightTertiary,
            onTertiary = lightOnTertiary,
            tertiaryContainer = lightTertiaryContainer,
            onTertiaryContainer = lightOnTertiaryContainer,
            background = lightBackground,
            onBackground = lightOnSurface,
            surface = lightSurface,
            onSurface = lightOnSurface,
            surfaceVariant = lightSurfaceVariant,
            onSurfaceVariant = lightOnSurfaceVariant,
            surfaceTint = lightPrimary,
            inverseSurface = lightInverseSurface,
            inverseOnSurface = lightInverseOnSurface,
            error = Color(0xFFBA1A1A),
            onError = Color.White,
            errorContainer = Color(0xFFFFDAD6),
            onErrorContainer = Color(0xFF410002),
            outline = lightOutline,
            outlineVariant = lightOutlineVariant,
            scrim = Color.Black,
            shadow = Color.Black,
            surfaceBright = lightSurfaceContainerLowest,
            surfaceDim = lightSurfaceContainerHigh,
            surfaceContainerLowest = lightSurfaceContainerLowest,
            surfaceContainerLow = lightSurfaceContainerLow,
            surfaceContainer = lightSurfaceContainer,
            surfaceContainerHigh = lightSurfaceContainerHigh,
            surfaceContainerHighest = lightSurfaceContainerHighest,
        )
    } else {
        MochiColorScheme(
            isDark = true,
            primary = darkPrimary,
            onPrimary = darkOnPrimary,
            primaryContainer = darkPrimaryContainer,
            onPrimaryContainer = darkOnPrimaryContainer,
            inversePrimary = darkInversePrimary,
            secondary = darkSecondary,
            onSecondary = darkOnSecondary,
            secondaryContainer = darkSecondaryContainer,
            onSecondaryContainer = darkOnSecondaryContainer,
            tertiary = darkTertiary,
            onTertiary = darkOnTertiary,
            tertiaryContainer = darkTertiaryContainer,
            onTertiaryContainer = darkOnTertiaryContainer,
            background = darkBackground,
            onBackground = darkOnSurface,
            surface = darkSurface,
            onSurface = darkOnSurface,
            surfaceVariant = darkSurfaceVariant,
            onSurfaceVariant = darkOnSurfaceVariant,
            surfaceTint = darkPrimary,
            inverseSurface = darkInverseSurface,
            inverseOnSurface = darkInverseOnSurface,
            error = Color(0xFFFFB4AB),
            onError = Color(0xFF690005),
            errorContainer = Color(0xFF93000A),
            onErrorContainer = Color(0xFFFFDAD6),
            outline = darkOutline,
            outlineVariant = darkOutlineVariant,
            scrim = Color.Black,
            shadow = Color.Black,
            surfaceBright = darkSurfaceContainerHighest,
            surfaceDim = darkSurfaceContainerLowest,
            surfaceContainerLowest = darkSurfaceContainerLowest,
            surfaceContainerLow = darkSurfaceContainerLow,
            surfaceContainer = darkSurfaceContainer,
            surfaceContainerHigh = darkSurfaceContainerHigh,
            surfaceContainerHighest = darkSurfaceContainerHighest,
        )
    }
}

@Composable
fun MochiQingTheme(content: @Composable () -> Unit) {
    val dark = isInDarkTheme()
    val colors = remember(dark) { qingWarmMochiScheme(dark) }
    MochiTheme(colors = colors) { content() }
}

/**
 * iOS-style large-title page: optional glass back button + trailing
 * actions, big title, optional subtitle, then scrolling content.
 * [bottomPadding] leaves room for the floating tab bar on main pages.
 */
@Composable
fun MochiPage(
    title: String,
    subtitle: String? = null,
    bottomPadding: Dp = 24.dp,
    onBack: (() -> Unit)? = null,
    actions: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MochiTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = QingLayout.pagePadding)
            .padding(top = 16.dp, bottom = bottomPadding + 28.dp),
        verticalArrangement = Arrangement.spacedBy(QingLayout.sectionGap),
    ) {
        if (onBack != null || actions != null) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onBack != null) {
                    MochiIconButton(onClick = onBack, style = MochiButtonStyle.Tonal) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = colors.onSurface)
                    }
                } else {
                    Spacer(Modifier.size(48.dp))
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    actions?.invoke()
                }
            }
        }
        // iOS large title: left aligned, bold, tight tracking, quiet sub.
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                text = title,
                fontSize = 34.sp,
                lineHeight = 40.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp,
                color = colors.onBackground,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    color = colors.onSurfaceVariant,
                )
            }
        }
        content()
    }
}

/** Grouped rounded list card with an iOS section header/footer. */
@Composable
fun MochiSection(
    header: String? = null,
    footer: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MochiTheme.colorScheme
    val text = MochiTheme.textStyles
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        if (header != null) {
            MochiSectionHeader(header)
        }
        MochiGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(vertical = 5.dp), content = content)
        }
        if (footer != null) {
            MochiText(
                footer,
                style = text.footnote,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = QingLayout.headerInset),
            )
        }
    }
}

/** Hairline divider inset like iOS grouped lists. */
@Composable
fun MochiDivider() {
    val colors = MochiTheme.colorScheme
    Box(
        Modifier
            .fillMaxWidth()
            .padding(start = QingLayout.rowInset)
            .height(0.5.dp)
            .background(colors.outlineVariant.copy(alpha = 0.7f)),
    )
}

/** Standard list row; shows a chevron when clickable and no trailing. */
@Composable
fun MochiRow(
    title: String,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val colors = MochiTheme.colorScheme
    MochiListRow(
        title = title,
        subtitle = subtitle,
        leading = leading,
        trailing = trailing ?: if (onClick != null) {
            {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    null,
                    tint = colors.onSurfaceVariant,
                )
            }
        } else {
            null
        },
        onClick = onClick,
    )
}

/** Row with a leading tinted icon tile (iOS Settings look). */
@Composable
fun MochiIconRow(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    iconTint: Color? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val colors = MochiTheme.colorScheme
    MochiRow(
        title = title,
        subtitle = subtitle,
        leading = {
            MochiSurface(
                shape = RoundedCornerShape(10.dp),
                color = colors.primaryContainer.copy(alpha = 0.85f),
                contentColor = iconTint ?: colors.onPrimaryContainer,
            ) {
                Box(Modifier.size(34.dp), contentAlignment = Alignment.Center) {
                    Icon(icon, null, modifier = Modifier.size(19.dp))
                }
            }
        },
        trailing = trailing,
        onClick = onClick,
    )
}

/** Row with an iOS-green Mochi switch. */
@Composable
fun MochiSwitchRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    onCheckedChange: (Boolean) -> Unit,
) {
    val dark = isInDarkTheme()
    val switchColors = MochiSwitchDefaults.colors(
        checkedTrack = if (dark) Color(0xFF30D158) else Color(0xFF34C759),
    )
    val switch: @Composable () -> Unit = {
        MochiSwitch(
            colors = switchColors,
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
        )
    }
    if (icon != null) {
        MochiIconRow(
            title = title,
            subtitle = subtitle,
            icon = icon,
            trailing = switch,
            onClick = if (enabled) ({ onCheckedChange(!checked) }) else null,
        )
    } else {
        MochiRow(
            title = title,
            subtitle = subtitle,
            trailing = switch,
            onClick = if (enabled) ({ onCheckedChange(!checked) }) else null,
        )
    }
}

/** Segmented picker row inside a section (label above the control). */
@Composable
fun MochiSegmentedRow(
    title: String,
    subtitle: String? = null,
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val colors = MochiTheme.colorScheme
    val text = MochiTheme.textStyles
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            MochiText(title, style = text.body, color = colors.onSurface)
            if (subtitle != null) {
                MochiText(subtitle, style = text.footnote, color = colors.onSurfaceVariant)
            }
        }
        MochiSegmentedControl(
            selectedIndex = selectedIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0)),
            onSelect = onSelect,
            items = items.toImmutableList(),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Full-width primary action button. */
@Composable
fun MochiPrimaryButton(
    label: String,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    MochiButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
    ) {
        MochiText(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Full-width tonal (secondary) action button. */
@Composable
fun MochiTonalButton(
    label: String,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    MochiButton(
        onClick = onClick,
        style = MochiButtonStyle.Tonal,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
    ) {
        MochiText(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** iOS-style search field. */
@Composable
fun MochiSearchField(
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    MochiTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = placeholder,
        modifier = modifier.fillMaxWidth(),
    )
}

/** Small selectable chip (filters / quick actions). */
@Composable
fun MochiFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    MochiChip(label = label, selected = selected, onClick = onClick)
}

/** Glass warning / notice card. */
@Composable
fun MochiNoticeCard(
    message: String,
    isError: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    val colors = MochiTheme.colorScheme
    val text = MochiTheme.textStyles
    val noticeShape = RoundedCornerShape(QingLayout.tileRadius)
    MochiSurface(
        modifier = Modifier
            .fillMaxWidth()
            .border(0.75.dp, colors.outlineVariant.copy(alpha = 0.5f), noticeShape),
        shape = noticeShape,
        color = if (isError) {
            colors.errorContainer.copy(alpha = 0.72f)
        } else {
            colors.secondaryContainer.copy(alpha = 0.72f)
        },
        contentColor = if (isError) colors.onErrorContainer else colors.onSecondaryContainer,
        onClick = onClick,
    ) {
        MochiText(
            message,
            style = text.body,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
        )
    }
}

/** Centered empty / loading state inside a page. */
@Composable
fun MochiEmptyState(message: String, loading: Boolean = false) {
    val colors = MochiTheme.colorScheme
    val text = MochiTheme.textStyles
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (loading) {
            CircularProgressIndicator(color = colors.primary)
        }
        MochiText(message, style = text.subhead, color = colors.onSurfaceVariant)
    }
}
