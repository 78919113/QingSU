package me.weishu.kernelsu.ui.screen.appprofile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReadMore
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.Natives
import me.weishu.kernelsu.R
import me.weishu.kernelsu.profile.Capabilities
import me.weishu.kernelsu.profile.Groups
import me.weishu.kernelsu.toRawFlags
import me.weishu.kernelsu.toRootProfileFlags
import me.weishu.kernelsu.ui.component.AppIconImage
import me.weishu.kernelsu.ui.component.material.SnackBarHost
import me.weishu.kernelsu.ui.component.mochi.MochiDivider
import me.weishu.kernelsu.ui.component.mochi.MochiGlassCard
import me.weishu.kernelsu.ui.component.mochi.MochiPage
import me.weishu.kernelsu.ui.component.mochi.MochiQingTheme
import me.weishu.kernelsu.ui.component.mochi.MochiRow
import me.weishu.kernelsu.ui.component.mochi.MochiSearchField
import me.weishu.kernelsu.ui.component.mochi.MochiSection
import me.weishu.kernelsu.ui.component.mochi.MochiSegmentedRow
import me.weishu.kernelsu.ui.component.mochi.MochiSwitchRow
import me.weishu.kernelsu.ui.component.mochi.QingLayout
import me.weishu.kernelsu.ui.component.profile.SELinuxDomainRegex
import me.weishu.kernelsu.ui.component.profile.dialogs.MultiSelectDialog
import me.weishu.kernelsu.ui.component.profile.dialogs.SingleSelectDialog
import me.weishu.kernelsu.ui.component.profile.rememberSepolicyValidity
import me.weishu.kernelsu.ui.util.listAppProfileTemplates
import me.weishu.kernelsu.ui.util.ownerNameForUid
import me.weishu.kernelsu.ui.util.setSepolicy
import me.weishu.kernelsu.ui.viewmodel.SuperUserViewModel
import me.weishu.kernelsu.ui.viewmodel.getTemplateInfoById
import ui.feice.mochi.basic.MochiButtonStyle
import ui.feice.mochi.basic.MochiIconButton
import ui.feice.mochi.basic.Text as MochiText
import ui.feice.mochi.theme.MochiTheme

/**
 * QingSU v5: Mochi (liquid glass) variant of the app profile screen.
 * Functionally identical to [AppProfileScreenMaterial]; only the layout
 * and components differ. The Material profile config panels are strongly
 * coupled to the Material segmented components, so they are rewritten here
 * with Mochi rows/sections and the exact same profile-change callbacks;
 * the generic single/multi-select dialogs are reused as-is. Plain
 * translucent surfaces only, no backdrop or layer-capture effects
 * (ColorOS / Dimensity crash lesson).
 */
