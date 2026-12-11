package com.example.movieapp.data.remote.api

import com.example.movieapp.data.remote.dto.MovieDto
import com.example.movieapp.data.remote.dto.ReviewResponseDto
import com.example.movieapp.data.remote.dto.TrailerResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface MovieApiService {
    @GET("movie/{movie_id}")
    suspend fun getMovieDetails(
        @Path("movie_id") movieId: Int
    ): MovieDto

    @GET("movie/{movie_id}/reviews")
    suspend fun getMovieReviews(
        @Path("movie_id") movieId: Int,
        @Query("page") page: Int
    ): ReviewResponseDto

    @GET("movie/{movie_id}/videos")
    suspend fun getMovieTrailer(
        @Path("movie_id") movieId: Int
    ): TrailerResponseDto
}