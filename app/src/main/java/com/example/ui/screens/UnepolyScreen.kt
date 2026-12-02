package com.example.ui.screens

import android.annotation.SuppressLint
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

private const val GAME_HOST = "appassets.androidplatform.net"
private const val GAME_URL = "https://$GAME_HOST/games/unepoly/"

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun UnepolyScreen(onBack: () -> Unit) {
    val goBack by rememberUpdatedState(onBack)
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { context ->
            WebView(context).apply {
                setBackgroundColor(android.graphics.Color.rgb(7, 15, 21))
                settings.apply {
                    // Unepoly runs only the bundled script, with no network or file access.
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    blockNetworkLoads = true
                    allowFileAccess = false
                    allowContentAccess = false
                }
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                        val url = request.url
                        if (request.isForMainFrame && url.host == GAME_HOST &&
                            url.path == "/" && url.fragment == "/games"
                        ) {
                            view.post { goBack() }
                        }
                        return true
                    }
                }
                val game = context.assets.open("games/unepoly.html").bufferedReader().use { it.readText() }
                loadDataWithBaseURL(GAME_URL, game, "text/html", "UTF-8", null)
            }
        },
        onRelease = { it.destroy() }
    )
}
