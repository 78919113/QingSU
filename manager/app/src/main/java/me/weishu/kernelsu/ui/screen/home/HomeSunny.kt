package me.weishu.kernelsu.ui.screen.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.statustag.StatusTag

/**
 * Sunny 首页：沉浸式毛玻璃风格（方案 D，Parker 2027-01-02 选定）。
 *
 * 整屏背景是小晴的照片（海边日落那张，竖版），上面浮着半透明的毛玻璃卡片：
 * 问候卡、提醒、状态、版本信息、照片栏、了解更多、底部署名。
 * 只用 Material 3 组件（Card / Text / Icon），不用 mochi——mochi 首页在
 * OPPO Find X8 上切到 Sunny 就闪退，Material 3 首页已确认能正常打开。
 * 内容和之前版本完全一样，只是换了布局和卡片样式。
 */
@Composable
fun HomePagerSunny(
    state: HomeUiState,
    actions: HomeActions,
    bottomInnerPadding: Dp,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // 整屏背景：小晴海边日落的照片，裁剪铺满。
        Image(
            painter = painterResource(R.drawable.xiaoqing_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // 小晴问候卡：头像 + 名字 + 问候语，毛玻璃卡片。
            val sunnyGreeting = stringResource(R.string.sunny_greeting)
            SunnyGlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_launcher_sunny),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                    )
                    Column {
                        Text(text = "Xiao Qing")
                        Text(
                            text = sunnyGreeting,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 提醒：有更新 / 需要新内核 / 需要新管理器 / GKI / LKM 更新 / root 失败时，
            // 点一下能进安装。
            val warnings = buildList {
                if (state.hasUpdate) add(stringResource(R.string.new_version_available, state.latestVersionInfo.versionCode))
                if (state.showManagerPrBuildWarning) add(stringResource(R.string.home_pr_build_warning))
                if (state.showKernelPrBuildWarning) add(stringResource(R.string.home_pr_kernel_warning))
                if (state.showGkiWarning) add(stringResource(R.string.home_gki_warning))
                if (state.requiresNewKernel) add(
                    stringResource(
                        if (state.canInstallKernelUpdate) R.string.require_kernel_version else R.string.require_kernel_version_gki
                    )
                )
                if (state.requiresNewManager) add(stringResource(R.string.require_manager_version))
                if (state.showLkmUpdate) add(stringResource(R.string.home_lkm_update_available))
                if (state.showRootWarning) add(stringResource(R.string.grant_root_failed))
            }
            if (warnings.isNotEmpty()) {
                SunnyGlassCard {
                    Text(
                        text = stringResource(R.string.home_tips),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    warnings.forEach { message ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { actions.onInstallClick() },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // 状态：绿勾 / 警告 / 禁止，副标题给版本或点此安装，
            // 右边是 LKM / GKI 运行模式角标，点整行进安装页。
            val ksuActive = state.ksuVersion != null
            val notInstalled = !ksuActive && state.kernelVersion.isGKI()
            val statusTitle = when {
                ksuActive -> stringResource(R.string.home_working)
                notInstalled -> stringResource(R.string.home_not_installed)
                else -> stringResource(R.string.home_unsupported)
            }
            val statusSummary = when {
                ksuActive -> stringResource(R.string.home_working_version, "${state.ksuVersion}-${state.kernelUAPIVersion}")
                notInstalled -> stringResource(R.string.home_click_to_install)
                else -> stringResource(R.string.home_unsupported_reason)
            }
            val workingMode = if (ksuActive) {
                when (state.lkmMode) {
                    null -> ""
                    true -> "LKM"
                    else -> "GKI"
                }
            } else ""
            val statusIcon = when {
                ksuActive -> Icons.Rounded.CheckCircle
                notInstalled -> Icons.Rounded.Warning
                else -> Icons.Rounded.Block
            }
            SunnyGlassCard {
                Text(
                    text = stringResource(R.string.home_status),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (!state.isLateLoadMode) actions.onInstallClick()
                        },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(statusIcon, contentDescription = statusTitle)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = statusTitle)
                        Text(
                            text = statusSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (workingMode.isNotEmpty()) {
                        StatusTag(
                            label = workingMode,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            backgroundColor = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                if (ksuActive && state.isSafeMode) {
                    Text(text = stringResource(R.string.safe_mode))
                }
                if (ksuActive && state.isLateLoadMode) {
                    Text(text = stringResource(R.string.jailbreak_mode))
                }
                if (state.showCustomLkmBadge) {
                    Text(text = stringResource(R.string.home_lkm_custom))
                }
            }

            // 版本信息：管理器版本、内核版本、机型、指纹、SELinux、Seccomp。
            SunnyGlassCard {
                Text(
                    text = stringResource(R.string.home_device_info),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                SunnyInfoRows(systemInfo = state.systemInfo)
            }

            // 小晴的照片：横向滑动看四张——薰衣草花园、咖啡馆女仆、红色旗袍、玫瑰园。
            SunnyGlassCard {
                Text(
                    text = "小晴的照片",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        listOf(
                            R.drawable.xiaoqing_banner,
                            R.drawable.xiaoqing_maid,
                            R.drawable.xiaoqing_qipao,
                            R.drawable.xiaoqing_rose
                        )
                    ) { photo ->
                        Image(
                            painter = painterResource(photo),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .width(200.dp)
                                .aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(16.dp))
                        )
                    }
                }
            }

            // 了解更多：支持作者、了解 KernelSU，点一下打开链接。
            SunnyGlassCard {
                Text(
                    text = stringResource(R.string.home_more),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                SunnySupportRows(onOpenUrl = actions.onOpenUrl)
            }

            // 底部署名：白字加阴影，直接写在照片上。
            val sunnyMadeWith = stringResource(R.string.sunny_made_with)
            Text(
                text = "SunnySU · $sunnyMadeWith",
                style = MaterialTheme.typography.bodySmall.copy(
                    shadow = Shadow(color = Color.Black.copy(alpha = 0.6f), blurRadius = 8f)
                ),
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(bottomInnerPadding + 16.dp))
        }
    }
}

/**
 * 毛玻璃卡片：半透明的 surface 底色，浮在整屏照片背景上。
 * 不是真的模糊，只是半透明——Compose 里真模糊要另外的库，半透明已经
 * 有毛玻璃的感觉，而且在所有手机上都稳。
 */
@Composable
private fun SunnyGlassCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.80f)
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}

@Composable
private fun SunnyInfoRows(
    systemInfo: SystemInfo,
    modifier: Modifier = Modifier,
) {
    @Composable
    fun InfoRow(
        icon: ImageVector,
        label: String,
        content: String,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(imageVector = icon, contentDescription = label)
            Column(modifier = Modifier.weight(1f)) {
                Text(text = label, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    val selinuxDisplay = when (systemInfo.selinuxStatus) {
        "Enforcing" -> stringResource(R.string.selinux_status_enforcing)
        "Permissive" -> stringResource(R.string.selinux_status_permissive)
        "Disabled" -> stringResource(R.string.selinux_status_disabled)
        else -> stringResource(R.string.selinux_status_unknown)
    }
    val seccompDisplay = when (systemInfo.seccompStatus) {
        -1 -> stringResource(R.string.seccomp_status_not_supported)
        0 -> stringResource(R.string.seccomp_status_disabled)
        1 -> stringResource(R.string.seccomp_status_strict)
        2 -> stringResource(R.string.seccomp_status_filter)
        else -> stringResource(R.string.seccomp_status_unknown)
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        InfoRow(
            icon = Icons.Filled.Tag,
            label = stringResource(R.string.home_manager_version),
            content = systemInfo.managerVersion,
        )
        InfoRow(
            icon = Icons.Filled.DeveloperBoard,
            label = stringResource(R.string.home_kernel),
            content = systemInfo.kernelVersion,
        )
        InfoRow(
            icon = Icons.Filled.Smartphone,
            label = stringResource(R.string.home_device_model),
            content = systemInfo.deviceModel,
        )
        InfoRow(
            icon = Icons.Filled.Fingerprint,
            label = stringResource(R.string.home_fingerprint),
            content = systemInfo.fingerprint,
        )
        InfoRow(
            icon = Icons.Filled.Security,
            label = stringResource(R.string.home_selinux_status),
            content = selinuxDisplay,
        )
        InfoRow(
            icon = Icons.Filled.FilterList,
            label = stringResource(R.string.home_seccomp_status),
            content = seccompDisplay,
        )
    }
}

@Composable
private fun SunnySupportRows(
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val learnMoreUrl = stringResource(R.string.home_learn_kernelsu_url)

    @Composable
    fun LinkRow(
        icon: ImageVector,
        headline: String,
        supporting: String,
        onClick: () -> Unit,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(imageVector = icon, contentDescription = headline)
            Column(modifier = Modifier.weight(1f)) {
                Text(text = headline)
                Text(
                    text = supporting,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null)
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        LinkRow(
            icon = Icons.Filled.VolunteerActivism,
            headline = stringResource(R.string.home_support_title),
            supporting = stringResource(R.string.home_support_content),
            onClick = { onOpenUrl("https://patreon.com/weishu") },
        )
        LinkRow(
            icon = Icons.AutoMirrored.Filled.MenuBook,
            headline = stringResource(R.string.home_learn_kernelsu),
            supporting = stringResource(R.string.home_click_to_learn_kernelsu),
            onClick = { onOpenUrl(learnMoreUrl) },
        )
    }
}
