package com.samvex.browser.app

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatDelegate
import androidx.preference.PreferenceManager
import com.samvex.browser.crash.CrashHandler
import com.samvex.browser.settings.datasaver.DataSaverMode
import com.samvex.browser.util.LocaleHelper
import com.samvex.browser.ui.theme.SystemDarkState
import com.samvex.browser.util.loadMeasurementSystemPreference
import java.lang.ref.WeakReference
import com.samvex.browser.ui.theme.AppearancePrefs
import com.samvex.browser.util.get
import com.samvex.browser.browser.network.NetworkSwitchMonitor
import com.samvex.browser.downloads.SamvexDownloadManager
import com.samvex.browser.privacy.PrivacyGuard
import com.samvex.browser.widget.DownloadsWidgetUpdater
import com.samvex.browser.widget.SearchWidgetUpdater
import com.samvex.browser.quiver.QuiverGuardAutoUpdater

class SamvexApplication : Application() {

    private var _currentActivity: WeakReference<Activity>? = null
    val currentActivity: Activity? get() = _currentActivity?.get()

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(LocaleHelper.wrapContext(base))
    }

    override fun onCreate() {
        super.onCreate()
        CrashHandler.install(this)
        applyNightMode()
        SystemDarkState.install(this)
        loadMeasurementSystemPreference(this)
        DataSaverMode.register(this)
        NetworkSwitchMonitor.register(this)
        PrivacyGuard.install(this)
        SearchWidgetUpdater.install(this)
        DownloadsWidgetUpdater.install(this)
        SamvexDownloadManager.init(this)
        QuiverGuardAutoUpdater.schedule(this)
        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
            override fun onActivityStarted(activity: Activity) {}
            override fun onActivityResumed(activity: Activity) {
                _currentActivity = WeakReference(activity)
            }
            override fun onActivityPaused(activity: Activity) {
                if (_currentActivity?.get() === activity) _currentActivity = null
            }
            override fun onActivityStopped(activity: Activity) {}
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {
                if (_currentActivity?.get() === activity) _currentActivity = null
            }
        })
    }

    fun applyNightMode() {
        val prefs = PreferenceManager.getDefaultSharedPreferences(this)
        val theme = prefs[AppearancePrefs.THEME]
        AppCompatDelegate.setDefaultNightMode(
            when (theme) {
                "dark" -> AppCompatDelegate.MODE_NIGHT_YES
                "light" -> AppCompatDelegate.MODE_NIGHT_NO
                else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
        )
    }
}
