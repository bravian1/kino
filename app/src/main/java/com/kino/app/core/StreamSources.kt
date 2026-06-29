package com.kino.app.core

data class StreamSource(
    val id: String,
    val displayName: String,
    val movieUrl: (Int) -> String,
    val tvUrl: (Int, Int, Int) -> String,
    val allowedHosts: Set<String>
)

object StreamSources {
    private fun withParams(base: String, params: Map<String, String>): String {
        if (params.isEmpty()) return base
        val separator = if (base.contains('?')) '&' else '?'
        return base + separator + params.entries.joinToString("&") { "${it.key}=${it.value}" }
    }

    /** VidZee-style params (Nova / default provider). */
    private val vidzeeParams = mapOf("autoplay" to "1", "sub" to "en")

    /** VidCore-style params (Kiwi). */
    private val vidcoreParams = mapOf("autoPlay" to "true", "sub" to "en")

    /** VidSrc-style params. */
    private val vidsrcParams = mapOf("autoplay" to "1", "ds_lang" to "en")

    /** VidFast already sets autoPlay in the path; append subtitle lang. */
    private val vidfastExtra = mapOf("sub" to "en")

    val VIDNEST = StreamSource(
        id = "vidnest",
        displayName = "VidNest",
        movieUrl = { id -> "https://vidnest.fun/movie/$id" },
        tvUrl = { id, season, episode -> "https://vidnest.fun/tv/$id/$season/$episode" },
        allowedHosts = hosts("vidnest.fun")
    )

    val VIDCORE = StreamSource(
        id = "vidcore",
        displayName = "VidCore",
        movieUrl = { id ->
            withParams("https://www.vidcore.org/embed/movie/$id", vidcoreParams)
        },
        tvUrl = { id, season, episode ->
            withParams(
                "https://www.vidcore.org/embed/tv/$id/$season/$episode",
                vidcoreParams
            )
        },
        allowedHosts = hosts("vidcore.org", "vidcore.net", "vidcore.created.app")
    )

    val MOVIESAPI = StreamSource(
        id = "moviesapi",
        displayName = "MoviesAPI",
        movieUrl = { id -> "https://moviesapi.to/movie/$id" },
        tvUrl = { id, season, episode ->
            "https://moviesapi.to/tv/$id-$season-$episode"
        },
        allowedHosts = hosts("moviesapi.to")
    )

    val PEACHIFY = StreamSource(
        id = "peachify",
        displayName = "Peachify",
        movieUrl = { id -> "https://peachify.top/embed/movie/$id" },
        tvUrl = { id, season, episode ->
            "https://peachify.top/embed/tv/$id/$season/$episode"
        },
        allowedHosts = hosts("peachify.top")
    )

    val MOVIES111 = StreamSource(
        id = "111movies",
        displayName = "111Movies",
        movieUrl = { id -> "https://111movies.net/movie/$id" },
        tvUrl = { id, season, episode ->
            "https://111movies.net/tv/$id/$season/$episode"
        },
        allowedHosts = hosts("111movies.net", "111movies.com")
    )

    /** Codename "Nova" — default provider. Supports ?autoplay=1&sub=en */
    val VIDZEE = StreamSource(
        id = "vidzee",
        displayName = "VidZee",
        movieUrl = { id ->
            withParams("https://player.vidzee.wtf/embed/movie/$id", vidzeeParams)
        },
        tvUrl = { id, season, episode ->
            withParams(
                "https://player.vidzee.wtf/embed/tv/$id/$season/$episode",
                vidzeeParams
            )
        },
        allowedHosts = hosts("player.vidzee.wtf", "vidzee.wtf")
    )

    val VIDZEE_V2 = StreamSource(
        id = "vidzee_v2",
        displayName = "VidZee V2",
        movieUrl = { id ->
            withParams("https://player.vidzee.wtf/v2/embed/movie/$id", vidzeeParams)
        },
        tvUrl = { id, season, episode ->
            withParams(
                "https://player.vidzee.wtf/v2/embed/tv/$id/$season/$episode",
                vidzeeParams
            )
        },
        allowedHosts = hosts("player.vidzee.wtf", "vidzee.wtf")
    )

