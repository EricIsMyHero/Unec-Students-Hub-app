package com.example

import android.app.Application
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import com.google.androidbrowserhelper.trusted.ManageDataLauncherActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LauncherTest {
    private val app: Application get() = RuntimeEnvironment.getApplication()

    @Test
    fun browserHelperCanUpdateSiteSettingsComponent() {
        val component = ComponentName(app, ManageDataLauncherActivity::class.java)
        val info = app.packageManager.getActivityInfo(component, PackageManager.GET_META_DATA)
        val launcher = app.packageManager.getActivityInfo(
            ComponentName(app, MainActivity::class.java),
            PackageManager.GET_META_DATA
        )

        assertFalse(info.exported)
        assertEquals(app.getString(R.string.website_launch_url),
            launcher.metaData.getString("android.support.customtabs.trusted.DEFAULT_URL"))
        assertEquals(
            launcher.metaData.getString("android.support.customtabs.trusted.DEFAULT_URL"),
            info.metaData.getString("android.support.customtabs.trusted.MANAGE_SPACE_URL")
        )
        ManageDataLauncherActivity.addSiteSettingsShortcut(app, null)
        assertEquals(
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            app.packageManager.getComponentEnabledSetting(component)
        )
    }

    @Test
    fun connectedLauncherWithoutBrowserOpensOfflineTools() {
        val connectivity = app.getSystemService(ConnectivityManager::class.java)
        shadowOf(connectivity).setDefaultNetworkActive(true)
        assertNotNull(connectivity.activeNetwork)
        shadowOf(app).checkActivities(true)
        val launcherIntent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        Robolectric.buildActivity(MainActivity::class.java, launcherIntent)
            .create().use { controller ->
                val next = shadowOf(controller.get()).nextStartedActivity
                assertEquals(ComponentName(app, OfflineActivity::class.java), next.component)
            }
    }
}