@Composable
fun AppProfileScreenMochi(
    state: AppProfileUiState,
    actions: AppProfileActions,
    snackBarHost: SnackbarHostState,
) {
    MochiQingTheme {
        val colors = MochiTheme.colorScheme
        var showActions by rememberSaveable { mutableStateOf(false) }
        val showAppActions = !state.isUidGroup && !state.appGroup.primary.isWebViewZygote

        Box(Modifier.fillMaxSize()) {
            MochiPage(
                title = stringResource(R.string.profile),
                onBack = actions.onBack,
                actions = if (showAppActions) {
                    {
                        MochiIconButton(
                            onClick = { showActions = !showActions },
                            style = MochiButtonStyle.Tonal,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MoreVert,
                                contentDescription = stringResource(R.string.settings),
                                tint = colors.onSurface,
                            )
                        }
                    }
                } else {
                    null
                },
            ) {
                if (showAppActions && showActions) {
                    val userId = state.uid / 100000
                    MochiSection(header = stringResource(R.string.settings)) {
                        MochiRow(
                            title = stringResource(R.string.launch_app),
                            onClick = {
                                showActions = false
                                actions.onLaunchApp(state.packageName, userId)
                            },
                        )
                        MochiDivider()
                        MochiRow(
                            title = stringResource(R.string.force_stop_app),
                            onClick = {
                                showActions = false
                                actions.onForceStopApp(state.packageName, userId)
                            },
                        )
                        MochiDivider()
                        MochiRow(
                            title = stringResource(R.string.restart_app),
                            onClick = {
                                showActions = false
                                actions.onRestartApp(state.packageName, userId)
                            },
                        )
                    }
                }

                AppProfileInnerMochi(
                    packageName = if (state.isUidGroup) {
                        ""
                    } else {
                        state.appGroup.primary.displayIdentifier
                    },
                    appLabel = if (state.isUidGroup) {
                        ownerNameForUid(state.appGroup.primary.uid)
                    } else {
                        state.appGroup.primary.label
                    },
                    appIcon = {
                        AppIconImage(
                            packageInfo = state.appGroup.primary.packageInfo,
                            label = state.appGroup.primary.label,
                            modifier = Modifier.size(56.dp),
                        )
                    },
                    appUid = state.uid,
                    sharedUserId = if (state.isUidGroup) state.sharedUserId else "",
                    appVersionName = if (state.isUidGroup) {
                        ""
                    } else {
                        state.appGroup.primary.packageInfo.versionName ?: ""
                    },
                    appVersionCode = if (state.isUidGroup) {
                        0L
                    } else {
                        state.appGroup.primary.packageInfo.longVersionCode
                    },
                    profile = state.profile,
                    isUidGroup = state.isUidGroup,
                    isSpecialApp = state.appGroup.primary.special,
                    affectedApps = state.appGroup.apps,
                    onViewTemplate = actions.onViewTemplate,
                    onManageTemplate = actions.onManageTemplate,
                    onProfileChange = actions.onProfileChange,
                )
            }
            SnackBarHost(
                hostState = snackBarHost,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .safeDrawingPadding()
                    .padding(16.dp),
            )
        }
    }
}

