package me.weishu.kernelsu.ui

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * QingSU component-library style.
 *
 * [Mochi] is the default since v5: the whole UI (all main pages, install
 * and about) is laid out with Mochi Compose liquid-glass components.
 * [Warm] is the previous QingSU look (Material/Miuix per [UiMode], warm
 * after-rain palette). [Meow]/[Komo]/[Opuix] restyle home + bottom bar:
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
        fun fromValue(value: String): UiStyle = entries.find { it.value == value } ?: Mochi

        val DEFAULT_VALUE = Mochi.value
    }
}

val LocalUiStyle = staticCompositionLocalOf { UiStyle.Mochi }
