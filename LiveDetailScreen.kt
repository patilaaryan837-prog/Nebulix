package com.nebulix.app.ui.live

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import com.nebulix.app.ui.components.CollectMessages
import com.nebulix.app.ui.components.ErrorBox
import com.nebulix.app.ui.components.LivePresetPreview
import com.nebulix.app.ui.components.LiveVideoTile
import com.nebulix.app.ui.components.glowBorder
import com.nebulix.app.ui.theme.NeonCyan
import com.nebulix.app.util.findActivity

@Composable
fun LiveDetailScreen(onBack: () -> Unit, vm: LiveDetailViewModel = hiltViewModel()) {
    val item = vm.item
    val rewards by vm.rewards.collectAsStateWithLifecycle()
    val busy by vm.busy.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    CollectMessages(vm.msg)

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        if (item == null) {
            ErrorBox("Nothing selected.", onBack, Modifier.align(Alignment.Center))
        } else {
            if (item.isVideo) LiveVideoTile(item.videoPreviewUrl, Modifier.fillMaxSize())
            else LivePresetPreview(item.preset, Modifier.fillMaxSize())
            IconButton(
                onClick = onBack,
                modifier = Modifier.statusBarsPadding().padding(8.dp).align(Alignment.TopStart).clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.45f))
            ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = NeonCyan) }

            val n = rewards[item.id] ?: 0
            val need = AdConfig.REWARDS_REQUIRED
            val unlocked = !item.premium || n >= need
            Column(
                Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(16.dp).fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp)).background(Color.Black.copy(alpha = 0.65f)).glowBorder().padding(16.dp)
            ) {
                Text(item.title, color = NeonCyan, fontSize = 18.sp)
                if (unlocked) {
                    Text("Runs as a real Android live wallpaper. You'll confirm Home, Lock or Both on Android's own screen.", color = Color.White, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp, bottom = 12.dp))
                    Button(onClick = { vm.setLive(ctx) }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Set as live wallpaper") }
                } else {
                    Text("Watch $need complete ads to unlock · $n/$need done", color = Color.White, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp, bottom = 8.dp))
                    LinearProgressIndicator(progress = { n / need.toFloat() }, modifier = Modifier.fillMaxWidth(), color = NeonCyan)
                    Button(onClick = { vm.watchAd(ctx.findActivity()) }, modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                        Text("Watch ad ${n + 1} of $need")
                    }
                }
            }
            if (busy) CircularProgressIndicator(Modifier.align(Alignment.Center), color = NeonCyan)
        }
    }
}
