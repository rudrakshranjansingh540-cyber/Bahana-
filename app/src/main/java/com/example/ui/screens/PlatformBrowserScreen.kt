package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.PlatformType
import com.example.phone.PhoneAppConnector
import com.example.ui.theme.BollywoodPink
import com.example.viewmodel.PlatformBrowserSession

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PlatformBrowserScreen(
    session: PlatformBrowserSession,
    onRecordVisit: (PlatformType, String, String) -> Unit,
    onSwitchPlatform: (PlatformType, String, String) -> Unit,
    onOpenPlatformHistory: (PlatformType) -> Unit,
    onCloseToApp: () -> Unit,
    onShowStatus: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var currentTitle by remember(session) { mutableStateOf(session.initialTitle) }
    var currentUrl by remember(session) { mutableStateOf(session.initialUrl) }
    var addressInput by remember(session) { mutableStateOf("") }
    var loadProgress by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }
    var activeSessionRef by remember { mutableStateOf(session) }
    activeSessionRef = session

    LaunchedEffect(session.initialUrl, session.platform) {
        val wv = webViewRef
        if (wv != null && wv.url != session.initialUrl) {
            wv.loadUrl(session.initialUrl)
        }
    }

    fun submitQueryOrUrl() {
        val raw = addressInput.trim()
        if (raw.isEmpty()) return
        focusManager.clearFocus()
        val targetUrl = when {
            raw.startsWith("http://") || raw.startsWith("https://") -> raw
            raw.contains(".") && !raw.contains(" ") -> "https://$raw"
            session.platform == PlatformType.YOUTUBE -> PhoneAppConnector.buildYouTubeSearchUrl(raw)
            session.platform == PlatformType.INSTAGRAM -> PhoneAppConnector.buildInstagramUrl(raw)
            else -> PhoneAppConnector.buildGoogleSearchUrl(raw)
        }
        webViewRef?.loadUrl(targetUrl)
    }

    BackHandler {
        val wv = webViewRef
        if (wv != null && wv.canGoBack()) {
            wv.goBack()
        } else {
            onCloseToApp()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.apply {
                stopLoading()
                destroy()
            }
            webViewRef = null
        }
    }

    val platformAccent = when (session.platform) {
        PlatformType.GOOGLE -> Color(0xFF2563EB)
        PlatformType.YOUTUBE -> Color(0xFFDC2626)
        PlatformType.INSTAGRAM -> BollywoodPink
        else -> MaterialTheme.colorScheme.primary
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = {
                            val wv = webViewRef
                            if (wv != null && wv.canGoBack()) {
                                wv.goBack()
                            } else {
                                onCloseToApp()
                            }
                        },
                        modifier = Modifier.testTag("platform_browser_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Go back"
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(platformAccent.copy(alpha = 0.14f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${session.platform.emoji} ${session.platform.displayName}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = platformAccent
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentTitle,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = currentUrl,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = { webViewRef?.reload() },
                        modifier = Modifier.testTag("platform_browser_refresh")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reload page",
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = { onOpenPlatformHistory(session.platform) },
                        modifier = Modifier.testTag("platform_browser_history")
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = "${session.platform.displayName} history",
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            val pkg = when (session.platform) {
                                PlatformType.YOUTUBE -> "com.google.android.youtube"
                                PlatformType.INSTAGRAM -> "com.instagram.android"
                                else -> null
                            }
                            PhoneAppConnector.openExternalUrl(context, currentUrl, pkg, onShowStatus)
                        },
                        modifier = Modifier.testTag("platform_browser_external")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = "Open external app",
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onCloseToApp,
                        modifier = Modifier.testTag("platform_browser_close")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Return to BahanaBaazi"
                        )
                    }
                }

                // Inline Search/URL + Quick Platform Switcher (Google / YouTube / Instagram)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = addressInput,
                        onValueChange = { addressInput = it },
                        placeholder = {
                            Text(
                                "Search ${session.platform.displayName} or URL...",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { submitQueryOrUrl() }),
                        trailingIcon = {
                            IconButton(onClick = { submitQueryOrUrl() }) {
                                Icon(Icons.Default.Search, contentDescription = "Go")
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("platform_browser_search_input")
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(PlatformType.GOOGLE, PlatformType.YOUTUBE, PlatformType.INSTAGRAM).forEach { target ->
                        val active = session.platform == target
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (active) platformAccent else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .clickable {
                                    if (!active) {
                                        onSwitchPlatform(
                                            target,
                                            target.homeUrl,
                                            "${target.displayName} Home"
                                        )
                                    } else {
                                        webViewRef?.loadUrl(target.homeUrl)
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("browser_switch_${target.id}")
                        ) {
                            Text(
                                text = "${target.emoji} ${target.displayName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (isLoading && loadProgress < 100) {
                    LinearProgressIndicator(
                        progress = { (loadProgress / 100f).coerceIn(0.05f, 1f) },
                        color = platformAccent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                    )
                }
            }
        }

        AndroidView(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    setLayerType(View.LAYER_TYPE_HARDWARE, null)

                    val webView = this
                    CookieManager.getInstance().apply {
                        setAcceptCookie(true)
                        setAcceptThirdPartyCookies(webView, true)
                    }

                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        databaseEnabled = true
                        loadWithOverviewMode = true
                        useWideViewPort = true
                        builtInZoomControls = true
                        displayZoomControls = false
                        mediaPlaybackRequiresUserGesture = false
                        mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                        cacheMode = WebSettings.LOAD_DEFAULT
                        textZoom = 100
                        // Remove '; wv' marker so Google/YouTube/Instagram mobile sites render cleanly
                        userAgentString = userAgentString.replace("; wv)", ")")
                    }

                    webChromeClient = object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                            loadProgress = newProgress
                            isLoading = newProgress < 100
                        }

                        override fun onReceivedTitle(view: WebView?, title: String?) {
                            if (!title.isNullOrBlank()) {
                                currentTitle = title
                            }
                        }
                    }

                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): Boolean {
                            val url = request?.url?.toString().orEmpty()
                            if (url.startsWith("http://") || url.startsWith("https://")) {
                                return false
                            }
                            if (url.startsWith("intent://")) {
                                return runCatching {
                                    val parsedIntent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME)
                                    val fallbackUrl = parsedIntent.getStringExtra("browser_fallback_url")
                                    if (!fallbackUrl.isNullOrBlank()) {
                                        view?.loadUrl(fallbackUrl)
                                        true
                                    } else {
                                        ctx.startActivity(parsedIntent)
                                        true
                                    }
                                }.getOrDefault(true)
                            }
                            if (url.startsWith("vnd.youtube:") || url.startsWith("instagram://")) {
                                return true
                            }
                            return runCatching {
                                PhoneAppConnector.openExternalUrl(ctx, url, null, onShowStatus)
                                true
                            }.getOrDefault(true)
                        }

                        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                            if (!url.isNullOrBlank()) {
                                currentUrl = url
                            }
                            isLoading = true
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            isLoading = false
                            val finalUrl = url.orEmpty()
                            val currentPlat = activeSessionRef.platform
                            val pageTitle = view?.title?.takeIf { it.isNotBlank() } ?: currentPlat.displayName
                            if (finalUrl.startsWith("http")) {
                                currentUrl = finalUrl
                                currentTitle = pageTitle
                                onRecordVisit(currentPlat, pageTitle, finalUrl)
                            }
                        }
                    }

                    loadUrl(session.initialUrl)
                    webViewRef = this
                }
            }
        )
    }
}
