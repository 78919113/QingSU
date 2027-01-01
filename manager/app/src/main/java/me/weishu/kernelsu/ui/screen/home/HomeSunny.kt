package me.weishu.kernelsu.ui.screen.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.R
import ui.feice.mochi.basic.Text
import ui.feice.mochi.icons.MochiLucideIcon
import ui.feice.mochi.ios.MochiIosTheme
import ui.feice.mochi.list.MochiListIconTile
import ui.feice.mochi.list.MochiListRow
import ui.feice.mochi.list.MochiListSection
import ui.feice.mochi.theme.MochiTheme

/**
 * 首页 iOS 风格版（mochi-compose）。
 *
 * 按 Parker 选的第一种效果图：iOS 设置式的分组列表，灰底 + 白色圆角分组，
 * 状态、版本信息、了解更多各一组，行与行之间细线分开。
 * 为了不显空，状态卡里把工作状态、版本、运行模式都露出来，
 * 版本组里除了内核和管理器版本，还放了机型、指纹、SELinux、Seccomp。
 *
 * 只改首页：底栏、导航和其他页面仍走原来的 Material / Miuix，
 * 所以这里只在 MochiIosTheme 里画首页内容，不动 MainActivity 的脚手架。
 */
@Composable
fun HomePagerSunny(
    state: HomeUiState,
    actions: HomeActions,
    bottomInnerPadding: Dp,
) {
    MochiIosTheme(isDark = isSystemInDarkTheme()) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Spacer(modifier = Modifier.height(4.dp))
            val sunnyGreeting = stringResource(R.string.sunny_greeting)
            MochiListSection(header = "Xiao Qing") {
                MochiListRow(
                    title = "Xiao Qing",
                    subtitle = sunnyGreeting,
                    leading = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                    Image(
                                        painter = painterResource(R.drawable.ic_launcher_sunny),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(40.dp).clip(CircleShape)
                                        )
                            }
                    }
                    )
            }

            // 提醒：有更新 / 需要新内核 / 需要新管理器 / GKI / LKM 更新 / root 失败时，
            // 原来是散在页面顶部的警告卡，这里收成一组 iOS 风格的行，点一下能进安装。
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
                MochiListSection(header = stringResource(R.string.home_tips)) {
                    warnings.forEach { message ->
                        MochiListRow(
                            title = message,
                            leading = {
                                MochiListIconTile(
                                    containerColor = Color(0xFFFF9500),
                                    contentColor = Color.White,
                                ) {
                                    MochiLucideIcon(name = "triangle-alert", size = 19.dp, contentDescription = null)
                                }
                            },
                            onClick = actions.onInstallClick,
                        )
                    }
                }
            }

            // 状态组：绿盾牌 + 工作正常 / 未安装 / 不支持，副标题给版本或点此安装，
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
            val statusColor = if (ksuActive) Color(0xFF34C759) else Color(0xFFFF3B30)
            val statusIcon = when {
                ksuActive -> "shield-check"
                notInstalled -> "triangle-alert"
                else -> "shield-off"
            }
            MochiListSection(header = stringResource(R.string.home_status)) {
                MochiListRow(
                    title = statusTitle,
                    subtitle = statusSummary,
                    leading = {
                        MochiListIconTile(
                            containerColor = statusColor,
                            contentColor = Color.White,
                        ) {
                            MochiLucideIcon(name = statusIcon, size = 19.dp, contentDescription = null)
                        }
                    },
                    trailing = if (workingMode.isNotEmpty()) {
                        {
                            Text(
                                text = workingMode,
                                style = MochiTheme.textStyles.footnote,
                                color = MochiTheme.colorScheme.primary,
                            )
                        }
                    } else {
                        null
                    },
                    onClick = {
                        if (!state.isLateLoadMode) actions.onInstallClick()
                    },
                )
                if (ksuActive && state.isSafeMode) {
                    MochiListRow(title = stringResource(R.string.safe_mode))
                }
                if (ksuActive && state.isLateLoadMode) {
                    MochiListRow(title = stringResource(R.string.jailbreak_mode))
                }
                if (state.showCustomLkmBadge) {
                    MochiListRow(title = stringResource(R.string.home_lkm_custom))
                }
            }

            // 版本信息组：管理器版本、内核版本、机型、指纹、SELinux、Seccomp，
            // 每行一个彩色小方块图标，跟 iOS 设置的分组列表一个排法。
            val systemInfo = state.systemInfo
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
            MochiListSection(header = stringResource(R.string.home_device_info)) {
                MochiListRow(
                    title = stringResource(R.string.home_manager_version),
                    subtitle = systemInfo.managerVersion,
                    leading = {
                        MochiListIconTile(
                            containerColor = Color(0xFF007AFF),
                            contentColor = Color.White,
                        ) {
                            MochiLucideIcon(name = "tag", size = 19.dp, contentDescription = null)
                        }
                    },
                )
                MochiListRow(
                    title = stringResource(R.string.home_kernel),
                    subtitle = systemInfo.kernelVersion,
                    leading = {
                        MochiListIconTile(
                            containerColor = Color(0xFF5856D6),
                            contentColor = Color.White,
                        ) {
                            MochiLucideIcon(name = "cpu", size = 19.dp, contentDescription = null)
                        }
                    },
                )
                MochiListRow(
                    title = stringResource(R.string.home_device_model),
                    subtitle = systemInfo.deviceModel,
                    leading = {
                        MochiListIconTile(
                            containerColor = Color(0xFF34C759),
                            contentColor = Color.White,
                        ) {
                            MochiLucideIcon(name = "smartphone", size = 19.dp, contentDescription = null)
                        }
                    },
                )
                MochiListRow(
                    title = stringResource(R.string.home_fingerprint),
                    subtitle = systemInfo.fingerprint,
                    leading = {
                        MochiListIconTile(
                            containerColor = Color(0xFFFF9500),
                            contentColor = Color.White,
                        ) {
                            MochiLucideIcon(name = "fingerprint", size = 19.dp, contentDescription = null)
                        }
                    },
                )
                MochiListRow(
                    title = stringResource(R.string.home_selinux_status),
                    subtitle = selinuxDisplay,
                    leading = {
                        MochiListIconTile(
                            containerColor = Color(0xFFFF2D55),
                            contentColor = Color.White,
                        ) {
                            MochiLucideIcon(name = "shield", size = 19.dp, contentDescription = null)
                        }
                    },
                )
                MochiListRow(
                    title = stringResource(R.string.home_seccomp_status),
                    subtitle = seccompDisplay,
                    leading = {
                        MochiListIconTile(
                            containerColor = Color(0xFF8E8E93),
                            contentColor = Color.White,
                        ) {
                            MochiLucideIcon(name = "list-filter", size = 19.dp, contentDescription = null)
                        }
                    },
                )
            }

            // 了解更多组：支持作者、了解 KernelSU，点一下打开链接。
            // learnUrl 提前取出来：stringResource 是 @Composable，不能在 onClick 里调用。
            val learnUrl = stringResource(R.string.home_learn_kernelsu_url)
            MochiListSection(header = stringResource(R.string.home_more)) {
                MochiListRow(
                    title = stringResource(R.string.home_support_title),
                    subtitle = stringResource(R.string.home_support_content),
                    leading = {
                        MochiListIconTile(
                            containerColor = Color(0xFFFF2D55),
                            contentColor = Color.White,
                        ) {
                            MochiLucideIcon(name = "heart", size = 19.dp, contentDescription = null)
                        }
                    },
                    onClick = { actions.onOpenUrl("https://patreon.com/weishu") },
                )
                MochiListRow(
                    title = stringResource(R.string.home_learn_kernelsu),
                    subtitle = stringResource(R.string.home_click_to_learn_kernelsu),
                    leading = {
                        MochiListIconTile(
                            containerColor = Color(0xFF007AFF),
                            contentColor = Color.White,
                        ) {
                            MochiLucideIcon(name = "book-open", size = 19.dp, contentDescription = null)
                        }
                    },
                    onClick = { actions.onOpenUrl(learnUrl) },
                )
            }

            val sunnyMadeWith = stringResource(R.string.sunny_made_with)
            Text(
                text = "SunnySU · $sunnyMadeWith",
                style = MochiTheme.textStyles.footnote,
                color = MochiTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(bottomInnerPadding + 16.dp))
        }
    }
}
