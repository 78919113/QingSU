package me.weishu.kernelsu.ui.screen.superuser

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.model.AppInfo
import me.weishu.kernelsu.ui.component.AppIconImage
import me.weishu.kernelsu.ui.component.ScrollToTopOnChange
import me.weishu.kernelsu.ui.component.mochi.MochiDivider
import me.weishu.kernelsu.ui.component.mochi.MochiEmptyState
import me.weishu.kernelsu.ui.component.mochi.MochiFilterChip
import me.weishu.kernelsu.ui.component.mochi.MochiNoticeCard
import me.weishu.kernelsu.ui.component.mochi.MochiQingTheme
import me.weishu.kernelsu.ui.component.mochi.MochiRow
import me.weishu.kernelsu.ui.component.mochi.MochiSearchField
import me.weishu.kernelsu.ui.util.ownerNameForUid
import me.weishu.kernelsu.ui.viewmodel.AppSortType
import ui.feice.mochi.basic.MochiButtonStyle
import ui.feice.mochi.basic.MochiIconButton
import ui.feice.mochi.basic.MochiSurface
import ui.feice.mochi.basic.Text as MochiText
import ui.feice.mochi.theme.MochiTheme

/**
 * QingSU v5 Mochi (liquid glass) superuser page.
 *
 * Functionally mirrors [SuperUserPagerMaterial]: search, system-app /
 * primary-user filters, sorting, pull-to-refresh, SU log entry and the
 * grouped app list leading into AppProfile. The page is a self-built
 * large-title [LazyColumn] instead of MochiPage because MochiPage is a
 * verticalScroll Column and nesting a lazy list inside it would crash;
 * the app list can hold hundreds of entries so it must stay lazy.
 *
 * Only plain translucent surfaces are used; no backdrop / layer-capture
 * effects anywhere (ColorOS / Dimensity GPU crash lesson).
 */
@Composable
fun SuperUserPagerMochi(
    uiState: SuperUserUiState,
    actions: SuperUserActions,
    bottomInnerPadding: Dp,
) {
    MochiQingTheme {
        SuperUserMochiContent(uiState, actions, bottomInnerPadding)
    }
}

