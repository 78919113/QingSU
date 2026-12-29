package me.weishu.kernelsu.ui.screen.about

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.FixedScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.mochi.MochiDivider
import me.weishu.kernelsu.ui.component.mochi.MochiPage
import me.weishu.kernelsu.ui.component.mochi.MochiQingTheme
import me.weishu.kernelsu.ui.component.mochi.MochiRow
import me.weishu.kernelsu.ui.component.mochi.MochiSection
import ui.feice.mochi.basic.MochiSurface
import ui.feice.mochi.basic.Text as MochiText
import ui.feice.mochi.theme.MochiTheme

/**
 * QingSU v5: Mochi (liquid glass) variant of the about screen.
 * Functionally identical to [AboutScreenMaterial]; only the layout
 * and components differ. Plain translucent surfaces only, no backdrop
 * or layer-capture effects (ColorOS / Dimensity crash lesson).
 */
@Composable
fun AboutScreenMochi(
    state: AboutUiState,
    actions: AboutScreenActions,
) {
    MochiQingTheme {
        val colors = MochiTheme.colorScheme
        val text = MochiTheme.textStyles
        MochiPage(
            title = state.title,
            onBack = actions.onBack,
        ) {
            AboutBannerMochi()

            MochiSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = colors.surfaceContainer.copy(alpha = 0.85f),
                contentColor = colors.onSurface,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(colors.primaryContainer.copy(alpha = 0.85f))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_launcher_foreground),
                            contentDescription = null,
                            contentScale = FixedScale(1f)
                        )
                    }
                    MochiText(
                        state.appName,
                        style = text.titleLarge,
                        color = colors.onSurface,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                    MochiText(
                        state.versionName,
                        style = text.subhead,
                        color = colors.onSurfaceVariant,
                    )
                }
            }

            if (state.links.isNotEmpty()) {
                MochiSection {
                    state.links.forEachIndexed { index, linkInfo ->
                        if (index > 0) MochiDivider()
                        MochiRow(
                            title = linkInfo.fullText,
                            onClick = { actions.onOpenLink(linkInfo.url) },
                        )
                    }
                }
            }
        }
    }
}

/** Mahiru banner, same treatment as the home screen banner. */
@Composable
private fun AboutBannerMochi() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(21f / 9f)
            .clip(RoundedCornerShape(28.dp)),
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
        MochiText(
            stringResource(R.string.home_brand_subtitle),
            style = MochiTheme.textStyles.titleSmall,
            color = Color.White,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp),
        )
    }
}
