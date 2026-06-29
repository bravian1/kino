package com.kino.app.core

import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

fun openYouTubeTrailer(context: Context, videoKey: String) {
    val appIntent = Intent(Intent.ACTION_VIEW, "vnd.youtube:$videoKey".toUri())
    val webIntent = Intent(Intent.ACTION_VIEW, "https://www.youtube.com/watch?v=$videoKey".toUri())
    runCatching {
        context.startActivity(appIntent)
    }.getOrElse {
        context.startActivity(webIntent)
    }
}
