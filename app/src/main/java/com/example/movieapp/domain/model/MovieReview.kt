package com.example.movieapp.domain.model

data class MovieReviews(
    val page: Int,
    val totalPages: Int,
    val reviews: List<Review>
)

data class Review(
    val id: String,
    val author: String,
    val content: String,
    val createdAt: String
)
