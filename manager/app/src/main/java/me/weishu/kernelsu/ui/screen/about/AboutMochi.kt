package me.weishu.kernelsu.ui.screen.about

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Link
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
import me.weishu.kernelsu.ui.component.mochi.MochiGlassCard
import me.weishu.kernelsu.ui.component.mochi.MochiIconRow
import me.weishu.kernelsu.ui.component.mochi.MochiPage
import me.weishu.kernelsu.ui.component.mochi.MochiQingTheme
import me.weishu.kernelsu.ui.component.mochi.MochiSection
import me.weishu.kernelsu.ui.component.mochi.QingLayout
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

            // Identity card: glass, centred icon / name / version pill.
            MochiGlassCard(
                modifier = Modifier.fillMaxWidth(),
                radius = 32.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(QingLayout.tileRadius))
                            .background(colors.primaryContainer.copy(alpha = 0.85f))
                            .border(
                                0.75.dp,
                                colors.outlineVariant.copy(alpha = 0.55f),
                                RoundedCornerShape(QingLayout.tileRadius),
                            )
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
                        modifier = Modifier.padding(top = 8.dp),
                    )
                    MochiSurface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.surfaceContainerHigh.copy(alpha = 0.8f),
                        contentColor = colors.onSurfaceVariant,
                    ) {
                        MochiText(
                            state.versionName,
                            style = text.footnote,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(
                                horizontal = 12.dp,
                                vertical = 8.dp,
                            ),
                        )
                    }
                }
            }

            if (state.links.isNotEmpty()) {
                MochiSection(header = stringResource(R.string.home_support_title)) {
                    state.links.forEachIndexed { index, linkInfo ->
                        if (index > 0) MochiDivider()
                        MochiIconRow(
                            title = linkInfo.fullText,
                            icon = Icons.Outlined.Link,
                            onClick = { actions.onOpenLink(linkInfo.url) },
                        )
                    }
                }
            }

            // Quiet brand footer with breathing room below the groups.
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                MochiText(
                    stringResource(R.string.home_brand_subtitle),
                    style = text.footnote,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}

/** Mahiru banner, same treatment as the home screen banner. */
@Composable
private fun AboutBannerMochi() {
    val colors = MochiTheme.colorScheme
    val bannerShape = RoundedCornerShape(32.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(21f / 9f)
            .clip(bannerShape)
            .border(0.75.dp, colors.outlineVariant.copy(alpha = 0.55f), bannerShape),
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
                .padding(horizontal = QingLayout.rowInset, vertical = 16.dp),
        )
    }
}
