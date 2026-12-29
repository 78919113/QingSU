package me.weishu.kernelsu.ui.screen.sulog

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.ScrollToTopOnChange
import me.weishu.kernelsu.ui.component.mochi.MochiDivider
import me.weishu.kernelsu.ui.component.mochi.MochiEmptyState
import me.weishu.kernelsu.ui.component.mochi.MochiFilterChip
import me.weishu.kernelsu.ui.component.mochi.MochiGlassCard
import me.weishu.kernelsu.ui.component.mochi.MochiNoticeCard
import me.weishu.kernelsu.ui.component.mochi.MochiPrimaryButton
import me.weishu.kernelsu.ui.component.mochi.MochiQingTheme
import me.weishu.kernelsu.ui.component.mochi.MochiRow
import me.weishu.kernelsu.ui.component.mochi.MochiSearchField
import me.weishu.kernelsu.ui.component.mochi.MochiSection
import me.weishu.kernelsu.ui.component.mochi.MochiSectionHeader
import me.weishu.kernelsu.ui.component.mochi.QingLayout
import me.weishu.kernelsu.ui.util.SulogEntry
import me.weishu.kernelsu.ui.util.SulogEventFilter
import ui.feice.mochi.basic.MochiButtonStyle
import ui.feice.mochi.basic.MochiIconButton
import ui.feice.mochi.basic.MochiSurface
import ui.feice.mochi.basic.Text as MochiText
import ui.feice.mochi.theme.MochiTheme

/**
 * QingSU v5: Mochi (liquid glass) variant of the SU log screen.
 * Functionally identical to [SulogScreenMaterial]; only the layout and
 * components differ. The entry list can be long, so this page builds its
 * own large-title [LazyColumn] instead of using MochiPage (which scrolls
 * internally and must not nest a lazy list). iOS-refined skeleton (v6):
 * large-title block with subtitle, one search + filter control block,
 * then log rows grouped inside glass cards (chunked so the list stays
 * lazy) with inset dividers. Spacing uses QingLayout tokens / the
 * 8-12-14-16-20-24 ladder only. Plain translucent surfaces only, no
 * backdrop or layer-capture effects (ColorOS / Dimensity crash lesson).
 */
