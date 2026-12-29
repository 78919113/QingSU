package me.weishu.kernelsu.ui.screen.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Rule
import androidx.compose.material.icons.filled.Adb
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DeveloperMode
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LayersClear
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.SystemUpdateAlt
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.UiStyle
import me.weishu.kernelsu.ui.component.KsuIsValid
import me.weishu.kernelsu.ui.component.material.SendLogBottomSheet
import me.weishu.kernelsu.ui.component.material.SnackBarHost
import me.weishu.kernelsu.ui.component.mochi.MochiDivider
import me.weishu.kernelsu.ui.component.mochi.MochiFilterChip
import me.weishu.kernelsu.ui.component.mochi.MochiGlassCard
import me.weishu.kernelsu.ui.component.mochi.MochiIconRow
import me.weishu.kernelsu.ui.component.mochi.MochiPage
import me.weishu.kernelsu.ui.component.mochi.MochiQingTheme
import me.weishu.kernelsu.ui.component.mochi.MochiSection
import me.weishu.kernelsu.ui.component.mochi.MochiSectionHeader
import me.weishu.kernelsu.ui.component.mochi.MochiSegmentedRow
import me.weishu.kernelsu.ui.component.mochi.MochiSwitchRow
import me.weishu.kernelsu.ui.component.mochi.QingLayout
import me.weishu.kernelsu.ui.component.uninstalldialog.UninstallDialog
import ui.feice.mochi.basic.Text as MochiText
import ui.feice.mochi.theme.MochiTheme

/**
 * QingSU v5 Mochi (liquid glass) settings page.
 *
 * Functionally mirrors [SettingPagerMaterial] item for item, regrouped
 * iOS-Settings style: updates / appearance / profile template / kernel
 * features / advanced / uninstall / about. All conditional visibility
 * (KsuIsValid, isLkmMode, isLateLoadMode) and feature-status summaries
 * follow the Material version exactly.
 *
 * Only plain translucent surfaces are used; no backdrop / layer-capture
 * effects anywhere (ColorOS / Dimensity GPU crash lesson).
 */
@Composable
fun SettingPagerMochi(
    uiState: SettingsUiState,
    actions: SettingsScreenActions,
    bottomInnerPadding: Dp,
) {
    MochiQingTheme {
        SettingMochiContent(uiState, actions, bottomInnerPadding)
    }
}

