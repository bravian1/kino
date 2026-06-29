package com.kino.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.ui.graphics.vector.ImageVector
import com.kino.app.core.MediaType

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Movies : Screen("movies")
    data object TvShows : Screen("tv")
    data object Search : Screen("search")
    data object Library : Screen("library")

    data object Detail : Screen("detail/{mediaType}/{id}") {
        fun createRoute(mediaType: MediaType, id: Int) = "detail/${mediaType.value}/$id"
    }

    data object Player : Screen("player/{mediaType}/{id}/{season}/{episode}") {
        fun createRoute(
            mediaType: MediaType,
            id: Int,
            season: Int = 1,
            episode: Int = 1
        ) = "player/${mediaType.value}/$id/$season/$episode"
    }
}

enum class MainTab(
    val index: Int,
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    HOME(0, Screen.Home.route, "Watch Now", Icons.Filled.Home),
    MOVIES(1, Screen.Movies.route, "Movies", Icons.Filled.Movie),
    TV(2, Screen.TvShows.route, "TV Shows", Icons.Filled.Tv),
    SEARCH(3, Screen.Search.route, "Search", Icons.Filled.Search),
    LIBRARY(4, Screen.Library.route, "Library", Icons.Filled.VideoLibrary);

    companion object {
        fun fromRoute(route: String?): MainTab =
            entries.firstOrNull { route?.startsWith(it.route) == true } ?: HOME
    }
}
