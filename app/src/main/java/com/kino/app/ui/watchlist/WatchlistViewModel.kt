package com.kino.app.ui.watchlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kino.app.data.repository.WatchlistFilter
import com.kino.app.data.repository.WatchlistRepository
import com.kino.app.domain.model.WatchlistItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@HiltViewModel
class WatchlistViewModel @Inject constructor(
    private val watchlistRepository: WatchlistRepository
) : ViewModel() {

    private val filter = MutableStateFlow(WatchlistFilter.ALL)

    val items: StateFlow<List<WatchlistItem>> = filter
        .flatMapLatest { watchlistRepository.observe(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val currentFilter: StateFlow<WatchlistFilter> = filter
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WatchlistFilter.ALL)

    fun setFilter(newFilter: WatchlistFilter) {
        filter.value = newFilter
    }

    fun remove(id: Int) {
        viewModelScope.launch { watchlistRepository.remove(id) }
    }

    fun toggleWatched(id: Int, watched: Boolean) {
        viewModelScope.launch { watchlistRepository.toggleWatched(id, watched) }
    }
}