@Composable
private fun SuperUserMochiContent(
    uiState: SuperUserUiState,
    actions: SuperUserActions,
    bottomInnerPadding: Dp,
) {
    val colors = MochiTheme.colorScheme
    val text = MochiTheme.textStyles
    val haptic = LocalHapticFeedback.current
    val listState = rememberLazyListState()
    val refreshTick = remember { mutableIntStateOf(0) }
    val pullToRefreshState = rememberPullToRefreshState()

    var localSearchText by remember { mutableStateOf(uiState.searchStatus.searchText) }
    LaunchedEffect(uiState.searchStatus.searchText) {
        localSearchText = uiState.searchStatus.searchText
    }
    val searching = localSearchText.isNotEmpty()

    var expandedUids by remember { mutableStateOf(setOf<Int>()) }

    val latestGroupedApps = rememberUpdatedState(uiState.groupedApps)
    val latestRefreshing = rememberUpdatedState(uiState.isRefreshing)
    ScrollToTopOnChange(
        listState,
        uiState.sortConfig,
        uiState.showSystemApps,
        uiState.showOnlyPrimaryUserApps,
        refreshTick.intValue,
        isBusy = { latestRefreshing.value },
    ) { latestGroupedApps.value }

    val onRefresh = {
        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
        actions.onRefresh()
        refreshTick.intValue += 1
    }

    PullToRefreshBox(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding(),
        isRefreshing = uiState.isRefreshing,
        onRefresh = onRefresh,
        state = pullToRefreshState,
        indicator = {
            PullToRefreshDefaults.LoadingIndicator(
                modifier = Modifier.align(Alignment.TopCenter),
                isRefreshing = uiState.isRefreshing,
                state = pullToRefreshState,
            )
        },
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 12.dp,
                bottom = 24.dp + bottomInnerPadding,
            ),
        ) {
            item(key = "header") {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MochiText(
                        stringResource(R.string.superuser),
                        style = text.largeTitle,
                        color = colors.onBackground,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MochiIconButton(
                            onClick = actions.onOpenSulog,
                            style = MochiButtonStyle.Tonal,
                        ) {
                            Icon(
                                Icons.AutoMirrored.Outlined.Article,
                                contentDescription = stringResource(R.string.settings_sulog),
                                tint = colors.onSurface,
                            )
                        }
                        MochiIconButton(
                            onClick = onRefresh,
                            style = MochiButtonStyle.Tonal,
                        ) {
                            Icon(
                                Icons.Filled.Refresh,
                                contentDescription = stringResource(R.string.refresh_refresh),
                                tint = colors.onSurface,
                            )
                        }
                    }
                }
            }

            item(key = "search") {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MochiSearchField(
                        value = localSearchText,
                        placeholder = stringResource(R.string.search_apps),
                        onValueChange = {
                            localSearchText = it
                            actions.onSearchTextChange(it)
                        },
                        modifier = Modifier.weight(1f),
                    )
                    if (searching) {
                        MochiIconButton(
                            onClick = {
                                localSearchText = ""
                                actions.onClearSearch()
                            },
                            style = MochiButtonStyle.Tonal,
                        ) {
                            Icon(
                                Icons.Filled.Close,
                                contentDescription = null,
                                tint = colors.onSurface,
                            )
                        }
                    }
                }
            }

            if (!searching) {
                item(key = "filters") {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        MochiFilterChip(
                            label = stringResource(R.string.show_system_apps),
                            selected = uiState.showSystemApps,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                actions.onToggleShowSystemApps()
                            },
                        )
                        if (uiState.userIds.size > 1) {
                            MochiFilterChip(
                                label = stringResource(R.string.show_only_primary_user_apps),
                                selected = uiState.showOnlyPrimaryUserApps,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                    actions.onToggleShowOnlyPrimaryUserApps()
                                },
                            )
                        }
                    }
                }

                item(key = "sort") {
                    val sortEntries = listOf(
                        AppSortType.NAME to R.string.sort_by_name,
                        AppSortType.PACKAGE_NAME to R.string.sort_by_package_name,
                        AppSortType.INSTALL_TIME to R.string.sort_by_install_time,
                        AppSortType.UPDATE_TIME to R.string.sort_by_update_time,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        MochiText(
                            stringResource(R.string.menu_sort),
                            style = text.footnote,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(start = 16.dp),
                        )
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            sortEntries.forEach { (type, resId) ->
                                MochiFilterChip(
                                    label = stringResource(resId),
                                    selected = uiState.sortConfig.sortType == type,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                        actions.onUpdateSortConfig(
                                            uiState.sortConfig.withType(type)
                                        )
                                    },
                                )
                            }
                            MochiFilterChip(
                                label = stringResource(R.string.sort_reverse),
                                selected = uiState.sortConfig.reversed,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                    actions.onUpdateSortConfig(
                                        uiState.sortConfig.toggleReversed()
                                    )
                                },
                            )
                        }
                    }
                }
            }

            uiState.error?.let { error ->
                item(key = "error") {
                    MochiNoticeCard(
                        message = error.message ?: error.toString(),
                        isError = true,
                        onClick = onRefresh,
                    )
                }
            }

            if (searching) {
                if (uiState.searchResults.isEmpty()) {
                    item(key = "search-empty") {
                        // No generic "no results" string resource exists yet.
                        MochiEmptyState(
                            message = stringResource(R.string.no_apps_found),
                            loading = uiState.isRefreshing,
                        )
                    }
                }
                items(uiState.searchResults, key = { "search-${it.uid}" }) { group ->
                    GroupCard(
                        group = group,
                        expanded = true,
                        showExpandToggle = false,
                        onToggleExpand = {},
                        onOpenProfile = { actions.onOpenProfile(group) },
                    )
                }
            } else {
                if (!uiState.hasLoaded && uiState.isRefreshing) {
                    item(key = "loading") {
                        MochiEmptyState(
                            message = stringResource(R.string.refresh_refresh),
                            loading = true,
                        )
                    }
                }

                if (uiState.recentlyInstalledResults.isNotEmpty()) {
                    item(key = "recent-header") {
                        MochiText(
                            stringResource(R.string.recently_installed),
                            style = text.footnote,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(start = 16.dp, top = 6.dp),
                        )
                    }
                    items(
                        uiState.recentlyInstalledResults,
                        key = { "recent-${it.uid}" },
                    ) { group ->
                        GroupCard(
                            group = group,
                            expanded = true,
                            showExpandToggle = false,
                            onToggleExpand = {},
                            onOpenProfile = { actions.onOpenProfile(group) },
                        )
                    }
                    item(key = "all-header") {
                        MochiText(
                            stringResource(R.string.superuser),
                            style = text.footnote,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(start = 16.dp, top = 6.dp),
                        )
                    }
                }

                if (uiState.hasLoaded && uiState.groupedApps.isEmpty()) {
                    item(key = "empty") {
                        // No generic "no apps" string resource exists yet.
                        MochiEmptyState(message = stringResource(R.string.no_apps_found))
                    }
                }
                items(uiState.groupedApps, key = { "app-${it.uid}" }) { group ->
                    val expanded = expandedUids.contains(group.uid)
                    GroupCard(
                        group = group,
                        expanded = expanded,
                        showExpandToggle = group.apps.size > 1,
                        onToggleExpand = {
                            expandedUids = if (expanded) {
                                expandedUids - group.uid
                            } else {
                                expandedUids + group.uid
                            }
                        },
                        onOpenProfile = { actions.onOpenProfile(group) },
                    )
                }
            }

            item(key = "bottom-spacer") {
                Spacer(Modifier.size(4.dp))
            }
        }
    }
}

