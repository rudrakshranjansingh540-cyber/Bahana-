package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ExcuseCardData
import com.example.model.PlatformHistoryEntry
import com.example.model.PlatformType
import com.example.ui.components.ExcuseResultCard
import com.example.ui.theme.BollywoodPink
import com.example.viewmodel.SavedSubTab
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SavedHistoryScreen(
    activeSubTab: SavedSubTab,
    selectedPlatformFilter: PlatformType,
    favourites: List<ExcuseCardData>,
    history: List<ExcuseCardData>,
    platformHistory: List<PlatformHistoryEntry>,
    favouriteKeys: Set<String>,
    onSelectSubTab: (SavedSubTab) -> Unit,
    onSelectPlatformFilter: (PlatformType) -> Unit,
    onCopy: (ExcuseCardData) -> Unit,
    onToggleFavourite: (ExcuseCardData) -> Unit,
    onShare: (ExcuseCardData) -> Unit,
    onOpenWebApps: (ExcuseCardData) -> Unit,
    onOpenPlatformEntry: (PlatformHistoryEntry) -> Unit,
    onCopyPlatformEntry: (PlatformHistoryEntry) -> Unit,
    onDeletePlatformEntry: (String) -> Unit,
    onClearPlatformHistory: (PlatformType) -> Unit,
    onClearHistory: () -> Unit,
    onBackToStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        onBackToStudio()
    }

    var showClearConfirm by remember { mutableStateOf(false) }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = {
                Text(
                    if (activeSubTab == SavedSubTab.PLATFORMS) {
                        "Clear ${selectedPlatformFilter.displayName} History?"
                    } else {
                        "Saari History Saaf Karein?"
                    }
                )
            },
            text = {
                Text(
                    if (activeSubTab == SavedSubTab.PLATFORMS) {
                        "Sirf ${selectedPlatformFilter.displayName} ki saved history delete hogi. Baaki platforms aur Favourites safe rahenge!"
                    } else {
                        "Recently generated bahane delete ho jayenge. Tumhari Favourites safe rahengi!"
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (activeSubTab == SavedSubTab.PLATFORMS) {
                            onClearPlatformHistory(selectedPlatformFilter)
                        } else {
                            onClearHistory()
                        }
                        showClearConfirm = false
                    }
                ) {
                    Text("Clear")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    val filteredPlatformEntries = remember(platformHistory, selectedPlatformFilter) {
        platformHistory.filter { it.platform == selectedPlatformFilter }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Bahana Vault 🔐",
                    style = MaterialTheme.typography.headlineMedium
                )
                val canClear = (activeSubTab == SavedSubTab.HISTORY && history.isNotEmpty()) ||
                    (activeSubTab == SavedSubTab.PLATFORMS && filteredPlatformEntries.isNotEmpty())
                if (canClear) {
                    TextButton(
                        onClick = { showClearConfirm = true },
                        modifier = Modifier.testTag("clear_history_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = "Clear history",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            if (activeSubTab == SavedSubTab.PLATFORMS) {
                                "Clear ${selectedPlatformFilter.displayName}"
                            } else {
                                "Clear History"
                            }
                        )
                    }
                }
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = activeSubTab == SavedSubTab.FAVOURITES,
                    onClick = { onSelectSubTab(SavedSubTab.FAVOURITES) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                    icon = {
                        Icon(
                            Icons.Default.Favorite,
                            contentDescription = null,
                            tint = BollywoodPink,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier.testTag("tab_favourites")
                ) {
                    Text("Favs (${favourites.size})", maxLines = 1)
                }
                SegmentedButton(
                    selected = activeSubTab == SavedSubTab.HISTORY,
                    onClick = { onSelectSubTab(SavedSubTab.HISTORY) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
                    icon = {
                        Icon(
                            Icons.Default.History,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier.testTag("tab_history")
                ) {
                    Text("Bahane (${history.size})", maxLines = 1)
                }
                SegmentedButton(
                    selected = activeSubTab == SavedSubTab.PLATFORMS,
                    onClick = { onSelectSubTab(SavedSubTab.PLATFORMS) },
                    shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
                    icon = {
                        Icon(
                            Icons.Default.Devices,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier.testTag("tab_platforms")
                ) {
                    Text("Platforms (${platformHistory.size})", maxLines = 1)
                }
            }

            if (activeSubTab == SavedSubTab.PLATFORMS) {
                androidx.compose.foundation.lazy.LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = PlatformType.entries,
                        key = { it.id }
                    ) { platform ->
                        val count = platformHistory.count { it.platform == platform }
                        FilterChip(
                            selected = selectedPlatformFilter == platform,
                            onClick = { onSelectPlatformFilter(platform) },
                            label = { Text("${platform.emoji} ${platform.displayName} ($count)") },
                            modifier = Modifier.testTag("platform_filter_${platform.id}")
                        )
                    }
                }

                if (filteredPlatformEntries.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "${selectedPlatformFilter.emoji} ${selectedPlatformFilter.displayName} History Khaali Hai",
                                style = MaterialTheme.typography.titleLarge,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Jab aap ${selectedPlatformFilter.displayName} ko app ke andar connect karke use karoge, uski saari activity sirf yahin save hogi!",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (selectedPlatformFilter.homeUrl.isNotEmpty()) {
                                Button(
                                    onClick = {
                                        onOpenPlatformEntry(
                                            PlatformHistoryEntry(
                                                id = "home",
                                                platform = selectedPlatformFilter,
                                                title = selectedPlatformFilter.displayName,
                                                detail = selectedPlatformFilter.homeUrl
                                            )
                                        )
                                    }
                                ) {
                                    Text("Open ${selectedPlatformFilter.displayName} Now ${selectedPlatformFilter.emoji}")
                                }
                            } else {
                                Button(onClick = onBackToStudio) {
                                    Text("Studio Wapas Chalo 🚀")
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = filteredPlatformEntries,
                            key = { it.id }
                        ) { entry ->
                            PlatformHistoryCard(
                                entry = entry,
                                onOpen = { onOpenPlatformEntry(entry) },
                                onCopy = { onCopyPlatformEntry(entry) },
                                onDelete = { onDeletePlatformEntry(entry.id) }
                            )
                        }
                        item { Spacer(modifier = Modifier.height(18.dp)) }
                    }
                }
            } else {
                val displayedList = if (activeSubTab == SavedSubTab.FAVOURITES) favourites else history

                if (displayedList.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (activeSubTab == SavedSubTab.FAVOURITES) {
                                    Icons.Default.Favorite
                                } else {
                                    Icons.Default.History
                                },
                                contentDescription = null,
                                tint = if (activeSubTab == SavedSubTab.FAVOURITES) {
                                    BollywoodPink
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = if (activeSubTab == SavedSubTab.FAVOURITES) {
                                    "Abhi koi Favourite Bahana nahi hai ❤️"
                                } else {
                                    "Recent History khaali hai 🕒"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = if (activeSubTab == SavedSubTab.FAVOURITES) {
                                    "Kisi bhi excuse card pe heart icon dabao aur apna emergency arsenal save karo!"
                                } else {
                                    "Jab bhi aap naye bahane generate karoge, woh yahan automatically save ho jayenge."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(onClick = onBackToStudio) {
                                Text("Bahana Banane Chalo 🚀")
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(
                            items = displayedList,
                            key = { idx, item -> "${activeSubTab.name}_${item.id}_$idx" }
                        ) { index, card ->
                            val isFav = favouriteKeys.contains(card.id) ||
                                favouriteKeys.contains("${card.title}::${card.excuseText}")
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Situation: ${card.situationTitle}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(start = 6.dp)
                                )
                                ExcuseResultCard(
                                    index = index,
                                    card = card,
                                    isFavourite = isFav,
                                    isRegenerating = false,
                                    onCopy = { onCopy(card) },
                                    onToggleFavourite = { onToggleFavourite(card) },
                                    onShare = { onShare(card) },
                                    onOpenWebApps = { onOpenWebApps(card) },
                                    onRegenerateSingle = null
                                )
                            }
                        }
                        item { Spacer(modifier = Modifier.height(18.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlatformHistoryCard(
    entry: PlatformHistoryEntry,
    onOpen: () -> Unit,
    onCopy: () -> Unit,
    onDelete: () -> Unit
) {
    val timeText = remember(entry.timestampMs) {
        SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(entry.timestampMs))
    }

    Surface(
        onClick = onOpen,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = entry.platform.emoji,
                style = MaterialTheme.typography.headlineSmall
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = entry.detail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${entry.platform.displayName} • $timeText",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onOpen) {
                Icon(
                    imageVector = Icons.Default.OpenInBrowser,
                    contentDescription = "Open ${entry.platform.displayName} item",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onCopy) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "Copy item",
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Delete history item",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