@Composable
private fun SettingMochiContent(
    uiState: SettingsUiState,
    actions: SettingsScreenActions,
    bottomInnerPadding: Dp,
) {
    val colors = MochiTheme.colorScheme
    val text = MochiTheme.textStyles
    val snackBarHost = remember { SnackbarHostState() }
    val showUninstallDialog = rememberSaveable { mutableStateOf(false) }
    var showBottomSheet by remember { mutableStateOf(false) }

    UninstallDialog(
        show = showUninstallDialog.value,
        onDismissRequest = { showUninstallDialog.value = false },
    )

    Box(Modifier.fillMaxSize()) {
        MochiPage(
            title = stringResource(R.string.settings),
            bottomPadding = bottomInnerPadding,
        ) {
            // Updates
            KsuIsValid {
                MochiSection(header = stringResource(R.string.module_update)) {
                    MochiSwitchRow(
                        title = stringResource(R.string.settings_check_update),
                        subtitle = stringResource(R.string.settings_check_update_summary),
                        checked = uiState.checkUpdate,
                        icon = Icons.Filled.SystemUpdate,
                        onCheckedChange = actions.onSetCheckUpdate,
                    )
                    MochiDivider()
                    MochiSwitchRow(
                        title = stringResource(R.string.settings_module_check_update),
                        subtitle = stringResource(R.string.settings_check_update_summary),
                        checked = uiState.checkModuleUpdate,
                        icon = Icons.Filled.SystemUpdateAlt,
                        onCheckedChange = actions.onSetCheckModuleUpdate,
                    )
                }
            }

            // Appearance: UI mode, component library, theme
            MochiSection(header = stringResource(R.string.settings_theme_group_interface)) {
                MochiSegmentedRow(
                    title = stringResource(R.string.settings_ui_mode),
                    subtitle = stringResource(R.string.settings_ui_mode_summary),
                    items = UiMode.entries.map { it.name },
                    selectedIndex = if (uiState.uiMode == UiMode.Material.value) 1 else 0,
                    onSelect = actions.onSetUiModeIndex,
                )
                MochiDivider()
                MochiChipPickerRow(
                    title = stringResource(R.string.settings_ui_library),
                    subtitle = stringResource(R.string.settings_ui_library_summary),
                    items = listOf(
                        stringResource(R.string.ui_style_warm),
                        stringResource(R.string.ui_style_mochi),
                        stringResource(R.string.ui_style_meow),
                        stringResource(R.string.ui_style_komo),
                        stringResource(R.string.ui_style_opuix),
                    ),
                    selectedIndex = UiStyle.fromValue(uiState.uiStyle).ordinal,
                    onSelect = actions.onSetUiStyleIndex,
                )
                MochiDivider()
                MochiIconRow(
                    title = stringResource(R.string.settings_theme),
                    subtitle = stringResource(R.string.settings_theme_summary),
                    icon = Icons.Filled.Palette,
                    onClick = actions.onOpenTheme,
                )
            }

            // App profile template
            KsuIsValid {
                MochiSection(header = stringResource(R.string.profile)) {
                    MochiIconRow(
                        title = stringResource(R.string.settings_profile_template),
                        subtitle = stringResource(R.string.settings_profile_template_summary),
                        icon = Icons.Filled.Description,
                        onClick = actions.onOpenProfileTemplate,
                    )
                }
            }

            // Kernel features
            KsuIsValid {
                MochiSection(header = stringResource(R.string.home_system_info)) {
                    MochiChipPickerRow(
                        title = stringResource(R.string.settings_sucompat),
                        subtitle = featureSummary(
                            uiState.suCompatStatus,
                            R.string.settings_sucompat_summary,
                        ),
                        items = listOf(
                            stringResource(R.string.settings_mode_enable_by_default),
                            stringResource(R.string.settings_mode_disable_until_reboot),
                            stringResource(R.string.settings_mode_disable_always),
                        ),
                        selectedIndex = uiState.suCompatMode,
                        enabled = uiState.suCompatStatus == "supported",
                        onSelect = actions.onSetSuCompatMode,
                    )
                    MochiDivider()
                    MochiSwitchRow(
                        title = stringResource(R.string.settings_kernel_umount),
                        subtitle = featureSummary(
                            uiState.kernelUmountStatus,
                            R.string.settings_kernel_umount_summary,
                        ),
                        checked = uiState.isKernelUmountEnabled,
                        enabled = uiState.kernelUmountStatus == "supported",
                        icon = Icons.Filled.LayersClear,
                        onCheckedChange = actions.onSetKernelUmountEnabled,
                    )
                    MochiDivider()
                    MochiSwitchRow(
                        title = stringResource(R.string.settings_selinux_hide),
                        subtitle = featureSummary(
                            uiState.selinuxHideStatus,
                            R.string.settings_selinux_hide_summary,
                        ),
                        checked = uiState.isSelinuxHideEnabled,
                        enabled = uiState.selinuxHideStatus == "supported",
                        icon = Icons.Filled.Security,
                        onCheckedChange = actions.onSetSelinuxHideEnabled,
                    )
                    MochiDivider()
                    MochiSwitchRow(
                        title = stringResource(R.string.settings_sulog),
                        subtitle = featureSummary(
                            uiState.sulogStatus,
                            R.string.settings_sulog_summary,
                        ),
                        checked = uiState.isSulogEnabled,
                        enabled = uiState.sulogStatus == "supported",
                        icon = Icons.AutoMirrored.Filled.Article,
                        onCheckedChange = actions.onSetSulogEnabled,
                    )
                    MochiDivider()
                    MochiSwitchRow(
                        title = stringResource(R.string.settings_adb_root),
                        subtitle = featureSummary(
                            uiState.adbRootStatus,
                            R.string.settings_adb_root_summary,
                        ),
                        checked = uiState.isAdbRootEnabled,
                        enabled = uiState.adbRootStatus == "supported",
                        icon = Icons.Filled.Adb,
                        onCheckedChange = actions.onSetAdbRootEnabled,
                    )
                    MochiDivider()
                    MochiSwitchRow(
                        title = stringResource(R.string.settings_shell_su_adb_only),
                        subtitle = featureSummary(
                            uiState.shellSuAdbOnlyStatus,
                            R.string.settings_shell_su_adb_only_summary,
                        ),
                        checked = uiState.isShellSuAdbOnlyEnabled,
                        enabled = uiState.shellSuAdbOnlyStatus == "supported",
                        icon = Icons.Filled.VerifiedUser,
                        onCheckedChange = actions.onSetShellSuAdbOnlyEnabled,
                    )
                    MochiDivider()
                    MochiSwitchRow(
                        title = stringResource(R.string.settings_soft_reboot),
                        subtitle = stringResource(R.string.settings_soft_reboot_summary),
                        checked = uiState.isLateLoadMode || uiState.useSoftReboot,
                        enabled = !uiState.isLateLoadMode,
                        icon = Icons.Filled.RestartAlt,
                        onCheckedChange = actions.onSetUseSoftReboot,
                    )
                }

                // Advanced
                MochiSection(header = stringResource(R.string.advanced_options)) {
                    MochiSwitchRow(
                        title = stringResource(R.string.settings_umount_modules_default),
                        subtitle = stringResource(
                            R.string.settings_umount_modules_default_summary
                        ),
                        checked = uiState.isDefaultUmountModules,
                        icon = Icons.AutoMirrored.Filled.Rule,
                        onCheckedChange = actions.onSetDefaultUmountModules,
                    )
                    MochiDivider()
                    MochiSwitchRow(
                        title = stringResource(R.string.enable_web_debugging),
                        subtitle = stringResource(R.string.enable_web_debugging_summary),
                        checked = uiState.enableWebDebugging,
                        icon = Icons.Filled.DeveloperMode,
                        onCheckedChange = actions.onSetEnableWebDebugging,
                    )
                    MochiDivider()
                    MochiSwitchRow(
                        title = stringResource(R.string.settings_auto_jailbreak),
                        subtitle = stringResource(R.string.settings_auto_jailbreak_summary),
                        checked = uiState.autoJailbreak,
                        enabled = uiState.isLateLoadMode,
                        icon = Icons.Filled.FlashOn,
                        onCheckedChange = actions.onSetAutoJailbreak,
                    )
                }
            }

            // Kernel uninstall (LKM mode only): danger action gets its
            // own error-tinted glass card, apart from the normal groups.
            if (uiState.isLkmMode) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MochiSectionHeader(stringResource(R.string.settings_uninstall))
                    MochiGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        color = colors.errorContainer.copy(alpha = 0.55f),
                        contentColor = colors.onErrorContainer,
                        // Late-load mode cannot uninstall; a null onClick
                        // also drops the chevron, matching a disabled row.
                        onClick = if (uiState.isLateLoadMode) {
                            null
                        } else {
                            { showUninstallDialog.value = true }
                        },
                    ) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = QingLayout.rowInset,
                                    vertical = 16.dp,
                                ),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colors.error.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Filled.Delete,
                                    null,
                                    tint = if (uiState.isLateLoadMode) {
                                        colors.onSurfaceVariant
                                    } else {
                                        colors.error
                                    },
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                            MochiText(
                                stringResource(R.string.settings_uninstall),
                                style = text.body,
                                color = if (uiState.isLateLoadMode) {
                                    colors.onSurfaceVariant
                                } else {
                                    colors.error
                                },
                                modifier = Modifier.weight(1f),
                            )
                            if (!uiState.isLateLoadMode) {
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    null,
                                    tint = colors.error.copy(alpha = 0.6f),
                                )
                            }
                        }
                    }
                }
            }

            // Support / about
            MochiSection(header = stringResource(R.string.module_repo_support)) {
                MochiIconRow(
                    title = stringResource(R.string.send_log),
                    icon = Icons.Filled.BugReport,
                    onClick = { showBottomSheet = true },
                )
                MochiDivider()
                MochiIconRow(
                    title = stringResource(R.string.about),
                    icon = Icons.Filled.Info,
                    onClick = actions.onOpenAbout,
                )
            }
        }

        SnackBarHost(
            hostState = snackBarHost,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = bottomInnerPadding),
        )

        if (showBottomSheet) {
            SendLogBottomSheet(
                onDismiss = { showBottomSheet = false },
                snackbarHostState = snackBarHost,
            )
        }
    }
}

