package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ExcuseCardData
import com.example.phone.PhoneAppConnector
import com.example.ui.theme.BollywoodPink
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.MarigoldYellow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CameraProofStudioSheet(
    photoUri: String?,
    activeSituation: String,
    latestExcuse: ExcuseCardData?,
    onSnapCameraPhoto: () -> Unit,
    onPickGalleryPhoto: () -> Unit,
    onClearPhoto: () -> Unit,
    onShowStatus: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var decodedBitmap by remember(photoUri) { mutableStateOf<Bitmap?>(null) }
    var isDecoding by remember(photoUri) { mutableStateOf(false) }

    LaunchedEffect(photoUri) {
        if (photoUri.isNullOrBlank()) {
            decodedBitmap = null
            isDecoding = false
        } else {
            isDecoding = true
            decodedBitmap = withContext(Dispatchers.IO) {
                PhoneAppConnector.loadCrispBitmapFromUri(context, photoUri, 1080)
            }
            isDecoding = false
        }
    }

    val captionText = remember(latestExcuse, activeSituation) {
        if (latestExcuse != null) {
            PhoneAppConnector.formatInstagramCaption(latestExcuse)
        } else {
            "POV: $activeSituation 😂\n#BahanaBaazi #DesiComedy #ProofPic"
        }
    }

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
                        text = "Bahana Meme Photo Studio 📸",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "Photo upload ya snap karo, bahana lagao & Instagram/WhatsApp pe post karo!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close photo studio")
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(listOf(DeepPlum, ElectricPurple, BollywoodPink))
                    ),
                contentAlignment = Alignment.Center
            ) {
                when {
                    isDecoding -> CircularProgressIndicator(color = Color.White)
                    decodedBitmap != null -> {
                        Image(
                            bitmap = decodedBitmap!!.asImageBitmap(),
                            contentDescription = "Captured Bahana meme photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.62f))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = latestExcuse?.title?.let { "😂 $it: ${latestExcuse.excuseText}" }
                                    ?: "😂 Situation: $activeSituation",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    else -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = null,
                                tint = MarigoldYellow,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = "Meme ya proof photo click karo ya Gallery se upload karo!",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onSnapCameraPhoto,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("camera_snap_btn")
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Click Photo 📷", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onPickGalleryPhoto,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("camera_gallery_btn")
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Upload 🖼️", maxLines = 1)
                }
            }

            if (!photoUri.isNullOrBlank()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = {
                            PhoneAppConnector.sharePhotoWithText(
                                context = context,
                                photoUriString = photoUri,
                                captionText = captionText,
                                targetPackage = "com.instagram.android",
                                platformLabel = "Instagram",
                                onStatus = onShowStatus
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BollywoodPink),
                        modifier = Modifier.testTag("camera_share_instagram")
                    ) {
                        Text("Post to Instagram 📸")
                    }
                    Button(
                        onClick = {
                            PhoneAppConnector.sharePhotoWithText(
                                context = context,
                                photoUriString = photoUri,
                                captionText = captionText,
                                targetPackage = "com.whatsapp",
                                platformLabel = "WhatsApp",
                                onStatus = onShowStatus
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                        modifier = Modifier.testTag("camera_share_whatsapp")
                    ) {
                        Text("WhatsApp 💬")
                    }
                    OutlinedButton(
                        onClick = {
                            PhoneAppConnector.sharePhotoWithText(
                                context = context,
                                photoUriString = photoUri,
                                captionText = captionText,
                                targetPackage = null,
                                platformLabel = "Social",
                                onStatus = onShowStatus
                            )
                        }
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Share")
                    }
                    OutlinedButton(onClick = onClearPhoto) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Clear")
                    }
                }
            }
        }
    }
}
