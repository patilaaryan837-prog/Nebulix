package com.nebulix.app.ui.live

import android.app.Activity
import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nebulix.app.ads.AdConfig
import com.nebulix.app.ads.AdManager
import com.nebulix.app.data.local.AppPrefs
import com.nebulix.app.data.repository.WallpaperRepository
import com.nebulix.app.domain.model.LiveItem
import com.nebulix.app.wallpaper.LiveWallpaperController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LiveViewModel @Inject constructor(
    private val repo: WallpaperRepository,
    prefs: AppPrefs,
    private val controller: LiveWallpaperController
) : ViewModel() {
    private val _items = MutableStateFlow(LiveItem.presets())
    val items: StateFlow<List<LiveItem>> = _items.asStateFlow()
    val rewards = prefs.rewards
    private val _msg = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val msg: SharedFlow<String> = _msg.asSharedFlow()

    init { viewModelScope.launch { _items.value = LiveItem.presets() + repo.liveVideos() } }

    fun select(i: LiveItem) { repo.selectedLive = i }

    /** Video-to-live-wallpaper: use any video from the gallery. */
    fun useGalleryVideo(uri: Uri, ctx: Context) {
        viewModelScope.launch {
            controller.useVideoUri(uri)
                .onSuccess {
                    _msg.tryEmit(if (controller.launch(ctx)) "Tap “Set wallpaper” on the next screen and choose Home, Lock or Both."
                    else "Live wallpapers aren't supported on this device.")
                }
                .onFailure { _msg.tryEmit("Couldn't use that video.") }
        }
    }
}

@HiltViewModel
class LiveDetailViewModel @Inject constructor(
    private val repo: WallpaperRepository,
    private val prefs: AppPrefs,
    private val ads: AdManager,
    private val controller: LiveWallpaperController
) : ViewModel() {
    val item: LiveItem? = repo.selectedLive
    val rewards = prefs.rewards
    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()
    private val _msg = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val msg: SharedFlow<String> = _msg.asSharedFlow()

    /** Counts a reward only after the user watched the whole ad. */
    fun watchAd(activity: Activity?) {
        val id = item?.id ?: return
        ads.showRewarded(activity,
            onEarned = {
                val n = prefs.addReward(id)
                _msg.tryEmit(if (n >= AdConfig.REWARDS_REQUIRED) "Unlocked! You can set this live wallpaper now."
                else "Ad $n of ${AdConfig.REWARDS_REQUIRED} complete.")
            },
            onUnavailable = { _msg.tryEmit("The ad isn't ready yet. Please try again in a moment.") })
    }

    fun setLive(ctx: Context) {
        val i = item ?: return
        viewModelScope.launch {
            _busy.value = true
            val r = if (i.isVideo) controller.useVideoUrl(i.videoFullUrl) else { controller.usePreset(i.preset); Result.success(Unit) }
            _busy.value = false
            r.onSuccess {
                _msg.tryEmit(if (controller.launch(ctx)) "Tap “Set wallpaper” on the next screen and choose Home, Lock or Both."
                else "Live wallpapers aren't supported on this device.")
            }.onFailure { _msg.tryEmit("Couldn't prepare the video. Check your connection.") }
        }
    }
}
