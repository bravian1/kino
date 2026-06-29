package com.kino.app.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.kino.app.core.MediaType
import com.kino.app.data.repository.CatalogRepository
import com.kino.app.domain.model.MediaItem

class DiscoverPagingSource(
    private val repository: CatalogRepository,
    private val mediaType: MediaType,
    private val genreId: Int?
) : PagingSource<Int, MediaItem>() {

    override fun getRefreshKey(state: PagingState<Int, MediaItem>): Int? =
        state.anchorPosition?.let { anchor ->
            state.closestPageToPosition(anchor)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchor)?.nextKey?.minus(1)
        }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, MediaItem> {
        val page = params.key ?: 1
        return try {
            val items = when (mediaType) {
                MediaType.MOVIE -> repository.discoverMovies(genreId, page)
                MediaType.TV -> repository.discoverTv(genreId, page)
            }
            LoadResult.Page(
                data = items,
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (items.isEmpty()) null else page + 1
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}
