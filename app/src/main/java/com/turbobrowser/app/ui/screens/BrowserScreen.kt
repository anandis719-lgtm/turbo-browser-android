package com.turbobrowser.app.ui.screens

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.view.ViewGroup
import android.webkit.*
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import com.turbobrowser.app.ui.TurboViewModel
import com.turbobrowser.app.ui.navigation.Route
import com.turbobrowser.app.ui.theme.*
import com.turbobrowser.app.util.UrlUtils

@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserScreen(vm: TurboViewModel, nav: NavController, incognito: Boolean) {
    val context = LocalContext.current
    val settings by vm.settings.collectAsState()
    val tabs by if (incognito) vm.incognitoTabs.collectAsState() else vm.tabs.collectAsState()
    val tabId by if (incognito) vm.currentIncognitoTabId.collectAsState() else vm.currentTabId.collectAsState()
    val tab = tabs.firstOrNull { it.id == tabId } ?: tabs.first()

    var urlInput by remember(tab.id) { mutableStateOf(if (tab.url == "turbo:home") "" else tab.url) }
    var progress by remember(tab.id) { mutableIntStateOf(0) }
    var loading by remember(tab.id) { mutableStateOf(false) }
    var canBack by remember(tab.id) { mutableStateOf(false) }
    var canForward by remember(tab.id) { mutableStateOf(false) }
    var pageTitle by remember(tab.id) { mutableStateOf(tab.title) }
    var showMenu by remember { mutableStateOf(false) }
    var showFind by remember { mutableStateOf(false) }
    var findQuery by remember { mutableStateOf("") }
    val webViewRef = remember { mutableStateOf<WebView?>(null) }

    fun load(input: String) {
        val target = UrlUtils.normalizeOrSearch(input, settings.searchEngine)
        if (target == "turbo:home") {
            vm.updateTab(tab.id, url = "turbo:home", title = "Home", incognito = incognito)
        } else {
            val finalUrl = if (settings.httpsFirst && target.startsWith("http://")) target.replaceFirst("http://", "https://") else target
            urlInput = finalUrl
            vm.updateTab(tab.id, url = finalUrl, title = UrlUtils.host(finalUrl), incognito = incognito)
            webViewRef.value?.loadUrl(finalUrl)
        }
    }

    LaunchedEffect(tab.url) {
        val wv = webViewRef.value ?: return@LaunchedEffect
        val current = wv.url
        if (tab.url != "turbo:home" && tab.url.isNotBlank() && current != tab.url) {
            urlInput = tab.url
            wv.loadUrl(tab.url)
        }
    }

    BackHandler {
        val wv = webViewRef.value
        if (showFind) { showFind = false; wv?.clearMatches() }
        else if (wv?.canGoBack() == true) wv.goBack()
        else if (incognito) { vm.closeAllIncognito(); nav.popBackStack() }
        else nav.popBackStack()
    }

    Scaffold(containerColor = Bg, topBar = {
        Column(Modifier.background(if (incognito) Color(0xFF1A1025) else Bg).statusBarsPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { if (webViewRef.value?.canGoBack() == true) webViewRef.value?.goBack() else nav.popBackStack() }) { Icon(Icons.Filled.ArrowBack, "Back", tint = TextPrimary) }
                TextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    modifier = Modifier.weight(1f).height(50.dp).clip(RoundedCornerShape(14.dp)),
                    placeholder = { Text(if (incognito) "Incognito search or URL" else "Search or enter URL", color = TextMuted) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = { load(urlInput) }),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Surface2, unfocusedContainerColor = Surface2,
                        focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = Accent, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary
                    ),
                    leadingIcon = { Icon(if (incognito) Icons.Filled.VisibilityOff else Icons.Filled.Lock, null, tint = if (incognito) Accent else Success) }
                )
                IconButton(onClick = { load(urlInput) }) { Icon(Icons.Filled.ArrowForward, "Go", tint = Accent) }
                BadgedBox(badge = { Badge { Text(tabs.size.toString()) } }) {
                    IconButton(onClick = { nav.navigate(Route.Tabs.path) }) { Icon(Icons.Filled.Tab, "Tabs", tint = TextPrimary) }
                }
                Box {
                    IconButton(onClick = { showMenu = true }) { Icon(Icons.Filled.MoreVert, "Menu", tint = TextPrimary) }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(text = { Text("New tab") }, onClick = { showMenu = false; vm.newTab("turbo:home", incognito); }, leadingIcon = { Icon(Icons.Filled.Add, null) })
                        DropdownMenuItem(text = { Text("Refresh") }, onClick = { showMenu = false; webViewRef.value?.reload() }, leadingIcon = { Icon(Icons.Filled.Refresh, null) })
                        DropdownMenuItem(text = { Text("Forward") }, onClick = { showMenu = false; if (webViewRef.value?.canGoForward() == true) webViewRef.value?.goForward() }, leadingIcon = { Icon(Icons.Filled.ArrowForward, null) })
                        DropdownMenuItem(text = { Text("Bookmark") }, onClick = { showMenu = false; val u = webViewRef.value?.url ?: tab.url; if (u.startsWith("http")) { vm.toggleBookmark(pageTitle, u); Toast.makeText(context, "Bookmark updated", Toast.LENGTH_SHORT).show() } }, leadingIcon = { Icon(Icons.Filled.BookmarkAdd, null) })
                        DropdownMenuItem(text = { Text("Find on page") }, onClick = { showMenu = false; showFind = !showFind }, leadingIcon = { Icon(Icons.Filled.FindInPage, null) })
                        DropdownMenuItem(text = { Text("Share") }, onClick = { showMenu = false; val u = webViewRef.value?.url ?: tab.url; context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, u) }, "Share page")) }, leadingIcon = { Icon(Icons.Filled.Share, null) })
                        DropdownMenuItem(text = { Text("Desktop mode") }, onClick = { showMenu = false; val newDesktop = !settings.desktopMode; vm.setDesktopMode(newDesktop); webViewRef.value?.apply { this.settings.userAgentString = if (newDesktop) desktopUa() else null; reload() } }, leadingIcon = { Icon(Icons.Filled.DesktopWindows, null) })
                        DropdownMenuItem(text = { Text("Downloads") }, onClick = { showMenu = false; nav.navigate(Route.Downloads.path) }, leadingIcon = { Icon(Icons.Filled.Download, null) })
                        DropdownMenuItem(text = { Text("Settings") }, onClick = { showMenu = false; nav.navigate(Route.Settings.path) }, leadingIcon = { Icon(Icons.Filled.Settings, null) })
                        if (incognito) DropdownMenuItem(text = { Text("Close incognito") }, onClick = { showMenu = false; vm.closeAllIncognito(); nav.popBackStack() }, leadingIcon = { Icon(Icons.Filled.Close, null) })
                    }
                }
            }
            if (loading) LinearProgressIndicator(progress = { progress / 100f }, modifier = Modifier.fillMaxWidth().height(2.dp), color = Accent, trackColor = Surface2)
            if (showFind) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    TextField(value = findQuery, onValueChange = { findQuery = it; webViewRef.value?.findAllAsync(it) }, modifier = Modifier.weight(1f), placeholder = { Text("Find on page") }, singleLine = true, colors = TextFieldDefaults.colors(focusedContainerColor = Surface2, unfocusedContainerColor = Surface2, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary))
                    IconButton(onClick = { webViewRef.value?.findNext(true) }) { Icon(Icons.Filled.KeyboardArrowDown, null, tint = TextPrimary) }
                    IconButton(onClick = { webViewRef.value?.findNext(false) }) { Icon(Icons.Filled.KeyboardArrowUp, null, tint = TextPrimary) }
                    IconButton(onClick = { showFind = false; webViewRef.value?.clearMatches() }) { Icon(Icons.Filled.Close, null, tint = TextPrimary) }
                }
            }
        }
    }) { pad ->
        Box(Modifier.fillMaxSize().padding(pad)) {
            if (tab.url == "turbo:home") {
                HomeInBrowser(onOpen = { load(it) })
            } else {
                AndroidView(factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                        this.settings.javaScriptEnabled = settings.javascriptEnabled
                        this.settings.domStorageEnabled = true
                        this.settings.loadsImagesAutomatically = true
                        this.settings.useWideViewPort = true
                        this.settings.loadWithOverviewMode = true
                        this.settings.builtInZoomControls = true
                        this.settings.displayZoomControls = false
                        this.settings.setSupportMultipleWindows(false)
                        this.settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                        this.settings.mediaPlaybackRequiresUserGesture = false
                        this.settings.userAgentString = if (settings.desktopMode) desktopUa() else null
                        this.settings.textZoom = settings.textSize
                        CookieManager.getInstance().setAcceptCookie(settings.cookiesEnabled)
                        CookieManager.getInstance().setAcceptThirdPartyCookies(this, settings.cookiesEnabled)
                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                loading = true; if (!url.isNullOrBlank()) { urlInput = url; vm.updateTab(tab.id, url = url, incognito = incognito) }
                            }
                            override fun onPageFinished(view: WebView?, url: String?) {
                                loading = false; canBack = canGoBack(); canForward = canGoForward()
                                val t = view?.title.orEmpty(); val u = url.orEmpty()
                                pageTitle = t.ifBlank { UrlUtils.host(u) }
                                vm.updateTab(tab.id, title = pageTitle, url = u, incognito = incognito)
                                vm.onPageVisited(pageTitle, u, incognito)
                            }
                            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                val u = request?.url?.toString().orEmpty()
                                if (u.startsWith("http://") || u.startsWith("https://")) return false
                                return runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(u))); true }.getOrDefault(true)
                            }
                        }
                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) { progress = newProgress }
                            override fun onReceivedTitle(view: WebView?, title: String?) { if (!title.isNullOrBlank()) { pageTitle = title; vm.updateTab(tab.id, title = title, incognito = incognito) } }
                        }
                        setDownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
                            vm.enqueueDownload(url, userAgent, contentDisposition, mimeType, this.url)
                            Toast.makeText(context, "Download started", Toast.LENGTH_SHORT).show()
                        }
                        if (tab.url != "turbo:home") loadUrl(tab.url)
                        webViewRef.value = this
                    }
                }, modifier = Modifier.fillMaxSize(), update = { wv ->
                    wv.settings.javaScriptEnabled = settings.javascriptEnabled
                    wv.settings.userAgentString = if (settings.desktopMode) desktopUa() else null
                    CookieManager.getInstance().setAcceptCookie(settings.cookiesEnabled)
                    CookieManager.getInstance().setAcceptThirdPartyCookies(wv, settings.cookiesEnabled)
                    wv.settings.textZoom = settings.textSize
                })
            }
        }
    }
}

private fun desktopUa(): String = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"

@Composable
private fun HomeInBrowser(onOpen: (String) -> Unit) {
    val sites = listOf(
        "https://www.google.com" to "Google",
        "https://www.youtube.com" to "YouTube",
        "https://m.facebook.com" to "Facebook",
        "https://www.instagram.com" to "Instagram",
        "https://en.wikipedia.org" to "Wikipedia"
    )
    Column(Modifier.fillMaxSize().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(40.dp))
        Icon(Icons.Filled.Bolt, contentDescription = null, tint = Accent, modifier = Modifier.size(56.dp))
        Spacer(Modifier.height(10.dp))
        Text("Turbo Browser", color = TextPrimary, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Text("Fast. Private. Powerful.", color = TextMuted)
        Spacer(Modifier.height(24.dp))
        sites.forEach { (url, name) ->
            Button(onClick = { onOpen(url) }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Surface2), shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Filled.Public, null, tint = Accent)
                Spacer(Modifier.width(10.dp))
                Text("Open $name", color = TextPrimary)
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}
