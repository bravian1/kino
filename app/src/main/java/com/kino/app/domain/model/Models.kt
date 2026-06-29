package com.kino.app.domain.model

import com.kino.app.core.MediaType

data class MediaItem(
    val id: Int,
    val mediaType: MediaType,
    val title: String,
    val overview: String,
    val posterPath: String?,
    val backdropPath: String?,
    val voteAverage: Double,
    val releaseDate: String?,
    val genreIds: List<Int> = emptyList()
)

data class CastMember(
    val id: Int,
    val name: String,
    val character: String,
    val profilePath: String?
)

data class Ratings(
    val imdb: String? = null,
    val rottenTomatoes: String? = null,
    val metacritic: String? = null,
    val tmdb: Double? = null
)

data class MediaDetail(
    val id: Int,
    val mediaType: MediaType,
    val title: String,
    val overview: String,
    val posterPath: String?,
    val backdropPath: String?,
    val releaseDate: String?,
    val runtime: Int?,
    val genres: List<String>,
    val cast: List<CastMember>,
    val ratings: Ratings,
    val imdbId: String?,
    val numberOfSeasons: Int? = null,
    val numberOfEpisodes: Int? = null,
    val seasons: List<SeasonInfo> = emptyList(),
    val trailerYouTubeKey: String? = null
)

data class SeasonInfo(
    val seasonNumber: Int,
    val name: String,
    val episodeCount: Int
)

data class EpisodeDetail(
    val episodeNumber: Int,
    val name: String,
    val overview: String,
    val stillPath: String?,
    val airDate: String?,
    val runtime: Int?,
    val voteAverage: Double
)

data class Genre(
    val id: Int,
    val name: String
)

data class WatchlistItem(
    val id: Int,
    val mediaType: MediaType,
    val title: String,
    val posterPath: String?,
    val isWatched: Boolean,
    val addedAt: Long
)
