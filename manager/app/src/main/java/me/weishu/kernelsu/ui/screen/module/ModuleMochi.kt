package me.weishu.kernelsu.ui.screen.module

import android.app.Activity.RESULT_OK
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.FixedScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.model.Module
import me.weishu.kernelsu.data.model.ModuleUpdateInfo
import me.weishu.kernelsu.data.repository.isSoftRebootPreferred
import me.weishu.kernelsu.ui.component.ObserveAsEvents
import me.weishu.kernelsu.ui.component.SearchStatus
import me.weishu.kernelsu.ui.component.dialog.rememberConfirmDialog
import me.weishu.kernelsu.ui.component.dialog.rememberLoadingDialog
import me.weishu.kernelsu.ui.component.material.SnackBarHost
import me.weishu.kernelsu.ui.component.mochi.MochiEmptyState
import me.weishu.kernelsu.ui.component.mochi.MochiFilterChip
import me.weishu.kernelsu.ui.component.mochi.MochiGlassCard
import me.weishu.kernelsu.ui.component.mochi.MochiNoticeCard
import me.weishu.kernelsu.ui.component.mochi.MochiPage
import me.weishu.kernelsu.ui.component.mochi.MochiPrimaryButton
import me.weishu.kernelsu.ui.component.mochi.MochiQingTheme
import me.weishu.kernelsu.ui.component.mochi.MochiSearchField
import me.weishu.kernelsu.ui.component.mochi.MochiTonalButton
import me.weishu.kernelsu.ui.component.mochi.QingLayout
import me.weishu.kernelsu.ui.theme.LocalModuleDescriptionMaxLines
import me.weishu.kernelsu.ui.theme.isInDarkTheme
import me.weishu.kernelsu.ui.util.reboot
import top.yukonga.miuix.kmp.nav.gesture.WindowNavigationEventBridge
import ui.feice.mochi.basic.MochiButton
import ui.feice.mochi.basic.MochiButtonStyle
import ui.feice.mochi.basic.MochiIconButton
import ui.feice.mochi.basic.MochiSurface
import ui.feice.mochi.basic.MochiSwitch
import ui.feice.mochi.basic.MochiSwitchDefaults
import ui.feice.mochi.basic.Text as MochiText
import ui.feice.mochi.theme.MochiTheme

/**
 * QingSU v5: module page in Mochi (liquid glass) style.
 *
 * Functionality mirrors [ModulePagerMaterial]: same [ModuleUiState],
 * [ModuleActions], confirm-dialog and shortcut flows, search, sorting,
 * install picker, repo entry, WebUI / action execution, update and
 * uninstall / undo. Only the layout and components differ.
 *
 * Safety note (ColorOS / Dimensity GPU): plain translucent surfaces only,
 * no backdrop source / layer capture modifiers anywhere.
 */
