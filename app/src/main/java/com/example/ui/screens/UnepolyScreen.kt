package com.example.ui.screens

import android.annotation.SuppressLint
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.strings.s
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val GAME_HOST = "appassets.androidplatform.net"
private const val GAME_URL = "https://$GAME_HOST/games/unepoly/"

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun UnepolyScreen(onBack: () -> Unit) {
    val goBack by rememberUpdatedState(onBack)
    val context = LocalContext.current
    val asset by produceState<Result<String>?>(null, context) {
        value = withContext(Dispatchers.IO) {
            runCatching { context.assets.open("games/unepoly.html").bufferedReader().use { it.readText() } }
        }
    }
    val html = asset?.getOrNull()
    var rendererStopped by remember { mutableStateOf(false) }

    if (html == null || rendererStopped) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
        ) {
            if (asset == null) {
                CircularProgressIndicator()
            } else {
                Text(s("gameUnavailable"))
                if (rendererStopped) {
                    Button(onClick = { rendererStopped = false }) { Text(s("btnRetry")) }
                }
            }
        }
        return
    }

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

                    override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
                        rendererStopped = true
                        return true
                    }
                }
                loadDataWithBaseURL(GAME_URL, html, "text/html", "UTF-8", null)
            }
        },
        onRelease = { it.destroy() }
    )
}
