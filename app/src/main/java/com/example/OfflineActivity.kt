package com.example

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.MainShell
import com.example.ui.strings.LocalStrings
import com.example.ui.strings.stringsFor
import com.example.ui.theme.UnecTheme
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.CancellationException

private enum class OfflineState { Loading, Ready, Unavailable }

class OfflineActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as UnecApp

        setContent {
            val state by produceState(initialValue = OfflineState.Loading, app) {
                value = try {
                    app.prepareOffline()
                    OfflineState.Ready
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Exception) {
                    Log.e("OfflineActivity", "Could not load the offline catalog", error)
                    OfflineState.Unavailable
                }
            }

            if (state == OfflineState.Ready) {
                val mainViewModel: MainViewModel = viewModel(factory = app.viewModelFactory)
                val prefs by mainViewModel.prefsState.collectAsState()
                CompositionLocalProvider(LocalStrings provides stringsFor(prefs.lang)) {
                    UnecTheme(themeKey = prefs.themeKey) {
                        MainShell(factory = app.viewModelFactory, mainViewModel = mainViewModel)
                    }
                }
            } else {
                UnecTheme(themeKey = "unec") {
                    Surface(Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val message = if (state == OfflineState.Loading) {
                                CircularProgressIndicator()
                                R.string.offline_loading
                            } else {
                                R.string.offline_unavailable
                            }
                            Text(stringResource(message))
                        }
                    }
                }
            }
        }
    }
}
