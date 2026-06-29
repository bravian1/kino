package com.kino.app.core

import android.webkit.WebResourceResponse
import java.io.ByteArrayInputStream

/**
 * Lightweight host-based ad/tracker blocker for the embed WebView.
 *
 * Embed providers monetize via pop-unders, redirect ads, and third-party ad/tracker
 * scripts. We can't stop the iframe from existing, but we can refuse network requests
 * to known ad/analytics hosts and block new-window/popup attempts (handled in the player).
 */
object AdBlocker {

    private val blockedKeywords = listOf(
        "doubleclick", "googlesyndication", "googleadservices", "google-analytics",
        "googletagmanager", "googletagservices", "adservice", "adsystem",
        "adnxs", "adsterra", "adskeeper", "adservice", "popads", "popcash",
        "propellerads", "propeller", "exoclick", "exosrv", "juicyads", "trafficjunky",
        "hilltopads", "clickadu", "adcash", "mgid", "outbrain", "taboola",
        "onclickads", "onclkds", "clksite", "clickaine", "revcontent",
        "bidvertiser", "yllix", "adstart", "admaven", "ad-maven", "adsterra",
        "histats", "quantserve", "scorecardresearch", "moatads", "amplitude",
        "mixpanel", "segment.io", "sentry.io", "hotjar", "yandex.ru/metrika",
        "facebook.net", "fbcdn.net/signals", "/ads/", "/ad/", "adserver",
        "tsyndicate", "smartadserver", "popunder", "pop-under", "vidsrc-ads",
        "luckyforbet", "betteradsystem", "a-ads", "coinzilla", "cointraffic",
        "mc.yandex", "stats.wp.com", "banner", "advertising"
    )

    private val allowKeywords = listOf(
        "themoviedb", "tmdb", "image.tmdb"
    )

    fun shouldBlock(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val lower = url.lowercase()
        if (allowKeywords.any { lower.contains(it) }) return false
        return blockedKeywords.any { lower.contains(it) }
    }

    fun blockedResponse(): WebResourceResponse =
        WebResourceResponse(
            "text/plain",
            "utf-8",
            ByteArrayInputStream(ByteArray(0))
        )
}
