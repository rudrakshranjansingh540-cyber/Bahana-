package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BahanaLanguage
import com.example.model.BahanaPersonality
import com.example.model.DramaLevel
import com.example.model.PlatformType
import com.example.model.PresetSituations
import com.example.model.SituationCategory
import com.example.model.SituationItem
import com.example.phone.PhoneAppConnector
import com.example.ui.components.FooterInfoTopic
import com.example.ui.components.ReactiveCharacterBanner
import com.example.ui.theme.BollywoodPink
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.DramaticAmber
import com.example.ui.theme.HonestTeal
import com.example.ui.theme.MahaCrimson
import com.example.ui.theme.MarigoldYellow
import com.example.ui.theme.MasalaOrange
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SafeMint
import com.example.viewmodel.BahanaUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeCreateScreen(
    uiState: BahanaUiState,
    onStartStudioClick: () -> Unit,
    onRandomModeClick: () -> Unit,
    onSelectCategory: (SituationCategory) -> Unit,
    onSelectSituation: (SituationItem) -> Unit,
    onSearchChange: (String) -> Unit,
    onCustomTextChange: (String) -> Unit,
    onActivateCustom: (Boolean) -> Unit,
    onSelectDrama: (DramaLevel) -> Unit,
    onSelectPersonality: (BahanaPersonality) -> Unit,
    onSelectLanguage: (BahanaLanguage) -> Unit,
    onToggleHonestMode: (Boolean) -> Unit,
    onGenerateClick: () -> Unit,
    onOpenPlatform: (PlatformType, String) -> Unit,
    onOpenCameraStudio: () -> Unit,
    onOpenWhatsAppQuick: (String) -> Unit,
    onOpenPlatformHistory: (PlatformType) -> Unit,
    onCopyWebsiteLink: () -> Unit,
    onShareAppClick: () -> Unit,
    onFooterTopicClick: (FooterInfoTopic) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    LaunchedEffect(uiState.scrollToStudioSignal) {
        if (uiState.scrollToStudioSignal > 0) {
            listState.animateScrollToItem(index = 1)
        }
    }

    val filteredSituations = remember(uiState.searchQuery, uiState.selectedCategory) {
        val q = uiState.searchQuery.trim().lowercase()
        if (q.isNotEmpty()) {
            PresetSituations.all.filter { item ->
                item.title.lowercase().contains(q) ||
                    item.vibeHint.lowercase().contains(q) ||
                    item.category.title.lowercase().contains(q) ||
                    item.keywords.any { it.contains(q) }
            }
        } else {
            PresetSituations.all.filter { it.category == uiState.selectedCategory }
        }
    }

    val activeSituationLabel = if (uiState.useCustomSituation && uiState.customSituationText.isNotBlank()) {
        uiState.customSituationText.trim()
    } else {
        uiState.selectedSituation.title
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. HERO SECTION
            item(key = "hero_banner") {
                HeroBannerCard(
                    onPrimaryClick = onStartStudioClick,
                    onRandomClick = onRandomModeClick
                )
            }

            // 2. SITUATION SEARCH & CATEGORIES
            item(key = "situation_selector") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = "1. Situation Chuno 🎭",
                        subtitle = "Student tension, desi parents ya friends ka drama?"
                    )

                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = { Text("Search situations... (e.g. exam, mummy, birthday)") },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = "Search situations")
                        },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("situation_search_input")
                    )

                    if (uiState.searchQuery.isBlank()) {
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(
                                items = SituationCategory.entries,
                                key = { it.id }
                            ) { cat ->
                                val isSelected = !uiState.useCustomSituation && uiState.selectedCategory == cat
                                CategoryIllustrationCard(
                                    category = cat,
                                    isSelected = isSelected,
                                    onClick = { onSelectCategory(cat) }
                                )
                            }
                        }
                    }

                    if (filteredSituations.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Koi matching preset nahi mila 🤔",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Neeche apni custom situation likh do — hum uske liye 5 solid bahane bana denge!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                TextButton(
                                    onClick = {
                                        onCustomTextChange(uiState.searchQuery)
                                        onActivateCustom(true)
                                    }
                                ) {
                                    Text("Use '${uiState.searchQuery}' as Custom Situation →")
                                }
                            }
                        }
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            filteredSituations.forEach { item ->
                                val selected = !uiState.useCustomSituation && uiState.selectedSituation.id == item.id
                                SituationChip(
                                    item = item,
                                    selected = selected,
                                    onClick = { onSelectSituation(item) }
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = if (uiState.useCustomSituation) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (uiState.useCustomSituation) 2.dp else 1.dp,
                                color = if (uiState.useCustomSituation) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outline
                                },
                                shape = RoundedCornerShape(22.dp)
                            )
                            .clickable { onActivateCustom(true) }
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.EditNote,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Custom Situation Mode ✍️",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                                if (uiState.useCustomSituation) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(MaterialTheme.colorScheme.primary)
                                            .padding(horizontal = 10.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = "ACTIVE",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = uiState.customSituationText,
                                onValueChange = onCustomTextChange,
                                placeholder = {
                                    Text("Apni situation khud likho... jaise: Mummy ne mera gaming history dekh liya 😂")
                                },
                                minLines = 2,
                                maxLines = 4,
                                isError = uiState.customInputError != null,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("custom_situation_input")
                            )
                            AnimatedVisibility(visible = uiState.customInputError != null) {
                                Text(
                                    text = uiState.customInputError.orEmpty(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            // 3. REACTIVE CHARACTER
            item(key = "reactive_character") {
                ReactiveCharacterBanner(
                    situationTitle = activeSituationLabel,
                    dramaLevel = uiState.dramaLevel,
                    personality = uiState.personality,
                    isHonestMode = uiState.isHonestMode
                )
            }

            // 4. DRAMA LEVEL SELECTOR
            item(key = "drama_selector") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "2. Drama Level Set Karo 🎬",
                        subtitle = "Har level mein comedy ka style aur plot twist badalta hai"
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DramaLevel.entries.forEach { level ->
                            val selected = uiState.dramaLevel == level
                            val accentColor = when (level) {
                                DramaLevel.SAFE -> SafeMint
                                DramaLevel.DRAMATIC -> DramaticAmber
                                DramaLevel.MAHA_DRAMA -> MahaCrimson
                            }
                            Surface(
                                onClick = { onSelectDrama(level) },
                                shape = RoundedCornerShape(18.dp),
                                color = if (selected) accentColor.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) accentColor else MaterialTheme.colorScheme.outline,
                                        shape = RoundedCornerShape(18.dp)
                                    )
                                    .testTag("drama_${level.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = level.badgeEmoji,
                                        style = MaterialTheme.typography.headlineSmall
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = level.label,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = level.tagline,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. BAHANA PERSONALITY SELECTOR
            item(key = "personality_selector") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "3. Bahana Personality 🎭",
                        subtitle = "Kis andaaz mein justification chahiye?"
                    )
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = BahanaPersonality.entries,
                            key = { it.id }
                        ) { persona ->
                            val selected = uiState.personality == persona
                            Surface(
                                onClick = { onSelectPersonality(persona) },
                                shape = RoundedCornerShape(18.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                modifier = Modifier
                                    .width(156.dp)
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outline
                                        },
                                        shape = RoundedCornerShape(18.dp)
                                    )
                                    .testTag("personality_${persona.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = persona.emoji,
                                        style = MaterialTheme.typography.headlineSmall
                                    )
                                    Text(
                                        text = persona.label,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = persona.shortDesc,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6. LANGUAGE & HONEST MODE
            item(key = "language_and_honest") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "4. Language & Vibe 🌐",
                        subtitle = "Hinglish default hai — bilkul natural desi style"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BahanaLanguage.entries.forEach { lang ->
                            val selected = uiState.language == lang
                            Surface(
                                onClick = { onSelectLanguage(lang) },
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .border(
                                        width = 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .testTag("language_${lang.id}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = lang.shortLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    Surface(
                        onClick = { onToggleHonestMode(!uiState.isHonestMode) },
                        shape = RoundedCornerShape(20.dp),
                        color = if (uiState.isHonestMode) {
                            HonestTeal.copy(alpha = 0.14f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (uiState.isHonestMode) 2.dp else 1.dp,
                                color = if (uiState.isHonestMode) HonestTeal else MaterialTheme.colorScheme.outline,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .testTag("honest_mode_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Bahana nahi, sach bolne ka funny tareeka 😇",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (uiState.isHonestMode) HonestTeal else MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Honest Mode: Truthful & respectful confessions with killer desi humour",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Switch(
                                checked = uiState.isHonestMode,
                                onCheckedChange = onToggleHonestMode,
                                colors = SwitchDefaults.colors(checkedTrackColor = HonestTeal),
                                modifier = Modifier.testTag("honest_mode_switch")
                            )
                        }
                    }
                }
            }

            // 7. SUMMARY + GENERATE BUTTON
            item(key = "generate_cta") {
                val ctaBrush = remember(uiState.isHonestMode) {
                    if (uiState.isHonestMode) {
                        Brush.horizontalGradient(listOf(HonestTeal, SafeMint))
                    } else {
                        Brush.horizontalGradient(listOf(RoyalViolet, BollywoodPink, MasalaOrange))
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Locked In: ${uiState.dramaLevel.badgeEmoji} ${uiState.dramaLevel.label} • ${uiState.personality.emoji} ${uiState.personality.label} • ${uiState.language.shortLabel}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(ctaBrush)
                    ) {
                        Button(
                            onClick = onGenerateClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(vertical = 18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("generate_bahane_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (uiState.isHonestMode) {
                                    "GENERATE 5 HONEST LINES 😇"
                                } else {
                                    "GENERATE 5 BAHANE 🚀"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            // 8. CONNECTED WEB PLATFORMS & PUBLIC LINK
            item(key = "web_platforms_hub") {
                WebConnectedPlatformsHub(
                    activeSituation = activeSituationLabel,
                    hasPhoto = !uiState.capturedPhotoUri.isNullOrBlank(),
                    onOpenPlatform = onOpenPlatform,
                    onOpenCameraStudio = onOpenCameraStudio,
                    onOpenWhatsAppQuick = { onOpenWhatsAppQuick(activeSituationLabel) },
                    onOpenPlatformHistory = onOpenPlatformHistory,
                    onCopyWebsiteLink = onCopyWebsiteLink,
                    onShareAppClick = onShareAppClick
                )
            }

            // 9. FOOTER
            item(key = "footer") {
                BahanaFooter(onFooterTopicClick = onFooterTopicClick)
            }
        }
    }
}

@Composable
private fun WebConnectedPlatformsHub(
    activeSituation: String,
    hasPhoto: Boolean,
    onOpenPlatform: (PlatformType, String) -> Unit,
    onOpenCameraStudio: () -> Unit,
    onOpenWhatsAppQuick: () -> Unit,
    onOpenPlatformHistory: (PlatformType) -> Unit,
    onCopyWebsiteLink: () -> Unit,
    onShareAppClick: () -> Unit
) {
    var quickQuery by remember { mutableStateOf("") }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(24.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Explore & Connect Online 🌐",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Instagram, YouTube, Google & Photo Meme Studio — har platform ki apni saved history",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(
                    onClick = { onOpenPlatformHistory(PlatformType.INSTAGRAM) },
                    modifier = Modifier.testTag("home_platform_history_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("History")
                }
            }

            OutlinedTextField(
                value = quickQuery,
                onValueChange = { quickQuery = it },
                placeholder = { Text("Search Google, YouTube or Instagram...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("platform_quick_query")
            )

            val resolvedQuery = quickQuery.trim().ifBlank { activeSituation }

            // Row 1: Instagram, YouTube, Google
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WebPlatformHubButton(
                    label = "Instagram",
                    icon = Icons.Default.CameraAlt,
                    accent = BollywoodPink,
                    onClick = { onOpenPlatform(PlatformType.INSTAGRAM, resolvedQuery) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_instagram_btn")
                )
                WebPlatformHubButton(
                    label = "YouTube",
                    icon = Icons.Default.PlayCircleFilled,
                    accent = Color(0xFFDC2626),
                    onClick = { onOpenPlatform(PlatformType.YOUTUBE, resolvedQuery) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_youtube_btn")
                )
                WebPlatformHubButton(
                    label = "Google",
                    icon = Icons.Default.Search,
                    accent = Color(0xFF2563EB),
                    onClick = { onOpenPlatform(PlatformType.GOOGLE, resolvedQuery) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_google_btn")
                )
            }

            // Row 2: Photo Meme Studio, WhatsApp, Share Site
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WebPlatformHubButton(
                    label = if (hasPhoto) "Photo Ready ✓" else "Photo Meme",
                    icon = Icons.Default.CameraAlt,
                    accent = Color(0xFF0D9488),
                    onClick = onOpenCameraStudio,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_camera_btn")
                )
                WebPlatformHubButton(
                    label = "WhatsApp",
                    icon = Icons.AutoMirrored.Filled.Chat,
                    accent = Color(0xFF16A34A),
                    onClick = onOpenWhatsAppQuick,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_whatsapp_btn")
                )
                WebPlatformHubButton(
                    label = "Share Link",
                    icon = Icons.Default.Share,
                    accent = Color(0xFFE11D48),
                    onClick = onShareAppClick,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_share_app_btn")
                )
            }

            // Public Website URL Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(16.dp)
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Public,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "BahanaBaazi Online URL",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = PhoneAppConnector.PUBLIC_APP_URL,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    TextButton(
                        onClick = onCopyWebsiteLink,
                        modifier = Modifier.testTag("copy_public_url_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy website URL",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Copy")
                    }
                }
            }
        }
    }
}

@Composable
private fun WebPlatformHubButton(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = accent.copy(alpha = 0.11f),
        modifier = modifier
            .height(62.dp)
            .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HeroBannerCard(
    onPrimaryClick: () -> Unit,
    onRandomClick: () -> Unit
) {
    val heroBrush = remember {
        Brush.linearGradient(
            colors = listOf(DeepPlum, RoyalViolet, BollywoodPink, MasalaOrange)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(heroBrush)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.18f))
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "Situation tumhari. Bahana cinematic.",
                        style = MaterialTheme.typography.labelMedium,
                        color = MarigoldYellow
                    )
                }
                Text(text = "😂🎬🔥")
            }

            Image(
                painter = painterResource(id = R.drawable.img_hero_banner),
                contentDescription = "BahanaBaazi 3D cartoon illustration of panicked Indian student",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp)
                    .clip(RoundedCornerShape(20.dp))
            )

            Text(
                text = "Phas Gaye? Bahana Ready Hai! 😂",
                style = MaterialTheme.typography.displaySmall,
                color = Color.White
            )

            Text(
                text = "Test kharab ho, late ho gaye, ya explanation dene ka mood nahi? Apni situation batao, hum uska cinematic version banayenge!",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.92f)
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onPrimaryClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MarigoldYellow,
                        contentColor = DeepPlum
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("hero_start_button")
                ) {
                    Text(
                        text = "CHALO BAHANA BANATE HAIN",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                OutlinedButton(
                    onClick = onRandomClick,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, Color.White.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("hero_random_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Casino,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Random Bahana 🎲",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryIllustrationCard(
    category: SituationCategory,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .width(184.dp)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(22.dp)
            )
            .testTag("category_${category.id}")
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Image(
                painter = painterResource(id = category.illustrationRes),
                contentDescription = "${category.title} 3D illustration",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
            Text(
                text = "${category.emoji} ${category.title}",
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1
            )
            Text(
                text = category.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun SituationChip(
    item: SituationItem,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .border(
                width = 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(16.dp)
            )
            .testTag("situation_${item.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(text = item.emoji)
            Text(
                text = item.title,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun SectionHeader(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BahanaFooter(onFooterTopicClick: (FooterInfoTopic) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "BahanaBaazi",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Indian situations. Unlimited drama. 😂",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Made for fun, memes and comedy. Serious situations deserve honest conversations.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            FooterInfoTopic.entries.forEach { topic ->
                TextButton(
                    onClick = { onFooterTopicClick(topic) },
                    modifier = Modifier.testTag("footer_${topic.name.lowercase()}")
                ) {
                    Text(
                        text = when (topic) {
                            FooterInfoTopic.ABOUT -> "About"
                            FooterInfoTopic.PRIVACY -> "Privacy"
                            FooterInfoTopic.FEEDBACK -> "Feedback"
                            FooterInfoTopic.CONTACT -> "Contact"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
