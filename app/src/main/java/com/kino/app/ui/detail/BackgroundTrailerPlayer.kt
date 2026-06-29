package com.kino.app.ui.detail

import android.annotation.SuppressLint
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.kino.app.core.MediaType
import com.kino.app.core.backdropUrl
import kotlinx.coroutines.delay

private const val TRAILER_AUTOPLAY_DELAY_MS = 5_000L

internal class TrailerPlaybackState(
    val isPlaying: Boolean,
    val muted: Boolean,
    val startNow: (withSound: Boolean) -> Unit
)

@Composable
internal fun rememberTrailerPlayback(
    trailerKey: String?,
    mediaType: MediaType
): TrailerPlaybackState {
    var isPlaying by remember(trailerKey) { mutableStateOf(false) }
    var muted by remember(trailerKey) { mutableStateOf(true) }

    LaunchedEffect(trailerKey, mediaType) {
        isPlaying = false
        muted = true
        if (mediaType == MediaType.MOVIE && !trailerKey.isNullOrBlank()) {
            delay(TRAILER_AUTOPLAY_DELAY_MS)
            isPlaying = true
        }
    }

    val startNow: (Boolean) -> Unit = { withSound ->
        if (!trailerKey.isNullOrBlank()) {
            muted = !withSound
            isPlaying = true
        }
    }

    return TrailerPlaybackState(
        isPlaying = isPlaying,
        muted = muted,
        startNow = startNow
    )
}

@Composable
internal fun CinematicBackdrop(
    backdropPath: String?,
    posterPath: String?,
    title: String,
    trailerKey: String?,
    isTrailerPlaying: Boolean,
    trailerMuted: Boolean,
    modifier: Modifier = Modifier
) {
    val backdrop = backdropUrl(backdropPath ?: posterPath)

    Crossfade(
        targetState = isTrailerPlaying && !trailerKey.isNullOrBlank(),
        animationSpec = tween(800),
        label = "backdropTrailerCrossfade",
        modifier = modifier
    ) { playing ->
        if (playing) {
            BackgroundTrailerPlayer(
                videoKey = trailerKey!!,
                muted = trailerMuted,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            AsyncImage(
                model = backdrop,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun BackgroundTrailerPlayer(
    videoKey: String,
    muted: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val baseUrl = remember { "https://${context.packageName}/" }
    val html = remember(videoKey, muted, baseUrl) {
        buildYoutubeBackgroundHtml(videoKey, muted, baseUrl)
    }

    val webView = remember(videoKey) {
        WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.loadWithOverviewMode = true
            settings.useWideViewPort = true
            setBackgroundColor(Color.BLACK)
            isFocusable = false
            isFocusableInTouchMode = false
            isClickable = false
            isLongClickable = false
            setLayerType(View.LAYER_TYPE_HARDWARE, null)

            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: android.webkit.WebResourceRequest?
                ): Boolean = true
            }
        }
    }

    DisposableEffect(webView) {
        onDispose {
            webView.stopLoading()
            webView.loadUrl("about:blank")
            webView.destroy()
        }
    }

    LaunchedEffect(html) {
        webView.loadDataWithBaseURL(
            baseUrl,
            html,
            "text/html",
            "UTF-8",
            null
        )
    }

    AndroidView(
        factory = { webView },
        modifier = modifier
    )
}

private fun buildYoutubeBackgroundHtml(videoKey: String, muted: Boolean, origin: String): String {
    val muteParam = if (muted) "1" else "0"
    val encodedOrigin = java.net.URLEncoder.encode(origin.trimEnd('/'), "UTF-8")
    return """
        <!DOCTYPE html>
        <html>
        <head>
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <meta name="referrer" content="strict-origin-when-cross-origin">
            <style>
                html, body {
                    margin: 0;
                    padding: 0;
                    width: 100%;
                    height: 100%;
                    overflow: hidden;
                    background: #000;
                }
                .frame-wrap {
                    position: fixed;
                    inset: 0;
                    overflow: hidden;
                }
                iframe {
                    position: absolute;
                    top: 50%;
                    left: 50%;
                    width: 300%;
                    height: 300%;
                    transform: translate(-50%, -50%);
                    border: 0;
                    pointer-events: none;
                }
            </style>
        </head>
        <body>
            <div class="frame-wrap">
                <iframe
                    src="https://www.youtube.com/embed/$videoKey?autoplay=1&mute=$muteParam&controls=0&rel=0&modestbranding=1&playsinline=1&loop=1&playlist=$videoKey&iv_load_policy=3&disablekb=1&fs=0&enablejsapi=1&origin=$encodedOrigin"
                    allow="autoplay; encrypted-media; picture-in-picture"
                    referrerpolicy="strict-origin-when-cross-origin">
                </iframe>
            </div>
        </body>
        </html>
    """.trimIndent()
}
