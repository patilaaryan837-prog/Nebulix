package com.nebulix.app.ads

import com.nebulix.app.BuildConfig

/** Single access point for AdMob IDs and ad rules. IDs come from /nebulix-ads.properties. */
object AdConfig {
    val bannerId: String = BuildConfig.ADMOB_BANNER_ID
    val interstitialId: String = BuildConfig.ADMOB_INTERSTITIAL_ID
    val rewardedId: String = BuildConfig.ADMOB_REWARDED_ID

    /** Completed rewarded ads needed to unlock one live wallpaper. */
    const val REWARDS_REQUIRED = 3

    /** Minimum gap between interstitials after wallpaper taps (app-start ad ignores it). Set 0 for every tap. */
    const val INTERSTITIAL_MIN_INTERVAL_MS: Long = 30_000L
}
