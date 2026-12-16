package com.turbobrowser.app.ui

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.turbobrowser.app.TurboApp
import com.turbobrowser.app.ui.navigation.Route
import com.turbobrowser.app.ui.screens.*
import kotlinx.coroutines.delay

@Composable
fun TurboRoot(app: TurboApp) {
    val nav = rememberNavController()
    val vm: TurboViewModel = viewModel(factory = androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.getInstance(app))

    NavHost(navController = nav, startDestination = Route.Splash.path) {
        composable(Route.Splash.path) {
            SplashScreen()
            LaunchedEffect(Unit) { delay(900); nav.navigate(Route.Home.path) { popUpTo(Route.Splash.path) { inclusive = true } } }
        }
        composable(Route.Home.path) { HomeScreen(vm, nav) }
        composable(Route.Browser.path) { BrowserScreen(vm, nav, incognito = false) }
        composable(Route.Tabs.path) { TabsScreen(vm, nav, incognito = false) }
        composable(Route.Downloads.path) { DownloadsScreen(vm, nav) }
        composable(Route.VideoLibrary.path) { VideoLibraryScreen(vm, nav) }
        composable(Route.MusicLibrary.path) { MusicLibraryScreen(vm, nav) }
        composable(Route.VideoPlayer.path, arguments = listOf(
            navArgument("uri") { type = NavType.StringType; defaultValue = "" },
            navArgument("title") { type = NavType.StringType; defaultValue = "Video" }
        )) { back ->
            val uri = Uri.decode(back.arguments?.getString("uri").orEmpty())
            val title = Uri.decode(back.arguments?.getString("title").orEmpty())
            VideoPlayerScreen(nav, uri, title)
        }
        composable(Route.AudioPlayer.path, arguments = listOf(
            navArgument("uri") { type = NavType.StringType; defaultValue = "" },
            navArgument("title") { type = NavType.StringType; defaultValue = "Audio" }
        )) { back ->
            val uri = Uri.decode(back.arguments?.getString("uri").orEmpty())
            val title = Uri.decode(back.arguments?.getString("title").orEmpty())
            AudioPlayerScreen(nav, uri, title)
        }
        composable(Route.Bookmarks.path) { BookmarksScreen(vm, nav) }
        composable(Route.History.path) { HistoryScreen(vm, nav) }
        composable(Route.FileManager.path) { FileManagerScreen(vm, nav) }
        composable(Route.Incognito.path) { BrowserScreen(vm, nav, incognito = true) }
        composable(Route.Settings.path) { SettingsScreen(vm, nav) }
        composable(Route.About.path) { AboutScreen(nav) }
    }
}
