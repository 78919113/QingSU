package me.weishu.kernelsu.ui.screen.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.material.SegmentedColumn
import me.weishu.kernelsu.ui.component.material.SegmentedListItem
import me.weishu.kernelsu.ui.component.material.TonalCard
import me.weishu.kernelsu.ui.component.statustag.StatusTag

/**
 * Sunny 首页：Material 3 风格，不用 mochi 组件。
 *
 * 之前版本用 mochi-compose（MochiIosTheme / MochiListSection / MochiListRow 等），
 * 在 OPPO Find X8 上切到 Sunny 就闪退；Material 首页（HomeMaterial.kt）用同一套
 * Material 3 组件能正常打开，所以 Sunny 首页也改用 Material 3，只保留小晴元素。
 * 内容和旧版 Sunny 首页完全一样：小晴问候卡、提醒、状态、版本信息、了解更多、底部署名。
 */
@Composable
fun HomePagerSunny(
    state: HomeUiState,
    actions: HomeActions,
    bottomInnerPadding: Dp,
) {
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Spacer(modifier = Modifier.height(4.dp))

        // 小晴问候卡
        val sunnyGreeting = stringResource(R.string.sunny_greeting)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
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

        // 小晴大图横幅：薰衣草花园那张，阳光下的她。
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
        ) {
            Image(
                painter = painterResource(R.drawable.xiaoqing_banner),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(20.dp))
            )
        }

        // 提醒：有更新 / 需要新内核 / 需要新管理器 / GKI / LKM 更新 / root 失败时，
        // 原来是散在页面顶部的警告卡，这里收成一组，点一下能进安装。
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
            Text(
                text = stringResource(R.string.home_tips),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            warnings.forEach { message ->
                SunnyWarningCard(
                    message = message,
                    onClick = actions.onInstallClick
                )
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
        Text(
            text = stringResource(R.string.home_status),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )
        SegmentedColumn(modifier = Modifier.fillMaxWidth()) {
            item {
                SegmentedListItem(
                    onClick = {
                        if (!state.isLateLoadMode) actions.onInstallClick()
                    },
                    headlineContent = { Text(text = statusTitle) },
                    supportingContent = { Text(text = statusSummary) },
                    leadingContent = { Icon(statusIcon, contentDescription = statusTitle) },
                    trailingContent = if (workingMode.isNotEmpty()) {
                        {
                            StatusTag(
                                label = workingMode,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                backgroundColor = MaterialTheme.colorScheme.primary
                            )
                        }
                    } else {
                        null
                    },
                )
            }
            if (ksuActive && state.isSafeMode) {
                item {
                    SegmentedListItem(
                        headlineContent = { Text(stringResource(R.string.safe_mode)) }
                    )
                }
            }
            if (ksuActive && state.isLateLoadMode) {
                item {
                    SegmentedListItem(
                        headlineContent = { Text(stringResource(R.string.jailbreak_mode)) }
                    )
                }
            }
            if (state.showCustomLkmBadge) {
                item {
                    SegmentedListItem(
                        headlineContent = { Text(stringResource(R.string.home_lkm_custom)) }
                    )
                }
            }
        }

        // 版本信息：管理器版本、内核版本、机型、指纹、SELinux、Seccomp。
        Text(
            text = stringResource(R.string.home_device_info),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )
        SunnyInfoCard(systemInfo = state.systemInfo)

        // 小晴的照片：横向滑动看另外三张。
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

        // 了解更多：支持作者、了解 KernelSU，点一下打开链接。
        Text(
            text = stringResource(R.string.home_more),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )
        SunnySupportLinks(onOpenUrl = actions.onOpenUrl)

        val sunnyMadeWith = stringResource(R.string.sunny_made_with)
        Text(
            text = "SunnySU · $sunnyMadeWith",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(bottomInnerPadding + 16.dp))
    }
}

@Composable
private fun SunnyWarningCard(
    message: String,
    onClick: (() -> Unit)? = null,
) {
    val content = @Composable {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
    }
    if (onClick != null) {
        TonalCard(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            onClick = onClick,
            content = content
        )
    } else {
        TonalCard(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            content = content
        )
    }
}

@Composable
private fun SunnyInfoCard(
    systemInfo: SystemInfo,
    modifier: Modifier = Modifier,
) {
    @Composable
    fun InfoCardItem(
        icon: ImageVector,
        label: String,
        content: String,
        modifier: Modifier = Modifier,
    ) {
        SegmentedListItem(
            modifier = modifier,
            headlineContent = { Text(text = label, style = MaterialTheme.typography.bodyLarge) },
            leadingContent = { Icon(imageVector = icon, contentDescription = label) },
            supportingContent = {
                Text(
                    text = content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
        )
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
        verticalArrangement = Arrangement.spacedBy(13.dp),
    ) {
        SegmentedColumn(modifier = Modifier.fillMaxWidth()) {
            item {
                InfoCardItem(
                    icon = Icons.Filled.Tag,
                    label = stringResource(R.string.home_manager_version),
                    content = systemInfo.managerVersion,
                )
            }
            item {
                InfoCardItem(
                    icon = Icons.Filled.DeveloperBoard,
                    label = stringResource(R.string.home_kernel),
                    content = systemInfo.kernelVersion,
                )
            }
            item {
                InfoCardItem(
                    icon = Icons.Filled.Smartphone,
                    label = stringResource(R.string.home_device_model),
                    content = systemInfo.deviceModel,
                )
            }
            item {
                InfoCardItem(
                    icon = Icons.Filled.Fingerprint,
                    label = stringResource(R.string.home_fingerprint),
                    content = systemInfo.fingerprint,
                )
            }
        }
        SegmentedColumn(modifier = Modifier.fillMaxWidth()) {
            item {
                InfoCardItem(
                    icon = Icons.Filled.Security,
                    label = stringResource(R.string.home_selinux_status),
                    content = selinuxDisplay,
                )
            }
            item {
                InfoCardItem(
                    icon = Icons.Filled.FilterList,
                    label = stringResource(R.string.home_seccomp_status),
                    content = seccompDisplay,
                )
            }
        }
    }
}

@Composable
private fun SunnySupportLinks(
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val learnMoreUrl = stringResource(R.string.home_learn_kernelsu_url)

    SegmentedColumn(modifier = modifier.fillMaxWidth()) {
        item {
            SegmentedListItem(
                onClick = { onOpenUrl("https://patreon.com/weishu") },
                headlineContent = { Text(stringResource(R.string.home_support_title)) },
                supportingContent = { Text(stringResource(R.string.home_support_content)) },
                leadingContent = {
                    Icon(Icons.Filled.VolunteerActivism, stringResource(R.string.home_support_title))
                },
                trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null) },
            )
        }
        item {
            SegmentedListItem(
                onClick = { onOpenUrl(learnMoreUrl) },
                headlineContent = { Text(stringResource(R.string.home_learn_kernelsu)) },
                supportingContent = { Text(stringResource(R.string.home_click_to_learn_kernelsu)) },
                leadingContent = {
                    Icon(Icons.AutoMirrored.Filled.MenuBook, stringResource(R.string.home_learn_kernelsu))
                },
                trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null) },
            )
        }
    }
}
