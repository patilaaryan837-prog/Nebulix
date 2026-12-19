package com.nebulix.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nebulix.app.ads.AdManager
import com.nebulix.app.ads.LocalAdManager
import com.nebulix.app.data.local.AppPrefs
import com.nebulix.app.ui.NebulixRoot
import com.nebulix.app.ui.theme.NebulixTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var ads: AdManager
    @Inject lateinit var prefs: AppPrefs

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ads.start(this) // consent form (if required), then AdMob init + ad preloading
        setContent {
            val mode by prefs.theme.collectAsStateWithLifecycle()
            val dark = when (mode) { 0 -> isSystemInDarkTheme(); 1 -> true; else -> false }
            CompositionLocalProvider(LocalAdManager provides ads) {
                NebulixTheme(darkTheme = dark) {
                    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { NebulixRoot() }
                }
            }
        }
    }
}
