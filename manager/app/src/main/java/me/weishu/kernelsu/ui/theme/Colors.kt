package me.weishu.kernelsu.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

/** QingSU brand seed color: clear-sky blue (小晴, sun after rain). */
val qingSuBrandKeyColor: Int = Color(0xFF1B9BD8).toArgb()

/**
 * Warm "after rain" mood seed: caramel amber.
 * Selecting it applies the hand-tuned warm palette below instead of a plain
 * Monet scheme, so surfaces stay cream in light mode and warm brown in dark.
 */
val qingSuWarmKeyColor: Int = Color(0xFFC58A3A).toArgb()

val keyColorOptions = listOf(
    qingSuWarmKeyColor,
    qingSuBrandKeyColor,
    Color(0xFFF44336).toArgb(),
    Color(0xFFE91E63).toArgb(),
    Color(0xFF9C27B0).toArgb(),
    Color(0xFF673AB7).toArgb(),
    Color(0xFF3F51B5).toArgb(),
    Color(0xFF2196F3).toArgb(),
    Color(0xFF00BCD4).toArgb(),
    Color(0xFF009688).toArgb(),
    Color(0xFF4FAF50).toArgb(),
    Color(0xFFFFEB3B).toArgb(),
    Color(0xFFFFC107).toArgb(),
    Color(0xFFFF9800).toArgb(),
    Color(0xFF795548).toArgb(),
    Color(0xFF607D8F).toArgb(),
    Color(0xFFFF9CA8).toArgb(),
)

/** Hand-tuned warm palette: cream base, flaxen/caramel accents, soft sky blue. */
object WarmMoodPalette {
    // Light
    val lightBackground = Color(0xFFFFF8EC)
    val lightSurface = Color(0xFFFFFBF2)
    val lightSurfaceVariant = Color(0xFFF3E5CC)
    val lightSurfaceContainerLowest = Color(0xFFFFFDF8)
    val lightSurfaceContainerLow = Color(0xFFFBF0DC)
    val lightSurfaceContainer = Color(0xFFF7E8CF)
    val lightSurfaceContainerHigh = Color(0xFFF1DEC0)
    val lightSurfaceContainerHighest = Color(0xFFEAD3AC)
    val lightOnSurface = Color(0xFF3D2C1E)
    val lightOnSurfaceVariant = Color(0xFF7A6753)
    val lightPrimary = Color(0xFF9C6414)
    val lightOnPrimary = Color(0xFFFFF8EC)
    val lightPrimaryContainer = Color(0xFFF6DFB8)
    val lightOnPrimaryContainer = Color(0xFF4A3205)
    val lightSecondary = Color(0xFF4E7FA6)
    val lightOnSecondary = Color(0xFFFFFFFF)
    val lightSecondaryContainer = Color(0xFFDCEBF5)
    val lightOnSecondaryContainer = Color(0xFF23455E)
    val lightTertiary = Color(0xFFB7791F)
    val lightOnTertiary = Color(0xFFFFFFFF)
    val lightTertiaryContainer = Color(0xFFFBEBC8)
    val lightOnTertiaryContainer = Color(0xFF4A3205)
    val lightOutline = Color(0xFFC9B18C)
    val lightOutlineVariant = Color(0xFFE3D3B8)
    val lightInverseSurface = Color(0xFF3D2C1E)
    val lightInverseOnSurface = Color(0xFFFFF3DF)
    val lightInversePrimary = Color(0xFFF2C572)

    // Dark: warm brown base instead of cold black
    val darkBackground = Color(0xFF211812)
    val darkSurface = Color(0xFF2A1F16)
    val darkSurfaceVariant = Color(0xFF463524)
    val darkSurfaceContainerLowest = Color(0xFF1A120C)
    val darkSurfaceContainerLow = Color(0xFF2E2118)
    val darkSurfaceContainer = Color(0xFF33261B)
    val darkSurfaceContainerHigh = Color(0xFF3B2C1F)
    val darkSurfaceContainerHighest = Color(0xFF463524)
    val darkOnSurface = Color(0xFFF3E6D3)
    val darkOnSurfaceVariant = Color(0xFFCBB59A)
    val darkPrimary = Color(0xFFF0BE6E)
    val darkOnPrimary = Color(0xFF4A3205)
    val darkPrimaryContainer = Color(0xFF5C4218)
    val darkOnPrimaryContainer = Color(0xFFFBE3B8)
    val darkSecondary = Color(0xFF9CC3E0)
    val darkOnSecondary = Color(0xFF17344A)
    val darkSecondaryContainer = Color(0xFF2E4A61)
    val darkOnSecondaryContainer = Color(0xFFDCEBF5)
    val darkTertiary = Color(0xFFE3B45C)
    val darkOnTertiary = Color(0xFF4A3205)
    val darkTertiaryContainer = Color(0xFF57401A)
    val darkOnTertiaryContainer = Color(0xFFFBEBC8)
    val darkOutline = Color(0xFF8A7358)
    val darkOutlineVariant = Color(0xFF4E3E2E)
    val darkInverseSurface = Color(0xFFF3E6D3)
    val darkInverseOnSurface = Color(0xFF33261B)
    val darkInversePrimary = Color(0xFF9C6414)

    /** Home header gradient: rain gray-blue -> cream -> clear sky. */
    val lightGradient = listOf(Color(0xFFB9CBD8), Color(0xFFFFF3DC), Color(0xFFA9D6EE))
    val darkGradient = listOf(Color(0xFF3A4653), Color(0xFF4A3826), Color(0xFF2E4A61))
}
