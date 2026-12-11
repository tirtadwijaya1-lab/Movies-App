package com.example.movieapp.domain.model

data class GenreData(
    val genreLists: List<Genre>
)

data class Genre(
    val id: Int,
    val name: String
)
