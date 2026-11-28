package com.rgi.shopsmart.core.network.model

import com.google.gson.annotations.SerializedName

data class AuthLoginRequestDto(
    val username: String,
    val password: String,
    val expiresInMins: Int = 60
)

data class AuthUserDto(
    val id: Int,
    val username: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    @SerializedName("accessToken") val accessToken: String? = null,
    val refreshToken: String? = null
)
