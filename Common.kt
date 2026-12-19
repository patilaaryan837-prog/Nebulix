package com.nebulix.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.nebulix.app.domain.model.Wallpaper
import com.nebulix.app.ui.theme.ElectricPurple
import com.nebulix.app.ui.theme.GlassWhite
import com.nebulix.app.ui.theme.NeonCyan
import com.nebulix.app.ui.theme.brandFont
import com.nebulix.app.wallpaper.WallpaperUtils

fun Modifier.glowBorder(shape: Shape = RoundedCornerShape(20.dp)): Modifier =
    this.border(1.dp, Brush.linearGradient(listOf(NeonCyan.copy(alpha = 0.7f), ElectricPurple.copy(alpha = 0.7f))), shape)

fun categoryBrush(index: Int): Brush {
    val h = (index * 12f) % 360f
    return Brush.linearGradient(listOf(Color.hsv(h, 0.75f, 0.55f), Color.hsv((h + 40f) % 360f, 0.8f, 0.22f)))
}

@Composable
fun GradientTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text, modifier = modifier,
        style = MaterialTheme.typography.titleLarge.copy(
            brush = Brush.horizontalGradient(listOf(NeonCyan, ElectricPurple)),
            fontFamily = brandFont("orbitron_bold", FontFamily.SansSerif),
            fontWeight = FontWeight.Bold, letterSpacing = 3.sp
        )
    )
}

@Composable
fun SectionTitle(text: String, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
        if (action != null && onAction != null) Text(action, color = NeonCyan, modifier = Modifier.clickable(onClick = onAction), fontSize = 13.sp)
    }
}

@Composable
fun WallpaperTile(wallpaper: Wallpaper, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Box(modifier.clip(shape).background(GlassWhite).glowBorder(shape).clickable(onClick = onClick)) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current).data(wallpaper.displayThumb).crossfade(true).build(),
            contentDescription = wallpaper.alt, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()
        )
        Text(
            wallpaper.resolutionLabel, color = Color.White, fontSize = 11.sp,
            modifier = Modifier.align(Alignment.BottomStart).padding(8.dp).clip(RoundedCornerShape(10.dp))
                .background(Color.Black.copy(alpha = 0.55f)).padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun WallpaperRow(title: String, items: List<Wallpaper>, onClick: (Wallpaper) -> Unit) {
    if (items.isEmpty()) return
    SectionTitle(title)
    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(items, key = { it.id }) { w -> WallpaperTile(w, Modifier.width(140.dp).aspectRatio(0.66f)) { onClick(w) } }
    }
}

@Composable
fun LoadingBox(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = NeonCyan) }
}

@Composable
fun ErrorBox(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(message, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedButton(onClick = onRetry) { Text("Retry", color = NeonCyan) }
    }
}

@Composable
fun TargetDialog(onPick: (Int) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set wallpaper") },
        text = {
            Column {
                TextButton(onClick = { onPick(WallpaperUtils.TARGET_HOME) }) { Text("Set as Home Screen", color = NeonCyan) }
                TextButton(onClick = { onPick(WallpaperUtils.TARGET_LOCK) }) { Text("Set as Lock Screen", color = NeonCyan) }
                TextButton(onClick = { onPick(WallpaperUtils.TARGET_BOTH) }) { Text("Set as Both", color = NeonCyan) }
            }
        },
        confirmButton = {}, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun InfoScreen(title: String, message: String) {
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(32.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        GradientTitle(title)
        Text(message, Modifier.padding(top = 16.dp), textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun TopBack(title: String, onBack: () -> Unit) {
    Row(Modifier.statusBarsPadding(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = NeonCyan) }
        Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
    }
}

@Composable
fun TextPage(title: String, body: String, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        TopBack(title, onBack)
        Text(body, Modifier.verticalScroll(rememberScrollState()).padding(20.dp), color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 22.sp)
    }
}
