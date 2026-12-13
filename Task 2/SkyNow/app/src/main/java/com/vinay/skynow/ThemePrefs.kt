package com.vinay.skynow

import android.app.Application
import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

/** Remembers the user's light/dark choice between launches. */
object ThemePrefs {
    private const val FILE = "skynow_prefs"
    private const val KEY_NIGHT_MODE = "night_mode"

    fun load(context: Context): Int =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .getInt(KEY_NIGHT_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)

    fun save(context: Context, mode: Int) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_NIGHT_MODE, mode)
            .apply()
    }
}

class SkyNowApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppCompatDelegate.setDefaultNightMode(ThemePrefs.load(this))
    }
}