@Composable
private fun AppProfileInnerMochi(
    packageName: String,
    appLabel: String,
    appIcon: @Composable () -> Unit,
    appUid: Int,
    sharedUserId: String = "",
    appVersionName: String,
    appVersionCode: Long,
    profile: Natives.Profile,
    isUidGroup: Boolean = false,
    isSpecialApp: Boolean = false,
    affectedApps: List<SuperUserViewModel.AppInfo> = emptyList(),
    onViewTemplate: (id: String) -> Unit = {},
    onManageTemplate: () -> Unit = {},
    onProfileChange: (Natives.Profile) -> Unit,
) {
    val isRootGranted = !isSpecialApp && profile.allowSu
    val userId = appUid / 100000
    val appId = appUid % 100000

    val initialRootMode = if (profile.rootUseDefault) {
        Mode.Default
    } else if (profile.rootTemplate != null) {
        Mode.Template
    } else {
        Mode.Custom
    }
    var rootMode by rememberSaveable(profile) {
        mutableStateOf(initialRootMode)
    }
    val nonRootMode = if (profile.nonRootUseDefault) Mode.Default else Mode.Custom
    val mode = if (isRootGranted) rootMode else nonRootMode

    val subtitle = buildList {
        if (isSpecialApp) {
            add(packageName)
        } else if (!isUidGroup) {
            add("$appVersionName ($appVersionCode)")
            add(packageName)
        } else {
            if (sharedUserId.isNotEmpty()) add(sharedUserId)
            add(stringResource(R.string.group_contains_apps, affectedApps.size))
        }
        if (userId != 0) {
            add("USER $userId · UID $appId")
        } else {
            add("UID $appUid")
        }
    }.joinToString("\n")

    // App identity: glass hero card, icon / name / package hierarchy.
    val colors = MochiTheme.colorScheme
    val text = MochiTheme.textStyles
    MochiGlassCard(
        modifier = Modifier.fillMaxWidth(),
        radius = 32.dp,
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = QingLayout.rowInset, vertical = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            appIcon()
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MochiText(
                    appLabel,
                    style = text.titleLarge,
                    color = colors.onSurface,
                )
                MochiText(
                    subtitle,
                    style = text.footnote,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }

    // Authorization switch + profile mode in one grouped card.
    MochiSection(header = stringResource(R.string.superuser)) {
        if (!isSpecialApp) {
            MochiSwitchRow(
                title = stringResource(R.string.superuser),
                subtitle = mode.text,
                checked = isRootGranted,
                icon = Icons.Filled.Security,
                onCheckedChange = { onProfileChange(profile.copy(allowSu = it)) },
            )
            MochiDivider()
        }
        MochiSegmentedRow(
            title = stringResource(R.string.profile),
            items = listOf(
                stringResource(R.string.profile_default),
                stringResource(R.string.profile_template),
                stringResource(R.string.profile_custom),
            ),
            selectedIndex = mode.ordinal,
            onSelect = { index ->
                val selected = Mode.entries[index]
                if (isRootGranted) {
                    // template mode shouldn't change profile here!
                    if (selected == Mode.Default || selected == Mode.Custom) {
                        onProfileChange(
                            profile.copy(
                                rootUseDefault = selected == Mode.Default,
                                rootTemplate = null,
                            ),
                        )
                    }
                    rootMode = selected
                } else if (selected != Mode.Template) {
                    // Template is disabled for non-root profiles, mirroring
                    // the Material toggle group.
                    onProfileChange(
                        profile.copy(nonRootUseDefault = selected == Mode.Default),
                    )
                }
            },
        )
    }

    if (isRootGranted) {
        AnimatedVisibility(
            visible = mode == Mode.Template,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            TemplateConfigMochi(
                profile = profile,
                onViewTemplate = onViewTemplate,
                onManageTemplate = onManageTemplate,
                onProfileChange = onProfileChange,
            )
        }
        AnimatedVisibility(
            visible = mode == Mode.Custom,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            RootProfileConfigMochi(
                enabled = mode == Mode.Custom,
                profile = profile,
                onProfileChange = onProfileChange,
            )
        }
    } else {
        AppProfileConfigMochi(
            profile = profile,
            enabled = mode == Mode.Custom,
            onProfileChange = onProfileChange,
        )
    }

    if (isUidGroup) {
        MochiSection(
            header = stringResource(R.string.app_profile_affects_following_apps),
        ) {
            affectedApps.forEachIndexed { index, app ->
                if (index > 0) MochiDivider()
                MochiRow(
                    title = app.label,
                    subtitle = app.displayIdentifier,
                    leading = {
                        AppIconImage(
                            packageInfo = app.packageInfo,
                            label = app.label,
                            modifier = Modifier.size(36.dp),
                        )
                    },
                )
            }
        }
    }
}

/** Non-root profile config: umount modules toggle (fixed name, as used here). */
@Composable
private fun AppProfileConfigMochi(
    profile: Natives.Profile,
    enabled: Boolean,
    onProfileChange: (Natives.Profile) -> Unit,
) {
    MochiSection(header = stringResource(R.string.profile_custom)) {
        MochiSwitchRow(
            title = stringResource(R.string.profile_umount_modules),
            subtitle = stringResource(R.string.profile_umount_modules_summary),
            checked = if (enabled) {
                profile.umountModules
            } else {
                Natives.isDefaultUmountModules()
            },
            enabled = enabled,
            onCheckedChange = {
                onProfileChange(
                    profile.copy(
                        umountModules = it,
                        nonRootUseDefault = false,
                    ),
                )
            },
        )
    }
}

private data class TemplateOptionMochi(
    val id: String,
    val name: String,
)

@Composable
private fun TemplateConfigMochi(
    profile: Natives.Profile,
    onViewTemplate: (id: String) -> Unit = {},
    onManageTemplate: () -> Unit = {},
    onProfileChange: (Natives.Profile) -> Unit,
) {
    val colors = MochiTheme.colorScheme
    val showDialog = remember { mutableStateOf(false) }
    val template = profile.rootTemplate ?: ""
    val profileTemplates = listAppProfileTemplates()
    val noTemplates = profileTemplates.isEmpty()

    val templateOptions = remember(profileTemplates) {
        profileTemplates.map { tid -> TemplateOptionMochi(tid, tid) }
    }
    val selectedTemplate = remember(template, templateOptions) {
        templateOptions.find { it.id == template } ?: templateOptions.firstOrNull()
    }

    if (showDialog.value && !noTemplates) {
        SingleSelectDialog(
            title = stringResource(R.string.profile_template),
            items = templateOptions,
            selectedItem = selectedTemplate ?: templateOptions.first(),
            itemTitle = { it.name },
            onConfirm = { selected ->
                val tid = selected.id
                val templateInfo = getTemplateInfoById(tid)
                if (templateInfo != null && setSepolicy(tid, templateInfo.rules.joinToString("\n"))) {
                    onProfileChange(
                        profile.copy(
                            rootTemplate = tid,
                            rootUseDefault = false,
                            uid = templateInfo.uid,
                            gid = templateInfo.gid,
                            groups = templateInfo.groups,
                            capabilities = templateInfo.capabilities,
                            context = templateInfo.context,
                            namespace = templateInfo.namespace,
                        ),
                    )
                }
                showDialog.value = false
            },
            onDismiss = { showDialog.value = false },
        )
    }

    MochiSection(header = stringResource(R.string.profile_template)) {
        MochiRow(
            title = template.ifEmpty { "None" },
            trailing = if (noTemplates) {
                {
                    Icon(
                        Icons.Filled.Create,
                        contentDescription = null,
                        tint = colors.onSurfaceVariant,
                    )
                }
            } else {
                null
            },
            onClick = if (noTemplates) {
                onManageTemplate
            } else {
                { showDialog.value = true }
            },
        )
        if (template.isNotEmpty()) {
            MochiDivider()
            MochiRow(
                title = stringResource(R.string.app_profile_template_view),
                trailing = {
                    Icon(
                        Icons.AutoMirrored.Filled.ReadMore,
                        contentDescription = null,
                        tint = colors.onSurfaceVariant,
                    )
                },
                onClick = { onViewTemplate(template) },
            )
        }
    }
}

/** Root custom profile config: UID/GID, groups, caps, namespace, flags, SELinux. */
@Composable
private fun RootProfileConfigMochi(
    enabled: Boolean = true,
    profile: Natives.Profile,
    onProfileChange: (Natives.Profile) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(QingLayout.sectionGap)) {
        UidGidPanelMochi(
            enabled = enabled,
            uid = profile.uid,
            gid = profile.gid,
            onUidChange = { onProfileChange(profile.copy(uid = it, rootUseDefault = false)) },
            onGidChange = { onProfileChange(profile.copy(gid = it, rootUseDefault = false)) },
        )
        GroupsPanelMochi(
            enabled = enabled,
            selected = profile.groups.mapNotNull { gid ->
                Groups.entries.find { it.gid == gid }
            },
            onSelectionChange = { selection ->
                onProfileChange(
                    profile.copy(
                        groups = selection.map { it.gid },
                        rootUseDefault = false,
                    ),
                )
            },
        )
        CapsPanelMochi(
            enabled = enabled,
            selected = profile.capabilities,
            onSelectionChange = { selection ->
                onProfileChange(
                    profile.copy(
                        capabilities = selection.map { it.cap },
                        rootUseDefault = false,
                    ),
                )
            },
        )
        MountNameSpacePanelMochi(
            enabled = enabled,
            namespace = profile.namespace,
            onNamespaceChange = {
                onProfileChange(profile.copy(namespace = it, rootUseDefault = false))
            },
        )
        RootProfileFlagPanelMochi(
            enabled = enabled,
            selected = profile.flags.toRootProfileFlags(),
            onSelectionChange = {
                onProfileChange(profile.copy(flags = it.toRawFlags()))
            },
        )
        SELinuxPanelMochi(
            enabled = enabled,
            context = profile.context,
            rules = profile.rules,
            onSELinuxChange = { domain, rules ->
                onProfileChange(
                    profile.copy(context = domain, rules = rules, rootUseDefault = false),
                )
            },
        )
    }
}

