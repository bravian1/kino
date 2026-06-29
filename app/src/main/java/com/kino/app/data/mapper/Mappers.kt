package com.kino.app.data.mapper

import com.kino.app.core.MediaType
import com.kino.app.data.remote.dto.OmdbResponseDto
import com.kino.app.data.remote.dto.TmdbCastDto
import com.kino.app.data.remote.dto.TmdbGenreDto
import com.kino.app.data.remote.dto.TmdbMediaDto
import com.kino.app.data.remote.dto.TmdbMovieDetailDto
import com.kino.app.data.remote.dto.TmdbTvDetailDto
import com.kino.app.domain.model.CastMember
import com.kino.app.domain.model.Genre
import com.kino.app.domain.model.MediaDetail
import com.kino.app.domain.model.MediaItem
import com.kino.app.domain.model.Ratings

fun TmdbMediaDto.toMediaItem(fallbackType: MediaType = MediaType.MOVIE): MediaItem? {
    val resolvedTitle = title ?: name ?: return null
    val type = mediaType?.let { MediaType.from(it) } ?: fallbackType
    return MediaItem(
        id = id,
        mediaType = type,
        title = resolvedTitle,
        overview = overview,
        posterPath = posterPath,
        backdropPath = backdropPath,
        voteAverage = voteAverage,
        releaseDate = releaseDate ?: firstAirDate,
        genreIds = genreIds.orEmpty()
    )
}

fun TmdbGenreDto.toGenre() = Genre(id = id, name = name)

fun TmdbCastDto.toCastMember() = CastMember(
    id = id,
    name = name,
    character = character,
    profilePath = profilePath
)

fun TmdbMovieDetailDto.toMediaDetail(ratings: Ratings) = MediaDetail(
    id = id,
    mediaType = MediaType.MOVIE,
    title = title,
    overview = overview,
    posterPath = posterPath,
    backdropPath = backdropPath,
    releaseDate = releaseDate,
    runtime = runtime,
    genres = genres.map { it.name },
    cast = credits?.cast?.take(20)?.map { it.toCastMember() }.orEmpty(),
    ratings = ratings.copy(tmdb = voteAverage),
    imdbId = externalIds?.imdbId
)

fun TmdbTvDetailDto.toMediaDetail(ratings: Ratings) = MediaDetail(
    id = id,
    mediaType = MediaType.TV,
    title = name,
    overview = overview,
    posterPath = posterPath,
    backdropPath = backdropPath,
    releaseDate = firstAirDate,
    runtime = null,
    genres = genres.map { it.name },
    cast = credits?.cast?.take(20)?.map { it.toCastMember() }.orEmpty(),
    ratings = ratings.copy(tmdb = voteAverage),
    imdbId = externalIds?.imdbId,
    numberOfSeasons = numberOfSeasons,
    numberOfEpisodes = numberOfEpisodes,
    seasons = seasons
        .filter { it.seasonNumber >= 1 && it.episodeCount > 0 }
        .sortedBy { it.seasonNumber }
        .map {
            com.kino.app.domain.model.SeasonInfo(
                seasonNumber = it.seasonNumber,
                name = it.name ?: "Season ${it.seasonNumber}",
                episodeCount = it.episodeCount
            )
        }
)

fun com.kino.app.data.remote.dto.TmdbEpisodeDto.toEpisodeDetail() =
    com.kino.app.domain.model.EpisodeDetail(
        episodeNumber = episodeNumber,
        name = name?.takeIf { it.isNotBlank() } ?: "Episode $episodeNumber",
        overview = overview,
        stillPath = stillPath,
        airDate = airDate,
        runtime = runtime,
        voteAverage = voteAverage
    )

fun OmdbResponseDto.toRatings(): Ratings {
    if (response != "True") return Ratings()
    val rt = ratings?.firstOrNull {
        it.Source.contains("Rotten Tomatoes", ignoreCase = true)
    }?.Value
    return Ratings(
        imdb = imdbRating?.takeIf { it != "N/A" },
        rottenTomatoes = rt?.takeIf { it != "N/A" },
        metacritic = metascore?.takeIf { it != "N/A" }
    )
}

fun MediaItem.toWatchlistEntity(isWatched: Boolean = false) =
    com.kino.app.data.local.WatchlistEntity(
        id = id,
        mediaType = mediaType.value,
        title = title,
        posterPath = posterPath,
        isWatched = isWatched,
        addedAt = System.currentTimeMillis()
    )

fun MediaDetail.toWatchlistEntity(isWatched: Boolean = false) =
    com.kino.app.data.local.WatchlistEntity(
        id = id,
        mediaType = mediaType.value,
        title = title,
        posterPath = posterPath,
        isWatched = isWatched,
        addedAt = System.currentTimeMillis()
    )
