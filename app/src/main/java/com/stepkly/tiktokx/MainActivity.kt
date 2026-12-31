package com.stepkly.tiktokx

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.os.Bundle
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

private val Background = Color(0xFF09090D)
private val Accent = Color(0xFFFF4F9A)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(9, 9, 13)
        window.navigationBarColor = android.graphics.Color.rgb(9, 9, 13)
        setContent { TikTokWebApp() }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun TikTokWebApp() {
    var webView by remember { mutableStateOf<WebView?>(null) }
    var progress by remember { mutableIntStateOf(0) }
    var loading by remember { mutableStateOf(true) }
    var pageError by remember { mutableStateOf<String?>(null) }
    var canGoBack by remember { mutableStateOf(false) }

    BackHandler(enabled = canGoBack) {
        webView?.goBack()
    }

    MaterialTheme {
        Column(
            modifier = Modifier.fillMaxSize().background(Background)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().height(54.dp).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(30.dp).background(Color(0xFF28212B), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("X", color = Accent, fontSize = 17.sp)
                }
                Spacer(Modifier.width(10.dp))
                Text("TIKTOK X", color = Color.White, fontSize = 13.sp, letterSpacing = 2.sp)
                Spacer(Modifier.weight(1f))
                TextButton(onClick = {
                    pageError = null
                    webView?.reload()
                }) {
                    Text("Обновить", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                }
            }

            if (loading && pageError == null) {
                androidx.compose.material3.LinearProgressIndicator(
                    progress = { progress.coerceIn(0, 100) / 100f },
                    modifier = Modifier.fillMaxWidth().height(2.dp),
                    color = Accent,
                    trackColor = Color.White.copy(alpha = 0.06f)
                )
            }

            Box(modifier = Modifier.fillMaxSize()) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { context ->
                        WebView(context).apply {
                            webView = this
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.loadsImagesAutomatically = true
                            settings.javaScriptCanOpenWindowsAutomatically = false
                            settings.setSupportMultipleWindows(false)
                            settings.mediaPlaybackRequiresUserGesture = false
                            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                            settings.allowFileAccess = false
                            settings.allowContentAccess = true
                            CookieManager.getInstance().setAcceptCookie(true)
                            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)

                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView, newProgress: Int) {
                                    progress = newProgress
                                    loading = newProgress < 100
                                }
                            }
                            webViewClient = object : WebViewClient() {
                                override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
                                    loading = true
                                    pageError = null
                                    canGoBack = view.canGoBack()
                                }

                                override fun onPageFinished(view: WebView, url: String?) {
                                    loading = false
                                    progress = 100
                                    canGoBack = view.canGoBack()
                                }

                                override fun onReceivedError(
                                    view: WebView,
                                    request: WebResourceRequest,
                                    error: WebResourceError
                                ) {
                                    if (request.isForMainFrame) {
                                        loading = false
                                        pageError = "Не удалось загрузить TikTok. Проверь подключение и попробуй ещё раз."
                                    }
                                }

                                override fun shouldOverrideUrlLoading(
                                    view: WebView,
                                    request: WebResourceRequest
                                ): Boolean {
                                    val scheme = request.url.scheme
                                    return scheme != "https" && scheme != "http"
                                }
                            }
                            loadUrl("https://www.tiktok.com/foryou")
                        }
                    },
                    update = { view ->
                        webView = view
                        canGoBack = view.canGoBack()
                    }
                )

                if (pageError != null) {
                    Column(
                        modifier = Modifier.align(Alignment.Center).padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("TikTok пока недоступен", color = Color.White, fontSize = 19.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            pageError.orEmpty(),
                            color = Color.White.copy(alpha = 0.62f),
                            fontSize = 13.sp
                        )
                        Spacer(Modifier.height(14.dp))
                        TextButton(onClick = {
                            pageError = null
                            webView?.loadUrl("https://www.tiktok.com/foryou")
                        }) {
                            Text("Попробовать снова", color = Accent)
                        }
                    }
                }

                if (loading && pageError == null) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center).size(28.dp),
                        color = Accent,
                        strokeWidth = 2.dp
                    )
                }
            }
        }
    }
}
