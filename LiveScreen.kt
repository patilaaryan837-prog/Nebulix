package com.nebulix.app.ui.live

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.FilterChip
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.nebulix.app.domain.model.LIVE_GROUPS
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nebulix.app.ads.AdConfig
import com.nebulix.app.domain.model.LiveItem
import com.nebulix.app.ui.components.CollectMessages
import com.nebulix.app.ui.components.GradientTitle
import com.nebulix.app.ui.components.LivePresetPreview
import com.nebulix.app.ui.components.LiveVideoTile
import com.nebulix.app.ui.components.glowBorder
import com.nebulix.app.ui.theme.NeonCyan

/** Every tile below is already running live. You don't have to tap one to see it moving. */
@Composable
fun LiveScreen(onOpen: () -> Unit, vm: LiveViewModel = hiltViewModel()) {
    val all by vm.items.collectAsStateWithLifecycle()
    var group by rememberSaveable { mutableStateOf("All") }
    val shown = remember(all, group) { if (group == "All") all else all.filter { it.group == group } }
    val rewards by vm.rewards.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    CollectMessages(vm.msg)
    val pickVideo = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) vm.useGalleryVideo(uri, ctx)
    }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            GradientTitle("LIVE")
            OutlinedButton(onClick = { pickVideo.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) }) {
                Text("Use my video", color = NeonCyan)
            }
        }
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            androidx.compose.foundation.lazy.items(LIVE_GROUPS) { g -> FilterChip(selected = group == g, onClick = { group = g }, label = { Text(g) }) }
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(shown, key = { it.id }) { item ->
                val n = rewards[item.id] ?: 0
                val locked = item.premium && n < AdConfig.REWARDS_REQUIRED
                LiveTile(item, locked, n) { vm.select(item); onOpen() }
            }
        }
    }
}

@Composable
private fun LiveTile(item: LiveItem, locked: Boolean, count: Int, onClick: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Box(Modifier.aspectRatio(0.62f).clip(shape).glowBorder(shape).clickable(onClick = onClick)) {
        if (item.isVideo) LiveVideoTile(item.videoPreviewUrl, Modifier.fillMaxSize())
        else LivePresetPreview(item.preset, Modifier.fillMaxSize())
        Text("● LIVE", color = NeonCyan, fontSize = 10.sp, modifier = Modifier.padding(10.dp).align(Alignment.TopStart))
        if (locked) {
            Row(
                Modifier.align(Alignment.TopEnd).padding(8.dp).clip(RoundedCornerShape(10.dp)).background(Color.Black.copy(alpha = 0.6f)).padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Lock, null, tint = Color.White, modifier = Modifier.padding(end = 4.dp))
                Text("$count/${AdConfig.REWARDS_REQUIRED}", color = Color.White, fontSize = 11.sp)
            }
        }
        Text(
            item.title, color = Color.White, fontSize = 12.sp,
            modifier = Modifier.align(Alignment.BottomStart).padding(8.dp).clip(RoundedCornerShape(10.dp)).background(Color.Black.copy(alpha = 0.55f)).padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
