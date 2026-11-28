package com.example.ui.components

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.model.BahanaLanguage
import com.example.model.ThemeMode
import com.example.ui.theme.BollywoodPink
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.MarigoldYellow
import com.example.ui.theme.MasalaOrange
import com.example.viewmodel.RandomRouletteState

enum class FooterInfoTopic(val title: String) {
    ABOUT("About BahanaBaazi"),
    PRIVACY("Privacy & Data"),
    FEEDBACK("Send Feedback"),
    CONTACT("Contact Team")
}

@Composable
fun RandomRouletteDialog(roulette: RandomRouletteState) {
    if (!roulette.isSpinning) return
    Dialog(onDismissRequest = {}) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(ElectricPurple, BollywoodPink, MasalaOrange)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Casino,
                        contentDescription = "Spinning random bahana",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }
                Text(
                    text = "Bahana Roulette Chal Raha Hai! 🎲",
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center
                )
                RouletteSlotRow("Situation", roulette.previewSituation.ifBlank { "Picking chaos..." })
                RouletteSlotRow(
                    "Drama",
                    "${roulette.previewDrama.badgeEmoji} ${roulette.previewDrama.label}"
                )
                RouletteSlotRow(
                    "Style",
                    "${roulette.previewPersonality.emoji} ${roulette.previewPersonality.label}"
                )
                RouletteSlotRow("Language", roulette.previewLanguage.label)
            }
        }
    }
}

@Composable
private fun RouletteSlotRow(label: String, value: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
    themeMode: ThemeMode,
    defaultLanguage: BahanaLanguage,
    onSelectTheme: (ThemeMode) -> Unit,
    onSelectLanguage: (BahanaLanguage) -> Unit,
    onClearHistory: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Website Preferences ⚙️",
                    style = MaterialTheme.typography.headlineSmall
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close settings")
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "App Theme",
                    style = MaterialTheme.typography.titleMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = themeMode == mode,
                            onClick = { onSelectTheme(mode) },
                            label = { Text(mode.label) },
                            modifier = Modifier.testTag("theme_chip_${mode.id}")
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Default Language",
                    style = MaterialTheme.typography.titleMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BahanaLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = defaultLanguage == lang,
                            onClick = { onSelectLanguage(lang) },
                            label = { Text(lang.shortLabel) },
                            modifier = Modifier.testTag("default_lang_chip_${lang.id}")
                        )
                    }
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Excuses History",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(
                    onClick = onClearHistory,
                    modifier = Modifier.testTag("settings_clear_history_btn")
                ) {
                    Text("Clear History")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FooterInfoBottomSheet(
    topic: FooterInfoTopic,
    onShowToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var feedbackText by remember { mutableStateOf("") }
    var feedbackSubmitted by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = topic.title,
                    style = MaterialTheme.typography.headlineSmall
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close info sheet")
                }
            }

            when (topic) {
                FooterInfoTopic.ABOUT -> {
                    Text(
                        text = "BahanaBaazi — \"Situation tumhari. Bahana cinematic.\" 😂",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Built for Indian students, hostel survivors, chai lovers, and anyone dodging Mummy-Papa interrogation or friends' group-chat drama. Choose your situation, pick a drama level, switch between 10 comedy personalities, or turn on Honest Mode when you want to tell the truth with style.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "Disclaimer: Made purely for fun, memes, and comedy. Serious real-life situations deserve honest, respectful conversations.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                FooterInfoTopic.PRIVACY -> {
                    Text(
                        text = "No Login. No Account Tracking.",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "• Your favourite excuses, recent history, captured proof photos, platform history, language choice, and sound settings stay privately on your device.\n• Only your selected situation and comedy style are used to craft custom excuses.\n• You can clear your recent or platform history anytime in Saved or Settings.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                FooterInfoTopic.FEEDBACK -> {
                    Text(
                        text = "Naya situation idea hai ya koi mast comedy punchline suggest karni hai?",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    OutlinedTextField(
                        value = feedbackText,
                        onValueChange = { feedbackText = it },
                        label = { Text("Apna feedback ya naya bahana idea likho...") },
                        minLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("feedback_input")
                    )
                    Button(
                        onClick = {
                            if (feedbackText.trim().length < 3) {
                                onShowToast("Thoda sa feedback toh likho dost! 😂")
                            } else {
                                feedbackSubmitted = true
                                val text = feedbackText.trim()
                                com.example.phone.PhoneAppConnector.copyToClipboard(
                                    context,
                                    "BahanaBaazi Feedback",
                                    text
                                )
                                val mailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse("mailto:hello@bahanabaazi.app")
                                    putExtra(Intent.EXTRA_SUBJECT, "BahanaBaazi App Feedback")
                                    putExtra(Intent.EXTRA_TEXT, text)
                                }
                                val opened = runCatching {
                                    context.startActivity(mailIntent)
                                    true
                                }.getOrDefault(false)
                                onShowToast(
                                    if (opened) "Shukriya! Email app khul gaya ❤️"
                                    else "Shukriya! Feedback save & copy ho gaya ❤️"
                                )
                                feedbackText = ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("submit_feedback_btn")
                    ) {
                        Text(if (feedbackSubmitted) "Submitted! Send Another" else "Send Feedback 🚀")
                    }
                }

                FooterInfoTopic.CONTACT -> {
                    Text(
                        text = "BahanaBaazi Comedy Studio 🎬",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Email: hello@bahanabaazi.app\nCreator Collab & Meme Submissions: Always open!\nTag us when you test an excuse on your friends (results not guaranteed with Desi Parents 😂).",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Button(
                        onClick = {
                            val mailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                data = Uri.parse("mailto:hello@bahanabaazi.app")
                                putExtra(Intent.EXTRA_SUBJECT, "Hello BahanaBaazi Team!")
                            }
                            runCatching { context.startActivity(mailIntent) }
                                .onFailure {
                                    com.example.phone.PhoneAppConnector.copyToClipboard(
                                        context,
                                        "BahanaBaazi Email",
                                        "hello@bahanabaazi.app"
                                    )
                                    onShowToast("Email app nahi mila — hello@bahanabaazi.app copy ho gaya ✉️")
                                }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("contact_email_btn")
                    ) {
                        Text("Email BahanaBaazi Team ✉️")
                    }
                    androidx.compose.material3.OutlinedButton(
                        onClick = {
                            com.example.phone.PhoneAppConnector.copyToClipboard(
                                context,
                                "BahanaBaazi Email",
                                "hello@bahanabaazi.app"
                            )
                            onShowToast("Email hello@bahanabaazi.app copy ho gaya 📋")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("contact_copy_email_btn")
                    ) {
                        Text("Copy Email Address 📋")
                    }
                    androidx.compose.material3.OutlinedButton(
                        onClick = {
                            com.example.phone.PhoneAppConnector.openYouTubeSearch(
                                context,
                                "Indian student comedy excuses",
                                onShowToast
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("contact_youtube_btn")
                    ) {
                        Text("Watch Comedy Inspiration on YouTube 🎬")
                    }
                }
            }
        }
    }
}
