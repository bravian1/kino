package com.kino.app.core

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

object KinoPrefs {
    const val NAME = "kino_prefs"
    const val AUTO_PIP_ON_HOME = "auto_pip_on_home"
    const val ADBLOCK_NOTICE_SEEN = "adblock_notice_seen"

    fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    fun isAutoPipOnHomeEnabled(context: Context): Boolean =
        prefs(context).getBoolean(AUTO_PIP_ON_HOME, true)

    fun setAutoPipOnHomeEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit { putBoolean(AUTO_PIP_ON_HOME, enabled) }
    }
}
