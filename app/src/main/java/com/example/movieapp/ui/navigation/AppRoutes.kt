package com.example.movieapp.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
object GenreScreenRoute

@Serializable
data class DiscoverMovieScreenRoute(
    val genreId: Int,
    val genreName: String
)

@Serializable
data class MovieDetailScreenRoute(
    val movieId: Int
)
