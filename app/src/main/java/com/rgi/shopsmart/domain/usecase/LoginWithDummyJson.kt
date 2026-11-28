package com.rgi.shopsmart.domain.usecase

import com.rgi.shopsmart.core.network.model.AuthUserDto
import com.rgi.shopsmart.domain.repository.AuthRepository
import javax.inject.Inject

class LoginWithDummyJson @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(username: String, password: String): AuthUserDto =
        repository.login(username.trim(), password)
}