@Composable
fun ModulePagerMochi(
    uiState: ModuleUiState,
    confirmDialogState: ModuleConfirmDialogState?,
    moduleEvent: Flow<ModuleEffect>,
    actions: ModuleActions,
    bottomInnerPadding: Dp,
) {
    MochiQingTheme {
        ModulePagerMochiContent(
            uiState = uiState,
            confirmDialogState = confirmDialogState,
            moduleEvent = moduleEvent,
            actions = actions,
            bottomInnerPadding = bottomInnerPadding,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ModulePagerMochiContent(
    uiState: ModuleUiState,
    confirmDialogState: ModuleConfirmDialogState?,
    moduleEvent: Flow<ModuleEffect>,
    actions: ModuleActions,
    bottomInnerPadding: Dp,
) {
    val colors = MochiTheme.colorScheme
    val snackBarHost = remember { SnackbarHostState() }
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val resource = LocalResources.current
    val scope = rememberCoroutineScope()
    val pullToRefreshState = rememberPullToRefreshState()
    val loadingDialog = rememberLoadingDialog()

    val shortcutState = rememberModuleShortcutState(context)
    val showShortcutDialog = remember { mutableStateOf(false) }
    val confirmDialog = rememberConfirmDialog(
        onConfirm = {
            when (val request = confirmDialogState?.request) {
                is ModuleConfirmRequest.Uninstall -> actions.onUninstallModule(request.module)
                is ModuleConfirmRequest.Update -> actions.onConfirmUpdate(request)
                null -> Unit
            }
        },
        onDismiss = actions.onDismissConfirmRequest,
    )

    fun openShortcutDialogForType(type: ShortcutType) {
        shortcutState.selectType(type)
        showShortcutDialog.value = true
    }

    val pickShortcutIconLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        shortcutState.updateIconUri(uri?.toString())
    }

    fun onModuleAddShortcut(module: Module, type: ShortcutType) {
        shortcutState.bindModule(module)
        openShortcutDialogForType(type)
    }

    // Same multi-ZIP picker as the Material FAB: hand every picked URI to
    // onOpenFlash, which routes single script ZIPs / flash batches itself.
    val selectZipLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { activityResult ->
        if (activityResult.resultCode != RESULT_OK) {
            return@rememberLauncherForActivityResult
        }
        val data = activityResult.data ?: return@rememberLauncherForActivityResult
        val clipData = data.clipData

        val uris = mutableListOf<Uri>()
        if (clipData != null) {
            for (i in 0 until clipData.itemCount) {
                clipData.getItemAt(i)?.uri?.let { uris.add(it) }
            }
        } else {
            data.data?.let { uris.add(it) }
        }

        actions.onOpenFlash(uris)
    }

    LaunchedEffect(confirmDialogState) {
        confirmDialogState?.let {
            confirmDialog.showConfirm(
                title = it.title,
                content = it.content,
                markdown = it.markdown,
                html = it.html,
                confirm = it.confirm,
                dismiss = it.dismiss,
                restricted = it.restricted,
            )
        }
    }

    val snackbarJob = remember { mutableStateOf<Job?>(null) }
    ObserveAsEvents(moduleEvent) { event ->
        when (event) {
            is ModuleEffect.Toast -> {
                Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
            }

            is ModuleEffect.SnackBar -> {
                // Cancel the previous reboot snackbar so a new one replaces it instead of queueing
                snackbarJob.value?.cancel()
                snackBarHost.currentSnackbarData?.dismiss()
                // Soft reboot keeps the jailbreak and still applies module changes
                val softReboot = isSoftRebootPreferred()
                snackbarJob.value = scope.launch {
                    val result = snackBarHost.showSnackbar(
                        message = event.message,
                        actionLabel = resource.getString(if (softReboot) R.string.reboot_soft else R.string.reboot),
                        duration = SnackbarDuration.Long
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        reboot(if (softReboot) "soft_reboot" else "")
                    }
                }
            }
        }
    }

    fun clearSearch() {
        actions.onSearchStatusChange(
            uiState.searchStatus.copy(
                searchText = "",
                current = SearchStatus.Status.COLLAPSED,
            )
        )
    }

    val searching = uiState.searchStatus.searchText.isNotEmpty()
    val displayModules = if (searching) uiState.searchResults else uiState.moduleList

    Box(Modifier.fillMaxSize()) {
        PullToRefreshBox(
            modifier = Modifier.fillMaxSize(),
            isRefreshing = uiState.isRefreshing,
            onRefresh = {
                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                actions.onRefresh()
            },
            state = pullToRefreshState,
            indicator = {
                PullToRefreshDefaults.LoadingIndicator(
                    modifier = Modifier.align(Alignment.TopCenter),
                    isRefreshing = uiState.isRefreshing,
                    state = pullToRefreshState,
                )
            },
        ) {
            MochiPage(
                title = stringResource(R.string.module),
                subtitle = if (uiState.isRefreshing) {
                    stringResource(R.string.refresh_refresh)
                } else {
                    null
                },
                bottomPadding = bottomInnerPadding,
                actions = {
                    MochiIconButton(onClick = actions.onOpenRepo, style = MochiButtonStyle.Tonal) {
                        Icon(
                            imageVector = Icons.Outlined.Cloud,
                            contentDescription = stringResource(R.string.module_repos),
                            tint = colors.onSurface,
                        )
                    }
                    MochiIconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            actions.onRefresh()
                        },
                        style = MochiButtonStyle.Tonal,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = stringResource(R.string.refresh_pulling),
                            tint = colors.onSurface,
                        )
                    }
                },
            ) {
                if (uiState.magiskInstalled) {
                    // Same as Material: conflict replaces the whole list,
                    // search and install stay unavailable.
                    MochiNoticeCard(
                        message = stringResource(R.string.module_magisk_conflict),
                        isError = true,
                    )
                } else {
                    if (uiState.isSafeMode) {
                        MochiNoticeCard(
                            message = stringResource(R.string.safe_mode_module_disabled),
                            isError = false,
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        MochiSearchField(
                            value = uiState.searchStatus.searchText,
                            placeholder = uiState.searchStatus.label.ifBlank {
                                stringResource(android.R.string.search_go)
                            },
                            onValueChange = { text ->
                                actions.onSearchStatusChange(
                                    uiState.searchStatus.copy(
                                        searchText = text,
                                        current = if (text.isEmpty()) {
                                            SearchStatus.Status.COLLAPSED
                                        } else {
                                            SearchStatus.Status.EXPANDED
                                        },
                                    )
                                )
                            },
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            MochiFilterChip(
                                label = stringResource(R.string.module_sort_action_first),
                                selected = uiState.sortActionFirst,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                    actions.onToggleSortActionFirst()
                                },
                            )
                            MochiFilterChip(
                                label = stringResource(R.string.module_sort_enabled_first),
                                selected = uiState.sortEnabledFirst,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                    actions.onToggleSortEnabledFirst()
                                },
                            )
                            if (searching) {
                                MochiFilterChip(
                                    label = stringResource(android.R.string.cancel),
                                    selected = false,
                                    onClick = ::clearSearch,
                                )
                            }
                        }
                    }

                    if (uiState.installButtonVisible) {
                        val moduleInstall = stringResource(R.string.module_install)
                        MochiButton(
                            onClick = {
                                // Select the zip files to install
                                val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                                    type = "application/zip"
                                    putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
                                }
                                selectZipLauncher.launch(intent)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Filled.Add, moduleInstall)
                                MochiText(moduleInstall)
                            }
                        }
                    }

                    if (displayModules.isEmpty()) {
                        when {
                            searching &&
                                uiState.searchStatus.resultStatus == SearchStatus.ResultStatus.LOAD ->
                                MochiEmptyState(
                                    message = stringResource(R.string.refresh_refresh),
                                    loading = true,
                                )

                            !uiState.hasLoaded ->
                                MochiEmptyState(
                                    message = stringResource(R.string.refresh_refresh),
                                    loading = true,
                                )

                            else ->
                                MochiEmptyState(
                                    message = stringResource(R.string.module_empty),
                                )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            displayModules.forEach { module ->
                                key(module.id) {
                                    val moduleUpdateInfo =
                                        uiState.updateInfo[module.id] ?: ModuleUpdateInfo.Empty
                                    ModuleCardMochi(
                                        module = module,
                                        updateUrl = moduleUpdateInfo.downloadUrl,
                                        onUninstallClicked = {
                                            if (module.remove) {
                                                actions.onUndoUninstallModule(module)
                                            } else {
                                                actions.onRequestUninstallConfirmation(module)
                                            }
                                        },
                                        onCheckChanged = {
                                            actions.onToggleModule(module)
                                        },
                                        onUpdate = {
                                            scope.launch {
                                                loadingDialog.withLoading {
                                                    actions.onRequestUpdateConfirmation(
                                                        module,
                                                        moduleUpdateInfo,
                                                    )
                                                }
                                            }
                                        },
                                        onAddShortcut = { type -> onModuleAddShortcut(module, type) },
                                        onOpenWebUi = {
                                            if (module.hasWebUi) {
                                                actions.onOpenWebUi(module)
                                            }
                                        },
                                        onExecuteAction = { actions.onExecuteModuleAction(module) },
                                        closeSearch = ::clearSearch,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        SnackBarHost(
            hostState = snackBarHost,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = QingLayout.pagePadding)
                .padding(bottom = bottomInnerPadding + 16.dp),
        )
    }

    ModuleShortcutSheetMochi(
        show = showShortcutDialog.value,
        shortcutState = shortcutState,
        onDismiss = { showShortcutDialog.value = false },
        onPickShortcutIcon = { pickShortcutIconLauncher.launch("image/*") },
        onDeleteShortcut = {
            shortcutState.deleteShortcut(context)
            showShortcutDialog.value = false
        },
        onConfirmShortcut = {
            shortcutState.createShortcut(context)
            showShortcutDialog.value = false
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ModuleCardMochi(
    module: Module,
    updateUrl: String,
    onUninstallClicked: () -> Unit,
    onCheckChanged: (Boolean) -> Unit,
    onUpdate: () -> Unit,
    onAddShortcut: (ShortcutType) -> Unit,
    onOpenWebUi: () -> Unit,
    onExecuteAction: () -> Unit,
    closeSearch: () -> Unit,
) {
    val colors = MochiTheme.colorScheme
    val text = MochiTheme.textStyles
    val haptic = LocalHapticFeedback.current
    val hasDescription = module.description.isNotBlank()
    val maxLinesLimit = LocalModuleDescriptionMaxLines.current
    var expanded by rememberSaveable(module.id) { mutableStateOf(false) }
    var descriptionCanExpand by rememberSaveable(module.id) { mutableStateOf(true) }
    val canOpenWebUi = module.hasWebUi && !module.remove && module.enabled
    val descriptionInteractionSource = remember { MutableInteractionSource() }
    val textDecoration = if (!module.remove) null else TextDecoration.LineThrough
    val hasUpdate = updateUrl.isNotEmpty()
    val actionButtonsEnabled = !module.remove && module.enabled

    val dark = isInDarkTheme()
    val switchColors = MochiSwitchDefaults.colors(
        checkedTrack = if (dark) Color(0xFF30D158) else Color(0xFF34C759),
    )

    MochiGlassCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = {
            if (canOpenWebUi) {
                onOpenWebUi()
                closeSearch()
            } else if (hasDescription) {
                expanded = !expanded
            }
        },
    ) {
        Column(
            modifier = Modifier.padding(QingLayout.rowInset),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Icon tile anchors the header row (iOS Settings look).
                MochiSurface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.primaryContainer.copy(alpha = 0.85f),
                    contentColor = colors.onPrimaryContainer,
                ) {
                    Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Extension,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // Material Text here only so a pending-removal module can
                    // keep its strikethrough name, exactly like Material.
                    Text(
                        text = module.name,
                        fontSize = 17.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSurface,
                        textDecoration = textDecoration,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MochiTagMochi(
                            label = module.version,
                            containerColor = colors.secondaryContainer,
                            contentColor = colors.onSecondaryContainer,
                        )
                        MochiText(
                            text = module.author,
                            style = text.footnote,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                    }
                }
                MochiSwitch(
                    colors = switchColors,
                    checked = module.enabled,
                    onCheckedChange = {
                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                        onCheckChanged(it)
                    },
                    enabled = !module.update,
                )
            }

            if (hasDescription) {
                ExpandableDescriptionText(
                    text = module.description,
                    expanded = expanded,
                    maxLinesLimit = maxLinesLimit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (canOpenWebUi) {
                                Modifier.clickable(
                                    interactionSource = descriptionInteractionSource,
                                    indication = null
                                ) {
                                    if (descriptionCanExpand) {
                                        expanded = !expanded
                                    } else {
                                        onOpenWebUi()
                                        closeSearch()
                                    }
                                }
                            } else {
                                Modifier
                            }
                        ),
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                    textDecoration = textDecoration,
                    onCanExpandChange = { descriptionCanExpand = it }
                )
            }

            if (module.metamodule || module.preinitWarning() != null) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (module.metamodule) {
                        MochiTagMochi(
                            label = "META",
                            containerColor = colors.primaryContainer,
                            contentColor = colors.onPrimaryContainer,
                        )
                    }
                    module.preinitWarning()?.let {
                        MochiTagMochi(
                            label = stringResource(it),
                            containerColor = colors.errorContainer,
                            contentColor = colors.onErrorContainer,
                        )
                    }
                }
            }

            Box(
                Modifier
                    .fillMaxWidth()
                    .height(0.5.dp)
                    .background(colors.outlineVariant.copy(alpha = 0.7f)),
            )

            AnimatedVisibility(
                visible = actionButtonsEnabled && (module.hasActionScript || module.hasWebUi),
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (module.hasActionScript) {
                        // Long-press adds a home-screen shortcut, as in Material.
                        CombinedClickableButton(
                            onClick = {
                                onExecuteAction()
                                closeSearch()
                            },
                            onLongClick = { onAddShortcut(ShortcutType.Action) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.secondaryContainer,
                                contentColor = colors.onSecondaryContainer
                            ),
                            contentPadding = ButtonDefaults.TextButtonContentPadding
                        ) {
                            Icon(
                                modifier = Modifier.size(20.dp),
                                imageVector = Icons.Outlined.PlayArrow,
                                contentDescription = null
                            )
                            Text(
                                modifier = Modifier.padding(start = 8.dp),
                                text = stringResource(R.string.action),
                            )
                        }
                    }
                    if (module.hasWebUi) {
                        CombinedClickableButton(
                            onClick = {
                                onOpenWebUi()
                                closeSearch()
                            },
                            onLongClick = { onAddShortcut(ShortcutType.WebUI) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.secondaryContainer,
                                contentColor = colors.onSecondaryContainer
                            ),
                            contentPadding = ButtonDefaults.TextButtonContentPadding
                        ) {
                            Icon(
                                modifier = Modifier.size(20.dp),
                                imageVector = Icons.Outlined.Code,
                                contentDescription = null
                            )
                            Text(
                                modifier = Modifier.padding(start = 8.dp),
                                text = stringResource(R.string.open),
                            )
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AnimatedVisibility(
                    visible = hasUpdate,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.weight(1f),
                ) {
                    MochiButton(
                        onClick = onUpdate,
                        enabled = !module.remove,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                modifier = Modifier.size(20.dp),
                                imageVector = Icons.Outlined.Download,
                                contentDescription = null
                            )
                            MochiText(stringResource(R.string.module_update))
                        }
                    }
                }
                MochiButton(
                    onClick = onUninstallClicked,
                    style = MochiButtonStyle.Tonal,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (!module.remove) {
                            Icon(
                                modifier = Modifier.size(20.dp),
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = null,
                                tint = colors.onSecondaryContainer,
                            )
                        } else {
                            Icon(
                                modifier = Modifier
                                    .size(20.dp)
                                    .rotate(180f),
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = null,
                                tint = colors.onSecondaryContainer,
                            )
                        }
                        MochiText(
                            stringResource(if (module.remove) R.string.undo else R.string.uninstall)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MochiTagMochi(
    label: String,
    containerColor: Color,
    contentColor: Color,
) {
    val text = MochiTheme.textStyles
    MochiSurface(
        shape = RoundedCornerShape(10.dp),
        color = containerColor.copy(alpha = 0.85f),
        contentColor = contentColor,
    ) {
        MochiText(
            label,
            style = text.footnote,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun ModuleShortcutSheetMochi(
    show: Boolean,
    shortcutState: ModuleShortcutState,
    onDismiss: () -> Unit,
    onPickShortcutIcon: () -> Unit,
    onDeleteShortcut: () -> Unit,
    onConfirmShortcut: () -> Unit,
) {
    if (!show) return
    val colors = MochiTheme.colorScheme
    val text = MochiTheme.textStyles
    val context = LocalContext.current
    val resources = LocalResources.current

    fun copyShortcutUrl() {
        val url = shortcutState.buildShortcutUrl() ?: return
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("KernelSU deep link", url))
        Toast.makeText(context, resources.getString(R.string.module_shortcut_scheme_copied), Toast.LENGTH_SHORT).show()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
        ),
        containerColor = colors.surfaceContainer,
        contentColor = colors.onSurface,
    ) {
        WindowNavigationEventBridge()
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = QingLayout.pagePadding, vertical = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            MochiText(
                text = stringResource(R.string.module_shortcut_title),
                style = text.titleLarge,
                color = colors.onSurface,
                modifier = Modifier.fillMaxWidth(),
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(QingLayout.tileRadius))
            ) {
                val preview = shortcutState.previewIcon
                if (preview != null) {
                    Image(
                        bitmap = preview,
                        modifier = Modifier.size(96.dp),
                        contentDescription = null,
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .background(colors.surfaceContainerHigh)
                    )
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_foreground),
                        contentDescription = null,
                        contentScale = FixedScale(1.5f)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.weight(1f)) {
                    MochiTonalButton(
                        label = stringResource(R.string.module_shortcut_icon_pick),
                        onClick = onPickShortcutIcon,
                    )
                }
                AnimatedVisibility(
                    visible = shortcutState.iconUri != shortcutState.defaultShortcutIconUri,
                    enter = expandHorizontally() + slideInHorizontally(initialOffsetX = { it }),
                    exit = shrinkHorizontally() + slideOutHorizontally(targetOffsetX = { it }),
                ) {
                    IconButton(
                        onClick = shortcutState::resetIconToDefault,
                        modifier = Modifier.padding(start = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp),
                            tint = colors.onSurface,
                        )
                    }
                }
            }
            OutlinedTextField(
                state = shortcutState.nameField,
                label = { Text(stringResource(id = R.string.module_shortcut_name_label)) },
                modifier = Modifier.fillMaxWidth()
            )
            if (shortcutState.hasExistingShortcut) {
                MochiTonalButton(
                    label = stringResource(R.string.module_shortcut_delete),
                    onClick = onDeleteShortcut,
                )
            }
            MochiTonalButton(
                label = stringResource(R.string.module_shortcut_copy_scheme),
                onClick = ::copyShortcutUrl,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(Modifier.weight(1f)) {
                    MochiTonalButton(
                        label = stringResource(android.R.string.cancel),
                        onClick = onDismiss,
                    )
                }
                Box(Modifier.weight(1f)) {
                    MochiPrimaryButton(
                        label = if (shortcutState.hasExistingShortcut) {
                            stringResource(R.string.module_update)
                        } else {
                            stringResource(android.R.string.ok)
                        },
                        onClick = onConfirmShortcut,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
