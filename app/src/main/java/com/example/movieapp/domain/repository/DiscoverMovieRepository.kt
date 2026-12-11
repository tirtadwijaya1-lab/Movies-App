package com.example.movieapp.domain.repository

import com.example.movieapp.domain.model.MovieData

interface DiscoverMovieRepository {
    suspend fun discoverMoviesByGenre(genreId: Int, discoverPage: Int): Result<MovieData>
}
