package com.prototype001.app.domain.model

import com.prototype001.app.domain.enums.UserRole

data class AuthSession(
    val userId: String,
    val email: String?,
    val token: String,
    val role: UserRole,
    val expiresAt: Long,
    val isOffline: Boolean = false,
    val lastActiveAt: Long = System.currentTimeMillis()
)

sealed interface AuthState {
    data object Unauthenticated : AuthState
    data object Authenticating : AuthState
    data class Authenticated(val session: AuthSession) : AuthState
    data class SessionExpired(val lastEmail: String?) : AuthState
    data class OfflineAuthenticated(val session: AuthSession) : AuthState
}

data class ParentChildRelationship(
    val relationshipId: String,
    val parentUserId: String,
    val childUserId: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class ContentVersion(
    val bookId: String,
    val version: Int,
    val updatedAt: Long
)