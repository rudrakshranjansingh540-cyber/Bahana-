package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ExcuseCardData
import com.example.model.PlatformType
import com.example.phone.PhoneAppConnector
import com.example.ui.theme.BollywoodPink
import com.example.ui.theme.MasalaOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebShareAndExploreSheet(
    card: ExcuseCardData,
    onOpenInAppPlatform: (PlatformType, String, String) -> Unit,
    onOpenCameraStudio: () -> Unit,
    onLogPlatformAction: (PlatformType, String, String) -> Unit,
    onShowStatus: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Explore & Post Online 🌐",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = card.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close sheet")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WebPlatformTile(
                    title = "Instagram",
                    subtitle = "Caption + Open IG",
                    icon = Icons.Default.CameraAlt,
                    gradient = listOf(Color(0xFF9333EA), BollywoodPink, MasalaOrange),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("connect_instagram"),
                    onClick = {
                        val caption = PhoneAppConnector.formatInstagramCaption(card)
                        PhoneAppConnector.copyToClipboard(context, "Instagram Caption", caption)
                        val url = PhoneAppConnector.buildInstagramUrl(card.situationTitle)
                        onDismiss()
                        onShowStatus("Instagram caption copied! Opening Instagram 📸")
                        onOpenInAppPlatform(PlatformType.INSTAGRAM, url, "Instagram: ${card.title}")
                    }
                )
                WebPlatformTile(
                    title = "YouTube",
                    subtitle = "Watch + Save YT History",
                    icon = Icons.Default.PlayCircleFilled,
                    gradient = listOf(Color(0xFFDC2626), MasalaOrange),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("connect_yt_watch"),
                    onClick = {
                        val url = PhoneAppConnector.buildYouTubeSearchUrl(card.situationTitle)
                        onDismiss()
                        onOpenInAppPlatform(PlatformType.YOUTUBE, url, "YouTube: ${card.situationTitle}")
                    }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WebPlatformTile(
                    title = "Google Search",
                    subtitle = "Browse + Google History",
                    icon = Icons.Default.Search,
                    gradient = listOf(Color(0xFF2563EB), Color(0xFF0EA5E9)),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("connect_google"),
                    onClick = {
                        val url = PhoneAppConnector.buildGoogleSearchUrl(card.situationTitle)
                        onDismiss()
                        onOpenInAppPlatform(PlatformType.GOOGLE, url, "Google: ${card.situationTitle}")
                    }
                )
                WebPlatformTile(
                    title = "WhatsApp",
                    subtitle = "Send + Save WA History",
                    icon = Icons.AutoMirrored.Filled.Chat,
                    gradient = listOf(Color(0xFF16A34A), Color(0xFF22C55E)),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("connect_whatsapp"),
                    onClick = {
                        PhoneAppConnector.sendViaWhatsApp(context, card, onShowStatus, onLogPlatformAction)
                        onDismiss()
                    }
                )
            }

            Surface(
                onClick = {
                    onDismiss()
                    onOpenCameraStudio()
                },
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF0F766E).copy(alpha = 0.14f),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("connect_camera_proof")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = null,
                        tint = Color(0xFF0F766E)
                    )
                    Spacer(modifier = Modifier.size(10.dp))
                    Text(
                        text = "Pair with Photo / Meme Studio 📸",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF0F766E)
                    )
                }
            }

            Surface(
                onClick = {
                    val caption = PhoneAppConnector.formatYouTubeShortsCaption(card)
                    PhoneAppConnector.copyToClipboard(context, "YouTube Shorts Caption", caption)
                    val url = PhoneAppConnector.buildYouTubeSearchUrl("${card.situationTitle} shorts")
                    onDismiss()
                    onShowStatus("YouTube Shorts caption copied! Opening YouTube 🎬")
                    onOpenInAppPlatform(PlatformType.YOUTUBE, url, "YouTube Shorts: ${card.title}")
                },
                shape = RoundedCornerShape(18.dp),
                color = BollywoodPink.copy(alpha = 0.14f),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("connect_yt_shorts")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.VideoCall,
                        contentDescription = null,
                        tint = BollywoodPink
                    )
                    Spacer(modifier = Modifier.size(10.dp))
                    Text(
                        text = "Copy YouTube Shorts Caption & Open YouTube 🎬",
                        style = MaterialTheme.typography.labelLarge,
                        color = BollywoodPink
                    )
                }
            }

            Surface(
                onClick = {
                    PhoneAppConnector.shareSystemChooser(context, card, onShowStatus)
                    onDismiss()
                },
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("connect_system_share")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.size(10.dp))
                    Text(
                        text = "Share Text Link Anywhere 🔗",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun WebPlatformTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    gradient: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        modifier = modifier.height(84.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.linearGradient(gradient))
                .padding(12.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.88f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
