package com.example

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.net.ConnectivityManager
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesManager
import com.example.data.repository.CatalogRepository
import com.example.data.repository.CatalogUpdater
import com.example.data.repository.NewsRepository
import com.example.data.repository.StudyRepository
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.TestsViewModel
import com.example.ui.viewmodel.TimerViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

class UnecApp : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val catalogRepository by lazy { CatalogRepository(this) }
    private val newsRepository by lazy { NewsRepository() }
    private val studyRepository by lazy {
        StudyRepository(AppDatabase.getInstance(this), PreferencesManager(this))
    }

    private val offlineReady by lazy {
        appScope.async<Unit> {
            catalogRepository.prepareOfflineIndex()
            createNotificationChannel()
            if (getSystemService(ConnectivityManager::class.java)?.activeNetwork != null) {
                appScope.launch { CatalogUpdater(this@UnecApp).refresh() }
            }
        }
    }

    suspend fun prepareOffline() = offlineReady.await()

    val viewModelFactory: ViewModelProvider.Factory by lazy {
        viewModelFactory {
            initializer {
                MainViewModel(
                    catalogRepo = catalogRepository,
                    newsRepo = newsRepository,
                    studyRepo = studyRepository
                )
            }
            initializer {
                TestsViewModel(
                    application = this@UnecApp,
                    catalogRepo = catalogRepository,
                    newsRepo = newsRepository,
                    studyRepo = studyRepository
                )
            }
            initializer {
                TimerViewModel(
                    application = this@UnecApp,
                    studyRepo = studyRepository
                )
            }
        }
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            TIMER_CHANNEL_ID,
            getString(R.string.timer_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = getString(R.string.timer_channel_desc)
        }
        getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
    }

    companion object {
        const val TIMER_CHANNEL_ID = "timer_alerts"
    }
}
