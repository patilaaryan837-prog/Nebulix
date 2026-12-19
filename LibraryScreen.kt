package com.nebulix.app.ui.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.nebulix.app.ads.LocalAdManager
import com.nebulix.app.data.repository.LibraryRepository
import com.nebulix.app.data.repository.WallpaperRepository
import com.nebulix.app.domain.model.Wallpaper
import com.nebulix.app.ui.components.GradientTitle
import com.nebulix.app.ui.components.TopBack
import com.nebulix.app.ui.components.WallpaperTile
import com.nebulix.app.util.findActivity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class LibraryViewModel @Inject constructor(library: LibraryRepository, private val repo: WallpaperRepository) : ViewModel() {
    val favorites = library.favorites().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val history = library.recent().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val downloads = library.downloads().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    fun select(w: Wallpaper) { repo.selected = w }
}

enum class LibraryKind(val title: String, val empty: String) {
    FAVORITES("FAVORITES", "No favourites yet. Tap the heart on any wallpaper."),
    HISTORY("HISTORY", "Wallpapers you view will appear here."),
    DOWNLOADS("DOWNLOADS", "Downloaded wallpapers appear here and work offline.")
}

@Composable
fun LibraryScreen(kind: LibraryKind, onBack: (() -> Unit)?, onOpenViewer: () -> Unit, vm: LibraryViewModel = hiltViewModel()) {
    val list by when (kind) {
        LibraryKind.FAVORITES -> vm.favorites
        LibraryKind.HISTORY -> vm.history
        LibraryKind.DOWNLOADS -> vm.downloads
    }.collectAsStateWithLifecycle()
    val ads = LocalAdManager.current
    val act = LocalContext.current.findActivity()

    Column(Modifier.fillMaxSize()) {
        if (onBack != null) TopBack(kind.title, onBack) else GradientTitle(kind.title, Modifier.statusBarsPadding().padding(16.dp))
        if (list.isEmpty()) {
            Text(kind.empty, Modifier.padding(24.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(list, key = { it.id }) { w ->
                WallpaperTile(w, Modifier.aspectRatio(0.66f)) { vm.select(w); ads.showInterstitial(act) { onOpenViewer() } }
            }
        }
    }
}
