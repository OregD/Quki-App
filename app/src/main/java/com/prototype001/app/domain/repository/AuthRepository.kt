package com.prototype001.app.domain.repository

import com.prototype001.app.domain.model.AuthSession
import com.prototype001.app.domain.model.AuthState
import com.prototype001.app.domain.model.ChildProfile
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun observeAuthState(): Flow<AuthState>
    suspend fun getCurrentSession(): AuthSession?
    suspend fun loginParent(email: String, passwordHash: String): Result<AuthSession>
    suspend fun selectChildProfile(childUserId: String): Result<ChildProfile>
    suspend fun logout()
    suspend fun restoreSession(): Result<AuthSession>
}