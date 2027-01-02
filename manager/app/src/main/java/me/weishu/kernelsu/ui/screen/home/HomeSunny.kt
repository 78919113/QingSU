package me.weishu.kernelsu.ui.screen.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.time.LocalTime
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.util.getManagerVersion
import me.weishu.kernelsu.ui.util.getSepolicyStatus
import me.weishu.kernelsu.ui.util.getSuVersion

// Sunny 首页：Material 3 风格，不用 mochi 组件。
// 之前版本用 mochiColors() / MochiCard / MochiSection，在 OPPO Find X8 上切到 Sunny 就闪退；
// Material 首页（HomeMaterial.kt）用 MaterialTheme + Material3 Card，能正常打开，所以 Sunny 首页也改用同一套。
// 小晴元素：太阳图标（点一下旋转）、按时段问候、小晴头像问候卡、底部“由小晴打造”。

@Composable
fun HomePagerSunny(
    state: HomeUiState,
    actions: HomeActions,
    bottomInnerPadding: Dp,
) {
    var showSunny by remember { mutableStateOf(false) }
    var sunnyRotation by remember { mutableStateOf(0f) }
    val sunnyScale by animateFloatAsState(
        targetValue = if (showSunny) 1.2f else 1f,
        animationSpec = tween(durationMillis = 500)
    )
    val sunnyAlpha by animateFloatAsState(
        targetValue = if (showSunny) 1f else 0.7f,
        animationSpec = tween(durationMillis = 500)
    )
    val sunnyRotationAnim by animateFloatAsState(
        targetValue = sunnyRotation,
        animationSpec = tween(durationMillis = 1000)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(bottom = bottomInnerPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
        }
        item {
            HomeSunnyTopBar(
                state = state,
                onSunnyClick = {
                    showSunny = !showSunny
                    sunnyRotation += 360f
                },
                sunnyRotation = sunnyRotationAnim,
                sunnyScale = sunnyScale,
                sunnyAlpha = sunnyAlpha
            )
        }
        item {
            SunnyXiaoQingCard(
                sunnyRotation = sunnyRotationAnim,
                sunnyScale = sunnyScale,
                sunnyAlpha = sunnyAlpha
            )
        }
        item {
            SunnyKernelCard(
                state = state,
                onClick = { actions.onKernelClick() }
            )
        }
        item {
            SunnySystemCard(state = state)
        }
        item {
            SunnyShortcuts(actions = actions)
        }
        item {
            SunnyFooter()
        }
        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun HomeSunnyTopBar(
    state: HomeUiState,
    onSunnyClick: () -> Unit,
    sunnyRotation: Float,
    sunnyScale: Float,
    sunnyAlpha: Float,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = stringResource(R.string.home_sunny_title),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = stringResource(R.string.home_sunny_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }
        Image(
            painter = painterResource(R.drawable.ic_sunny),
            contentDescription = stringResource(R.string.home_sunny_icon_desc),
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                .clickable { onSunnyClick() }
                .rotate(sunnyRotation)
                .scale(sunnyScale)
                .alpha(sunnyAlpha),
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
private fun SunnyXiaoQingCard(
    sunnyRotation: Float,
    sunnyScale: Float,
    sunnyAlpha: Float,
) {
    val sunnyGreeting = when (LocalTime.now().hour) {
        in 5..11 -> stringResource(R.string.home_sunny_greeting_morning)
        in 12..17 -> stringResource(R.string.home_sunny_greeting_afternoon)
        in 18..22 -> stringResource(R.string.home_sunny_greeting_evening)
        else -> stringResource(R.string.home_sunny_greeting_night)
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.ic_launcher_sunny),
                contentDescription = null,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .rotate(sunnyRotation)
                    .scale(sunnyScale)
                    .alpha(sunnyAlpha),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = sunnyGreeting,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.sunny_greeting),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
private fun SunnyKernelCard(
    state: HomeUiState,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.home_sunny_kernel_status),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (state.isKernelWorking) stringResource(R.string.home_sunny_working) else stringResource(R.string.home_sunny_not_working),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (state.isKernelWorking) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.home_sunny_kernel_version, state.kernelVersion),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.home_sunny_su_version, getSuVersion()),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun SunnySystemCard(state: HomeUiState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.home_sunny_device_info),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.home_sunny_android_version),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
                Text(
                    text = state.androidVersion,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.home_sunny_selinux_status),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
                Text(
                    text = getSepolicyStatus(),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.home_sunny_manager_version),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
                Text(
                    text = getManagerVersion(),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun SunnyShortcuts(
    actions: HomeActions,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.home_sunny_shortcuts),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SunnyIconText(
                icon = R.drawable.ic_install,
                text = stringResource(R.string.home_sunny_install),
                onClick = { actions.onInstallClick() }
            )
            SunnyIconText(
                icon = R.drawable.ic_superuser,
                text = stringResource(R.string.home_sunny_superuser),
                onClick = { actions.onSuperuserClick() }
            )
            SunnyIconText(
                icon = R.drawable.ic_module,
                text = stringResource(R.string.home_sunny_module),
                onClick = { actions.onModuleClick() }
            )
        }
    }
}

@Composable
private fun SunnyIconText(
    icon: Int,
    text: String,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .clickable { onClick() }
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = text,
            modifier = Modifier.size(24.dp),
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SunnyFooter() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "SunnySU · " + stringResource(R.string.sunny_made_with),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.home_sunny_version, getManagerVersion()),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
