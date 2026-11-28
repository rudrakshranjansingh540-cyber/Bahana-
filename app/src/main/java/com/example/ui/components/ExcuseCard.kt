package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.DramaLevel
import com.example.model.ExcuseCardData
import com.example.ui.theme.BollywoodPink
import com.example.ui.theme.DramaticAmberBg
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.HonestTeal
import com.example.ui.theme.HonestTealBg
import com.example.ui.theme.MahaCrimson
import com.example.ui.theme.MahaCrimsonBg
import com.example.ui.theme.MarigoldYellow
import com.example.ui.theme.MasalaOrange
import com.example.ui.theme.SafeMint
import com.example.ui.theme.SafeMintBg

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExcuseResultCard(
    index: Int,
    card: ExcuseCardData,
    isFavourite: Boolean,
    isRegenerating: Boolean,
    onCopy: () -> Unit,
    onToggleFavourite: () -> Unit,
    onShare: () -> Unit,
    onOpenWebApps: () -> Unit,
    onRegenerateSingle: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val heartScale by animateFloatAsState(
        targetValue = if (isFavourite) 1.15f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "heart_scale"
    )

    val topStripBrush = remember(card.isHonestMode, card.dramaLevel) {
        if (card.isHonestMode) {
            Brush.horizontalGradient(listOf(HonestTeal, SafeMint))
        } else {
            when (card.dramaLevel) {
                DramaLevel.SAFE -> Brush.horizontalGradient(listOf(SafeMint, ElectricPurple))
                DramaLevel.DRAMATIC -> Brush.horizontalGradient(listOf(MasalaOrange, MarigoldYellow))
                DramaLevel.MAHA_DRAMA -> Brush.horizontalGradient(listOf(MahaCrimson, BollywoodPink, ElectricPurple))
            }
        }
    }

    val badgeBrush = remember {
        Brush.linearGradient(listOf(ElectricPurple, BollywoodPink))
    }

    val outlineColor = MaterialTheme.colorScheme.outline
    val borderColor = if (isFavourite) BollywoodPink.copy(alpha = 0.7f) else outlineColor

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = if (isFavourite) 1.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(22.dp)
            )
            .testTag("excuse_card_$index"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(topStripBrush)
            )
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(badgeBrush),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "#${index + 1}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = card.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = card.excuseText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val (dramaBg, dramaFg) = when (card.dramaLevel) {
                        DramaLevel.SAFE -> SafeMintBg to Color(0xFF065F46)
                        DramaLevel.DRAMATIC -> DramaticAmberBg to Color(0xFF9A3412)
                        DramaLevel.MAHA_DRAMA -> MahaCrimsonBg to Color(0xFF991B1B)
                    }
                    BadgeChip(
                        text = "${card.dramaLevel.badgeEmoji} ${card.dramaLevel.label}",
                        containerColor = dramaBg,
                        contentColor = dramaFg
                    )
                    BadgeChip(
                        text = "${card.personality.emoji} ${card.personality.label}",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    if (card.isHonestMode) {
                        BadgeChip(
                            text = "😇 Honest Mode",
                            containerColor = HonestTealBg,
                            contentColor = Color(0xFF115E59)
                        )
                    } else {
                        BadgeChip(
                            text = "✨ ${card.comedyMechanism}",
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onCopy,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("copy_excuse_$index")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy excuse",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(
                            onClick = onToggleFavourite,
                            modifier = Modifier
                                .size(48.dp)
                                .graphicsLayer {
                                    scaleX = heartScale
                                    scaleY = heartScale
                                }
                                .testTag("fav_excuse_$index")
                        ) {
                            Icon(
                                imageVector = if (isFavourite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = if (isFavourite) "Remove from favourites" else "Save to favourites",
                                tint = if (isFavourite) BollywoodPink else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = onShare,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("share_excuse_$index")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share excuse",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Surface(
                            onClick = onOpenWebApps,
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.testTag("connect_apps_$index")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Language,
                                    contentDescription = "Open in Instagram, YouTube, Google or Share",
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "Post / Web",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }

                    if (onRegenerateSingle != null) {
                        Surface(
                            onClick = onRegenerateSingle,
                            enabled = !isRegenerating,
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.testTag("regen_single_$index")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (isRegenerating) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Regenerate this excuse",
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Text(
                                    text = if (isRegenerating) "Spinning..." else "New Twist",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BadgeChip(
    text: String,
    containerColor: Color,
    contentColor: Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = contentColor
        )
    }
}
