package com.nebulix.app.ui.navigation

import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nebulix.app.ads.BannerAd
import com.nebulix.app.ui.explore.ExploreScreen
import com.nebulix.app.ui.explore.WallpaperListScreen
import com.nebulix.app.ui.favorites.LibraryKind
import com.nebulix.app.ui.favorites.LibraryScreen
import com.nebulix.app.ui.home.HomeScreen
import com.nebulix.app.ui.live.LiveDetailScreen
import com.nebulix.app.ui.live.LiveScreen
import com.nebulix.app.ui.profile.AboutScreen
import com.nebulix.app.ui.profile.PrivacyScreen
import com.nebulix.app.ui.profile.ProfileScreen
import com.nebulix.app.ui.profile.SettingsScreen
import com.nebulix.app.ui.theme.ElectricPurple
import com.nebulix.app.ui.theme.NebulaSurface
import com.nebulix.app.ui.theme.NeonCyan
import com.nebulix.app.ui.theme.TextSecondary
import com.nebulix.app.ui.viewer.ViewerScreen

object Routes {
    const val HOME = "home"
    const val EXPLORE = "explore"
    const val LIVE = "live"
    const val FAVORITES = "favorites"
    const val PROFILE = "profile"
    const val LIST = "list/{title}/{query}"
    const val VIEWER = "viewer"
    const val LIVE_DETAIL = "livedetail"
    const val DOWNLOADS = "downloads"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
    const val ABOUT = "about"
    const val PRIVACY = "privacy"
    fun list(title: String, query: String) = "list/${Uri.encode(title)}/${Uri.encode(query)}"
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private fun NavHostController.goTab(route: String) = navigate(route) {
    popUpTo(Routes.HOME) { saveState = true }
    launchSingleTop = true
    restoreState = true
}

@Composable
fun NebulixNavHost() {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val tabs = listOf(
        Tab(Routes.HOME, "Home", Icons.Filled.Home), Tab(Routes.EXPLORE, "Explore", Icons.Filled.Explore),
        Tab(Routes.LIVE, "Live", Icons.Filled.PlayCircle), Tab(Routes.FAVORITES, "Favorites", Icons.Filled.Favorite),
        Tab(Routes.PROFILE, "Profile", Icons.Filled.Person)
    )
    val openViewer = { nav.navigate(Routes.VIEWER) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp),
        bottomBar = {
            // Banner only on the main browsing tabs, never on previews or dialogs.
            if (tabs.any { it.route == route }) Column {
                BannerAd()
                NavigationBar(containerColor = NebulaSurface) {
                    tabs.forEach { t ->
                        NavigationBarItem(
                            selected = route == t.route, onClick = { nav.goTab(t.route) },
                            icon = { Icon(t.icon, t.label) }, label = { Text(t.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = NeonCyan, selectedTextColor = NeonCyan,
                                indicatorColor = ElectricPurple.copy(alpha = 0.25f),
                                unselectedIconColor = TextSecondary, unselectedTextColor = TextSecondary
                            )
                        )
                    }
                }
            }
        }
    ) { pad ->
        NavHost(nav, startDestination = Routes.HOME, modifier = Modifier.padding(pad)) {
            composable(Routes.HOME) {
                HomeScreen(
                    onSearch = { q -> nav.navigate(Routes.list("Results: $q", q)) },
                    onCategory = { c -> nav.navigate(Routes.list(c.name, c.query)) },
                    onSeeAllCategories = { nav.goTab(Routes.EXPLORE) },
                    onOpenViewer = { openViewer() },
                    onOpenLiveDetail = { nav.navigate(Routes.LIVE_DETAIL) },
                    onSeeAllLive = { nav.goTab(Routes.LIVE) }
                )
            }
            composable(Routes.EXPLORE) { ExploreScreen { c -> nav.navigate(Routes.list(c.name, c.query)) } }
            composable(Routes.LIVE) { LiveScreen(onOpen = { nav.navigate(Routes.LIVE_DETAIL) }) }
            composable(Routes.FAVORITES) { LibraryScreen(LibraryKind.FAVORITES, null, { openViewer() }) }
            composable(Routes.PROFILE) {
                ProfileScreen(
                    onDownloads = { nav.navigate(Routes.DOWNLOADS) }, onHistory = { nav.navigate(Routes.HISTORY) },
                    onSettings = { nav.navigate(Routes.SETTINGS) }, onAbout = { nav.navigate(Routes.ABOUT) },
                    onPrivacy = { nav.navigate(Routes.PRIVACY) }
                )
            }
            composable(
                Routes.LIST,
                arguments = listOf(navArgument("title") { type = NavType.StringType }, navArgument("query") { type = NavType.StringType })
            ) { e ->
                WallpaperListScreen(
                    title = Uri.decode(e.arguments?.getString("title").orEmpty()),
                    query = Uri.decode(e.arguments?.getString("query").orEmpty()),
                    onBack = { nav.popBackStack() }, onOpenViewer = { openViewer() }
                )
            }
            composable(Routes.VIEWER) { ViewerScreen(onBack = { nav.popBackStack() }) }
            composable(Routes.LIVE_DETAIL) { LiveDetailScreen(onBack = { nav.popBackStack() }) }
            composable(Routes.DOWNLOADS) { LibraryScreen(LibraryKind.DOWNLOADS, { nav.popBackStack() }, { openViewer() }) }
            composable(Routes.HISTORY) { LibraryScreen(LibraryKind.HISTORY, { nav.popBackStack() }, { openViewer() }) }
            composable(Routes.SETTINGS) { SettingsScreen { nav.popBackStack() } }
            composable(Routes.ABOUT) { AboutScreen { nav.popBackStack() } }
            composable(Routes.PRIVACY) { PrivacyScreen { nav.popBackStack() } }
        }
    }
}
