package com.kino.app.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.edit
import androidx.core.net.toUri
import com.kino.app.R
import com.kino.app.ui.theme.KinoAccent
import com.kino.app.ui.theme.KinoSurface
import com.kino.app.ui.theme.KinoTextPrimary
import com.kino.app.ui.theme.KinoTextSecondary
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.kino.app.core.MediaType
import com.kino.app.core.isTvDevice
import com.kino.app.ui.browse.BrowseScreen
import com.kino.app.ui.components.GlassTopBar
import com.kino.app.ui.detail.DetailScreen
import com.kino.app.ui.home.HomeScreen
import com.kino.app.ui.navigation.MainTab
import com.kino.app.ui.navigation.Screen
import com.kino.app.ui.player.PlayerScreen
import com.kino.app.ui.search.SearchScreen
import com.kino.app.ui.theme.KinoBackground
import com.kino.app.ui.theme.KinoTypography
import com.kino.app.ui.watchlist.WatchlistScreen

@Composable
fun KinoApp() {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isTv = remember { context.isTvDevice() }

    val prefs = remember {
        context.getSharedPreferences("kino_prefs", android.content.Context.MODE_PRIVATE)
    }
    var showAdGuardNotice by remember {
        mutableStateOf(!prefs.getBoolean("adblock_notice_seen", false))
    }

    val showTopBar = currentRoute in setOf(
        Screen.Home.route,
        Screen.Movies.route,
        Screen.TvShows.route,
        Screen.Search.route,
        Screen.Library.route
    )

    val navigateToTab: (MainTab) -> Unit = { tab ->
        navController.navigate(tab.route) {
            popUpTo(Screen.Home.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    val selectedTabIndex = MainTab.fromRoute(currentRoute).index

    MaterialTheme(
        typography = KinoTypography,
        colorScheme = androidx.compose.material3.darkColorScheme(
            background = KinoBackground,
            surface = KinoBackground
        )
    ) {
        androidx.compose.material3.Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = KinoBackground,
            topBar = {
                if (showTopBar && isTv) {
                    GlassTopBar(
                        tabs = MainTab.entries.map {
                            com.kino.app.ui.components.TopBarTab(it.label, it.icon)
                        },
                        selectedIndex = selectedTabIndex,
                        onTabSelected = { index -> navigateToTab(MainTab.entries[index]) }
                    )
                }
            },
            bottomBar = {
                if (showTopBar && !isTv) {
                    KinoBottomBar(
                        selectedIndex = selectedTabIndex,
                        onTabSelected = { index -> navigateToTab(MainTab.entries[index]) }
                    )
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Home.route,
                        modifier = Modifier.fillMaxSize(),
                        enterTransition = {
                            slideInHorizontally(
                                initialOffsetX = { 300 },
                                animationSpec = tween(400, easing = FastOutSlowInEasing)
                            ) + fadeIn(animationSpec = tween(400))
                        },
                        exitTransition = {
                            slideOutHorizontally(
                                targetOffsetX = { -300 },
                                animationSpec = tween(400, easing = FastOutSlowInEasing)
                            ) + fadeOut(animationSpec = tween(400))
                        },
                        popEnterTransition = {
                            slideInHorizontally(
                                initialOffsetX = { -300 },
                                animationSpec = tween(400, easing = FastOutSlowInEasing)
                            ) + fadeIn(animationSpec = tween(400))
                        },
                        popExitTransition = {
                            slideOutHorizontally(
                                targetOffsetX = { 300 },
                                animationSpec = tween(400, easing = FastOutSlowInEasing)
                            ) + fadeOut(animationSpec = tween(400))
                        }
                    ) {
                        composable(Screen.Home.route) {
                            HomeScreen(
                                onMediaClick = { item ->
                                    navController.navigate(
                                        Screen.Detail.createRoute(item.mediaType, item.id)
                                    )
                                },
                                onPlay = { item ->
                                    val route = if (item.mediaType == MediaType.TV) {
                                        Screen.Detail.createRoute(item.mediaType, item.id)
                                    } else {
                                        Screen.Player.createRoute(item.mediaType, item.id)
                                    }
                                    navController.navigate(route)
                                }
                            )
                        }
                        composable(Screen.Movies.route) {
                            BrowseScreen(
                                mediaType = MediaType.MOVIE,
                                onMediaClick = { item ->
                                    navController.navigate(
                                        Screen.Detail.createRoute(item.mediaType, item.id)
                                    )
                                }
                            )
                        }
                        composable(Screen.TvShows.route) {
                            BrowseScreen(
                                mediaType = MediaType.TV,
                                onMediaClick = { item ->
                                    navController.navigate(
                                        Screen.Detail.createRoute(item.mediaType, item.id)
                                    )
                                }
                            )
                        }
                        composable(Screen.Search.route) {
                            SearchScreen(
                                onMediaClick = { item ->
                                    navController.navigate(
                                        Screen.Detail.createRoute(item.mediaType, item.id)
                                    )
                                }
                            )
                        }
                        composable(Screen.Library.route) {
                            WatchlistScreen(
                                onMediaClick = { type, id ->
                                    navController.navigate(Screen.Detail.createRoute(type, id))
                                }
                            )
                        }
                        composable(
                            route = Screen.Detail.route,
                            arguments = listOf(
                                navArgument("mediaType") { type = NavType.StringType },
                                navArgument("id") { type = NavType.IntType }
                            )
                        ) {
                            DetailScreen(
                                onBack = { navController.popBackStack() },
                                onPlay = { type, id, season, episode ->
                                    navController.navigate(
                                        Screen.Player.createRoute(type, id, season, episode)
                                    )
                                }
                            )
                        }
                        composable(
                            route = Screen.Player.route,
                            arguments = listOf(
                                navArgument("mediaType") { type = NavType.StringType },
                                navArgument("id") { type = NavType.IntType },
                                navArgument("season") {
                                    type = NavType.IntType
                                    defaultValue = 1
                                },
                                navArgument("episode") {
                                    type = NavType.IntType
                                    defaultValue = 1
                                }
                            )
                        ) { entry ->
                            val mediaType = MediaType.from(
                                checkNotNull(entry.arguments?.getString("mediaType"))
                            )
                            val id = checkNotNull(entry.arguments?.getInt("id"))
                            val season = entry.arguments?.getInt("season") ?: 1
                            val episode = entry.arguments?.getInt("episode") ?: 1
                            PlayerScreen(
                                mediaType = mediaType,
                                tmdbId = id,
                                season = season,
                                episode = episode,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }

        if (showAdGuardNotice) {
            AdGuardNoticeDialog(
                onSetup = {
                    prefs.edit { putBoolean("adblock_notice_seen", true) }
                    showAdGuardNotice = false
                    runCatching {
                        context.startActivity(
                            android.content.Intent(
                                android.content.Intent.ACTION_VIEW,
                                "https://adguard-dns.io/en/public-dns.html".toUri()
                            )
                        )
                    }
                },
                onDismiss = {
                    prefs.edit { putBoolean("adblock_notice_seen", true) }
                    showAdGuardNotice = false
                }
            )
        }
    }
}

@Composable
private fun AdGuardNoticeDialog(
    onSetup: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = KinoSurface,
        titleContentColor = KinoTextPrimary,
        textContentColor = KinoTextSecondary,
        title = { Text(stringResource(R.string.adblock_title)) },
        text = { Text(stringResource(R.string.adblock_message)) },
        confirmButton = {
            TextButton(onClick = onSetup) {
                Text(stringResource(R.string.adblock_setup), color = KinoAccent)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.adblock_later), color = KinoTextSecondary)
            }
        }
    )
}

@Composable
private fun KinoBottomBar(
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit
) {
    NavigationBar(
        containerColor = KinoSurface,
        contentColor = KinoTextSecondary
    ) {
        MainTab.entries.forEachIndexed { index, tab ->
            NavigationBarItem(
                selected = index == selectedIndex,
                onClick = { onTabSelected(index) },
                icon = { Icon(imageVector = tab.icon, contentDescription = tab.label) },
                label = { Text(text = tab.label) },
                alwaysShowLabel = true,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = KinoAccent,
                    selectedTextColor = KinoAccent,
                    unselectedIconColor = KinoTextSecondary,
                    unselectedTextColor = KinoTextSecondary,
                    indicatorColor = KinoSurface
                )
            )
        }
    }
}
