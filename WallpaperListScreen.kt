package com.nebulix.app.ui.explore

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nebulix.app.ads.LocalAdManager
import com.nebulix.app.ui.components.ErrorBox
import com.nebulix.app.ui.components.LoadingBox
import com.nebulix.app.ui.components.TopBack
import com.nebulix.app.ui.components.WallpaperTile
import com.nebulix.app.util.findActivity

private val RES_FILTERS = listOf("All", "HD", "Full HD", "2K", "4K")

@Composable
fun WallpaperListScreen(
    title: String, query: String, onBack: () -> Unit, onOpenViewer: () -> Unit,
    vm: WallpaperListViewModel = hiltViewModel()
) {
    LaunchedEffect(query) { vm.start(query) }
    val state by vm.state.collectAsStateWithLifecycle()
    var res by rememberSaveable { mutableStateOf("All") }
    var byRes by rememberSaveable { mutableStateOf(false) }
    val shown = remember(state.items, res, byRes) {
        state.items.filter { res == "All" || it.resolutionLabel == res }
            .let { l -> if (byRes) l.sortedByDescending { it.width.toLong() * it.height } else l }
    }
    val shownNow by rememberUpdatedState(shown)
    val latest by rememberUpdatedState(state)
    val gridState = rememberLazyGridState()
    val ads = LocalAdManager.current
    val act = LocalContext.current.findActivity()

    LaunchedEffect(gridState) {
        snapshotFlow { gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0 }.collect { last ->
            if (latest.items.isNotEmpty() && last >= shownNow.size - 6) vm.loadMore()
        }
    }

    Column(Modifier.fillMaxSize()) {
        TopBack(title, onBack)
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(RES_FILTERS) { f -> FilterChip(selected = res == f, onClick = { res = f }, label = { Text(f) }) }
            item { FilterChip(selected = byRes, onClick = { byRes = !byRes }, label = { Text("Sort: resolution") }) }
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(2), state = gridState,
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(shown, key = { it.id }) { w ->
                WallpaperTile(w, Modifier.aspectRatio(0.66f)) { vm.select(w); ads.showInterstitial(act) { onOpenViewer() } }
            }
            if (state.loading) item(span = { GridItemSpan(maxLineSpan) }) { LoadingBox() }
            state.error?.let { msg -> item(span = { GridItemSpan(maxLineSpan) }) { ErrorBox(msg, vm::loadMore) } }
            if (shown.isEmpty() && !state.loading && state.error == null && state.endReached) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text("No wallpapers found.", Modifier.padding(24.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
