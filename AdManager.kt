package com.nebulix.app.ads

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.compose.runtime.staticCompositionLocalOf
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import com.nebulix.app.BuildConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

val LocalAdManager = staticCompositionLocalOf<AdManager> { error("AdManager not provided") }

@Singleton
class AdManager @Inject constructor(@ApplicationContext private val ctx: Context) {
    private val main = Handler(Looper.getMainLooper())
    private var interstitial: InterstitialAd? = null
    private var rewarded: RewardedAd? = null
    private var loadingI = false
    private var loadingR = false
    private var lastShown = 0L
    private var started = false

    private val _ready = MutableStateFlow(false)
    /** True once the Mobile Ads SDK is initialised (after consent). Banners wait for this. */
    val sdkReady: StateFlow<Boolean> = _ready.asStateFlow()

    /** Runs the consent (UMP) flow, then initialises ads. Call once from the activity. */
    fun start(activity: Activity) {
        if (started) return
        started = true
        val info = UserMessagingPlatform.getConsentInformation(activity)
        info.requestConsentInfoUpdate(activity, ConsentRequestParameters.Builder().build(), {
            UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { _ ->
                if (info.canRequestAds()) initSdk()
            }
        }, { _ -> if (info.canRequestAds()) initSdk() })
        if (info.canRequestAds()) initSdk()
    }

    @Synchronized
    private fun initSdk() {
        if (_ready.value) return
        val devices = BuildConfig.ADMOB_TEST_DEVICES.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        MobileAds.setRequestConfiguration(RequestConfiguration.Builder().setTestDeviceIds(devices).build())
        MobileAds.initialize(ctx) {
            main.post {
                _ready.value = true
                loadInterstitial()
                loadRewarded()
            }
        }
    }

    private fun loadInterstitial() {
        if (loadingI || interstitial != null || !_ready.value) return
        loadingI = true
        InterstitialAd.load(ctx, AdConfig.interstitialId, AdRequest.Builder().build(), object : InterstitialAdLoadCallback() {
            override fun onAdLoaded(ad: InterstitialAd) { interstitial = ad; loadingI = false }
            override fun onAdFailedToLoad(e: LoadAdError) { interstitial = null; loadingI = false }
        })
    }

    private fun loadRewarded() {
        if (loadingR || rewarded != null || !_ready.value) return
        loadingR = true
        RewardedAd.load(ctx, AdConfig.rewardedId, AdRequest.Builder().build(), object : RewardedAdLoadCallback() {
            override fun onAdLoaded(ad: RewardedAd) { rewarded = ad; loadingR = false }
            override fun onAdFailedToLoad(e: LoadAdError) { rewarded = null; loadingR = false }
        })
    }

    /** Shows an interstitial if one is ready, then runs [onDone]. Never blocks the user if no ad is available. */
    fun showInterstitial(activity: Activity?, ignoreCooldown: Boolean = false, onDone: () -> Unit) {
        val ad = interstitial
        val now = SystemClock.elapsedRealtime()
        if (activity == null || ad == null || (!ignoreCooldown && now - lastShown < AdConfig.INTERSTITIAL_MIN_INTERVAL_MS)) {
            if (ad == null) loadInterstitial()
            onDone(); return
        }
        var finished = false
        fun done() { if (!finished) { finished = true; onDone() } }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitial = null; lastShown = SystemClock.elapsedRealtime(); loadInterstitial(); done()
            }
            override fun onAdFailedToShowFullScreenContent(e: AdError) { interstitial = null; loadInterstitial(); done() }
        }
        ad.show(activity)
    }

    fun isRewardedReady(): Boolean = rewarded != null

    /** [onEarned] runs only after the user fully watched the ad and earned the reward. */
    fun showRewarded(activity: Activity?, onEarned: () -> Unit, onUnavailable: () -> Unit) {
        val ad = rewarded
        if (activity == null || ad == null) { loadRewarded(); onUnavailable(); return }
        var earned = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() { rewarded = null; loadRewarded(); if (earned) onEarned() }
            override fun onAdFailedToShowFullScreenContent(e: AdError) { rewarded = null; loadRewarded(); onUnavailable() }
        }
        ad.show(activity) { _ -> earned = true }
    }
}
