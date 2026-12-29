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

/** Apply the hand-tuned warm palette over the generated Miuix colors. */
internal fun Colors.withWarmMoodPalette(isDark: Boolean): Colors = if (!isDark) {
    copy(
        primary = WarmMoodPalette.lightPrimary,
        onPrimary = WarmMoodPalette.lightOnPrimary,
        primaryContainer = WarmMoodPalette.lightPrimaryContainer,
        onPrimaryContainer = WarmMoodPalette.lightOnPrimaryContainer,
        inversePrimary = WarmMoodPalette.lightInversePrimary,
        secondary = WarmMoodPalette.lightSecondary,
        onSecondary = WarmMoodPalette.lightOnSecondary,
        secondaryContainer = WarmMoodPalette.lightSecondaryContainer,
        onSecondaryContainer = WarmMoodPalette.lightOnSecondaryContainer,
        tertiary = WarmMoodPalette.lightTertiary,
        onTertiary = WarmMoodPalette.lightOnTertiary,
        tertiaryContainer = WarmMoodPalette.lightTertiaryContainer,
        onTertiaryContainer = WarmMoodPalette.lightOnTertiaryContainer,
        background = WarmMoodPalette.lightBackground,
        onBackground = WarmMoodPalette.lightOnSurface,
        surface = WarmMoodPalette.lightSurface,
        onSurface = WarmMoodPalette.lightOnSurface,
        surfaceVariant = WarmMoodPalette.lightSurfaceVariant,
        onSurfaceVariant = WarmMoodPalette.lightOnSurfaceVariant,
        onSurfaceVariantSummary = WarmMoodPalette.lightOnSurfaceVariant,
        onSurfaceContainer = WarmMoodPalette.lightOnSurface,
        surfaceTint = WarmMoodPalette.lightPrimary,
        inverseSurface = WarmMoodPalette.lightInverseSurface,
        inverseOnSurface = WarmMoodPalette.lightInverseOnSurface,
        outline = WarmMoodPalette.lightOutline,
        outlineVariant = WarmMoodPalette.lightOutlineVariant,
        surfaceBright = WarmMoodPalette.lightSurface,
        surfaceDim = WarmMoodPalette.lightSurfaceContainerHigh,
        surfaceContainer = WarmMoodPalette.lightSurfaceContainer,
        surfaceContainerHigh = WarmMoodPalette.lightSurfaceContainerHigh,
        surfaceContainerHighest = WarmMoodPalette.lightSurfaceContainerHighest,
        surfaceContainerLow = WarmMoodPalette.lightSurfaceContainerLow,
        surfaceContainerLowest = WarmMoodPalette.lightSurfaceContainerLowest,
    )
} else {
    copy(
        primary = WarmMoodPalette.darkPrimary,
        onPrimary = WarmMoodPalette.darkOnPrimary,
        primaryContainer = WarmMoodPalette.darkPrimaryContainer,
        onPrimaryContainer = WarmMoodPalette.darkOnPrimaryContainer,
        inversePrimary = WarmMoodPalette.darkInversePrimary,
        secondary = WarmMoodPalette.darkSecondary,
        onSecondary = WarmMoodPalette.darkOnSecondary,
        secondaryContainer = WarmMoodPalette.darkSecondaryContainer,
        onSecondaryContainer = WarmMoodPalette.darkOnSecondaryContainer,
        tertiary = WarmMoodPalette.darkTertiary,
        onTertiary = WarmMoodPalette.darkOnTertiary,
        tertiaryContainer = WarmMoodPalette.darkTertiaryContainer,
        onTertiaryContainer = WarmMoodPalette.darkOnTertiaryContainer,
        background = WarmMoodPalette.darkBackground,
        onBackground = WarmMoodPalette.darkOnSurface,
        surface = WarmMoodPalette.darkSurface,
        onSurface = WarmMoodPalette.darkOnSurface,
        surfaceVariant = WarmMoodPalette.darkSurfaceVariant,
        onSurfaceVariant = WarmMoodPalette.darkOnSurfaceVariant,
        onSurfaceVariantSummary = WarmMoodPalette.darkOnSurfaceVariant,
        onSurfaceContainer = WarmMoodPalette.darkOnSurface,
        surfaceTint = WarmMoodPalette.darkPrimary,
        inverseSurface = WarmMoodPalette.darkInverseSurface,
        inverseOnSurface = WarmMoodPalette.darkInverseOnSurface,
        outline = WarmMoodPalette.darkOutline,
        outlineVariant = WarmMoodPalette.darkOutlineVariant,
        surfaceBright = WarmMoodPalette.darkSurfaceContainerHighest,
        surfaceDim = WarmMoodPalette.darkBackground,
        surfaceContainer = WarmMoodPalette.darkSurfaceContainer,
        surfaceContainerHigh = WarmMoodPalette.darkSurfaceContainerHigh,
        surfaceContainerHighest = WarmMoodPalette.darkSurfaceContainerHighest,
        surfaceContainerLow = WarmMoodPalette.darkSurfaceContainerLow,
        surfaceContainerLowest = WarmMoodPalette.darkSurfaceContainerLowest,
    )
}
