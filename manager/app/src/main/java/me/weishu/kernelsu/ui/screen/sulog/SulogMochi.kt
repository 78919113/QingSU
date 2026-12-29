package me.weishu.kernelsu.ui.screen.sulog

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
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.ScrollToTopOnChange
import me.weishu.kernelsu.ui.component.mochi.MochiDivider
import me.weishu.kernelsu.ui.component.mochi.MochiEmptyState
import me.weishu.kernelsu.ui.component.mochi.MochiFilterChip
import me.weishu.kernelsu.ui.component.mochi.MochiNoticeCard
import me.weishu.kernelsu.ui.component.mochi.MochiPrimaryButton
import me.weishu.kernelsu.ui.component.mochi.MochiQingTheme
import me.weishu.kernelsu.ui.component.mochi.MochiRow
import me.weishu.kernelsu.ui.component.mochi.MochiSearchField
import me.weishu.kernelsu.ui.component.mochi.MochiSection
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
 * internally and must not nest a lazy list). Plain translucent surfaces
 * only, no backdrop or layer-capture effects (ColorOS / Dimensity crash
 * lesson).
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
                    start = 20.dp,
                    end = 20.dp,
                    top = 12.dp,
                    bottom = 48.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item(key = "header") {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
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
                        MochiText(
                            stringResource(R.string.settings_sulog),
                            style = text.largeTitle,
                            color = colors.onBackground,
                        )
                    }
                }

                item(key = "status") {
                    SulogStatusSectionMochi(state, actions)
                }

                item(key = "search") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                                IconButton(
                                    onClick = {
                                        localSearchText = ""
                                        actions.onSearchTextChange("")
                                    },
                                ) {
                                    Icon(
                                        Icons.Filled.Close,
                                        contentDescription = stringResource(android.R.string.cancel),
                                        tint = colors.onSurfaceVariant,
                                    )
                                }
                            }
                        }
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
                                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                        actions.onToggleFilter(filter)
                                    },
                                )
                            }
                        }
                    }
                }

                item(key = "files") {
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

                when {
                    state.errorMessage != null -> item(key = "error") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            MochiNoticeCard(
                                message = stringResource(R.string.sulog_failed_to_load),
                            )
                            MochiText(
                                state.errorMessage,
                                style = text.footnote,
                                color = colors.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 16.dp),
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
                        itemsIndexed(
                            state.visibleEntries,
                            key = { index, entry -> "$index-${entry.key}" },
                        ) { _, entry ->
                            SulogEntryCardMochi(
                                entry = entry,
                                onClick = { selectedEntry = entry },
                            )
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
            MochiNoticeCard(message = stringResource(R.string.sulog_unsupported_title))
        }

        "managed" -> {
            MochiNoticeCard(message = stringResource(R.string.feature_status_managed_summary))
        }

        "forced" -> {
            MochiNoticeCard(message = stringResource(R.string.feature_status_forced_summary))
        }

        "supported" if !state.isSulogEnabled -> {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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

@Composable
private fun SulogEntryCardMochi(
    entry: SulogEntry,
    onClick: () -> Unit,
) {
    val colors = MochiTheme.colorScheme
    val text = MochiTheme.textStyles
    MochiSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = colors.surfaceContainer.copy(alpha = 0.85f),
        contentColor = colors.onSurface,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                MochiText(
                    sulogEntryTitle(entry),
                    style = text.body,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                sulogEntryDescription(entry)?.let {
                    MochiText(
                        it,
                        style = text.footnote,
                        color = colors.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                entry.timestampText?.let {
                    MochiText(
                        it,
                        style = text.footnote,
                        color = colors.onSurfaceVariant,
                    )
                }
                val tags = sulogEntrySummaryTags(entry)
                if (tags.isNotEmpty()) {
                    Spacer(Modifier.height(2.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val tagColors = listOf(
                            colors.primaryContainer to colors.onPrimaryContainer,
                            colors.secondaryContainer to colors.onSecondaryContainer,
                            colors.surfaceContainer to colors.onSurfaceVariant,
                        )
                        tags.forEachIndexed { index, tag ->
                            val (bg, fg) = tagColors.getOrElse(index) { tagColors.last() }
                            MochiSurface(
                                shape = RoundedCornerShape(8.dp),
                                color = bg.copy(alpha = 0.85f),
                                contentColor = fg,
                            ) {
                                MochiText(
                                    tag,
                                    style = text.footnote,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
            sulogEntryStatus(entry)?.let {
                MochiText(
                    it,
                    style = text.subhead,
                    color = colors.onSurfaceVariant,
                )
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
        MochiSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = colors.surfaceContainer.copy(alpha = 0.95f),
            contentColor = colors.onSurface,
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
