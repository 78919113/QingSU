package me.weishu.kernelsu.ui

import androidx.compose.runtime.staticCompositionLocalOf

enum class UiMode(val value: String) {
    Sunny("sunny"),
    Miuix("miuix"),
    Material("material");

    companion object {
        fun fromValue(value: String): UiMode = when (value) {
            Sunny.value -> Sunny
            Material.value -> Material
            else -> Miuix
        }
        val DEFAULT_VALUE = Sunny.value
    }
}

val LocalUiMode = staticCompositionLocalOf { UiMode.Sunny }