/** One grouped-app card: primary row plus expandable member apps. */
@Composable
private fun GroupCard(
    group: GroupedApps,
    expanded: Boolean,
    showExpandToggle: Boolean,
    onToggleExpand: () -> Unit,
    onOpenProfile: () -> Unit,
) {
    val colors = MochiTheme.colorScheme
    val userId = group.uid / 100000
    val tags = remember(group.anyAllowSu, group.shouldUmount, group.anyCustom, userId, colors) {
        buildList {
            if (group.anyAllowSu) {
                add(StatusMeta("ROOT", colors.primaryContainer, colors.onPrimaryContainer))
            }
            if (group.shouldUmount) {
                add(StatusMeta("UMOUNT", colors.errorContainer, colors.onErrorContainer))
            }
            if (group.anyCustom) {
                add(StatusMeta("CUSTOM", colors.secondaryContainer, colors.onSecondaryContainer))
            }
            if (userId != 0) {
                add(StatusMeta("USER $userId", colors.outlineVariant, colors.onSurfaceVariant))
            }
        }
    }
    val summaryText = if (group.apps.size > 1) {
        stringResource(R.string.group_contains_apps, group.apps.size)
    } else {
        group.primary.displayIdentifier
    }

    MochiSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = colors.surfaceContainer.copy(alpha = 0.85f),
        contentColor = colors.onSurface,
    ) {
        Column(Modifier.padding(vertical = 6.dp)) {
            MochiRow(
                title = if (group.apps.size > 1) {
                    ownerNameForUid(group.uid)
                } else {
                    group.primary.label
                },
                subtitle = summaryText,
                leading = {
                    AppIconImage(
                        packageInfo = group.primary.packageInfo,
                        label = group.primary.label,
                        modifier = Modifier.size(44.dp),
                    )
                },
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (tags.isNotEmpty()) {
                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                tags.forEach { tag -> StatusPill(tag) }
                            }
                        }
                        if (showExpandToggle) {
                            IconButton(onClick = onToggleExpand) {
                                Icon(
                                    if (expanded) {
                                        Icons.Filled.ExpandLess
                                    } else {
                                        Icons.Filled.ExpandMore
                                    },
                                    contentDescription = null,
                                    tint = colors.onSurfaceVariant,
                                )
                            }
                        }
                    }
                },
                onClick = onOpenProfile,
            )
            AnimatedVisibility(
                visible = expanded && group.apps.size > 1,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Column {
                    group.apps.forEach { app ->
                        MochiDivider()
                        SimpleAppRow(
                            app = app,
                            matched = group.matchedIdentifiers.contains(app.displayIdentifier),
                            onClick = onOpenProfile,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SimpleAppRow(
    app: AppInfo,
    matched: Boolean = false,
    onClick: () -> Unit,
) {
    val colors = MochiTheme.colorScheme
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .background(
                color = if (matched) {
                    colors.secondaryContainer.copy(alpha = 0.7f)
                } else {
                    Color.Transparent
                },
                shape = RoundedCornerShape(20.dp),
            ),
    ) {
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
            trailing = {
                Icon(
                    Icons.Filled.Remove,
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                )
            },
            onClick = onClick,
        )
    }
}

@Composable
private fun StatusPill(tag: StatusMeta) {
    val text = MochiTheme.textStyles
    MochiSurface(
        shape = RoundedCornerShape(12.dp),
        color = tag.bg.copy(alpha = 0.9f),
        contentColor = tag.fg,
    ) {
        MochiText(
            tag.label,
            style = text.footnote,
            color = tag.fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}
