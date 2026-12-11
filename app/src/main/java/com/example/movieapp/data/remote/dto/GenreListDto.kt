package com.example.movieapp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GenreListResponseDto(
    val genres: List<GenreDto>
)

@Serializable
data class GenreDto(
    val id: Int,

    @SerialName("name")
    val genreName: String
)
