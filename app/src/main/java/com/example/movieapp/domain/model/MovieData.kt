package com.example.movieapp.domain.model

data class MovieData(
    val pages: Int,
    val totalPages: Int,
    val movies: List<Movie>
)

data class Movie(
    val id: Int,
    val title: String,
    val overview: String,
    val adult: Boolean,
    val posterPath: String? = null,
    val backdropPath: String? = null,
    val releaseDate: String? = null,
    val voteAverage: Double = 0.0
)
