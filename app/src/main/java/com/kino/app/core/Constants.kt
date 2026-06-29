package com.kino.app.core

enum class MediaType(val value: String) {
    MOVIE("movie"),
    TV("tv");

    companion object {
        fun from(value: String): MediaType =
            entries.firstOrNull { it.value.equals(value, ignoreCase = true) } ?: MOVIE
    }
}

object TmdbImage {
    const val BASE_URL = "https://image.tmdb.org/t/p/"
    const val POSTER_W500 = "w500"
    const val BACKDROP_W1280 = "w1280"
    const val PROFILE_W185 = "w185"
    const val STILL_W300 = "w300"
}

fun posterUrl(path: String?): String? =
    path?.let { "${TmdbImage.BASE_URL}${TmdbImage.POSTER_W500}$it" }

fun backdropUrl(path: String?): String? =
    path?.let { "${TmdbImage.BASE_URL}${TmdbImage.BACKDROP_W1280}$it" }

fun profileUrl(path: String?): String? =
    path?.let { "${TmdbImage.BASE_URL}${TmdbImage.PROFILE_W185}$it" }

fun stillUrl(path: String?): String? =
    path?.let { "${TmdbImage.BASE_URL}${TmdbImage.STILL_W300}$it" }
