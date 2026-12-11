package com.example.movieapp.domain.repository

import com.example.movieapp.domain.model.GenreData

interface GenreRepository {
    suspend fun getGenreMovies(): Result<GenreData>
}
