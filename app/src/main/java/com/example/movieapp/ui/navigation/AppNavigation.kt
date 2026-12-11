package com.example.movieapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.movieapp.ui.screen.detail.MovieDetailScreen
import com.example.movieapp.ui.screen.discover.DiscoverMoviesScreen
import com.example.movieapp.ui.screen.genre.PickGenreScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = GenreScreenRoute
    ) {
        /* 1. Pick Genre Screen */
        composable<GenreScreenRoute> {
            PickGenreScreen(
                onGenreClick = { genreId, genreName ->
                    navController.navigate(
                        DiscoverMovieScreenRoute(
                            genreId = genreId,
                            genreName = genreName
                        )
                    )
                }
            )
        }

        /* 2. Discover Movies Screen */
        composable<DiscoverMovieScreenRoute> { backStackEntry ->
            val route: DiscoverMovieScreenRoute = backStackEntry.toRoute()
            DiscoverMoviesScreen(
                genreName = route.genreName,
                onMovieClick = { movieId ->
                    navController.navigate(MovieDetailScreenRoute(movieId = movieId))
                },
                onBackClick = {
                    navController.navigateUp()
                }
            )
        }

        /* 3. Movie Details Screen */
        composable<MovieDetailScreenRoute> {
            MovieDetailScreen(
                onBackClick = {
                    navController.navigateUp()
                }
            )
        }
    }
}