/**
 * Picker row for option sets whose labels are too long for a segmented
 * control (five component-library styles, three SuCompat modes): label
 * above a horizontally scrollable chip row, same layout rhythm as
 * MochiSegmentedRow.
 */
@Composable
private fun MochiChipPickerRow(
    title: String,
    subtitle: String? = null,
    items: List<String>,
    selectedIndex: Int,
    enabled: Boolean = true,
    onSelect: (Int) -> Unit,
) {
    val colors = MochiTheme.colorScheme
    val text = MochiTheme.textStyles
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = QingLayout.rowInset, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column {
            MochiText(title, style = text.body, color = colors.onSurface)
            if (subtitle != null) {
                MochiText(subtitle, style = text.footnote, color = colors.onSurfaceVariant)
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items.forEachIndexed { index, label ->
                MochiFilterChip(
                    label = label,
                    selected = index == selectedIndex,
                    onClick = { if (enabled) onSelect(index) },
                )
            }
        }
    }
}

/** Feature-status summary, same mapping as the Material settings page. */
@Composable
private fun featureSummary(status: String, @StringRes defaultSummary: Int): String =
    when (status) {
        "unsupported" -> stringResource(R.string.feature_status_unsupported_summary)
        "managed" -> stringResource(R.string.feature_status_managed_summary)
        "forced" -> stringResource(R.string.feature_status_forced_summary)
        else -> stringResource(defaultSummary)
    }
