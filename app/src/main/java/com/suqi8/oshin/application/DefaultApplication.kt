package com.suqi8.oshin.application

import androidx.appcompat.app.AppCompatDelegate
import com.highcapable.yukihookapi.hook.factory.prefs
import com.highcapable.yukihookapi.hook.xposed.application.ModuleApplication
import dagger.hilt.android.HiltAndroidApp

/**
 * Hardened fork: no third-party SDK init (Umeng / ads / analytics removed).
 * SoftUpdate fully removed — scrub legacy GitHub PAT / auto-check / privacy prefs on launch.
 */
@HiltAndroidApp
class DefaultApplication : ModuleApplication() {

    override fun onCreate() {
        super.onCreate()
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        prefs("settings").edit {
            remove("github_pat")
            remove("privacy")
            remove("auto_check_update")
        }
    }
}
