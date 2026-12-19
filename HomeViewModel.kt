package com.nebulix.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nebulix.app.data.remote.CatalogWallpaper
import com.nebulix.app.data.repository.LibraryRepository
import com.nebulix.app.data.repository.WallpaperRepository
import com.nebulix.app.data.repository.toUserMessage
import com.nebulix.app.domain.model.LiveItem
import com.nebulix.app.domain.model.Wallpaper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class HomeState(
    val loading: Boolean = true,
    val error: String? = null,
    val featured: List<Wallpaper> = emptyList(),
    val daily: Wallpaper? = null,
    val trending: List<Wallpaper> = emptyList(),
    val recentAdded: List<Wallpaper> = emptyList(),
    val uhd: List<Wallpaper> = emptyList()
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repo: WallpaperRepository,
    library: LibraryRepository
) : ViewModel() {
    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()
    val recent = library.recent().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val favorites = library.favorites().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.value = HomeState(loading = true)
            coroutineScope {
                val p1 = async { repo.curated(1) }
                val p2 = async { repo.curated(2) }
                val uhd = async { repo.search("4k ultra hd wallpaper", 1) }
                val cat = async { repo.catalog() }
                p1.await().fold(
                    onSuccess = { list ->
                        val added = (cat.await()?.wallpapers.orEmpty().map { it.toWallpaper() } + p2.await().getOrNull().orEmpty()).take(12)
                        _state.value = HomeState(
                            loading = false,
                            featured = list.take(8),
                            daily = if (list.isEmpty()) null else list[LocalDate.now().dayOfYear % list.size],
                            trending = list.drop(8),
                            recentAdded = added,
                            uhd = uhd.await().getOrNull().orEmpty().filter { maxOf(it.width, it.height) >= 3840 }.take(12)
                        )
                    },
                    onFailure = { _state.value = HomeState(loading = false, error = it.toUserMessage()) }
                )
            }
        }
    }

    private fun CatalogWallpaper.toWallpaper() = Wallpaper(-id, thumbUrl, url, url, width, height, credit, "", title)

    fun select(w: Wallpaper) { repo.selected = w }
    fun selectLive(i: LiveItem) { repo.selectedLive = i }
}
