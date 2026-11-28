package com.rgi.shopsmart.domain.model

data class User(
    val email: String,
    val displayName: String,
    val tier: String = "Silver Member",
    val isGuest: Boolean = false
)
