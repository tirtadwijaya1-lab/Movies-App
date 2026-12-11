package com.example.movieapp.data.remote.api

import com.example.movieapp.data.remote.dto.GenreListResponseDto
import retrofit2.http.GET

interface GenreMovieApiService {
    @GET("genre/movie/list")
    suspend fun getGenreMovies(): GenreListResponseDto
}