    val VIDEASY = StreamSource(
        id = "videasy",
        displayName = "Videasy",
        movieUrl = { id ->
            withParams("https://player.videasy.net/movie/$id", vidcoreParams)
        },
        tvUrl = { id, season, episode ->
            withParams(
                "https://player.videasy.net/tv/$id/$season/$episode",
                vidcoreParams
            )
        },
        allowedHosts = hosts("player.videasy.net", "videasy.net", "videasy.to", "api.videasy.net")
    )

    val VIDSRC = StreamSource(
        id = "vidsrc",
        displayName = "VidSrc",
        movieUrl = { id ->
            withParams("https://vidsrc.me/embed/movie?tmdb=$id", vidsrcParams)
        },
        tvUrl = { id, season, episode ->
            withParams(
                "https://vidsrc.me/embed/tv?tmdb=$id&season=$season&episode=$episode",
                vidsrcParams
            )
        },
        allowedHosts = hosts("vidsrc.me", "vidsrc.net", "vidsrc.xyz", "vidsrc.rip", "vidsrc.cc")
    )

    val VIDSRC_TO = StreamSource(
        id = "vidsrc_to",
        displayName = "VidSrc.to",
        movieUrl = { id ->
            withParams("https://vidsrc.to/embed/movie/$id", vidsrcParams)
        },
        tvUrl = { id, season, episode ->
            withParams(
                "https://vidsrc.to/embed/tv/$id/$season/$episode",
                vidsrcParams
            )
        },
        allowedHosts = hosts("vidsrc.to", "vidsrc.cc", "vidsrc.me")
    )

    val VIDFAST = StreamSource(
        id = "vidfast",
        displayName = "VidFast",
        movieUrl = { id ->
            withParams("https://vidfast.pro/movie/$id?autoPlay=true", vidfastExtra)
        },
        tvUrl = { id, season, episode ->
            withParams(
                "https://vidfast.pro/tv/$id/$season/$episode?autoPlay=true",
                vidfastExtra
            )
        },
        allowedHosts = hosts(
            "vidfast.pro",
            "vidfast.in",
            "vidfast.io",
            "vidfast.me",
            "vidfast.net",
            "vidfast.pm",
            "vidfast.xyz"
        )
    )

    val VIDLINK = StreamSource(
        id = "vidlink",
        displayName = "VidLink",
        movieUrl = { id -> "https://vidlink.pro/movie/$id" },
        tvUrl = { id, season, episode ->
            "https://vidlink.pro/tv/$id/$season/$episode"
        },
        allowedHosts = hosts("vidlink.pro")
    )

    val SUPEREMBED = StreamSource(
        id = "superembed",
        displayName = "SuperEmbed",
        movieUrl = { id -> "https://multiembed.mov/?video_id=$id&tmdb=1" },
        tvUrl = { id, season, episode ->
            "https://multiembed.mov/?video_id=$id&tmdb=1&s=$season&e=$episode"
        },
        allowedHosts = hosts("multiembed.mov", "multiembed.movdirect")
    )

    val default: StreamSource = VIDZEE

    val all: List<StreamSource> = listOf(
        VIDNEST,
        VIDCORE,
        MOVIESAPI,
        PEACHIFY,
        MOVIES111,
        VIDZEE,
        VIDZEE_V2,
        VIDEASY,
        VIDSRC,
        VIDSRC_TO,
        VIDFAST,
        VIDLINK,
        SUPEREMBED
    )

    fun fromId(id: String?): StreamSource =
        all.firstOrNull { it.id == id } ?: default

    // User-facing labels that hide the real provider behind neutral codenames.
    private val codenames = listOf(
        "Pluto", "Kiwi", "Mango", "Comet", "Maple", "Nova", "Orion",
        "Pebble", "Quartz", "Raven", "Saffron", "Tundra", "Vesper"
    )

    fun displayLabel(index: Int): String =
        codenames.getOrElse(index) { "Server ${index + 1}" }

    /** Maps a codename label back to the underlying provider id (e.g. Nova -> vidzee). */
    fun providerIdForIndex(index: Int): String? =
        all.getOrNull(index)?.id

    private fun hosts(vararg domains: String): Set<String> = domains.toSet()
}
