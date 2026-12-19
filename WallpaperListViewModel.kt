package com.nebulix.app.ui.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nebulix.app.data.repository.WallpaperRepository
import com.nebulix.app.data.repository.toUserMessage
import com.nebulix.app.domain.model.Wallpaper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ListState(
    val items: List<Wallpaper> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val endReached: Boolean = false
)

@HiltViewModel
class WallpaperListViewModel @Inject constructor(private val repo: WallpaperRepository) : ViewModel() {
    private val _state = MutableStateFlow(ListState())
    val state: StateFlow<ListState> = _state.asStateFlow()

    private var query: String? = null
    private var page = 1
    private var started = false
    private var job: Job? = null

    fun start(q: String) {
        if (started && q == query) return
        started = true
        query = q
        page = 1
        job?.cancel()
        _state.value = ListState()
        loadMore()
    }

    fun loadMore() {
        val current = _state.value
        val q = query ?: return
        if (current.loading || current.endReached) return
        _state.value = current.copy(loading = true, error = null)
        job = viewModelScope.launch {
            repo.search(q, page).fold(
                onSuccess = { list ->
                    page++
                    val old = _state.value.items
                    val fresh = list.filter { n -> old.none { it.id == n.id } }
                    _state.value = _state.value.copy(items = old + fresh, loading = false, endReached = list.isEmpty())
                },
                onFailure = { _state.value = _state.value.copy(loading = false, error = it.toUserMessage()) }
            )
        }
    }

    fun select(w: Wallpaper) { repo.selected = w }
}
