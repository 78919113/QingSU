package me.weishu.kernelsu.ui.screen.install

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DriveFileMove
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.dialog.rememberConfirmDialog
import me.weishu.kernelsu.ui.component.material.SnackBarHost
import me.weishu.kernelsu.ui.component.mochi.MochiDivider
import me.weishu.kernelsu.ui.component.mochi.MochiIconRow
import me.weishu.kernelsu.ui.component.mochi.MochiPage
import me.weishu.kernelsu.ui.component.mochi.MochiPrimaryButton
import me.weishu.kernelsu.ui.component.mochi.MochiQingTheme
import me.weishu.kernelsu.ui.component.mochi.MochiSection
import me.weishu.kernelsu.ui.component.mochi.MochiSwitchRow
import me.weishu.kernelsu.ui.component.mochi.QingLayout
import me.weishu.kernelsu.ui.util.LkmSelection
import ui.feice.mochi.theme.MochiTheme

/**
 * QingSU v5: Mochi (liquid glass) variant of the install screen.
 * Functionally identical to [InstallScreenMaterial]; only the layout
 * and components differ. Plain translucent surfaces only, no backdrop
 * or layer-capture effects (ColorOS / Dimensity crash lesson).
 */
@Composable
internal fun InstallScreenMochi(
    uiState: InstallUiState,
    actions: InstallScreenActions,
    snackBarHost: SnackbarHostState,
) {
    MochiQingTheme {
        Box(Modifier.fillMaxSize()) {
            MochiPage(
                title = stringResource(R.string.install),
                onBack = actions.onBack,
            ) {
                SelectInstallMethodMochi(
                    state = uiState,
                    onSelected = actions.onSelectMethod,
                    onDownloadFile = actions.onDownloadFile,
                    onSelectBootImage = actions.onSelectBootImage,
                )

                InstallOptionsMochi(uiState = uiState, actions = actions)

                AdvancedOptionsMochi(uiState = uiState, actions = actions)

                Column {
                    Spacer(Modifier.height(8.dp))
                    MochiPrimaryButton(
                        label = stringResource(R.string.install_next),
                        enabled = uiState.installMethod != null,
                        onClick = actions.onNext,
                    )
                    Spacer(Modifier.height(16.dp))
                }
            }
            SnackBarHost(
                hostState = snackBarHost,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .safeDrawingPadding()
                    .padding(horizontal = QingLayout.pagePadding, vertical = 16.dp),
            )
        }
    }
}

@Composable
private fun SelectInstallMethodMochi(
    state: InstallUiState,
    onSelected: (InstallMethod) -> Unit,
    onDownloadFile: () -> Unit,
    onSelectBootImage: () -> Unit,
) {
    val confirmDialog = rememberConfirmDialog(
        onConfirm = {
            onSelected(InstallMethod.DirectInstallToInactiveSlot)
        },
        onDismiss = null
    )
    val dialogTitle = stringResource(android.R.string.dialog_alert_title)
    val dialogContent = stringResource(R.string.install_inactive_slot_warning)

    val onClick = { option: InstallMethod ->
        when (option) {
            is InstallMethod.SelectFile -> onSelectBootImage()
            is InstallMethod.DownloadFile -> onDownloadFile()
            is InstallMethod.DirectInstall -> onSelected(option)
            is InstallMethod.DirectInstallToInactiveSlot -> confirmDialog.showConfirm(dialogTitle, dialogContent)
        }
    }

    key(state.installMethodOptions.size) {
        MochiSection {
            state.installMethodOptions.forEachIndexed { index, option ->
                if (index > 0) MochiDivider()
                val selected = option.javaClass == state.installMethod?.javaClass
                InstallSelectableRow(
                    title = stringResource(option.label),
                    subtitle = option.summary,
                    selected = selected,
                    onClick = { onClick(option) },
                )
            }
        }
    }
}

/**
 * Radio row for the install method / partition pickers: the selected row
 * gets an inset tonal fill plus a filled check circle, so the choice
 * reads at a glance inside the glass group. Title 16sp, summary 13sp.
 */