@Composable
fun SulogScreenMochi(
    state: SulogScreenState,
    actions: SulogActions,
) {
    MochiQingTheme {
        val colors = MochiTheme.colorScheme
        val text = MochiTheme.textStyles
        val haptic = LocalHapticFeedback.current
        val pullToRefreshState = rememberPullToRefreshState()
        val listState = rememberLazyListState()
        val fileSelector = buildSulogFileSelector(state.files, state.selectedFilePath)
        var selectedEntry by remember { mutableStateOf<SulogEntry?>(null) }
        var localSearchText by remember { mutableStateOf(state.searchText) }
        var fileExpanded by rememberSaveable { mutableStateOf(false) }

        LaunchedEffect(state.searchText) {
            localSearchText = state.searchText
        }

        if (selectedEntry != null) {
            SulogDetailDialogMochi(
                entry = selectedEntry!!,
                onDismiss = { selectedEntry = null },
            )
        }

        // visibleEntries already equals the filtered browse list when the
        // search query is empty (see SulogViewModel), so one list covers
        // both the browse and search states of the Material variant.
        val latestEntries = rememberUpdatedState(state.visibleEntries)
        ScrollToTopOnChange(
            listState,
            state.searchText,
            state.selectedFilters,
            state.selectedFilePath,
        ) { latestEntries.value }

        PullToRefreshBox(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background),
            isRefreshing = state.isLoading || state.isRefreshing,
            onRefresh = {
                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                actions.onRefresh()
            },
            state = pullToRefreshState,
            indicator = {
                PullToRefreshDefaults.LoadingIndicator(
                    modifier = Modifier.align(Alignment.TopCenter),
                    isRefreshing = state.isLoading || state.isRefreshing,
                    state = pullToRefreshState,
                )
            },
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding(),
                contentPadding = PaddingValues(
                    start = QingLayout.pagePadding,
                    end = QingLayout.pagePadding,
                    top = 16.dp,
                    bottom = QingLayout.sectionGap,
                ),
            ) {
                item(key = "header") {
                    // iOS large-title block: nav actions, 34sp title,
                    // quiet 15sp subtitle (same hierarchy as MochiPage).
                    Column(
                        modifier = Modifier.padding(bottom = QingLayout.sectionGap),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            MochiIconButton(
                                onClick = actions.onBack,
                                style = MochiButtonStyle.Tonal,
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    null,
                                    tint = colors.onSurface,
                                )
                            }
                            MochiIconButton(
                                onClick = actions.onCleanFile,
                                style = MochiButtonStyle.Tonal,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteSweep,
                                    contentDescription = stringResource(R.string.sulog_clean_title),
                                    tint = colors.onSurface,
                                )
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = stringResource(R.string.settings_sulog),
                                fontSize = 34.sp,
                                lineHeight = 40.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.5).sp,
                                color = colors.onBackground,
                            )
                            Text(
                                text = stringResource(R.string.settings_sulog_summary),
                                fontSize = 15.sp,
                                lineHeight = 20.sp,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                }

                item(key = "status") {
                    SulogStatusSectionMochi(state, actions)
                }

                item(key = "search") {
                    // One control block: search, filter header + chips
                    // 12dp below it; 24dp before the next group.
                    Column(
                        modifier = Modifier.padding(bottom = QingLayout.sectionGap),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            MochiSearchField(
                                value = localSearchText,
                                placeholder = stringResource(R.string.settings_sulog),
                                onValueChange = {
                                    localSearchText = it
                                    actions.onSearchTextChange(it)
                                },
                                modifier = Modifier.weight(1f),
                            )
                            if (localSearchText.isNotEmpty()) {
                                MochiIconButton(
                                    onClick = {
                                        localSearchText = ""
                                        actions.onSearchTextChange("")
                                    },
                                    style = MochiButtonStyle.Tonal,
                                ) {
                                    Icon(
                                        Icons.Filled.Close,
                                        contentDescription = stringResource(
                                            android.R.string.cancel
                                        ),
                                        tint = colors.onSurface,
                                    )
                                }
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            MochiSectionHeader(
                                stringResource(R.string.sulog_filter_title)
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                SulogEventFilter.entries.forEach { filter ->
                                    MochiFilterChip(
                                        label = sulogFilterLabel(filter),
                                        selected = filter in state.selectedFilters,
                                        onClick = {
                                            haptic.performHapticFeedback(
                                                HapticFeedbackType.VirtualKey
                                            )
                                            actions.onToggleFilter(filter)
                                        },
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "files") {
                    Column(Modifier.padding(bottom = QingLayout.sectionGap)) {
                        MochiSection {
                            MochiRow(
                                title = stringResource(R.string.sulog_log_files),
                                subtitle = fileSelector.items.getOrNull(fileSelector.selectedIndex),
                                trailing = {
                                    Icon(
                                        imageVector = Icons.Filled.ExpandMore,
                                        contentDescription = stringResource(R.string.expand),
                                        tint = colors.onSurfaceVariant,
                                        modifier = Modifier.graphicsLayer {
                                            rotationZ = if (fileExpanded) 180f else 0f
                                        },
                                    )
                                },
                                onClick = if (fileSelector.items.isNotEmpty()) {
                                    { fileExpanded = !fileExpanded }
                                } else {
                                    null
                                },
                            )
                            if (fileExpanded) {
                                fileSelector.items.forEachIndexed { index, name ->
                                    MochiDivider()
                                    MochiRow(
                                        title = name,
                                        trailing = if (index == fileSelector.selectedIndex) {
                                            { Icon(Icons.Filled.Check, null, tint = colors.primary) }
                                        } else {
                                            null
                                        },
                                        onClick = {
                                            state.files.getOrNull(index)?.let { file ->
                                                actions.onSelectFile(file.path)
                                            }
                                            fileExpanded = false
                                        },
                                    )
                                }
                            }
                        }
                    }
                }

                when {
                    state.errorMessage != null -> item(key = "error") {
                        Column(
                            modifier = Modifier.padding(bottom = QingLayout.sectionGap),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            MochiNoticeCard(
                                message = stringResource(R.string.sulog_failed_to_load),
                            )
                            MochiText(
                                state.errorMessage,
                                style = text.footnote,
                                color = colors.onSurfaceVariant,
                                modifier = Modifier.padding(
                                    horizontal = QingLayout.headerInset
                                ),
                            )
                        }
                    }

                    state.visibleEntries.isEmpty() && (state.isLoading || state.isRefreshing) -> {
                        item(key = "loading") {
                            MochiEmptyState(
                                message = stringResource(R.string.settings_sulog),
                                loading = true,
                            )
                        }
                    }

                    else -> {
                        // Rows grouped inside glass cards, chunked so
                        // a long log stays lazy; inset dividers between
                        // rows, 12dp between cards.
                        itemsIndexed(
                            state.visibleEntries.chunked(8),
                            key = { index, chunk ->
                                "entries-$index-${chunk.first().key}"
                            },
                        ) { _, chunk ->
                            Column {
                                MochiGlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(vertical = 8.dp)) {
                                        chunk.forEachIndexed { index, entry ->
                                            if (index > 0) {
                                                MochiDivider()
                                            }
                                            SulogEntryRowMochi(
                                                entry = entry,
                                                onClick = { selectedEntry = entry },
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SulogStatusSectionMochi(
    state: SulogScreenState,
    actions: SulogActions,
) {
    when (state.sulogStatus) {
        "unsupported" -> {
            Column(Modifier.padding(bottom = QingLayout.sectionGap)) {
                MochiNoticeCard(message = stringResource(R.string.sulog_unsupported_title))
            }
        }

        "managed" -> {
            Column(Modifier.padding(bottom = QingLayout.sectionGap)) {
                MochiNoticeCard(
                    message = stringResource(R.string.feature_status_managed_summary)
                )
            }
        }

        "forced" -> {
            Column(Modifier.padding(bottom = QingLayout.sectionGap)) {
                MochiNoticeCard(
                    message = stringResource(R.string.feature_status_forced_summary)
                )
            }
        }

        "supported" if !state.isSulogEnabled -> {
            Column(
                modifier = Modifier.padding(bottom = QingLayout.sectionGap),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MochiNoticeCard(message = stringResource(R.string.sulog_disabled_title))
                MochiPrimaryButton(
                    label = stringResource(R.string.sulog_enable_action),
                    onClick = actions.onEnableSulog,
                )
            }
        }

        else -> Unit
    }
}

/**
 * One log row inside a grouped glass card: title with the status pill
 * aligned top-right, description and timestamp left-aligned under it,
 * summary tags as pills on their own line.
 */
@Composable
private fun SulogEntryRowMochi(
    entry: SulogEntry,
    onClick: () -> Unit,
) {
    val colors = MochiTheme.colorScheme
    val text = MochiTheme.textStyles
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = QingLayout.rowInset, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = sulogEntryTitle(entry),
                fontSize = 17.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            sulogEntryStatus(entry)?.let { status ->
                MochiSurface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.secondaryContainer.copy(alpha = 0.9f),
                    contentColor = colors.onSecondaryContainer,
                ) {
                    Box(
                        Modifier
                            .height(24.dp)
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        MochiText(
                            status,
                            style = text.footnote,
                            color = colors.onSecondaryContainer,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
        sulogEntryDescription(entry)?.let {
            Text(
                text = it,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = colors.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        entry.timestampText?.let {
            Text(
                text = it,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        val tags = sulogEntrySummaryTags(entry)
        if (tags.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val tagColors = listOf(
                    colors.primaryContainer to colors.onPrimaryContainer,
                    colors.secondaryContainer to colors.onSecondaryContainer,
                    colors.surfaceContainer to colors.onSurfaceVariant,
                )
                tags.forEachIndexed { index, tag ->
                    val (bg, fg) = tagColors.getOrElse(index) { tagColors.last() }
                    MochiSurface(
                        shape = RoundedCornerShape(12.dp),
                        color = bg.copy(alpha = 0.9f),
                        contentColor = fg,
                    ) {
                        Box(
                            Modifier
                                .height(24.dp)
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            MochiText(
                                tag,
                                style = text.footnote,
                                color = fg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SulogDetailDialogMochi(
    entry: SulogEntry,
    onDismiss: () -> Unit,
) {
    val colors = MochiTheme.colorScheme
    val text = MochiTheme.textStyles
    Dialog(onDismissRequest = onDismiss) {
        MochiGlassCard(
            modifier = Modifier.fillMaxWidth(),
            color = colors.surfaceContainer.copy(alpha = 0.95f),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                MochiText(
                    sulogEntryTitle(entry),
                    style = text.headlineSmall,
                    color = colors.onSurface,
                )
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(360.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    SelectionContainer {
                        Text(
                            text = sulogEntryDetailText(entry),
                            fontFamily = FontFamily.Monospace,
                            color = colors.onSurface,
                        )
                    }
                }
                MochiPrimaryButton(
                    label = stringResource(android.R.string.ok),
                    onClick = onDismiss,
                )
            }
        }
    }
}
