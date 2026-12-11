package com.example.movieapp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class TrailerResponseDto(
    val results: List<TrailerDto>
)

@Serializable
data class TrailerDto(
    val id: String,
    val key: String,
    val name: String,
    val site: String,
    val type: String
)
