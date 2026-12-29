package me.weishu.kernelsu.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowInsetsControllerCompat
import com.materialkolor.dynamiccolor.ColorSpec
import me.weishu.kernelsu.ui.webui.MonetColorsProvider
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.Colors
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeColorSpec
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.theme.ThemePaletteStyle

@Composable
fun MiuixKernelSUTheme(
    appSettings: AppSettings,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemDarkTheme = isSystemInDarkTheme()
    val darkTheme = appSettings.colorMode.isDark || (appSettings.colorMode.isSystem && systemDarkTheme)
    val controller = rememberMiuixThemeController(appSettings, darkTheme)

    MiuixTheme(
        controller = controller,
        content = {
            LaunchedEffect(darkTheme) {
                val window = (context as? Activity)?.window ?: return@LaunchedEffect
                WindowInsetsControllerCompat(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
            val generatedColors = MiuixTheme.colorScheme
            val colors = if (appSettings.keyColor == qingSuWarmKeyColor) {
                generatedColors.withWarmMoodPalette(darkTheme)
            } else {
                generatedColors
            }
            val pureBlack = appSettings.miuixPureBlack && appSettings.colorMode.isMonet && darkTheme
            MiuixTheme(colors = if (pureBlack) colors.withPureBlackBackground() else colors) {
                MonetColorsProvider.UpdateCss()
                content()
            }
        }
    )
}

@Composable
internal fun rememberMiuixThemeController(appSettings: AppSettings, darkTheme: Boolean): ThemeController {
    val context = LocalContext.current
    val seed = when {
        appSettings.keyColor != 0 -> Color(appSettings.keyColor)
        appSettings.colorMode.isMonet ->
            (if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)).primary
        else -> null
    }
    return remember(appSettings, darkTheme, seed) {
        ThemeController(
            colorSchemeMode = when (appSettings.colorMode) {
                ColorMode.SYSTEM -> ColorSchemeMode.System
                ColorMode.LIGHT -> ColorSchemeMode.Light
                ColorMode.DARK -> ColorSchemeMode.Dark
                ColorMode.MONET_SYSTEM -> ColorSchemeMode.MonetSystem
                ColorMode.MONET_LIGHT -> ColorSchemeMode.MonetLight
                ColorMode.MONET_DARK, ColorMode.DARK_AMOLED -> ColorSchemeMode.MonetDark
            },
            keyColor = seed,
            isDark = darkTheme,
            paletteStyle = ThemePaletteStyle.valueOf(appSettings.paletteStyle.name),
            colorSpec = if (appSettings.colorSpec.effectiveFor(appSettings.paletteStyle) == ColorSpec.SpecVersion.SPEC_2025) {
                ThemeColorSpec.Spec2025
            } else {
                ThemeColorSpec.Spec2021
            },
        )
    }
}

internal fun Colors.withPureBlackBackground(): Colors = copy(background = Color.Black, surface = Color.Black)

/**
 * Apply the hand-tuned warm palette over the generated Miuix colors.
 *
 * Note: Miuix [Colors] (0.9.5-rc07) has no Material-style inversePrimary,
 * surfaceTint, inverseSurface, outlineVariant, surfaceBright/Dim or
 * surfaceContainerLow/Lowest fields, so those palette values are mapped onto
 * the closest Miuix equivalents (dividerLine, onSurfaceSecondary, variants).
 */
internal fun Colors.withWarmMoodPalette(isDark: Boolean): Colors = if (!isDark) {
    copy(
        primary = WarmMoodPalette.lightPrimary,
        onPrimary = WarmMoodPalette.lightOnPrimary,
        primaryVariant = WarmMoodPalette.lightPrimaryContainer,
        onPrimaryVariant = WarmMoodPalette.lightOnPrimaryContainer,
        primaryContainer = WarmMoodPalette.lightPrimaryContainer,
        onPrimaryContainer = WarmMoodPalette.lightOnPrimaryContainer,
        secondary = WarmMoodPalette.lightSecondary,
        onSecondary = WarmMoodPalette.lightOnSecondary,
        secondaryVariant = WarmMoodPalette.lightSecondaryContainer,
        onSecondaryVariant = WarmMoodPalette.lightOnSecondaryContainer,
        secondaryContainer = WarmMoodPalette.lightSecondaryContainer,
        onSecondaryContainer = WarmMoodPalette.lightOnSecondaryContainer,
        secondaryContainerVariant = WarmMoodPalette.lightSurfaceContainerLow,
        onSecondaryContainerVariant = WarmMoodPalette.lightOnSecondaryContainer,
        tertiaryContainer = WarmMoodPalette.lightTertiaryContainer,
        onTertiaryContainer = WarmMoodPalette.lightOnTertiaryContainer,
        tertiaryContainerVariant = WarmMoodPalette.lightSurfaceContainerLow,
        background = WarmMoodPalette.lightBackground,
        onBackground = WarmMoodPalette.lightOnSurface,
        onBackgroundVariant = WarmMoodPalette.lightOnSurfaceVariant,
        surface = WarmMoodPalette.lightSurface,
        onSurface = WarmMoodPalette.lightOnSurface,
        surfaceVariant = WarmMoodPalette.lightSurfaceVariant,
        onSurfaceSecondary = WarmMoodPalette.lightOnSurfaceVariant,
        onSurfaceVariantSummary = WarmMoodPalette.lightOnSurfaceVariant,
        onSurfaceVariantActions = WarmMoodPalette.lightOnSurfaceVariant,
        surfaceContainer = WarmMoodPalette.lightSurfaceContainer,
        onSurfaceContainer = WarmMoodPalette.lightOnSurface,
        onSurfaceContainerVariant = WarmMoodPalette.lightOnSurfaceVariant,
        surfaceContainerHigh = WarmMoodPalette.lightSurfaceContainerHigh,
        onSurfaceContainerHigh = WarmMoodPalette.lightOnSurface,
        surfaceContainerHighest = WarmMoodPalette.lightSurfaceContainerHighest,
        onSurfaceContainerHighest = WarmMoodPalette.lightOnSurface,
        outline = WarmMoodPalette.lightOutline,
        dividerLine = WarmMoodPalette.lightOutlineVariant,
    )
} else {
    copy(
        primary = WarmMoodPalette.darkPrimary,
        onPrimary = WarmMoodPalette.darkOnPrimary,
        primaryVariant = WarmMoodPalette.darkPrimaryContainer,
        onPrimaryVariant = WarmMoodPalette.darkOnPrimaryContainer,
        primaryContainer = WarmMoodPalette.darkPrimaryContainer,
        onPrimaryContainer = WarmMoodPalette.darkOnPrimaryContainer,
        secondary = WarmMoodPalette.darkSecondary,
        onSecondary = WarmMoodPalette.darkOnSecondary,
        secondaryVariant = WarmMoodPalette.darkSecondaryContainer,
        onSecondaryVariant = WarmMoodPalette.darkOnSecondaryContainer,
        secondaryContainer = WarmMoodPalette.darkSecondaryContainer,
        onSecondaryContainer = WarmMoodPalette.darkOnSecondaryContainer,
        secondaryContainerVariant = WarmMoodPalette.darkSurfaceContainerLow,
        onSecondaryContainerVariant = WarmMoodPalette.darkOnSecondaryContainer,
        tertiaryContainer = WarmMoodPalette.darkTertiaryContainer,
        onTertiaryContainer = WarmMoodPalette.darkOnTertiaryContainer,
        tertiaryContainerVariant = WarmMoodPalette.darkSurfaceContainerLow,
        background = WarmMoodPalette.darkBackground,
        onBackground = WarmMoodPalette.darkOnSurface,
        onBackgroundVariant = WarmMoodPalette.darkOnSurfaceVariant,
        surface = WarmMoodPalette.darkSurface,
        onSurface = WarmMoodPalette.darkOnSurface,
        surfaceVariant = WarmMoodPalette.darkSurfaceVariant,
        onSurfaceSecondary = WarmMoodPalette.darkOnSurfaceVariant,
        onSurfaceVariantSummary = WarmMoodPalette.darkOnSurfaceVariant,
        onSurfaceVariantActions = WarmMoodPalette.darkOnSurfaceVariant,
        surfaceContainer = WarmMoodPalette.darkSurfaceContainer,
        onSurfaceContainer = WarmMoodPalette.darkOnSurface,
        onSurfaceContainerVariant = WarmMoodPalette.darkOnSurfaceVariant,
        surfaceContainerHigh = WarmMoodPalette.darkSurfaceContainerHigh,
        onSurfaceContainerHigh = WarmMoodPalette.darkOnSurface,
        surfaceContainerHighest = WarmMoodPalette.darkSurfaceContainerHighest,
        onSurfaceContainerHighest = WarmMoodPalette.darkOnSurface,
        outline = WarmMoodPalette.darkOutline,
        dividerLine = WarmMoodPalette.darkOutlineVariant,
    )
}
