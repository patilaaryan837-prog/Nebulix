package com.nebulix.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nebulix.app.ads.LocalAdManager
import com.nebulix.app.domain.model.Categories
import com.nebulix.app.domain.model.LiveItem
import com.nebulix.app.domain.model.WallCategory
import com.nebulix.app.domain.model.Wallpaper
import com.nebulix.app.ui.components.ErrorBox
import com.nebulix.app.ui.components.GradientTitle
import com.nebulix.app.ui.components.LivePresetPreview
import com.nebulix.app.ui.components.LoadingBox
import com.nebulix.app.ui.components.SectionTitle
import com.nebulix.app.ui.components.WallpaperRow
import com.nebulix.app.ui.components.WallpaperTile
import com.nebulix.app.ui.components.categoryBrush
import com.nebulix.app.ui.components.glowBorder
import com.nebulix.app.ui.theme.ElectricPurple
import com.nebulix.app.ui.theme.NeonCyan
import com.nebulix.app.ui.theme.TextSecondary
import com.nebulix.app.util.findActivity

@Composable
fun HomeScreen(
    onSearch: (String) -> Unit,
    onCategory: (WallCategory) -> Unit,
    onSeeAllCategories: () -> Unit,
    onOpenViewer: () -> Unit,
    onOpenLiveDetail: () -> Unit,
    onSeeAllLive: () -> Unit,
    vm: HomeViewModel = hiltViewModel()
) {
    val s by vm.state.collectAsStateWithLifecycle()
    val recent by vm.recent.collectAsStateWithLifecycle()
    val favs by vm.favorites.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    val ads = LocalAdManager.current
    val act = LocalContext.current.findActivity()
    // Interstitial ad on wallpaper tap, then open the preview.
    val open: (Wallpaper) -> Unit = { w -> vm.select(w); ads.showInterstitial(act) { onOpenViewer() } }
    val suggestions = remember(query) {
        if (query.isBlank()) emptyList() else Categories.all.filter { it.name.contains(query, ignoreCase = true) }.take(4)
    }

    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item { GradientTitle("NEBULIX", Modifier.padding(16.dp)) }
        item {
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                placeholder = { Text("Search wallpapers", color = TextSecondary) },
                leadingIcon = { Icon(Icons.Filled.Search, null, tint = NeonCyan) },
                singleLine = true, shape = RoundedCornerShape(18.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { if (query.isNotBlank()) onSearch(query.trim()) }),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan, unfocusedBorderColor = ElectricPurple.copy(alpha = 0.5f))
            )
        }
        if (query.isNotBlank()) item {
            LazyRow(Modifier.padding(top = 8.dp), contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { SuggestChip("Search “${query.trim()}”") { onSearch(query.trim()) } }
                items(suggestions) { c -> SuggestChip(c.name) { onCategory(c) } }
            }
        }
        item { SectionTitle("Categories", "See all", onSeeAllCategories) }
        item {
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                itemsIndexed(Categories.all.take(12)) { i, cat ->
                    Box(
                        Modifier.clip(RoundedCornerShape(16.dp)).background(categoryBrush(i)).glowBorder(RoundedCornerShape(16.dp))
                            .clickable { onCategory(cat) }.padding(horizontal = 18.dp, vertical = 14.dp)
                    ) { Text(cat.name, color = Color.White, fontSize = 13.sp) }
                }
            }
        }
        when {
            s.loading -> item { LoadingBox(Modifier.height(240.dp)) }
            s.error != null -> item { ErrorBox(s.error.orEmpty(), vm::load) }
            else -> {
                s.daily?.let { d ->
                    item { SectionTitle("Daily wallpaper") }
                    item { WallpaperTile(d, Modifier.padding(horizontal = 16.dp).fillMaxWidth().aspectRatio(1.4f)) { open(d) } }
                }
                item { SectionTitle("Featured") }
                item {
                    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(s.featured, key = { it.id }) { w -> WallpaperTile(w, Modifier.width(230.dp).aspectRatio(0.66f)) { open(w) } }
                    }
                }
                item { SectionTitle("Popular live wallpapers", "See all", onSeeAllLive) }
                item {
                    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(LiveItem.presets().let { all -> listOf(all[16], all[12], all[8], all[6]) }) { item ->
                            Box(
                                Modifier.width(130.dp).aspectRatio(0.62f).clip(RoundedCornerShape(20.dp)).glowBorder()
                                    .clickable { vm.selectLive(item); onOpenLiveDetail() }
                            ) {
                                LivePresetPreview(item.preset, Modifier.fillMaxSize())
                                Text("● LIVE", color = NeonCyan, fontSize = 10.sp, modifier = Modifier.padding(8.dp))
                            }
                        }
                    }
                }
                item { WallpaperRow("Recently added", s.recentAdded, open) }
                item { WallpaperRow("4K & Ultra HD", s.uhd, open) }
                item { SectionTitle("Trending") }
                items(s.trending.chunked(2)) { pair ->
                    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pair.forEach { w -> WallpaperTile(w, Modifier.weight(1f).aspectRatio(0.66f)) { open(w) } }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                item { WallpaperRow("Recently viewed", recent.take(12), open) }
                item { WallpaperRow("Your favourites", favs.take(12), open) }
            }
        }
    }
}

@Composable
private fun SuggestChip(text: String, onClick: () -> Unit) {
    Text(
        text, color = NeonCyan, fontSize = 13.sp,
        modifier = Modifier.clip(RoundedCornerShape(14.dp)).glowBorder(RoundedCornerShape(14.dp)).clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 8.dp)
    )
}
