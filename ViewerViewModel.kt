package com.nebulix.app.ui.viewer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nebulix.app.data.repository.LibraryRepository
import com.nebulix.app.data.repository.WallpaperRepository
import com.nebulix.app.domain.model.Wallpaper
import com.nebulix.app.wallpaper.WallpaperActions
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ViewerViewModel @Inject constructor(
    private val repo: WallpaperRepository,
    private val library: LibraryRepository,
    private val actions: WallpaperActions
) : ViewModel() {
    private val _w = MutableStateFlow(repo.selected)
    val wallpaper: StateFlow<Wallpaper?> = _w.asStateFlow()
    val favorite: StateFlow<Boolean> = _w.flatMapLatest { w -> if (w == null) flowOf(false) else library.isFavorite(w.id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    private val _similar = MutableStateFlow<List<Wallpaper>>(emptyList())
    val similar: StateFlow<List<Wallpaper>> = _similar.asStateFlow()
    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()
    private val _msg = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val msg: SharedFlow<String> = _msg.asSharedFlow()

    init { _w.value?.let { onShown(it) } }

    private fun onShown(w: Wallpaper) {
        viewModelScope.launch { library.markViewed(w) }
        viewModelScope.launch {
            val q = w.alt.split(" ").filter { it.length > 3 }.take(3).joinToString(" ").ifBlank { "wallpaper" }
            _similar.value = repo.search(q, 1).getOrNull().orEmpty().filter { it.id != w.id }.take(12)
        }
    }

    fun show(w: Wallpaper) { repo.selected = w; _w.value = w; onShown(w) }

    fun toggleFavorite() {
        val w = _w.value ?: return
        viewModelScope.launch {
            val now = library.toggleFavorite(w)
            _msg.tryEmit(if (now) "Added to favourites" else "Removed from favourites")
        }
    }

    fun download() {
        val w = _w.value ?: return
        viewModelScope.launch {
            _busy.value = true
            actions.download(w)
                .onSuccess { _msg.tryEmit("Saved. Available offline in Profile → Downloads.") }
                .onFailure { _msg.tryEmit("Download failed. Check your connection.") }
            _busy.value = false
        }
    }

    fun setWallpaper(target: Int) {
        val w = _w.value ?: return
        viewModelScope.launch {
            _busy.value = true
            actions.setWallpaper(w, target)
                .onSuccess { _msg.tryEmit("Wallpaper applied.") }
                .onFailure { _msg.tryEmit(it.message ?: "Android couldn't apply the wallpaper.") }
            _busy.value = false
        }
    }
}
