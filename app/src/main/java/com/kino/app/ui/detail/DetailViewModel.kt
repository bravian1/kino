package com.kino.app.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kino.app.core.MediaType
import com.kino.app.data.mapper.toWatchlistEntity
import com.kino.app.data.repository.CatalogRepository
import com.kino.app.data.repository.WatchlistRepository
import com.kino.app.domain.model.EpisodeDetail
import com.kino.app.domain.model.MediaDetail
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DetailUiState(
    val isLoading: Boolean = true,
    val detail: MediaDetail? = null,
    val error: String? = null,
    val selectedSeason: Int? = null,
    val episodes: List<EpisodeDetail> = emptyList(),
    val episodesLoading: Boolean = false,
    val episodesError: Boolean = false,
    val selectedEpisode: Int? = null
)

@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val catalogRepository: CatalogRepository,
    private val watchlistRepository: WatchlistRepository
) : ViewModel() {

    private val mediaType = MediaType.from(checkNotNull(savedStateHandle["mediaType"]))
    private val mediaId: Int = checkNotNull(savedStateHandle["id"])

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    val isInWatchlist: StateFlow<Boolean> = watchlistRepository
        .observeIsInWatchlist(mediaId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    val isWatched: StateFlow<Boolean> = watchlistRepository
        .observeIsWatched(mediaId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    init {
        loadDetail()
    }

    fun loadDetail() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val detail = catalogRepository.getDetail(mediaId, mediaType)
                _uiState.update { it.copy(isLoading = false, detail = detail) }
                if (detail.mediaType == MediaType.TV) {
                    detail.seasons.firstOrNull()?.let { selectSeason(it.seasonNumber) }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = e.message ?: "Failed to load details")
                }
            }
        }
    }

    fun selectSeason(seasonNumber: Int) {
        if (_uiState.value.selectedSeason == seasonNumber && _uiState.value.episodes.isNotEmpty()) return
        _uiState.update {
            it.copy(
                selectedSeason = seasonNumber,
                episodes = emptyList(),
                episodesLoading = true,
                episodesError = false,
                selectedEpisode = null
            )
        }
        viewModelScope.launch {
            try {
                val episodes = catalogRepository.getSeasonEpisodes(mediaId, seasonNumber)
                _uiState.update {
                    if (it.selectedSeason != seasonNumber) it
                    else it.copy(
                        episodes = episodes,
                        episodesLoading = false,
                        selectedEpisode = episodes.firstOrNull()?.episodeNumber
                    )
                }
            } catch (_: Exception) {
                _uiState.update {
                    if (it.selectedSeason != seasonNumber) it
                    else it.copy(episodesLoading = false, episodesError = true)
                }
            }
        }
    }

    fun selectEpisode(episodeNumber: Int) {
        _uiState.update { it.copy(selectedEpisode = episodeNumber) }
    }

    fun previousSeason() {
        val detail = _uiState.value.detail ?: return
        val current = _uiState.value.selectedSeason ?: return
        val seasons = detail.seasons.map { it.seasonNumber }.sorted()
        val index = seasons.indexOf(current)
        if (index > 0) selectSeason(seasons[index - 1])
    }

    fun nextSeason() {
        val detail = _uiState.value.detail ?: return
        val current = _uiState.value.selectedSeason ?: return
        val seasons = detail.seasons.map { it.seasonNumber }.sorted()
        val index = seasons.indexOf(current)
        if (index >= 0 && index < seasons.lastIndex) selectSeason(seasons[index + 1])
    }

    fun canGoToPreviousSeason(): Boolean {
        val detail = _uiState.value.detail ?: return false
        val current = _uiState.value.selectedSeason ?: return false
        val seasons = detail.seasons.map { it.seasonNumber }.sorted()
        return seasons.indexOf(current) > 0
    }

    fun canGoToNextSeason(): Boolean {
        val detail = _uiState.value.detail ?: return false
        val current = _uiState.value.selectedSeason ?: return false
        val seasons = detail.seasons.map { it.seasonNumber }.sorted()
        val index = seasons.indexOf(current)
        return index >= 0 && index < seasons.lastIndex
    }

    fun toggleWatchlist() {
        viewModelScope.launch {
            val detail = _uiState.value.detail ?: return@launch
            if (isInWatchlist.value) {
                watchlistRepository.remove(mediaId)
            } else {
                watchlistRepository.add(detail.toWatchlistEntity(isWatched = isWatched.value))
            }
        }
    }

    fun toggleWatched() {
        viewModelScope.launch {
            val detail = _uiState.value.detail ?: return@launch
            if (!isInWatchlist.value) {
                watchlistRepository.add(detail.toWatchlistEntity(isWatched = true))
            } else {
                watchlistRepository.toggleWatched(mediaId, !isWatched.value)
            }
        }
    }
}
