package com.kino.app.ui.player

import android.annotation.SuppressLint
import android.app.PictureInPictureParams
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.os.Build
import android.util.Rational
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.edit
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.kino.app.R
import com.kino.app.core.AdBlocker
import com.kino.app.core.KinoPrefs
import com.kino.app.core.MediaType
import com.kino.app.core.StreamSource
import com.kino.app.core.StreamSources
import com.kino.app.core.findActivity
import com.kino.app.core.isTvDevice
import com.kino.app.ui.components.ActionChip
import com.kino.app.ui.theme.KinoAccent
import com.kino.app.ui.theme.KinoBackground
import com.kino.app.ui.theme.KinoScrim
import com.kino.app.ui.theme.KinoTextPrimary
import com.kino.app.ui.theme.KinoTextSecondary
import kotlinx.coroutines.delay

private enum class PlayerStatus { LOADING, PLAYING, ALL_FAILED }

private const val LOAD_TIMEOUT_MS = 15_000L
private const val IMMERSE_DELAY_MS = 4_000L
private const val CONTROLS_AUTO_HIDE_MS = 5_000L
private const val REMOTE_SEEK_SECONDS = 10

/** Bridges Activity PiP/leave callbacks to the active player composable. */
object PipController {
    var onUserLeave: (() -> Unit)? = null
    var onPipChanged: ((Boolean) -> Unit)? = null
}

