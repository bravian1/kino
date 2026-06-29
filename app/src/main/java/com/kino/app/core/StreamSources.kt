package com.kino.app.core

data class StreamSource(
    val id: String,
    val displayName: String,
    val movieUrl: (Int) -> String,
    val tvUrl: (Int, Int, Int) -> String,
    val allowedHosts: Set<String>
)

object StreamSources {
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
        movieUrl = { id -> "https://www.vidcore.org/embed/movie/$id" },
        tvUrl = { id, season, episode ->
            "https://www.vidcore.org/embed/tv/$id/$season/$episode"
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

    val VIDZEE = StreamSource(
        id = "vidzee",
        displayName = "VidZee",
        movieUrl = { id -> "https://player.vidzee.wtf/embed/movie/$id" },
        tvUrl = { id, season, episode ->
            "https://player.vidzee.wtf/embed/tv/$id/$season/$episode"
        },
        allowedHosts = hosts("player.vidzee.wtf", "vidzee.wtf")
    )

    val VIDZEE_V2 = StreamSource(
        id = "vidzee_v2",
        displayName = "VidZee V2",
        movieUrl = { id -> "https://player.vidzee.wtf/v2/embed/movie/$id" },
        tvUrl = { id, season, episode ->
            "https://player.vidzee.wtf/v2/embed/tv/$id/$season/$episode"
        },
        allowedHosts = hosts("player.vidzee.wtf", "vidzee.wtf")
    )

    val VIDEASY = StreamSource(
        id = "videasy",
        displayName = "Videasy",
        movieUrl = { id -> "https://player.videasy.net/movie/$id" },
        tvUrl = { id, season, episode ->
            "https://player.videasy.net/tv/$id/$season/$episode"
        },
        allowedHosts = hosts("player.videasy.net", "videasy.net", "videasy.to", "api.videasy.net")
    )

    val VIDSRC = StreamSource(
        id = "vidsrc",
        displayName = "VidSrc",
        movieUrl = { id -> "https://vidsrc.me/embed/movie?tmdb=$id" },
        tvUrl = { id, season, episode ->
            "https://vidsrc.me/embed/tv?tmdb=$id&season=$season&episode=$episode"
        },
        allowedHosts = hosts("vidsrc.me", "vidsrc.net", "vidsrc.xyz", "vidsrc.rip", "vidsrc.cc")
    )

    val VIDSRC_TO = StreamSource(
        id = "vidsrc_to",
        displayName = "VidSrc.to",
        movieUrl = { id -> "https://vidsrc.to/embed/movie/$id" },
        tvUrl = { id, season, episode ->
            "https://vidsrc.to/embed/tv/$id/$season/$episode"
        },
        allowedHosts = hosts("vidsrc.to", "vidsrc.cc", "vidsrc.me")
    )

    val VIDFAST = StreamSource(
        id = "vidfast",
        displayName = "VidFast",
        movieUrl = { id -> "https://vidfast.pro/movie/$id?autoPlay=true" },
        tvUrl = { id, season, episode ->
            "https://vidfast.pro/tv/$id/$season/$episode?autoPlay=true"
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

    private fun hosts(vararg domains: String): Set<String> = domains.toSet()
}
