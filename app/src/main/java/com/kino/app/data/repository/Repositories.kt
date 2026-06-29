package com.kino.app.data.repository

import com.kino.app.BuildConfig
import com.kino.app.core.MediaType
import com.kino.app.data.local.WatchlistDao
import com.kino.app.data.local.WatchlistEntity
import com.kino.app.data.mapper.toGenre
import com.kino.app.data.mapper.toMediaDetail
import com.kino.app.data.mapper.toEpisodeDetail
import com.kino.app.data.mapper.toMediaItem
import com.kino.app.data.mapper.toRatings
import com.kino.app.data.remote.OmdbService
import com.kino.app.data.remote.TmdbService
import com.kino.app.domain.model.Genre
import com.kino.app.domain.model.MediaDetail
import com.kino.app.domain.model.MediaItem
import com.kino.app.domain.model.Ratings
import com.kino.app.domain.model.WatchlistItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CatalogRepository @Inject constructor(
    private val tmdbService: TmdbService,
    private val omdbService: OmdbService
) {
    suspend fun getTrending(): List<MediaItem> =
        tmdbService.getTrending().results.mapNotNull { it.toMediaItem() }

    suspend fun getPopularMovies(): List<MediaItem> =
        tmdbService.getPopularMovies().results.mapNotNull { it.toMediaItem(MediaType.MOVIE) }

    suspend fun getPopularTv(): List<MediaItem> =
        tmdbService.getPopularTv().results.mapNotNull { it.toMediaItem(MediaType.TV) }

    suspend fun getTopRatedMovies(): List<MediaItem> =
        tmdbService.getTopRatedMovies().results.mapNotNull { it.toMediaItem(MediaType.MOVIE) }

    suspend fun getTopRatedTv(): List<MediaItem> =
        tmdbService.getTopRatedTv().results.mapNotNull { it.toMediaItem(MediaType.TV) }

    suspend fun getNowPlaying(): List<MediaItem> =
        tmdbService.getNowPlaying().results.mapNotNull { it.toMediaItem(MediaType.MOVIE) }

    suspend fun search(query: String): List<MediaItem> {
        if (query.isBlank()) return emptyList()
        return tmdbService.searchMulti(query).results
            .filter { it.mediaType == "movie" || it.mediaType == "tv" }
            .mapNotNull { it.toMediaItem() }
    }

    suspend fun getMovieGenres(): List<Genre> =
        tmdbService.getMovieGenres().genres.map { it.toGenre() }

    suspend fun getTvGenres(): List<Genre> =
        tmdbService.getTvGenres().genres.map { it.toGenre() }

    suspend fun discoverMovies(genreId: Int?, page: Int): List<MediaItem> =
        tmdbService.discoverMovies(genreIds = genreId?.toString(), page = page)
            .results.mapNotNull { it.toMediaItem(MediaType.MOVIE) }

    suspend fun discoverTv(genreId: Int?, page: Int): List<MediaItem> =
        tmdbService.discoverTv(genreIds = genreId?.toString(), page = page)
            .results.mapNotNull { it.toMediaItem(MediaType.TV) }

    suspend fun getDetail(id: Int, mediaType: MediaType): MediaDetail {
        val omdbKey = BuildConfig.OMDB_API_KEY
        return when (mediaType) {
            MediaType.MOVIE -> {
                val movie = tmdbService.getMovieDetail(id)
                val ratings = fetchOmdbRatings(movie.externalIds?.imdbId, omdbKey)
                    .copy(tmdb = movie.voteAverage)
                movie.toMediaDetail(ratings)
            }
            MediaType.TV -> {
                val tv = tmdbService.getTvDetail(id)
                val ratings = fetchOmdbRatings(tv.externalIds?.imdbId, omdbKey)
                    .copy(tmdb = tv.voteAverage)
                tv.toMediaDetail(ratings)
            }
        }
    }

    suspend fun getSeasonEpisodes(tvId: Int, seasonNumber: Int): List<com.kino.app.domain.model.EpisodeDetail> =
        tmdbService.getSeasonDetail(tvId, seasonNumber).episodes
            .sortedBy { it.episodeNumber }
            .map { it.toEpisodeDetail() }

    private suspend fun fetchOmdbRatings(imdbId: String?, apiKey: String): Ratings {
        if (imdbId.isNullOrBlank() || apiKey.isBlank()) return Ratings()
        return try {
            omdbService.getByImdbId(imdbId, apiKey).toRatings()
        } catch (_: Exception) {
            Ratings()
        }
    }
}

enum class WatchlistFilter { ALL, WATCHED, UNWATCHED }

@Singleton
class WatchlistRepository @Inject constructor(
    private val watchlistDao: WatchlistDao
) {
    fun observe(filter: WatchlistFilter): Flow<List<WatchlistItem>> {
        val source = when (filter) {
            WatchlistFilter.ALL -> watchlistDao.observeAll()
            WatchlistFilter.WATCHED -> watchlistDao.observeWatched()
            WatchlistFilter.UNWATCHED -> watchlistDao.observeUnwatched()
        }
        return source.map { items -> items.map { it.toDomain() } }
    }

    fun observeIsInWatchlist(id: Int): Flow<Boolean> = watchlistDao.observeIsInWatchlist(id)

    fun observeIsWatched(id: Int): Flow<Boolean> =
        watchlistDao.observeIsWatched(id).map { it == true }

    suspend fun add(item: WatchlistEntity) = watchlistDao.upsert(item)

    suspend fun remove(id: Int) = watchlistDao.delete(id)

    suspend fun toggleWatched(id: Int, isWatched: Boolean) =
        watchlistDao.setWatched(id, isWatched)

    private fun WatchlistEntity.toDomain() = WatchlistItem(
        id = id,
        mediaType = MediaType.from(mediaType),
        title = title,
        posterPath = posterPath,
        isWatched = isWatched,
        addedAt = addedAt
    )
}
