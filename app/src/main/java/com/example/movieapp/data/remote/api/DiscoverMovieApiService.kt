package com.example.movieapp.data.remote.api

import com.example.movieapp.data.remote.dto.MovieListResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface DiscoverMovieApiService {
    @GET("discover/movie")
    suspend fun discoverMoviesByGenre(
        @Query("with_genres") genreId: Int,
        @Query("page") page: Int
    ): MovieListResponseDto
}