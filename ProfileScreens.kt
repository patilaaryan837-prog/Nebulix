package com.nebulix.app.ui.profile

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.nebulix.app.BuildConfig
import com.nebulix.app.data.local.AppPrefs
import com.nebulix.app.ui.components.CollectMessages
import com.nebulix.app.ui.components.GradientTitle
import com.nebulix.app.ui.components.TargetDialog
import com.nebulix.app.ui.components.TextPage
import com.nebulix.app.ui.components.TopBack
import com.nebulix.app.ui.components.glowBorder
import com.nebulix.app.ui.theme.NeonCyan
import com.nebulix.app.wallpaper.WallpaperActions
import com.nebulix.app.work.AutoWallpaperWorker
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    @ApplicationContext private val appCtx: Context,
    private val actions: WallpaperActions,
    val prefs: AppPrefs
) : ViewModel() {
    private val _msg = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val msg: SharedFlow<String> = _msg.asSharedFlow()

    fun setFromGallery(uri: Uri, target: Int) {
        viewModelScope.launch {
            actions.setFromUri(uri, target)
                .onSuccess { _msg.tryEmit("Wallpaper applied.") }
                .onFailure { _msg.tryEmit(it.message ?: "Android couldn't apply the wallpaper.") }
        }
    }

    fun setAuto(on: Boolean) {
        prefs.setAuto(on)
        val wm = WorkManager.getInstance(appCtx)
        if (on) {
            wm.enqueueUniquePeriodicWork(
                "nebulix_auto", ExistingPeriodicWorkPolicy.UPDATE,
                PeriodicWorkRequestBuilder<AutoWallpaperWorker>(1, TimeUnit.DAYS)
                    .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()).build()
            )
            _msg.tryEmit("Auto changer on: a new wallpaper from your favourites and downloads every day.")
        } else wm.cancelUniqueWork("nebulix_auto")
    }
}

@Composable
fun ProfileScreen(
    onDownloads: () -> Unit, onHistory: () -> Unit, onSettings: () -> Unit, onAbout: () -> Unit, onPrivacy: () -> Unit,
    vm: ProfileViewModel = hiltViewModel()
) {
    var pending by remember { mutableStateOf<Uri?>(null) }
    CollectMessages(vm.msg)
    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> pending = uri }

    Column(Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        GradientTitle("PROFILE")
        Text("Your Screen. Your Universe.", color = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(bottom = 8.dp))
        MenuRow("Use a photo from my gallery") { pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
        MenuRow("Downloads (offline)", onDownloads)
        MenuRow("Wallpaper history", onHistory)
        MenuRow("Settings", onSettings)
        MenuRow("About", onAbout)
        MenuRow("Privacy policy", onPrivacy)
    }
    pending?.let { uri ->
        TargetDialog(onPick = { vm.setFromGallery(uri, it); pending = null }, onDismiss = { pending = null })
    }
}

@Composable
private fun MenuRow(title: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Text(
        title, color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.fillMaxWidth().clip(shape).glowBorder(shape).clickable(onClick = onClick).padding(18.dp)
    )
}

@Composable
fun SettingsScreen(onBack: () -> Unit, vm: ProfileViewModel = hiltViewModel()) {
    val theme by vm.prefs.theme.collectAsStateWithLifecycle()
    val auto by vm.prefs.autoChange.collectAsStateWithLifecycle()
    CollectMessages(vm.msg)
    Column(Modifier.fillMaxSize()) {
        TopBack("SETTINGS", onBack)
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Theme", color = NeonCyan)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("System", "Dark", "Light").forEachIndexed { i, label ->
                    FilterChip(selected = theme == i, onClick = { vm.prefs.setTheme(i) }, label = { Text(label) })
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Automatic wallpaper changer", color = MaterialTheme.colorScheme.onBackground)
                    Text("Daily, from your favourites and downloads", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = auto, onCheckedChange = { vm.setAuto(it) })
            }
        }
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) = TextPage(
    "ABOUT",
    "NEBULIX\nYour Screen. Your Universe.\n\nVersion ${BuildConfig.VERSION_NAME}\nMade by Aaryan Patil\n\n" +
        "Wallpaper photos and videos are provided by Pexels (free licence). Each photo credits its photographer.",
    onBack
)

@Composable
fun PrivacyScreen(onBack: () -> Unit) = TextPage(
    "PRIVACY POLICY",
    "NEBULIX does not require an account and does not collect your name, email or contacts.\n\n" +
        "Ads: this app shows ads from Google AdMob. AdMob may use an advertising ID and similar data to show and measure ads. " +
        "On first launch you may be asked for consent where the law requires it, and you can decline personalised ads.\n\n" +
        "On your device: favourites, history, downloads and settings are stored locally on your phone. " +
        "Gallery photos or videos you choose are used only to set your wallpaper and are not uploaded.\n\n" +
        "Network: wallpapers are loaded from Pexels and optionally from the app's own catalog server.\n\n" +
        "Before publishing on Google Play, replace this text with your own hosted privacy policy URL and contact email.",
    onBack
)
