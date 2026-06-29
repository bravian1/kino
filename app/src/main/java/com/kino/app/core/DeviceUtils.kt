package com.kino.app.core

import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration

fun Context.isTvDevice(): Boolean {
    val uiMode = resources.configuration.uiMode and Configuration.UI_MODE_TYPE_MASK
    val isTelevisionUi = uiMode == Configuration.UI_MODE_TYPE_TELEVISION
    val hasLeanback = packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
    return isTelevisionUi || hasLeanback
}
