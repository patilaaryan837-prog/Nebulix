package com.nebulix.app.ui.viewer

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.nebulix.app.ui.components.CollectMessages
import com.nebulix.app.ui.components.ErrorBox
import com.nebulix.app.ui.components.TargetDialog
import com.nebulix.app.ui.components.WallpaperTile
import com.nebulix.app.ui.components.glowBorder
import com.nebulix.app.ui.theme.NeonCyan

/** Full-screen preview. No ads are ever shown on this screen. */
@Composable
fun ViewerScreen(onBack: () -> Unit, vm: ViewerViewModel = hiltViewModel()) {
    val w by vm.wallpaper.collectAsStateWithLifecycle()
    val fav by vm.favorite.collectAsStateWithLifecycle()
    val similar by vm.similar.collectAsStateWithLifecycle()
    val busy by vm.busy.collectAsStateWithLifecycle()
    var showTargets by remember { mutableStateOf(false) }
    val ctx = LocalContext.current
    CollectMessages(vm.msg)

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        val cur = w
        if (cur == null) {
            ErrorBox("No wallpaper selected.", onBack, Modifier.align(Alignment.Center))
        } else {
            AsyncImage(cur.displayPreview, cur.alt, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            Box(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f)), startY = 900f)))
            IconButton(
                onClick = onBack,
                modifier = Modifier.statusBarsPadding().padding(8.dp).align(Alignment.TopStart).clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.45f))
            ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = NeonCyan) }

            Column(Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(12.dp)) {
                if (similar.isNotEmpty()) {
                    Text("Similar wallpapers", color = Color.White, fontSize = 13.sp, modifier = Modifier.padding(start = 4.dp, bottom = 6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 10.dp)) {
                        items(similar, key = { it.id }) { s -> WallpaperTile(s, Modifier.width(70.dp).aspectRatio(0.66f)) { vm.show(s) } }
                    }
                }
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.Black.copy(alpha = 0.6f)).glowBorder().padding(14.dp)) {
                    Text("${cur.resolutionLabel}  ·  ${cur.resolutionText}", color = NeonCyan, fontSize = 15.sp)
                    Text("Photo by ${cur.photographer} on Pexels", color = Color.White, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                    Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                        Action(Icons.Filled.Download, "Download") { vm.download() }
                        Action(if (fav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, "Favourite") { vm.toggleFavorite() }
                        Action(Icons.Filled.Share, "Share") {
                            val send = Intent(Intent.ACTION_SEND).setType("text/plain")
                                .putExtra(Intent.EXTRA_TEXT, "Check out this wallpaper on NEBULIX: ${cur.sourceUrl}")
                            ctx.startActivity(Intent.createChooser(send, "Share wallpaper"))
                        }
                        Action(Icons.Filled.Wallpaper, "Set") { showTargets = true }
                    }
                }
            }
            if (busy) CircularProgressIndicator(Modifier.align(Alignment.Center), color = NeonCyan)
            if (showTargets) TargetDialog(onPick = { showTargets = false; vm.setWallpaper(it) }, onDismiss = { showTargets = false })
        }
    }
}

@Composable
private fun Action(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(Modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, label, tint = NeonCyan)
        Text(label, color = Color.White, fontSize = 11.sp, textAlign = TextAlign.Center)
    }
}