@Composable
private fun ProfileIdFieldMochi(
    label: String,
    value: Int,
    enabled: Boolean,
    onValueChange: (Int) -> Unit,
) {
    val colors = MochiTheme.colorScheme
    val text = MochiTheme.textStyles
    if (!enabled) {
        MochiRow(title = label, subtitle = value.toString())
        return
    }
    Column(
        modifier = Modifier.padding(horizontal = QingLayout.rowInset, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        MochiText(label, style = text.footnote, color = colors.onSurfaceVariant)
        MochiSearchField(
            value = value.toString(),
            placeholder = label,
            onValueChange = { input ->
                // Mirror the Material input transformation: digits only,
                // empty/invalid normalizes to 0.
                val digits = input.filter { it.isDigit() }.take(10)
                onValueChange(digits.toIntOrNull() ?: 0)
            },
        )
    }
}

@Composable
private fun UidGidPanelMochi(
    enabled: Boolean,
    uid: Int,
    gid: Int,
    onUidChange: (Int) -> Unit,
    onGidChange: (Int) -> Unit,
) {
    MochiSection(header = "UID / GID") {
        ProfileIdFieldMochi("UID", uid, enabled, onUidChange)
        MochiDivider()
        ProfileIdFieldMochi("GID", gid, enabled, onGidChange)
    }
}

@Composable
private fun GroupsPanelMochi(
    enabled: Boolean,
    selected: List<Groups>,
    onSelectionChange: (Set<Groups>) -> Unit,
) {
    val showDialog = remember { mutableStateOf(false) }
    val groups = remember {
        Groups.entries.sortedWith(
            compareBy<Groups> {
                when (it) {
                    Groups.ROOT -> 0
                    Groups.SYSTEM -> 1
                    Groups.SHELL -> 2
                    else -> Int.MAX_VALUE
                }
            }.then(compareBy { it.name }),
        )
    }

    if (showDialog.value) {
        MultiSelectDialog(
            title = "Groups",
            subtitle = "${selected.size} / 32",
            items = groups,
            selectedItems = selected.toSet(),
            itemTitle = { it.display },
            itemSubtitle = { it.desc },
            maxSelection = 32,
            onSelectionChange = onSelectionChange,
            onDismiss = { showDialog.value = false },
        )
    }

    MochiSection(header = stringResource(R.string.profile_groups)) {
        MochiRow(
            title = if (selected.isEmpty()) {
                "None"
            } else {
                selected.joinToString(", ") { it.display }
            },
            subtitle = "${selected.size} / 32",
            onClick = if (enabled) {
                { showDialog.value = true }
            } else {
                null
            },
        )
    }
}

@Composable
private fun MountNameSpacePanelMochi(
    enabled: Boolean,
    namespace: Int,
    onNamespaceChange: (Int) -> Unit,
) {
    data class NamespaceOption(val value: Int, val label: String)

    val showDialog = remember { mutableStateOf(false) }
    val inheritedLabel = stringResource(R.string.profile_namespace_inherited)
    val globalLabel = stringResource(R.string.profile_namespace_global)
    val individualLabel = stringResource(R.string.profile_namespace_individual)
    val options = remember(inheritedLabel, globalLabel, individualLabel) {
        listOf(
            NamespaceOption(0, inheritedLabel),
            NamespaceOption(1, globalLabel),
            NamespaceOption(2, individualLabel),
        )
    }
    val selectedOption = options.find { it.value == namespace } ?: options[0]

    if (showDialog.value) {
        SingleSelectDialog(
            title = stringResource(R.string.profile_namespace),
            items = options,
            selectedItem = selectedOption,
            itemTitle = { it.label },
            onConfirm = {
                onNamespaceChange(it.value)
                showDialog.value = false
            },
            onDismiss = { showDialog.value = false },
        )
    }

    MochiSection(header = stringResource(R.string.profile_namespace)) {
        MochiRow(
            title = selectedOption.label,
            onClick = if (enabled) {
                { showDialog.value = true }
            } else {
                null
            },
        )
    }
}

@Composable
private fun RootProfileFlagPanelMochi(
    enabled: Boolean,
    selected: List<Natives.Profile.RootProfileFlag>,
    onSelectionChange: (flags: List<Natives.Profile.RootProfileFlag>) -> Unit,
) {
    val showDialog = remember { mutableStateOf(false) }
    val selectedFlags = remember(selected) {
        selected.mapNotNull { flag ->
            Natives.Profile.RootProfileFlag.entries.find { it.ordinal == flag.ordinal }
        }
    }
    val flags = remember {
        Natives.Profile.RootProfileFlag.entries.sortedBy { it.display }
    }

    if (showDialog.value) {
        MultiSelectDialog(
            title = stringResource(R.string.profile_flags),
            subtitle = "${selectedFlags.size} / ${Natives.Profile.RootProfileFlag.entries.size}",
            items = flags,
            selectedItems = selectedFlags.toSet(),
            itemTitle = { it.display },
            itemSubtitle = { null },
            maxSelection = Int.MAX_VALUE,
            onSelectionChange = { onSelectionChange(it.toList()) },
            onDismiss = { showDialog.value = false },
        )
    }

    MochiSection(header = stringResource(R.string.profile_flags)) {
        MochiRow(
            title = if (selectedFlags.isEmpty()) {
                "None"
            } else {
                selectedFlags.joinToString(", ") { it.display }
            },
            subtitle = "${selectedFlags.size} / ${Natives.Profile.RootProfileFlag.entries.size}",
            onClick = if (enabled) {
                { showDialog.value = true }
            } else {
                null
            },
        )
    }
}

@Composable
private fun CapsPanelMochi(
    enabled: Boolean,
    selected: List<Int>,
    onSelectionChange: (Set<Capabilities>) -> Unit,
) {
    val showDialog = remember { mutableStateOf(false) }
    val selectedCaps = remember(selected) {
        selected.mapNotNull { cap -> Capabilities.entries.find { it.cap == cap } }
    }
    val capabilities = remember {
        Capabilities.entries.sortedBy { it.display }
    }

    if (showDialog.value) {
        MultiSelectDialog(
            title = "Capabilities",
            subtitle = "${selectedCaps.size} / ${Capabilities.entries.size}",
            items = capabilities,
            selectedItems = selectedCaps.toSet(),
            itemTitle = { it.display },
            itemSubtitle = { null },
            maxSelection = Int.MAX_VALUE,
            onSelectionChange = onSelectionChange,
            onDismiss = { showDialog.value = false },
        )
    }

    MochiSection(header = stringResource(R.string.profile_capabilities)) {
        MochiRow(
            title = if (selectedCaps.isEmpty()) {
                "None"
            } else {
                selectedCaps.joinToString(", ") { it.display }
            },
            subtitle = "${selectedCaps.size} / ${Capabilities.entries.size}",
            onClick = if (enabled) {
                { showDialog.value = true }
            } else {
                null
            },
        )
    }
}

@Composable
private fun SELinuxPanelMochi(
    enabled: Boolean,
    context: String,
    rules: String,
    onSELinuxChange: (domain: String, rules: String) -> Unit,
) {
    val showDialog = remember { mutableStateOf(false) }

    if (showDialog.value) {
        SELinuxDialogMochi(
            domain = context,
            rules = rules,
            onConfirm = { domain, newRules ->
                onSELinuxChange(domain, newRules)
                showDialog.value = false
            },
            onDismiss = { showDialog.value = false },
        )
    }

    MochiSection(header = stringResource(R.string.profile_selinux_context)) {
        MochiRow(
            title = context.ifEmpty { "—" },
            onClick = if (enabled) {
                { showDialog.value = true }
            } else {
                null
            },
        )
    }
}

@Composable
private fun SELinuxDialogMochi(
    domain: String,
    rules: String,
    onConfirm: (String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var currentDomain by remember { mutableStateOf(domain) }
    var currentRules by remember { mutableStateOf(rules) }
    val isDomainValid = remember(currentDomain) { SELinuxDomainRegex.matches(currentDomain) }
    val rulesValidity = rememberSepolicyValidity(currentRules)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.profile_selinux_context)) },
        text = {
            val colors = MochiTheme.colorScheme
            val text = MochiTheme.textStyles
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = currentDomain,
                    onValueChange = { currentDomain = it },
                    label = { Text(stringResource(R.string.profile_selinux_domain)) },
                    isError = !isDomainValid,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Ascii,
                        imeAction = ImeAction.Next,
                    ),
                    singleLine = true,
                )
                if (!isDomainValid) {
                    MochiText(
                        stringResource(R.string.script_param_invalid),
                        style = text.footnote,
                        color = colors.error,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = currentRules,
                    onValueChange = { currentRules = it },
                    label = { Text(stringResource(R.string.profile_selinux_rules)) },
                    isError = rulesValidity == false,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                    minLines = 3,
                    maxLines = 10,
                )
                if (rulesValidity == false) {
                    MochiText(
                        stringResource(R.string.script_param_invalid),
                        style = text.footnote,
                        color = colors.error,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(currentDomain, currentRules) },
                enabled = isDomainValid && rulesValidity == true,
            ) {
                Text(stringResource(R.string.confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(android.R.string.cancel))
            }
        },
    )
}
