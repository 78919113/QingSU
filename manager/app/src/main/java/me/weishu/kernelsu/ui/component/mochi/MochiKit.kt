package me.weishu.kernelsu.ui.component.mochi

import androidx.compose.foundation.background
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.toImmutableList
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
import ui.feice.mochi.theme.ColorSchemeMode
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.ThemeController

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

@Composable
fun MochiQingTheme(content: @Composable () -> Unit) {
    val dark = isInDarkTheme()
    val controller = remember(dark) {
        ThemeController(
            colorSchemeMode = if (dark) ColorSchemeMode.Dark else ColorSchemeMode.Light,
            keyColor = QingWarmSeed,
        )
    }
    MochiTheme(controller = controller) { content() }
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
    val text = MochiTheme.textStyles
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp, bottom = bottomPadding + 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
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
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            MochiText(title, style = text.largeTitle, color = colors.onBackground)
            if (subtitle != null) {
                MochiText(subtitle, style = text.subhead, color = colors.onSurfaceVariant)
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
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (header != null) {
            MochiText(
                header,
                style = text.footnote,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(start = 16.dp),
            )
        }
        MochiSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = colors.surfaceContainer.copy(alpha = 0.85f),
            contentColor = colors.onSurface,
        ) {
            Column(Modifier.padding(vertical = 6.dp), content = content)
        }
        if (footer != null) {
            MochiText(
                footer,
                style = text.footnote,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp),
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
            .padding(start = 20.dp)
            .height(0.5.dp)
            .background(colors.outlineVariant),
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
                Icon(
                    icon,
                    null,
                    modifier = Modifier
                        .padding(7.dp)
                        .size(20.dp),
                )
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
        modifier = Modifier.fillMaxWidth(),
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
        modifier = Modifier.fillMaxWidth(),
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
    MochiSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = if (isError) {
            colors.errorContainer.copy(alpha = 0.8f)
        } else {
            colors.secondaryContainer.copy(alpha = 0.8f)
        },
        contentColor = if (isError) colors.onErrorContainer else colors.onSecondaryContainer,
        onClick = onClick,
    ) {
        MochiText(message, style = text.body, modifier = Modifier.padding(18.dp))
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
            .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (loading) {
            CircularProgressIndicator(color = colors.primary)
        }
        MochiText(message, style = text.subhead, color = colors.onSurfaceVariant)
    }
}
