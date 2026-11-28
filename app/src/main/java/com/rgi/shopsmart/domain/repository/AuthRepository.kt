package com.rgi.shopsmart.domain.repository

import com.rgi.shopsmart.core.network.model.AuthUserDto

interface AuthRepository {
    suspend fun login(username: String, password: String): AuthUserDto
}