@Composable
private fun InstallSelectableRow(
    title: String,
    subtitle: String? = null,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MochiTheme.colorScheme
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (selected) {
                    colors.primaryContainer.copy(alpha = 0.55f)
                } else {
                    Color.Transparent
                }
            )
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) colors.primary else Color.Transparent)
                    .border(
                        width = 2.dp,
                        color = if (selected) colors.primary else colors.outline,
                        shape = RoundedCornerShape(12.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Icon(
                        Icons.Filled.Check,
                        null,
                        tint = colors.onPrimary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    lineHeight = 20.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** Partition picker, stock-backup toggle and local LKM file row. */
@Composable
private fun InstallOptionsMochi(
    uiState: InstallUiState,
    actions: InstallScreenActions,
) {
    val colors = MochiTheme.colorScheme
    var partitionExpanded by rememberSaveable { mutableStateOf(false) }

    val isDownload = uiState.installMethod is InstallMethod.DownloadFile
    val partitionItems = if (isDownload) {
        uiState.remoteDisplayPartitions
    } else {
        uiState.displayPartitions
    }
    val partitionIndex = if (isDownload) {
        uiState.remotePartitionSelectionIndex
    } else {
        uiState.partitionSelectionIndex
    }

    val rows = buildList<@Composable () -> Unit> {
        if (partitionItems.isNotEmpty()) add {
            MochiIconRow(
                title = if (isDownload) {
                    stringResource(R.string.install_select_partition)
                } else {
                    "${stringResource(R.string.install_select_partition)} (${uiState.slotSuffix})"
                },
                subtitle = partitionItems.getOrNull(partitionIndex),
                icon = Icons.Filled.Edit,
                trailing = {
                    val rotationState by animateFloatAsState(
                        targetValue = if (partitionExpanded) 180f else 0f,
                        label = "PartitionExpandRotation"
                    )
                    Icon(
                        imageVector = Icons.Filled.ExpandMore,
                        contentDescription = stringResource(R.string.expand),
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.graphicsLayer { rotationZ = rotationState },
                    )
                },
                onClick = if (uiState.canSelectPartition) {
                    { partitionExpanded = !partitionExpanded }
                } else {
                    null
                },
            )
            if (partitionExpanded && uiState.canSelectPartition) {
                partitionItems.forEachIndexed { index, name ->
                    MochiDivider()
                    InstallSelectableRow(
                        title = name,
                        selected = index == partitionIndex,
                        onClick = {
                            actions.onSelectPartition(index)
                            partitionExpanded = false
                        },
                    )
                }
            }
        }
        if (uiState.canForceBackup) add {
            MochiSwitchRow(
                title = stringResource(R.string.install_force_backup),
                subtitle = stringResource(R.string.install_force_backup_summary),
                checked = uiState.forceBackup,
                onCheckedChange = actions.onSelectForceBackup,
            )
        }
        add {
            MochiIconRow(
                title = stringResource(R.string.install_upload_lkm_file),
                subtitle = (uiState.lkmSelection as? LkmSelection.LkmUri)?.let {
                    stringResource(
                        R.string.selected_lkm,
                        it.uri.lastPathSegment ?: "(file)"
                    )
                },
                icon = Icons.AutoMirrored.Filled.DriveFileMove,
                trailing = if (uiState.lkmSelection is LkmSelection.LkmUri) {
                    {
                        IconButton(onClick = actions.onClearLkm) {
                            Icon(
                                Icons.Filled.Close,
                                contentDescription = stringResource(android.R.string.cancel),
                                tint = colors.onSurfaceVariant,
                            )
                        }
                    }
                } else {
                    null
                },
                onClick = actions.onUploadLkm,
            )
        }
    }

    MochiSection {
        rows.forEachIndexed { index, row ->
            if (index > 0) MochiDivider()
            row()
        }
    }
}

@Composable
private fun AdvancedOptionsMochi(
    uiState: InstallUiState,
    actions: InstallScreenActions,
) {
    val colors = MochiTheme.colorScheme
    MochiSection {
        val rotationState by animateFloatAsState(
            targetValue = if (uiState.advancedOptionsShown) 180f else 0f,
            label = "RotationAnimation"
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = actions.onAdvancedOptionsClicked)
                .padding(horizontal = 12.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.advanced_options),
                fontSize = 16.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surfaceContainerHigh.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.ExpandMore,
                    contentDescription = stringResource(R.string.expand),
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier
                        .size(20.dp)
                        .graphicsLayer { rotationZ = rotationState },
                )
            }
        }
        if (uiState.advancedOptionsShown) {
            MochiDivider()
            MochiSwitchRow(
                title = stringResource(id = R.string.allow_shell),
                subtitle = stringResource(id = R.string.allow_shell_summary),
                checked = uiState.allowShell,
                onCheckedChange = actions.onSelectAllowShell,
            )
            MochiDivider()
            MochiSwitchRow(
                title = stringResource(id = R.string.enable_adb),
                subtitle = stringResource(id = R.string.enable_adb_summary),
                checked = uiState.enableAdb,
                onCheckedChange = actions.onSelectEnableAdb,
            )
        }
    }
}
