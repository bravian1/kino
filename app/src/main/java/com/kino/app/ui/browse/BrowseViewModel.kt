package com.kino.app.ui.browse

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import com.kino.app.core.MediaType
import com.kino.app.data.paging.DiscoverPagingSource
import com.kino.app.data.repository.CatalogRepository
import com.kino.app.domain.model.Genre
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BrowseUiState(
    val genres: List<Genre> = emptyList(),
    val selectedGenreId: Int? = null,
    val isLoadingGenres: Boolean = true,
    val error: String? = null
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@HiltViewModel
class BrowseViewModel @Inject constructor(
    private val catalogRepository: CatalogRepository
) : ViewModel() {

    var mediaType: MediaType = MediaType.MOVIE
        private set

    private val _uiState = MutableStateFlow(BrowseUiState())
    val uiState: StateFlow<BrowseUiState> = _uiState.asStateFlow()

    private val genreId = MutableStateFlow<Int?>(null)
    private val mediaTypeFlow = MutableStateFlow(MediaType.MOVIE)

    val pagingFlow = combine(mediaTypeFlow, genreId) { type, selected ->
        type to selected
    }.flatMapLatest { (type, selected) ->
        Pager(
            config = PagingConfig(pageSize = 20, enablePlaceholders = false),
            pagingSourceFactory = {
                DiscoverPagingSource(
                    repository = catalogRepository,
                    mediaType = type,
                    genreId = selected
                )
            }
        ).flow
    }.cachedIn(viewModelScope)

    fun initialize(type: MediaType) {
        if (mediaType == type && _uiState.value.genres.isNotEmpty()) return
        mediaType = type
        mediaTypeFlow.value = type
        _uiState.value = BrowseUiState()
        genreId.value = null
        loadGenres()
    }

    private fun loadGenres() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingGenres = true, error = null) }
            try {
                val genres = when (mediaType) {
                    MediaType.MOVIE -> catalogRepository.getMovieGenres()
                    MediaType.TV -> catalogRepository.getTvGenres()
                }
                _uiState.update { it.copy(isLoadingGenres = false, genres = genres) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoadingGenres = false, error = e.message ?: "Failed to load genres")
                }
            }
        }
    }

    fun selectGenre(selectedGenreId: Int?) {
        _uiState.update { it.copy(selectedGenreId = selectedGenreId) }
        genreId.value = selectedGenreId
    }
}
