package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.ExcuseCardData
import com.example.ui.components.ExcuseResultCard
import com.example.ui.components.ReactiveMascotCanvas
import com.example.ui.theme.BollywoodPink
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.MasalaOrange
import com.example.viewmodel.BahanaUiState
import com.example.viewmodel.GenerationUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResultsScreen(
    uiState: BahanaUiState,
    favouriteIds: Set<String>,
    onBackToStudio: () -> Unit,
    onGenerateNewFive: () -> Unit,
    onTryLocalFallback: () -> Unit,
    onCopySingle: (ExcuseCardData) -> Unit,
    onCopyAll: (List<ExcuseCardData>) -> Unit,
    onToggleFavourite: (ExcuseCardData) -> Unit,
    onShareSingle: (ExcuseCardData) -> Unit,
    onOpenWebAppsSingle: (ExcuseCardData) -> Unit,
    onWatchYouTubeSkits: (String) -> Unit,
    onOpenInstagramTag: (String) -> Unit,
    onSearchGoogle: (String) -> Unit,
    onOpenCameraProof: () -> Unit,
    onRegenerateSingle: (ExcuseCardData) -> Unit,
    onOpenFavourites: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        onBackToStudio()
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        when (val state = uiState.generationState) {
            is GenerationUiState.Idle -> {
                EmptyResultsPlaceholder(
                    onGoToStudio = onBackToStudio,
                    modifier = Modifier.widthIn(max = 640.dp)
                )
            }

            is GenerationUiState.Loading -> {
                AnimatedLoadingStage(
                    message = state.funMessage,
                    uiState = uiState,
                    modifier = Modifier.widthIn(max = 640.dp)
                )
            }

            is GenerationUiState.Error -> {
                ErrorRecoveryView(
                    message = state.message,
                    onRetry = onGenerateNewFive,
                    onUseInstantMode = onTryLocalFallback,
                    onBackToStudio = onBackToStudio,
                    modifier = Modifier.widthIn(max = 640.dp)
                )
            }

            is GenerationUiState.Success -> {
                val situationTitle = state.cards.firstOrNull()?.situationTitle.orEmpty()
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item(key = "results_header") {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            IconButton(
                                onClick = onBackToStudio,
                                modifier = Modifier.testTag("results_back_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back to situation studio"
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (state.cards.firstOrNull()?.isHonestMode == true) {
                                        "5 Honest & Funny Lines 😇"
                                    } else {
                                        "5 Cinematic Bahane Ready! 😂"
                                    },
                                    style = MaterialTheme.typography.headlineSmall
                                )
                                Text(
                                    text = situationTitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2
                                )
                            }
                        }
                    }

                    if (state.isLocalFallback) {
                        item(key = "instant_mode_notice") {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Bolt,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Text(
                                        text = "Instant Desi Comedy Mode active — tap Generate 5 New Bahane anytime for a fresh twist!",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    item(key = "results_actions") {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = onGenerateNewFive,
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple),
                                modifier = Modifier.testTag("btn_generate_5_new")
                            ) {
                                Icon(Icons.Default.Casino, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("🎲 GENERATE 5 NEW BAHANE")
                            }
                            OutlinedButton(
                                onClick = onBackToStudio,
                                modifier = Modifier.testTag("btn_try_another_style")
                            ) {
                                Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("🔄 TRY ANOTHER STYLE")
                            }
                            OutlinedButton(
                                onClick = { onCopyAll(state.cards) },
                                modifier = Modifier.testTag("btn_copy_all")
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("📋 COPY ALL")
                            }
                            OutlinedButton(
                                onClick = onOpenFavourites,
                                modifier = Modifier.testTag("btn_my_favourites")
                            ) {
                                Icon(
                                    Icons.Default.Favorite,
                                    contentDescription = null,
                                    tint = BollywoodPink,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("❤️ MY FAVOURITES")
                            }
                            OutlinedButton(
                                onClick = onOpenCameraProof,
                                modifier = Modifier.testTag("btn_camera_proof")
                            ) {
                                Icon(
                                    Icons.Default.CameraAlt,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("📷 Proof Cam")
                            }
                            OutlinedButton(
                                onClick = { onOpenInstagramTag(situationTitle) },
                                modifier = Modifier.testTag("btn_instagram_open")
                            ) {
                                Text("📸 Instagram")
                            }
                            OutlinedButton(
                                onClick = { onWatchYouTubeSkits(situationTitle) },
                                modifier = Modifier.testTag("btn_youtube_skits")
                            ) {
                                Icon(
                                    Icons.Default.PlayCircleFilled,
                                    contentDescription = null,
                                    tint = Color(0xFFEF4444),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("🎬 YouTube")
                            }
                            OutlinedButton(
                                onClick = { onSearchGoogle(situationTitle) },
                                modifier = Modifier.testTag("btn_google_search")
                            ) {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = null,
                                    tint = Color(0xFF2563EB),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("🔍 Google")
                            }
                        }
                    }

                    itemsIndexed(
                        items = state.cards,
                        key = { _, card -> card.id }
                    ) { index, card ->
                        val isFav = favouriteIds.contains(card.id) || favouriteIds.contains("${card.title}::${card.excuseText}")
                        ExcuseResultCard(
                            index = index,
                            card = card,
                            isFavourite = isFav,
                            isRegenerating = uiState.regeneratingCardId == card.id,
                            onCopy = { onCopySingle(card) },
                            onToggleFavourite = { onToggleFavourite(card) },
                            onShare = { onShareSingle(card) },
                            onOpenWebApps = { onOpenWebAppsSingle(card) },
                            onRegenerateSingle = { onRegenerateSingle(card) },
                            modifier = Modifier.animateItem()
                        )
                    }

                    item(key = "results_bottom_spacer") {
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimatedLoadingStage(
    message: String,
    uiState: BahanaUiState,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "loading_spin")
    val rotation by infinite.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tilt"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(136.dp)
                .graphicsLayer { rotationZ = rotation }
                .clip(RoundedCornerShape(36.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            ElectricPurple.copy(alpha = 0.2f),
                            BollywoodPink.copy(alpha = 0.2f),
                            MasalaOrange.copy(alpha = 0.2f)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            ReactiveMascotCanvas(
                dramaLevel = uiState.dramaLevel,
                personality = uiState.personality,
                isHonestMode = uiState.isHonestMode,
                animate = false,
                modifier = Modifier.size(110.dp)
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        CircularProgressIndicator(color = ElectricPurple)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "5 fresh, punchy excuses taiyaar ho rahe hain...",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ErrorRecoveryView(
    message: String,
    onRetry: () -> Unit,
    onUseInstantMode: () -> Unit,
    onBackToStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Signal Aur Kismat Dono Hil Gaye! 😅",
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(10.dp))
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.errorContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.padding(14.dp)
            )
        }
        Spacer(modifier = Modifier.height(18.dp))
        Button(
            onClick = onRetry,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("retry_ai_btn")
        ) {
            Icon(Icons.Default.Refresh, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Try Again 🔄")
        }
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = onUseInstantMode,
            colors = ButtonDefaults.buttonColors(
                containerColor = MasalaOrange,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("use_local_engine_btn")
        ) {
            Icon(Icons.Default.Bolt, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Generate Instantly ⚡")
        }
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
            onClick = onBackToStudio,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back to Situation Studio")
        }
    }
}

@Composable
private fun EmptyResultsPlaceholder(
    onGoToStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Abhi Koi Bahana Generate Nahi Hua 🎬",
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Studio mein jaake apni situation chuno ya Random Bahana ghumao!",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onGoToStudio) {
            Text("Chalo Bahana Banate Hain 🚀")
        }
    }
}
