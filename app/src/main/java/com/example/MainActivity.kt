package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.firebase.configureAppCheck
import com.example.model.BahanaLanguage
import com.example.model.BahanaPersonality
import com.example.model.DramaLevel
import com.example.model.ExcuseCardData
import com.example.model.PlatformType
import com.example.model.ThemeMode
import com.example.phone.PhoneAppConnector
import com.example.ui.components.CameraProofStudioSheet
import com.example.ui.components.FooterInfoBottomSheet
import com.example.ui.components.FooterInfoTopic
import com.example.ui.components.RandomRouletteDialog
import com.example.ui.components.SettingsBottomSheet
import com.example.ui.components.WebShareAndExploreSheet
import com.example.ui.screens.HomeCreateScreen
import com.example.ui.screens.PlatformBrowserScreen
import com.example.ui.screens.ResultsScreen
import com.example.ui.screens.SavedHistoryScreen
import com.example.ui.theme.BahanaBaaziTheme
import com.example.ui.theme.BollywoodPink
import com.example.ui.theme.MasalaOrange
import com.example.ui.theme.RoyalViolet
import com.example.viewmodel.AppScreen
import com.example.viewmodel.BahanaViewModel
import com.example.viewmodel.GenerationUiState
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before UI or ViewModels
        configureAppCheck(this, intent)

        // STEP 2: Enable Edge-to-Edge and render Compose UI
        enableEdgeToEdge()
        setContent {
            BahanaBaaziApp()
        }
    }
}

