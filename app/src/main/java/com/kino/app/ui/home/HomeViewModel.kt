package com.kino.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kino.app.data.repository.CatalogRepository
import com.kino.app.domain.model.MediaItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val trending: List<MediaItem> = emptyList(),
    val popularMovies: List<MediaItem> = emptyList(),
    val popularTv: List<MediaItem> = emptyList(),
    val topRatedMovies: List<MediaItem> = emptyList(),
    val nowPlaying: List<MediaItem> = emptyList()
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val catalogRepository: CatalogRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val trendingDeferred = async { catalogRepository.getTrending() }
                val popularMoviesDeferred = async { catalogRepository.getPopularMovies() }
                val popularTvDeferred = async { catalogRepository.getPopularTv() }
                val topRatedMoviesDeferred = async { catalogRepository.getTopRatedMovies() }
                val nowPlayingDeferred = async { catalogRepository.getNowPlaying() }

                val trending = trendingDeferred.await()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        trending = trending,
                        popularMovies = popularMoviesDeferred.await(),
                        popularTv = popularTvDeferred.await(),
                        topRatedMovies = topRatedMoviesDeferred.await(),
                        nowPlaying = nowPlayingDeferred.await()
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = e.message ?: "Something went wrong")
                }
            }
        }
    }
}
