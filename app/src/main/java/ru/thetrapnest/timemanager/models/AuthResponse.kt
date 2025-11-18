package ru.thetrapnest.timemanager.models

data class AuthResponse(
    val accessToken: String,
    val refreshToken: String,
    val user: User
)