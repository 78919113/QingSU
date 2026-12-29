package me.weishu.kernelsu.ui.screen.superuser

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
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
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.model.AppInfo
import me.weishu.kernelsu.ui.component.AppIconImage
import me.weishu.kernelsu.ui.component.ScrollToTopOnChange
import me.weishu.kernelsu.ui.component.mochi.MochiDivider
import me.weishu.kernelsu.ui.component.mochi.MochiEmptyState
import me.weishu.kernelsu.ui.component.mochi.MochiFilterChip
import me.weishu.kernelsu.ui.component.mochi.MochiGlassCard
import me.weishu.kernelsu.ui.component.mochi.MochiNoticeCard
import me.weishu.kernelsu.ui.component.mochi.MochiQingTheme
import me.weishu.kernelsu.ui.component.mochi.MochiSectionHeader
import me.weishu.kernelsu.ui.component.mochi.MochiSearchField
import me.weishu.kernelsu.ui.component.mochi.QingLayout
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
 * iOS-refined skeleton (v6): large-title block, one search + filter
 * control block, then app rows grouped inside glass cards (chunked so
 * the list stays lazy) with inset dividers between rows. Spacing uses
 * QingLayout tokens / the 8-12-14-16-20-24 ladder only.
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
            contentPadding = PaddingValues(
                start = QingLayout.pagePadding,
                end = QingLayout.pagePadding,
                top = 16.dp,
                bottom = QingLayout.sectionGap + bottomInnerPadding,
            ),
        ) {
            item(key = "header") {
                // iOS large-title block: actions on their own row, then
                // the 34sp title (same hierarchy as MochiPage).
                Column(
                    modifier = Modifier.padding(bottom = QingLayout.sectionGap),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(
                            8.dp,
                            Alignment.End,
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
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
                    Text(
                        text = stringResource(R.string.superuser),
                        fontSize = 34.sp,
                        lineHeight = 40.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp,
                        color = colors.onBackground,
                    )
                }
            }

            item(key = "controls") {
                // One control block: search, then filter chips 12dp
                // below it, then the sort group; 24dp before the list.
                Column(
                    modifier = Modifier.padding(bottom = QingLayout.sectionGap),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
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

                    if (!searching) {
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

                        val sortEntries = listOf(
                            AppSortType.NAME to R.string.sort_by_name,
                            AppSortType.PACKAGE_NAME to R.string.sort_by_package_name,
                            AppSortType.INSTALL_TIME to R.string.sort_by_install_time,
                            AppSortType.UPDATE_TIME to R.string.sort_by_update_time,
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            MochiSectionHeader(stringResource(R.string.menu_sort))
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
                                            haptic.performHapticFeedback(
                                                HapticFeedbackType.VirtualKey
                                            )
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
            }

            uiState.error?.let { error ->
                item(key = "error") {
                    Column(Modifier.padding(bottom = QingLayout.sectionGap)) {
                        MochiNoticeCard(
                            message = error.message ?: error.toString(),
                            isError = true,
                            onClick = onRefresh,
                        )
                    }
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
                groupedAppItems(
                    groups = uiState.searchResults,
                    keyPrefix = "search",
                    bottomGap = 0.dp,
                    isExpanded = { true },
                    showExpandToggle = { false },
                    onToggleExpand = {},
                    onOpenProfile = actions.onOpenProfile,
                )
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
                        Column(Modifier.padding(bottom = 12.dp)) {
                            MochiSectionHeader(
                                stringResource(R.string.recently_installed)
                            )
                        }
                    }
                    groupedAppItems(
                        groups = uiState.recentlyInstalledResults,
                        keyPrefix = "recent",
                        bottomGap = QingLayout.sectionGap,
                        isExpanded = { true },
                        showExpandToggle = { false },
                        onToggleExpand = {},
                        onOpenProfile = actions.onOpenProfile,
                    )
                    item(key = "all-header") {
                        Column(Modifier.padding(bottom = 12.dp)) {
                            MochiSectionHeader(stringResource(R.string.superuser))
                        }
                    }
                }

                if (uiState.hasLoaded && uiState.groupedApps.isEmpty()) {
                    item(key = "empty") {
                        // No generic "no apps" string resource exists yet.
                        MochiEmptyState(message = stringResource(R.string.no_apps_found))
                    }
                }
                groupedAppItems(
                    groups = uiState.groupedApps,
                    keyPrefix = "app",
                    bottomGap = 0.dp,
                    isExpanded = { group -> expandedUids.contains(group.uid) },
                    showExpandToggle = { group -> group.apps.size > 1 },
                    onToggleExpand = { group ->
                        expandedUids = if (expandedUids.contains(group.uid)) {
                            expandedUids - group.uid
                        } else {
                            expandedUids + group.uid
                        }
                    },
                    onOpenProfile = actions.onOpenProfile,
                )
            }

        }
    }
}

/**
 * App rows grouped inside glass cards, iOS grouped-list style: rows in
 * one card are separated by inset [MochiDivider]s, cards sit 12dp apart
 * and the last card leaves [bottomGap] before the next section. Rows
 * are chunked (8 per card) so a list of hundreds of apps stays lazy
 * instead of composing one giant card.
 */
private fun LazyListScope.groupedAppItems(
    groups: List<GroupedApps>,
    keyPrefix: String,
    bottomGap: Dp,
    isExpanded: (GroupedApps) -> Boolean,
    showExpandToggle: (GroupedApps) -> Boolean,
    onToggleExpand: (GroupedApps) -> Unit,
    onOpenProfile: (GroupedApps) -> Unit,
) {
    val chunks = groups.chunked(8)
    items(chunks, key = { chunk -> "$keyPrefix-${chunk.first().uid}" }) { chunk ->
        Column {
            MochiGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(vertical = 8.dp)) {
                    chunk.forEachIndexed { index, group ->
                        if (index > 0) {
                            MochiDivider()
                        }
                        GroupRow(
                            group = group,
                            expanded = isExpanded(group),
                            showExpandToggle = showExpandToggle(group),
                            onToggleExpand = { onToggleExpand(group) },
                            onOpenProfile = { onOpenProfile(group) },
                        )
                    }
                }
            }
            Spacer(
                Modifier.height(
                    if (chunk === chunks.last()) bottomGap else 12.dp
                )
            )
        }
    }
}

/** One grouped-app row: icon / name / package / status pills / toggle. */
@Composable
private fun GroupRow(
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

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenProfile)
                .padding(horizontal = QingLayout.rowInset, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppIconImage(
                packageInfo = group.primary.packageInfo,
                label = group.primary.label,
                modifier = Modifier.size(44.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = if (group.apps.size > 1) {
                        ownerNameForUid(group.uid)
                    } else {
                        group.primary.label
                    },
                    fontSize = 17.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = summaryText,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (tags.isNotEmpty() || showExpandToggle) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (tags.isNotEmpty()) {
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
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
            }
        }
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

/** Member app inside an expanded group; matched rows stay highlighted. */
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
            .padding(horizontal = 12.dp)
            .background(
                color = if (matched) {
                    colors.secondaryContainer.copy(alpha = 0.7f)
                } else {
                    Color.Transparent
                },
                shape = RoundedCornerShape(12.dp),
            )
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppIconImage(
                packageInfo = app.packageInfo,
                label = app.label,
                modifier = Modifier.size(36.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = app.label,
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = app.displayIdentifier,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                Icons.Filled.Remove,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
            )
        }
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
        Box(
            Modifier
                .height(24.dp)
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            MochiText(
                tag.label,
                style = text.footnote,
                color = tag.fg,
                maxLines = 1,
            )
        }
    }
}
