package com.nebulix.app.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.nebulix.app.ads.LocalAdManager
import com.nebulix.app.ui.navigation.NebulixNavHost
import com.nebulix.app.ui.splash.SplashScreen
import com.nebulix.app.util.findActivity

@Composable
fun NebulixRoot() {
    var splashDone by rememberSaveable { mutableStateOf(false) }
    var startAdShown by rememberSaveable { mutableStateOf(false) }
    val ads = LocalAdManager.current
    val act = LocalContext.current.findActivity()

    // Interstitial when the app starts (right after the intro), if one is ready.
    LaunchedEffect(splashDone) {
        if (splashDone && !startAdShown) {
            startAdShown = true
            ads.showInterstitial(act, ignoreCooldown = true) { }
        }
    }
    Crossfade(targetState = splashDone, animationSpec = tween(700), label = "root") { done ->
        if (done) NebulixNavHost() else SplashScreen { splashDone = true }
    }
}
