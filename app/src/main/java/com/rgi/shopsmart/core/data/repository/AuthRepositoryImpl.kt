package com.rgi.shopsmart.core.data.repository

import com.rgi.shopsmart.core.network.api.DummyJsonApiService
import com.rgi.shopsmart.core.network.model.AuthLoginRequestDto
import com.rgi.shopsmart.core.network.model.AuthUserDto
import com.rgi.shopsmart.domain.repository.AuthRepository
import retrofit2.HttpException
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val api: DummyJsonApiService
) : AuthRepository {
    override suspend fun login(username: String, password: String): AuthUserDto {
        val response = api.login(AuthLoginRequestDto(username = username, password = password))
        if (!response.isSuccessful) {
            val message = when (response.code()) {
                400, 401 -> "Username or password is incorrect. Use a DummyJSON demo account."
                else -> "Sign in failed (${response.code()}). Please try again."
            }
            throw AuthFailure(message)
        }
        return response.body() ?: throw AuthFailure("The sign-in response was empty.")
    }
}

class AuthFailure(message: String) : Exception(message)