private fun enterPip(activity: android.app.Activity?) {
    if (activity == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    if (!activity.packageManager.hasSystemFeature(
            android.content.pm.PackageManager.FEATURE_PICTURE_IN_PICTURE
        )
    ) return
    runCatching {
        val params = PictureInPictureParams.Builder()
            .setAspectRatio(Rational(16, 9))
            .build()
        activity.enterPictureInPictureMode(params)
    }
}

private fun playerBootstrapScript(): String = """
    (function() {
      try {
        document.documentElement.tabIndex = 0;
        if (document.body) document.body.tabIndex = 0;
        window.focus();

        if (!window.__kinoVidZeeEventsInstalled) {
          window.__kinoVidZeeEventsInstalled = true;
          window.addEventListener('message', function(event) {
            if (event.origin !== 'https://player.vidzee.wtf') return;
            if (!event.data || (event.data.type !== 'PLAYER_EVENT' && event.data.type !== 'MEDIA_DATA')) return;

            try {
              localStorage.setItem('kino:lastVidZeeEvent', JSON.stringify(event.data));
            } catch (_) {}
          });
        }
      } catch (_) {}
    })();
""".trimIndent()

private fun playerCommandScript(command: String): String = """
    (function() {
      const command = "$command";
      const seekSeconds = $REMOTE_SEEK_SECONDS;

      function findVideo(root) {
        if (!root) return null;
        try {
          const videos = Array.from(root.querySelectorAll ? root.querySelectorAll('video') : []);
          const playable = videos.find(function(video) {
            return video.readyState > 0 || Number.isFinite(video.duration);
          });
          if (playable) return playable;

          const nodes = Array.from(root.querySelectorAll ? root.querySelectorAll('*') : []);
          for (const node of nodes) {
            if (node.shadowRoot) {
              const shadowVideo = findVideo(node.shadowRoot);
              if (shadowVideo) return shadowVideo;
            }
          }
        } catch (_) {}
        return null;
      }

      function controlVideo(video) {
        try {
          if (command === 'toggle') {
            if (video.paused) {
              const promise = video.play();
              if (promise && promise.catch) promise.catch(function() {});
            } else {
              video.pause();
            }
            return true;
          }
          if (command === 'play') {
            const promise = video.play();
            if (promise && promise.catch) promise.catch(function() {});
            return true;
          }
          if (command === 'pause') {
            video.pause();
            return true;
          }
          if (command === 'seekBack') {
            video.currentTime = Math.max(0, (video.currentTime || 0) - seekSeconds);
            return true;
          }
          if (command === 'seekForward') {
            const duration = Number.isFinite(video.duration) ? video.duration : Infinity;
            video.currentTime = Math.min(duration, (video.currentTime || 0) + seekSeconds);
            return true;
          }
        } catch (_) {}
        return false;
      }

      function dispatchKeyboardFallback() {
        let key = ' ';
        let code = 'Space';
        let keyCode = 32;

        if (command === 'seekBack') {
          key = 'ArrowLeft';
          code = 'ArrowLeft';
          keyCode = 37;
        } else if (command === 'seekForward') {
          key = 'ArrowRight';
          code = 'ArrowRight';
          keyCode = 39;
        } else if (command === 'play') {
          key = 'k';
          code = 'KeyK';
          keyCode = 75;
        } else if (command === 'pause') {
          key = 'k';
          code = 'KeyK';
          keyCode = 75;
        }

        const options = {
          key: key,
          code: code,
          keyCode: keyCode,
          which: keyCode,
          bubbles: true,
          cancelable: true
        };
        const targets = [document.activeElement, document.body, document, window].filter(Boolean);
        targets.forEach(function(target) {
          try {
            target.dispatchEvent(new KeyboardEvent('keydown', options));
            target.dispatchEvent(new KeyboardEvent('keyup', options));
          } catch (_) {}
        });
        return true;
      }

      const video = findVideo(document);
      if (video && controlVideo(video)) return true;
      return dispatchKeyboardFallback();
    })();
""".trimIndent()

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PlayerScreen(
    mediaType: MediaType,
    tmdbId: Int,
    season: Int,
    episode: Int,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    initialSourceId: String? = null
) {
    val context = LocalContext.current
    val isTv = remember { context.isTvDevice() }
    val sources = remember { StreamSources.all }

    val startIndex = remember(initialSourceId) {
        sources.indexOfFirst { it.id == StreamSources.fromId(initialSourceId).id }.coerceAtLeast(0)
    }

    var activeIndex by rememberSaveable { mutableIntStateOf(startIndex) }
    var failedCount by remember { mutableIntStateOf(0) }
    var status by remember { mutableStateOf(PlayerStatus.LOADING) }
    var attempt by remember { mutableIntStateOf(0) }
    var menuExpanded by remember { mutableStateOf(false) }
    var isInPipMode by remember { mutableStateOf(false) }
    var showControls by remember { mutableStateOf(true) }
    val prefs = remember { KinoPrefs.prefs(context) }
    var autoPipOnHome by remember {
        mutableStateOf(KinoPrefs.isAutoPipOnHomeEnabled(context))
    }
    val pipSupported = remember {
        !isTv && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            context.packageManager.hasSystemFeature(
                android.content.pm.PackageManager.FEATURE_PICTURE_IN_PICTURE
            )
    }

    val source = sources[activeIndex]
    val embedUrl = remember(mediaType, tmdbId, season, episode, source) {
        when (mediaType) {
            MediaType.MOVIE -> source.movieUrl(tmdbId)
            MediaType.TV -> source.tvUrl(tmdbId, season, episode)
        }
    }

    // --- Immersive fullscreen on phones and TV ---
    DisposableEffect(Unit) {
        val activity = context.findActivity()
        val window = activity?.window
        val previousOrientation = activity?.requestedOrientation
        if (!isTv && activity != null) {
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        }
        if (window != null) {
            WindowCompat.setDecorFitsSystemWindows(window, false)
            val controller = WindowInsetsControllerCompat(window, window.decorView)
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            if (!isTv && activity != null) {
                activity.requestedOrientation =
                    previousOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
            if (window != null) {
                WindowCompat.setDecorFitsSystemWindows(window, true)
                WindowInsetsControllerCompat(window, window.decorView)
                    .show(WindowInsetsCompat.Type.systemBars())
                window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }
    }

    // Picture-in-Picture (phones only): track mode + auto-enter when leaving the app while playing.
    val autoPipOnHomeState = rememberUpdatedState(autoPipOnHome)

    // Latest-value holder so the once-created WebView clients always call current logic.
    val onMainFrameFailure = rememberUpdatedState {
        if (status != PlayerStatus.ALL_FAILED) {
            failedCount += 1
            if (failedCount >= sources.size) {
                status = PlayerStatus.ALL_FAILED
            } else {
                activeIndex = (activeIndex + 1) % sources.size
            }
        }
    }
    val onPageOk = rememberUpdatedState {
        if (status == PlayerStatus.LOADING) status = PlayerStatus.PLAYING
    }
    val onRevealControls = rememberUpdatedState { showControls = true }
    val playerStatusState = rememberUpdatedState(status)
    val showControlsState = rememberUpdatedState(showControls)
    val menuExpandedState = rememberUpdatedState(menuExpanded)

    DisposableEffect(pipSupported) {
        val activity = context.findActivity()
        if (pipSupported && activity != null) {
            PipController.onUserLeave = {
                if (autoPipOnHomeState.value &&
                    playerStatusState.value == PlayerStatus.PLAYING
                ) {
                    enterPip(activity)
                }
            }
            PipController.onPipChanged = { inPip -> isInPipMode = inPip }
        }
        onDispose {
            PipController.onUserLeave = null
            PipController.onPipChanged = null
        }
    }

    LaunchedEffect(status, menuExpanded) {
        if (status == PlayerStatus.PLAYING && !menuExpanded) {
            delay(IMMERSE_DELAY_MS)
            if (status == PlayerStatus.PLAYING && !menuExpanded) {
                showControls = false
            }
        } else if (status != PlayerStatus.PLAYING) {
            showControls = true
        }
    }

    LaunchedEffect(showControls, menuExpanded, status) {
        if (showControls && status == PlayerStatus.PLAYING && !menuExpanded) {
            delay(CONTROLS_AUTO_HIDE_MS)
            if (status == PlayerStatus.PLAYING && !menuExpanded) {
                showControls = false
            }
        }
    }

    var customView by remember { mutableStateOf<View?>(null) }
    var customViewCallback by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }

    val webView = remember {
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
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(false)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                settings.safeBrowsingEnabled = true
            }
            setBackgroundColor(Color.BLACK)
            isFocusable = true
            isFocusableInTouchMode = true

            fun runPlayerCommand(command: String): Boolean {
                if (playerStatusState.value != PlayerStatus.PLAYING || menuExpandedState.value) {
                    return false
                }
                onRevealControls.value()
                evaluateJavascript(playerCommandScript(command), null)
                return true
            }

            fun handleRemoteKey(keyCode: Int, event: KeyEvent): Boolean {
                val command = when (keyCode) {
                    KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
                    KeyEvent.KEYCODE_HEADSETHOOK,
                    KeyEvent.KEYCODE_SPACE,
                    KeyEvent.KEYCODE_BUTTON_A,
                    KeyEvent.KEYCODE_DPAD_CENTER,
                    KeyEvent.KEYCODE_ENTER -> "toggle"
                    KeyEvent.KEYCODE_MEDIA_PLAY -> "play"
                    KeyEvent.KEYCODE_MEDIA_PAUSE -> "pause"
                    KeyEvent.KEYCODE_DPAD_LEFT,
                    KeyEvent.KEYCODE_MEDIA_REWIND -> "seekBack"
                    KeyEvent.KEYCODE_DPAD_RIGHT,
                    KeyEvent.KEYCODE_MEDIA_FAST_FORWARD -> "seekForward"
                    else -> null
                }

                if (command != null) {
                    if (event.action == KeyEvent.ACTION_DOWN) {
                        return runPlayerCommand(command)
                    }
                    return event.action == KeyEvent.ACTION_UP &&
                        playerStatusState.value == PlayerStatus.PLAYING &&
                        !menuExpandedState.value
                }

                if (event.action == KeyEvent.ACTION_DOWN &&
                    playerStatusState.value == PlayerStatus.PLAYING
                ) {
                    when (keyCode) {
                        KeyEvent.KEYCODE_DPAD_UP -> {
                            onRevealControls.value()
                            return true
                        }
                    }
                }

                return false
            }

            setOnTouchListener { _, event ->
                if (event.action == MotionEvent.ACTION_DOWN &&
                    playerStatusState.value == PlayerStatus.PLAYING
                ) {
                    onRevealControls.value()
                }
                false
            }
            setOnKeyListener { _, keyCode, event ->
                if (handleRemoteKey(keyCode, event)) return@setOnKeyListener true

                if (event.action == KeyEvent.ACTION_DOWN &&
                    !showControlsState.value &&
                    playerStatusState.value == PlayerStatus.PLAYING
                ) {
                    when (keyCode) {
                        KeyEvent.KEYCODE_DPAD_CENTER,
                        KeyEvent.KEYCODE_ENTER,
                        KeyEvent.KEYCODE_DPAD_UP -> {
                            onRevealControls.value()
                            true
                        }
                        else -> false
                    }
                } else {
                    false
                }
            }

            webChromeClient = object : WebChromeClient() {
                override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                    view?.isFocusable = true
                    view?.isFocusableInTouchMode = true
                    view?.setOnKeyListener { _, keyCode, event -> handleRemoteKey(keyCode, event) }
                    view?.requestFocus()
                    customView = view
                    customViewCallback = callback
                }

                override fun onHideCustomView() {
                    customView = null
                    customViewCallback = null
                }

                override fun onCreateWindow(
                    view: WebView?,
                    isDialog: Boolean,
                    isUserGesture: Boolean,
                    resultMsg: android.os.Message?
                ): Boolean = false
            }

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    val url = request?.url ?: return false
                    val scheme = url.scheme.orEmpty()
                    // Block non-web schemes (market://, intent://, tel:, etc. used by ad redirects)
                    if (scheme != "http" && scheme != "https") return true
                    // Block ad/redirect navigations of the main frame
                    if (request.isForMainFrame && AdBlocker.shouldBlock(url.toString())) return true
                    return false
                }

                override fun shouldInterceptRequest(
                    view: WebView?,
                    request: WebResourceRequest?
                ): WebResourceResponse? {
                    val url = request?.url?.toString()
                    return if (AdBlocker.shouldBlock(url)) AdBlocker.blockedResponse() else null
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    if (url != null && url != "about:blank") {
                        view?.evaluateJavascript(playerBootstrapScript(), null)
                        onPageOk.value()
                    }
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?
                ) {
                    if (request?.isForMainFrame == true) onMainFrameFailure.value()
                }

                override fun onReceivedHttpError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    errorResponse: WebResourceResponse?
                ) {
                    val code = errorResponse?.statusCode ?: 0
                    if (request?.isForMainFrame == true && code >= 400) onMainFrameFailure.value()
                }
            }
        }
    }

    // Load (or reload) whenever the active source / attempt changes, with a stall watchdog.
    LaunchedEffect(activeIndex, attempt) {
        status = PlayerStatus.LOADING
        webView.stopLoading()
        webView.loadUrl(embedUrl)
        delay(LOAD_TIMEOUT_MS)
        if (status == PlayerStatus.LOADING) onMainFrameFailure.value()
    }

    LaunchedEffect(status, showControls) {
        if (status == PlayerStatus.PLAYING && !showControls) {
            webView.requestFocus()
        }
    }

    fun exitFullscreenVideo(): Boolean {
        if (customView != null) {
            customViewCallback?.onCustomViewHidden()
            customView = null
            customViewCallback = null
            return true
        }
        return false
    }

    BackHandler { if (!exitFullscreenVideo()) onBack() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(KinoBackground)
    ) {
        // The WebView lives in a single controlled container that fills the screen.
        AndroidView(
            factory = { container ->
                FrameLayout(container).apply {
                    setBackgroundColor(Color.BLACK)
                    (webView.parent as? ViewGroup)?.removeView(webView)
                    addView(webView)
                }
            },
            modifier = Modifier.fillMaxSize(),
            update = { frame ->
                val fsView = customView
                if (fsView != null) {
                    if (fsView.parent !== frame) {
                        (fsView.parent as? ViewGroup)?.removeView(fsView)
                        webView.visibility = View.GONE
                        frame.addView(
                            fsView,
                            FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                        )
                    }
                } else {
                    if (frame.childCount > 1) {
                        // Remove a stale fullscreen view if present
                        for (i in frame.childCount - 1 downTo 0) {
                            if (frame.getChildAt(i) !== webView) frame.removeViewAt(i)
                        }
                    }
                    webView.visibility = View.VISIBLE
                }
            }
        )

        if (status == PlayerStatus.LOADING && !isInPipMode) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(color = KinoAccent)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.trying_server, StreamSources.displayLabel(activeIndex)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = KinoTextSecondary
                )
            }
        }

        if (status == PlayerStatus.ALL_FAILED && !isInPipMode) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.all_servers_failed),
                    style = MaterialTheme.typography.titleMedium,
                    color = KinoTextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                ActionChip(
                    text = stringResource(R.string.retry),
                    onClick = {
                        failedCount = 0
                        attempt += 1
                    }
                )
            }
        }

        // Auto-hiding top overlay: back + server menu. Hidden during immersive playback.
        AnimatedVisibility(
            visible = !isInPipMode && showControls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopStart)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(KinoScrim, androidx.compose.ui.graphics.Color.Transparent))
                    )
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { if (!exitFullscreenVideo()) onBack() }) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back),
                        tint = androidx.compose.ui.graphics.Color.White
                    )
                }
                Text(
                    text = StreamSources.displayLabel(activeIndex),
                    style = MaterialTheme.typography.labelLarge,
                    color = KinoTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                if (pipSupported) {
                    IconButton(onClick = { enterPip(context.findActivity()) }) {
                        Icon(
                            Icons.Filled.PictureInPictureAlt,
                            contentDescription = stringResource(R.string.picture_in_picture),
                            tint = androidx.compose.ui.graphics.Color.White
                        )
                    }
                }
                Box {
                    IconButton(onClick = {
                        showControls = true
                        menuExpanded = true
                    }) {
                        Icon(
                            Icons.Filled.Cloud,
                            contentDescription = stringResource(R.string.switch_server),
                            tint = androidx.compose.ui.graphics.Color.White
                        )
                    }
                    ServerMenu(
                        expanded = menuExpanded,
                        sources = sources,
                        currentId = source.id,
                        autoPipOnHome = autoPipOnHome,
                        showAutoPipToggle = pipSupported,
                        onDismiss = { menuExpanded = false },
                        onSelect = { index ->
                            menuExpanded = false
                            failedCount = 0
                            if (index == activeIndex) attempt += 1 else activeIndex = index
                        },
                        onAutoPipToggle = { enabled ->
                            autoPipOnHome = enabled
                            prefs.edit { putBoolean(KinoPrefs.AUTO_PIP_ON_HOME, enabled) }
                        }
                    )
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            customViewCallback?.onCustomViewHidden()
            webView.stopLoading()
            (webView.parent as? ViewGroup)?.removeView(webView)
            webView.destroy()
        }
    }
}

