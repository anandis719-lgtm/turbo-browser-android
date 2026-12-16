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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
    val detectedMediaUrls = remember(tab.id) { mutableStateListOf<String>() }
    var showMediaSheet by remember(tab.id) { mutableStateOf(false) }
    val webViewRef = remember { mutableStateOf<WebView?>(null) }
    val store = if (incognito) vm.incognitoWebViewStore else vm.webViewStore

    fun isMediaPage(url: String?): Boolean {
        val u = (url ?: "").lowercase()
        return u.contains("youtube.com/watch") || u.contains("youtu.be/") || u.contains("youtube.com/shorts/") ||
                u.contains("/video") || u.contains("facebook.com/reel") || u.contains("facebook.com/stories") ||
                u.contains("/stories/") || u.contains("instagram.com/reel") || u.contains("instagram.com/p/") ||
                u.contains("instagram.com/stories") || u.contains("dailymotion.com/video") || u.contains("vimeo.com/") ||
                u.endsWith(".mp4") || u.endsWith(".mp3") || u.endsWith(".m4a") || u.endsWith(".webm") ||
                u.endsWith(".pdf") || u.endsWith(".apk") || u.endsWith(".zip")
    }

    fun isDirectMediaUrl(url: String?): Boolean {
        val u = (url ?: "").lowercase()
        if (!(u.startsWith("http://") || u.startsWith("https://"))) return false
        if (u.startsWith("blob:")) return false
        val clean = u.substringBefore('?').substringBefore('#')
        val ext = listOf(".mp4", ".m4a", ".mp3", ".webm", ".mkv", ".wav", ".ogg", ".aac", ".flac", ".pdf", ".zip", ".apk", ".jpg", ".jpeg", ".png", ".webp", ".gif")
        if (ext.any { clean.endsWith(it) }) return true
        // common direct media CDNs / patterns
        if (u.contains("googlevideo.com/videoplayback")) return true
        if (u.contains(".cdninstagram.com/")) return true
        if (u.contains("fbcdn.net/") && (u.contains(".mp4") || u.contains("video") || u.contains("/v/"))) return true
        if (u.contains("video.twimg.com/") || u.contains("twimg.com/ext_tw_video")) return true
        if (u.contains("/video/") && (u.contains(".mp4") || u.contains("mime=video") || u.contains("bytestart"))) return true
        if ((u.contains("facebook.com") || u.contains("fbcdn")) && u.contains("mp4")) return true
        return false
    }

    fun isLikelyVideoUrl(url: String?): Boolean {
        val u = (url ?: "").lowercase()
        val clean = u.substringBefore('?').substringBefore('#')
        return clean.endsWith(".mp4") || clean.endsWith(".webm") || clean.endsWith(".mkv") || clean.endsWith(".m4a") || clean.endsWith(".mp3") ||
                u.contains(".cdninstagram.com/") ||
                (u.contains("fbcdn.net/") && (u.contains("video") || u.contains(".mp4") || u.contains("/v/"))) ||
                (u.contains("video.") && u.contains("fbcdn")) ||
                u.contains("video.twimg.com/") || u.contains("twimg.com/ext_tw_video") ||
                (u.contains("mime=video") && u.contains("http")) ||
                (u.contains(".mp4") && (u.contains("fbcdn") || u.contains("cdninstagram") || u.contains("tiktokcdn")))
    }

    fun isProtectedStreamingSite(url: String?): Boolean {
        val u = (url ?: "").lowercase()
        // YouTube is intentionally excluded from direct-download support in Turbo Browser.
        return u.contains("youtube.com/watch") || u.contains("youtu.be/") || u.contains("youtube.com/shorts/") ||
                u.contains("music.youtube.com/")
    }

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
                    (store[tab.id] ?: WebView(ctx).apply {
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
                        this.settings.userAgentString = if (settings.desktopMode) desktopUa() else this.settings.userAgentString
                        this.settings.textZoom = settings.textSize
                        CookieManager.getInstance().setAcceptCookie(settings.cookiesEnabled)
                        CookieManager.getInstance().setAcceptThirdPartyCookies(this, settings.cookiesEnabled)
                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                loading = true
                                detectedMediaUrls.clear()
                                if (!url.isNullOrBlank()) { urlInput = url; vm.updateTab(tab.id, url = url, incognito = incognito) }
                            }
                            override fun onPageFinished(view: WebView?, url: String?) {
                                loading = false; canBack = canGoBack(); canForward = canGoForward()
                                val t = view?.title.orEmpty(); val u = url.orEmpty()
                                pageTitle = t.ifBlank { UrlUtils.host(u) }
                                vm.updateTab(tab.id, title = pageTitle, url = u, incognito = incognito)
                                vm.onPageVisited(pageTitle, u, incognito)
                                // no-op; media candidates are collected from DOM/resources
                            }
                            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                val u = request?.url?.toString().orEmpty()
                                if (u.startsWith("http://") || u.startsWith("https://")) return false
                                return runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(u))); true }.getOrDefault(true)
                            }
                            override fun onLoadResource(view: WebView?, url: String?) {
                                super.onLoadResource(view, url)
                                val u = url.orEmpty()
                                if (isLikelyVideoUrl(u) && !u.contains(".googlevideo.com/") && detectedMediaUrls.none { it == u }) {
                                    detectedMediaUrls.add(0, u)
                                    if (detectedMediaUrls.size > 20) detectedMediaUrls.removeAt(detectedMediaUrls.lastIndex)
                                }
                            }
                        }
                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) { progress = newProgress }
                            override fun onReceivedTitle(view: WebView?, title: String?) { if (!title.isNullOrBlank()) { pageTitle = title; vm.updateTab(tab.id, title = title, incognito = incognito) } }
                        }
                        setDownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
                            val page = this.url
                            if (url.startsWith("blob:")) {
                                Toast.makeText(context, "Blob/streaming media can't be downloaded directly from this page.", Toast.LENGTH_LONG).show()
                            } else {
                                vm.enqueueDownload(url, userAgent, contentDisposition, mimeType, page)
                                Toast.makeText(context, "Download started", Toast.LENGTH_SHORT).show()
                            }
                        }
                        store[tab.id] = this
                        if (tab.url != "turbo:home" && this.url.isNullOrBlank()) loadUrl(tab.url)
                    }).also { wv ->
                        (wv.parent as? ViewGroup)?.removeView(wv)
                        webViewRef.value = wv
                        // Reattach: do NOT reload. Only load if it has no page yet.
                        if (wv.url.isNullOrBlank() && tab.url != "turbo:home") wv.loadUrl(tab.url)
                        val current = wv.url ?: tab.url
                        urlInput = if (current == "turbo:home") "" else current
                        pageTitle = wv.title?.takeIf { it.isNotBlank() } ?: UrlUtils.host(current)
                        canBack = wv.canGoBack()
                        canForward = wv.canGoForward()
                    }
                }, modifier = Modifier.fillMaxSize(), update = { wv ->
                    wv.settings.javaScriptEnabled = settings.javascriptEnabled
                    wv.settings.userAgentString = if (settings.desktopMode) desktopUa() else wv.settings.userAgentString
                    CookieManager.getInstance().setAcceptCookie(settings.cookiesEnabled)
                    CookieManager.getInstance().setAcceptThirdPartyCookies(wv, settings.cookiesEnabled)
                    wv.settings.textZoom = settings.textSize
                })

                val currentUrl = webViewRef.value?.url ?: tab.url
        val showDownloadFab = isMediaPage(currentUrl) || detectedMediaUrls.isNotEmpty()
        if (showDownloadFab) {
                    SmallFloatingActionButton(
                        onClick = {
                            val pageUrl = webViewRef.value?.url ?: tab.url
                            val js = """(function(){
                              function pick(u){ if(!u) return ''; u=''+u; if(u.indexOf('blob:')===0) return ''; if(u.indexOf('http')===0) return u; return ''; }
                              var out=[]; function add(u){ u=pick(u); if(!u) return; if(out.indexOf(u)===-1) out.push(u); }
                              document.querySelectorAll('video').forEach(function(v){ add(v.currentSrc); add(v.src); v.querySelectorAll('source').forEach(function(s){ add(s.src); }); });
                              document.querySelectorAll('audio').forEach(function(a){ add(a.currentSrc); add(a.src); a.querySelectorAll('source').forEach(function(s){ add(s.src); }); });
                              var og=document.querySelector('meta[property="og:video:secure_url"]')||document.querySelector('meta[property="og:video:url"]')||document.querySelector('meta[property="og:video"]');
                              if(og) add(og.getAttribute('content'));
                              // FB/IG sometimes expose playable URLs in inline scripts/JSON
                              try {
                                var html = document.documentElement ? (document.documentElement.innerHTML || '') : '';
                                var patterns = [
                                  /"playable_url_quality_hd":"([^"]+)"/g,
                                  /"playable_url":"([^"]+)"/g,
                                  /"browser_native_hd_url":"([^"]+)"/g,
                                  /"browser_native_sd_url":"([^"]+)"/g,
                                  /"hd_src":"([^"]+)"/g,
                                  /"sd_src":"([^"]+)"/g,
                                  /"video_url":"([^"]+)"/g,
                                  /"src":"(https:[^"]+?\.mp4[^"]*)"/g,
                                  /property="og:video"[^>]+content="([^"]+)"/g
                                ];
                                function unesc(u){
                                  return (u||'').split('\\/').join('/').split('\\u0026').join('&').split('\\u0025').join('%').split('&amp;').join('&');
                                }
                                patterns.forEach(function(re){
                                  var m; var n=0;
                                  while((m=re.exec(html)) && n<12){ n++; add(unesc(m[1]||'')); }
                                });
                              } catch(e) {}
                              return JSON.stringify(out.slice(0,20));
                            })()"""
                                                        webViewRef.value?.evaluateJavascript(js) { raw ->
                                val cleaned = raw?.trim()
                                    ?.removePrefix("\"")
                                    ?.removeSuffix("\"")
                                    ?.replace("\\\"", "\"")
                                    ?.replace("\\/", "/")
                                    .orEmpty()
                                val fromDom = runCatching {
                                    val arr = org.json.JSONArray(cleaned)
                                    (0 until arr.length()).mapNotNull { i -> arr.optString(i).takeIf { it.startsWith("http") } }
                                }.getOrDefault(emptyList())
                                val candidates = (fromDom + detectedMediaUrls + listOf(pageUrl))
                                    .filter { isDirectMediaUrl(it) && !it.contains(".googlevideo.com/") }
                                    .distinct()
                                when {
                                    candidates.size == 1 -> {
                                        vm.enqueueDownload(candidates.first(), webViewRef.value?.settings?.userAgentString, null, null, pageUrl)
                                        Toast.makeText(context, "Download started", Toast.LENGTH_SHORT).show()
                                    }
                                    candidates.size > 1 -> {
                                        detectedMediaUrls.clear(); detectedMediaUrls.addAll(candidates)
                                        showMediaSheet = true
                                    }
                                    isProtectedStreamingSite(pageUrl) -> {
                                        Toast.makeText(context, "YouTube direct download is not supported in Turbo Browser. Use MediaSave for YouTube.", Toast.LENGTH_LONG).show()
                                    }
                                    else -> {
                                        Toast.makeText(context, "No direct media file found. If the site gives a download button/link, use that. (Other platforms work only when a direct media file is exposed)", Toast.LENGTH_LONG).show()
                                    }
                                }
                            }
                        },
                        modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
                        containerColor = Primary,
                        contentColor = Color.White
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = "Download media")
                    }
                }

        if (showMediaSheet && detectedMediaUrls.isNotEmpty()) {
            AlertDialog(
                onDismissRequest = { showMediaSheet = false },
                confirmButton = { TextButton(onClick = { showMediaSheet = false }) { Text("Close") } },
                title = { Text("Select media to download") },
                text = {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(detectedMediaUrls) { mediaUrl ->
                            val name = mediaUrl.substringAfterLast('/').substringBefore('?').ifBlank { "media_file" }
                            Surface(shape = RoundedCornerShape(10.dp), color = Surface2, modifier = Modifier.fillMaxWidth().clickable {
                                val pageUrl = webViewRef.value?.url ?: tab.url
                                vm.enqueueDownload(mediaUrl, webViewRef.value?.settings?.userAgentString, null, null, pageUrl)
                                Toast.makeText(context, "Download started", Toast.LENGTH_SHORT).show()
                                showMediaSheet = false
                            }) {
                                Column(Modifier.padding(10.dp)) {
                                    Text(name, color = TextPrimary, maxLines = 1)
                                    Text(mediaUrl, color = TextMuted, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                                }
                            }
                        }
                    }
                }
            )
        }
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
