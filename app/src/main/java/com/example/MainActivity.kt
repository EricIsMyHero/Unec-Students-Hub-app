package com.example

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.ConnectivityManager
import com.google.androidbrowserhelper.trusted.LauncherActivity
import com.google.androidbrowserhelper.trusted.TwaLauncher

class MainActivity : LauncherActivity() {
    override fun shouldLaunchImmediately(): Boolean {
        val connection = getSystemService(ConnectivityManager::class.java)
        if (connection == null || connection.activeNetwork != null) return true

        openOffline()
        return false
    }

    override fun getFallbackStrategy(): TwaLauncher.FallbackStrategy {
        return TwaLauncher.FallbackStrategy { context, builder, browser, completed ->
            try {
                if (browser == null) {
                    context.startActivity(Intent(Intent.ACTION_VIEW, builder.uri))
                    completed?.run()
                } else {
                    TwaLauncher.CCT_FALLBACK_STRATEGY.launch(context, builder, browser, completed)
                }
            } catch (_: ActivityNotFoundException) {
                openOffline()
            }
        }
    }

    private fun openOffline() {
        startActivity(Intent(this, OfflineActivity::class.java))
        finish()
    }
}