@Composable
private fun ServerMenu(
    expanded: Boolean,
    sources: List<StreamSource>,
    currentId: String,
    autoPipOnHome: Boolean,
    showAutoPipToggle: Boolean,
    onDismiss: () -> Unit,
    onSelect: (Int) -> Unit,
    onAutoPipToggle: (Boolean) -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        modifier = Modifier.background(KinoBackground)
    ) {
        sources.forEachIndexed { index, source ->
            val selected = source.id == currentId
            DropdownMenuItem(
                text = {
                    Text(
                        text = StreamSources.displayLabel(index),
                        color = if (selected) KinoAccent else KinoTextPrimary
                    )
                },
                leadingIcon = {
                    if (selected) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = KinoAccent)
                    } else {
                        Spacer(modifier = Modifier.width(24.dp))
                    }
                },
                onClick = { onSelect(index) }
            )
        }
        if (showAutoPipToggle) {
            DropdownMenuItem(
                text = {
                    Text(
                        text = stringResource(R.string.pip_auto_home),
                        color = KinoTextPrimary
                    )
                },
                leadingIcon = {
                    if (autoPipOnHome) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = KinoAccent)
                    } else {
                        Spacer(modifier = Modifier.width(24.dp))
                    }
                },
                onClick = { onAutoPipToggle(!autoPipOnHome) }
            )
        }
    }
}
