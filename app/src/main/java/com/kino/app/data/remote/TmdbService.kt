package com.kino.app.data.remote

import com.kino.app.data.remote.dto.OmdbResponseDto
import com.kino.app.data.remote.dto.TmdbGenreListResponse
import com.kino.app.data.remote.dto.TmdbMediaDto
import com.kino.app.data.remote.dto.TmdbMovieDetailDto
import com.kino.app.data.remote.dto.TmdbPagedResponse
import com.kino.app.data.remote.dto.TmdbTvDetailDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbService {
    @GET("trending/all/{time_window}")
    suspend fun getTrending(
        @Path("time_window") timeWindow: String = "day",
        @Query("page") page: Int = 1
    ): TmdbPagedResponse<TmdbMediaDto>

    @GET("movie/popular")
    suspend fun getPopularMovies(@Query("page") page: Int = 1): TmdbPagedResponse<TmdbMediaDto>

    @GET("tv/popular")
    suspend fun getPopularTv(@Query("page") page: Int = 1): TmdbPagedResponse<TmdbMediaDto>

    @GET("movie/top_rated")
    suspend fun getTopRatedMovies(@Query("page") page: Int = 1): TmdbPagedResponse<TmdbMediaDto>

    @GET("tv/top_rated")
    suspend fun getTopRatedTv(@Query("page") page: Int = 1): TmdbPagedResponse<TmdbMediaDto>

    @GET("movie/now_playing")
    suspend fun getNowPlaying(@Query("page") page: Int = 1): TmdbPagedResponse<TmdbMediaDto>

    @GET("search/multi")
    suspend fun searchMulti(
        @Query("query") query: String,
        @Query("page") page: Int = 1
    ): TmdbPagedResponse<TmdbMediaDto>

    @GET("movie/{id}")
    suspend fun getMovieDetail(
        @Path("id") id: Int,
        @Query("append_to_response") append: String = "credits,external_ids,videos",
        @Query("include_video_language") includeVideoLanguage: String = "en,null"
    ): TmdbMovieDetailDto

    @GET("tv/{id}")
    suspend fun getTvDetail(
        @Path("id") id: Int,
        @Query("append_to_response") append: String = "credits,external_ids,videos",
        @Query("include_video_language") includeVideoLanguage: String = "en,null"
    ): TmdbTvDetailDto

    @GET("tv/{id}/season/{season_number}")
    suspend fun getSeasonDetail(
        @Path("id") id: Int,
        @Path("season_number") seasonNumber: Int
    ): com.kino.app.data.remote.dto.TmdbSeasonDetailDto

    @GET("genre/movie/list")
    suspend fun getMovieGenres(): TmdbGenreListResponse

    @GET("genre/tv/list")
    suspend fun getTvGenres(): TmdbGenreListResponse

    @GET("discover/movie")
    suspend fun discoverMovies(
        @Query("with_genres") genreIds: String? = null,
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("page") page: Int = 1
    ): TmdbPagedResponse<TmdbMediaDto>

    @GET("discover/tv")
    suspend fun discoverTv(
        @Query("with_genres") genreIds: String? = null,
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("page") page: Int = 1
    ): TmdbPagedResponse<TmdbMediaDto>
}

interface OmdbService {
    @GET("/")
    suspend fun getByImdbId(
        @Query("i") imdbId: String,
        @Query("apikey") apiKey: String,
        @Query("plot") plot: String = "short"
    ): OmdbResponseDto
}
