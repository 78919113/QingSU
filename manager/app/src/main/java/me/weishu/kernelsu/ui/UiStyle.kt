package me.weishu.kernelsu.ui

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * QingSU v4 component-library style for the home screen and bottom bar.
 *
 * [Warm] is the existing QingSU look (Material/Miuix per [UiMode], warm
 * after-rain palette). The other entries render the home screen and the
 * bottom bar with a third-party component library:
 * - [Mochi]: io.github.feice11:mochi-compose (liquid glass)
 * - [Meow]: io.github.lingqiqi5211.meowui:meowui (M3 Expressive / Miuix)
 * - [Komo]: io.github.derangga:komoui (shadcn-style)
 * - [Opuix]: warm-paper style recreated in-house; upstream Opuix has no
 *   Maven Central artifact and its GitHub Packages repo requires auth,
 *   so it cannot be fetched by CI (verified 2026-12-29).
 */
enum class UiStyle(val value: String) {
    Warm("warm"),
    Mochi("mochi"),
    Meow("meow"),
    Komo("komo"),
    Opuix("opuix");

    companion object {
        fun fromValue(value: String): UiStyle = entries.find { it.value == value } ?: Warm

        val DEFAULT_VALUE = Warm.value
    }
}

val LocalUiStyle = staticCompositionLocalOf { UiStyle.Warm }