@Composable
fun BahanaBaaziApp(viewModel: BahanaViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val userPrefs by viewModel.userPrefs.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showSettingsSheet by remember { mutableStateOf(false) }
    var activeFooterTopic by remember { mutableStateOf<FooterInfoTopic?>(null) }
    var connectSheetCard by remember { mutableStateOf<ExcuseCardData?>(null) }
    var pendingCameraUriString by remember { mutableStateOf<String?>(null) }

    fun showToastMessage(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val captured = pendingCameraUriString
        pendingCameraUriString = null
        if (success && !captured.isNullOrBlank()) {
            viewModel.onPhotoCaptured(captured, "Camera Snap 📷")
            showToastMessage("Photo click ho gayi! Photo Meme Studio ready 📸")
        } else {
            showToastMessage("Photo capture cancelled — Gallery se bhi pick kar sakte ho!")
        }
    }

    val pickGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { pickedUri: Uri? ->
        if (pickedUri != null) {
            val cachedUri = PhoneAppConnector.copyPickedImageToCache(context, pickedUri) ?: pickedUri.toString()
            viewModel.onPhotoCaptured(cachedUri, "Gallery Proof 🖼️")
            showToastMessage("Gallery photo ready for your bahana! 🖼️")
        }
    }

    fun launchSystemCamera() {
        runCatching {
            val (uri, uriStr) = PhoneAppConnector.createCameraPhotoUri(context)
            pendingCameraUriString = uriStr
            takePictureLauncher.launch(uri)
        }.onFailure {
            pendingCameraUriString = null
            showToastMessage("Camera unavailable — Gallery Photo Picker open kar rahe hain 📷")
            pickGalleryLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchSystemCamera()
        } else {
            showToastMessage("Camera permission denied — Gallery picker se photo choose kar sakte ho!")
        }
    }

    fun requestCameraAndSnap() {
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            launchSystemCamera()
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun openGalleryPicker() {
        pickGalleryLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    val darkTheme = when (userPrefs.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    val favouriteKeys = remember(userPrefs.favourites) {
        buildSet {
            userPrefs.favourites.forEach { card ->
                add(card.id)
                add("${card.title}::${card.excuseText}")
            }
        }
    }

    val activeSituationLabel = if (uiState.useCustomSituation && uiState.customSituationText.isNotBlank()) {
        uiState.customSituationText.trim()
    } else {
        uiState.selectedSituation.title
    }

    val latestExcuse = (uiState.generationState as? GenerationUiState.Success)?.cards?.firstOrNull()
        ?: userPrefs.recentHistory.firstOrNull()

    fun copyTextToClipboard(text: String, toastMessage: String = "Bahana clipboard mein pahunch gaya 😂") {
        val copied = PhoneAppConnector.copyToClipboard(context, "BahanaBaazi", text)
        if (copied) {
            showToastMessage(toastMessage)
        } else {
            Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show()
        }
    }

    fun shareExcuseCard(card: ExcuseCardData) {
        PhoneAppConnector.shareSystemChooser(context, card, ::showToastMessage)
    }

    fun openPlatformQueryInApp(platform: PlatformType, queryOrUrl: String) {
        val url = when (platform) {
            PlatformType.GOOGLE -> PhoneAppConnector.buildGoogleSearchUrl(queryOrUrl)
            PlatformType.YOUTUBE -> PhoneAppConnector.buildYouTubeSearchUrl(queryOrUrl)
            PlatformType.INSTAGRAM -> PhoneAppConnector.buildInstagramUrl(queryOrUrl)
            else -> queryOrUrl
        }
        val title = "${platform.displayName}: ${queryOrUrl.ifBlank { "Home" }}"
        viewModel.openPlatformBrowser(platform, url, title)
    }

    fun buildQuickCard(situation: String): ExcuseCardData {
        return latestExcuse ?: ExcuseCardData(
            id = "quick-${System.currentTimeMillis()}",
            title = "Bahana Ready Hai 😂",
            excuseText = "Situation: $situation — abhi cinematic justification ready hai!",
            comedyMechanism = "Quick Share",
            situationTitle = situation,
            dramaLevel = uiState.dramaLevel,
            personality = uiState.personality,
            language = uiState.language,
            isHonestMode = uiState.isHonestMode,
            isAiGenerated = false
        )
    }

    BahanaBaaziTheme(darkTheme = darkTheme) {
        RandomRouletteDialog(roulette = uiState.rouletteState)

        if (showSettingsSheet) {
            SettingsBottomSheet(
                themeMode = userPrefs.themeMode,
                defaultLanguage = userPrefs.defaultLanguage,
                onSelectTheme = viewModel::setThemeMode,
                onSelectLanguage = viewModel::selectLanguage,
                onClearHistory = {
                    viewModel.clearHistory()
                    showToastMessage("Recent history saaf ho gayi!")
                },
                onDismiss = { showSettingsSheet = false }
            )
        }

        activeFooterTopic?.let { topic ->
            FooterInfoBottomSheet(
                topic = topic,
                onShowToast = ::showToastMessage,
                onDismiss = { activeFooterTopic = null }
            )
        }

        connectSheetCard?.let { card ->
            WebShareAndExploreSheet(
                card = card,
                onOpenInAppPlatform = { platform, url, title ->
                    viewModel.openPlatformBrowser(platform, url, title)
                },
                onOpenCameraStudio = {
                    viewModel.openPhotoStudio()
                },
                onLogPlatformAction = { platform, title, detail ->
                    viewModel.recordPlatformHistory(platform, title, detail)
                },
                onShowStatus = ::showToastMessage,
                onDismiss = { connectSheetCard = null }
            )
        }

        if (uiState.showPhotoStudio) {
            CameraProofStudioSheet(
                photoUri = uiState.capturedPhotoUri,
                activeSituation = activeSituationLabel,
                latestExcuse = latestExcuse,
                onSnapCameraPhoto = ::requestCameraAndSnap,
                onPickGalleryPhoto = ::openGalleryPicker,
                onClearPhoto = viewModel::clearCapturedPhoto,
                onShowStatus = ::showToastMessage,
                onDismiss = viewModel::closePhotoStudio
            )
        }

        val resultsBadgeCount = (uiState.generationState as? GenerationUiState.Success)?.cards?.size ?: 0
        val savedCount = userPrefs.favourites.size
        val browserSession = uiState.activeBrowserSession

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                if (browserSession == null) {
                    WebsiteTopNavBar(
                        activeScreen = uiState.activeScreen,
                        resultsCount = resultsBadgeCount,
                        savedCount = savedCount,
                        onNavigate = viewModel::navigateTo,
                        onOpenRandom = viewModel::launchRandomMode,
                        onOpenInstagram = {
                            openPlatformQueryInApp(PlatformType.INSTAGRAM, activeSituationLabel)
                        },
                        onOpenYouTube = {
                            openPlatformQueryInApp(PlatformType.YOUTUBE, activeSituationLabel)
                        },
                        onOpenGoogle = {
                            openPlatformQueryInApp(PlatformType.GOOGLE, activeSituationLabel)
                        },
                        onOpenPhotoStudio = { viewModel.openPhotoStudio() },
                        onOpenSettings = { showSettingsSheet = true }
                    )
                }
            }
        ) { innerPadding ->
            if (browserSession != null) {
                PlatformBrowserScreen(
                    session = browserSession,
                    onRecordVisit = viewModel::recordPlatformHistory,
                    onSwitchPlatform = viewModel::switchBrowserPlatform,
                    onOpenPlatformHistory = { platform ->
                        viewModel.openPlatformHistory(platform)
                    },
                    onCloseToApp = viewModel::closePlatformBrowser,
                    onShowStatus = ::showToastMessage,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (uiState.activeScreen) {
                        AppScreen.CREATE -> {
                            HomeCreateScreen(
                                uiState = uiState,
                                onStartStudioClick = viewModel::triggerScrollToStudio,
                                onRandomModeClick = viewModel::launchRandomMode,
                                onSelectCategory = viewModel::selectCategory,
                                onSelectSituation = viewModel::selectSituation,
                                onSearchChange = viewModel::updateSearchQuery,
                                onCustomTextChange = viewModel::updateCustomSituationText,
                                onActivateCustom = viewModel::activateCustomMode,
                                onSelectDrama = viewModel::selectDramaLevel,
                                onSelectPersonality = viewModel::selectPersonality,
                                onSelectLanguage = viewModel::selectLanguage,
                                onToggleHonestMode = viewModel::toggleHonestMode,
                                onGenerateClick = { viewModel.generateExcuses(forceLocalFallback = false) },
                                onOpenPlatform = ::openPlatformQueryInApp,
                                onOpenCameraStudio = { viewModel.openPhotoStudio() },
                                onOpenWhatsAppQuick = { situation ->
                                    PhoneAppConnector.sendViaWhatsApp(
                                        context = context,
                                        card = buildQuickCard(situation),
                                        onStatus = ::showToastMessage,
                                        onLogged = viewModel::recordPlatformHistory
                                    )
                                },
                                onOpenPlatformHistory = { platform ->
                                    viewModel.openPlatformHistory(platform)
                                },
                                onCopyWebsiteLink = {
                                    copyTextToClipboard(
                                        PhoneAppConnector.PUBLIC_APP_URL,
                                        "BahanaBaazi live link copied! Share anywhere 🌐"
                                    )
                                },
                                onShareAppClick = {
                                    PhoneAppConnector.shareAppInvite(context, ::showToastMessage)
                                },
                                onFooterTopicClick = { topic ->
                                    activeFooterTopic = topic
                                }
                            )
                        }

                        AppScreen.RESULTS -> {
                            ResultsScreen(
                                uiState = uiState,
                                favouriteIds = favouriteKeys,
                                onBackToStudio = { viewModel.navigateTo(AppScreen.CREATE) },
                                onGenerateNewFive = { viewModel.generateExcuses(forceLocalFallback = false) },
                                onTryLocalFallback = { viewModel.generateExcuses(forceLocalFallback = true) },
                                onCopySingle = { card ->
                                    copyTextToClipboard("${card.title}\n${card.excuseText}")
                                },
                                onCopyAll = { cards ->
                                    val allText = cards.mapIndexed { idx, c ->
                                        "${idx + 1}. ${c.title}\n${c.excuseText}"
                                    }.joinToString("\n\n")
                                    copyTextToClipboard(allText)
                                },
                                onToggleFavourite = viewModel::toggleFavourite,
                                onShareSingle = ::shareExcuseCard,
                                onOpenWebAppsSingle = { card ->
                                    connectSheetCard = card
                                },
                                onWatchYouTubeSkits = { situation ->
                                    openPlatformQueryInApp(PlatformType.YOUTUBE, situation)
                                },
                                onOpenInstagramTag = { situation ->
                                    openPlatformQueryInApp(PlatformType.INSTAGRAM, situation)
                                },
                                onSearchGoogle = { situation ->
                                    openPlatformQueryInApp(PlatformType.GOOGLE, situation)
                                },
                                onOpenCameraProof = {
                                    viewModel.openPhotoStudio()
                                },
                                onRegenerateSingle = viewModel::regenerateSingleCard,
                                onOpenFavourites = viewModel::openFavourites
                            )
                        }

                        AppScreen.SAVED -> {
                            SavedHistoryScreen(
                                activeSubTab = uiState.savedSubTab,
                                selectedPlatformFilter = uiState.selectedPlatformFilter,
                                favourites = userPrefs.favourites,
                                history = userPrefs.recentHistory,
                                platformHistory = userPrefs.platformHistory,
                                favouriteKeys = favouriteKeys,
                                onSelectSubTab = viewModel::selectSavedSubTab,
                                onSelectPlatformFilter = viewModel::selectPlatformFilter,
                                onCopy = { card ->
                                    copyTextToClipboard("${card.title}\n${card.excuseText}")
                                },
                                onToggleFavourite = viewModel::toggleFavourite,
                                onShare = ::shareExcuseCard,
                                onOpenWebApps = { card ->
                                    connectSheetCard = card
                                },
                                onOpenPlatformEntry = { entry ->
                                    when (entry.platform) {
                                        PlatformType.GOOGLE,
                                        PlatformType.YOUTUBE,
                                        PlatformType.INSTAGRAM -> {
                                            viewModel.openPlatformBrowser(
                                                platform = entry.platform,
                                                url = entry.detail,
                                                title = entry.title
                                            )
                                        }
                                        PlatformType.CAMERA -> {
                                            viewModel.openPhotoStudio(entry.detail)
                                        }
                                        PlatformType.WHATSAPP -> {
                                            val dummy = ExcuseCardData(
                                                id = entry.id,
                                                title = entry.title,
                                                excuseText = entry.detail,
                                                comedyMechanism = "Saved",
                                                situationTitle = entry.title,
                                                dramaLevel = DramaLevel.DRAMATIC,
                                                personality = BahanaPersonality.BOLLYWOOD_HERO,
                                                language = BahanaLanguage.HINGLISH
                                            )
                                            PhoneAppConnector.sendViaWhatsApp(context, dummy, ::showToastMessage)
                                        }
                                    }
                                },
                                onCopyPlatformEntry = { entry ->
                                    copyTextToClipboard(
                                        "${entry.title}\n${entry.detail}",
                                        "${entry.platform.displayName} item copied! 📋"
                                    )
                                },
                                onDeletePlatformEntry = viewModel::removePlatformHistoryEntry,
                                onClearPlatformHistory = { platform ->
                                    viewModel.clearPlatformHistory(platform)
                                    showToastMessage("${platform.displayName} history cleared!")
                                },
                                onClearHistory = {
                                    viewModel.clearHistory()
                                    showToastMessage("Recent history saaf ho gayi!")
                                },
                                onBackToStudio = { viewModel.navigateTo(AppScreen.CREATE) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WebsiteTopNavBar(
    activeScreen: AppScreen,
    resultsCount: Int,
    savedCount: Int,
    onNavigate: (AppScreen) -> Unit,
    onOpenRandom: () -> Unit,
    onOpenInstagram: () -> Unit,
    onOpenYouTube: () -> Unit,
    onOpenGoogle: () -> Unit,
    onOpenPhotoStudio: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
            ) {
                // Brand bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(RoyalViolet, BollywoodPink, MasalaOrange)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Public,
                                contentDescription = "BahanaBaazi Website",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "BahanaBaazi.in 😂",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Situation tumhari. Bahana cinematic.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            onClick = onOpenRandom,
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("topbar_random_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Casino,
                                    contentDescription = "Random Bahana",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Random",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }

                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("topbar_settings_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Website Preferences",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Website navigation tabs row
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(key = "web_tab_home") {
                        WebsiteNavPill(
                            label = "Home",
                            icon = Icons.Default.Home,
                            selected = activeScreen == AppScreen.CREATE,
                            onClick = { onNavigate(AppScreen.CREATE) },
                            modifier = Modifier.testTag("nav_studio")
                        )
                    }
                    item(key = "web_tab_results") {
                        WebsiteNavPill(
                            label = if (resultsCount > 0) "Bahane ($resultsCount)" else "Bahane",
                            icon = Icons.Default.AutoAwesome,
                            selected = activeScreen == AppScreen.RESULTS,
                            onClick = { onNavigate(AppScreen.RESULTS) },
                            modifier = Modifier.testTag("nav_results")
                        )
                    }
                    item(key = "web_tab_saved") {
                        WebsiteNavPill(
                            label = if (savedCount > 0) "Saved ($savedCount)" else "Saved",
                            icon = Icons.Default.Bookmark,
                            selected = activeScreen == AppScreen.SAVED,
                            onClick = { onNavigate(AppScreen.SAVED) },
                            modifier = Modifier.testTag("nav_saved")
                        )
                    }
                    item(key = "web_tab_instagram") {
                        WebsiteNavPill(
                            label = "Instagram",
                            icon = Icons.Default.CameraAlt,
                            selected = false,
                            accentColor = BollywoodPink,
                            onClick = onOpenInstagram,
                            modifier = Modifier.testTag("nav_instagram")
                        )
                    }
                    item(key = "web_tab_youtube") {
                        WebsiteNavPill(
                            label = "YouTube",
                            icon = Icons.Default.PlayCircleFilled,
                            selected = false,
                            accentColor = Color(0xFFDC2626),
                            onClick = onOpenYouTube,
                            modifier = Modifier.testTag("nav_youtube")
                        )
                    }
                    item(key = "web_tab_google") {
                        WebsiteNavPill(
                            label = "Google",
                            icon = Icons.Default.Search,
                            selected = false,
                            accentColor = Color(0xFF2563EB),
                            onClick = onOpenGoogle,
                            modifier = Modifier.testTag("nav_google")
                        )
                    }
                    item(key = "web_tab_photo") {
                        WebsiteNavPill(
                            label = "Photo",
                            icon = Icons.Default.CameraAlt,
                            selected = false,
                            accentColor = Color(0xFF0D9488),
                            onClick = onOpenPhotoStudio,
                            modifier = Modifier.testTag("nav_photo")
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
            }
        }
    }
}

@Composable
private fun WebsiteNavPill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color? = null
) {
    val containerColor = when {
        selected -> MaterialTheme.colorScheme.primary
        accentColor != null -> accentColor.copy(alpha = 0.1f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
    }
    val contentColor = when {
        selected -> MaterialTheme.colorScheme.onPrimary
        accentColor != null -> accentColor
        else -> MaterialTheme.colorScheme.onSurface
    }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = containerColor,
        border = if (!selected) {
            BorderStroke(1.dp, (accentColor ?: MaterialTheme.colorScheme.outline).copy(alpha = 0.3f))
        } else null,
        modifier = modifier.height(48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1
            )
        }
    }
}
