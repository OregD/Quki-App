package com.prototype001.app.data.repository

import com.prototype001.app.data.local.dao.QukiAuthDao
import com.prototype001.app.data.local.dao.QukiUserDao
import com.prototype001.app.data.local.entity.AuthSessionEntity
import com.prototype001.app.data.local.entity.UserEntity
import com.prototype001.app.data.remote.RemoteUserDataSource
import com.prototype001.app.domain.enums.SyncStatus
import com.prototype001.app.domain.enums.UserRole
import com.prototype001.app.domain.model.AuthSession
import com.prototype001.app.domain.model.AuthState
import com.prototype001.app.domain.model.ChildProfile
import com.prototype001.app.domain.repository.AuthRepository
import com.prototype001.app.domain.repository.ChildProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authDao: QukiAuthDao,
    private val userDao: QukiUserDao,
    private val remoteUserDs: RemoteUserDataSource,
    private val childProfileRepo: ChildProfileRepository
) : AuthRepository {

    override fun observeAuthState(): Flow<AuthState> {
        return authDao.observeActiveAuthSession().map { entity ->
            if (entity == null) {
                AuthState.Unauthenticated
            } else {
                val session = mapToDomain(entity)
                if (session.isOffline) {
                    AuthState.OfflineAuthenticated(session)
                } else if (System.currentTimeMillis() > session.expiresAt) {
                    AuthState.SessionExpired(session.email)
                } else {
                    AuthState.Authenticated(session)
                }
            }
        }
    }

    override suspend fun getCurrentSession(): AuthSession? {
        val entity = authDao.getActiveAuthSession() ?: return null
        return mapToDomain(entity)
    }

    override suspend fun loginParent(email: String, passwordHash: String): Result<AuthSession> {
        // Try Remote Authentication
        val remoteResult = remoteUserDs.authenticateParent(email, passwordHash)
        if (remoteResult.isSuccess) {
            val session = remoteResult.getOrThrow()
            saveSessionLocally(session)
            
            // Save Parent User in Room
            userDao.insertUser(
                UserEntity(
                    userId = session.userId,
                    role = session.role,
                    displayName = email.substringBefore("@"),
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis(),
                    syncStatus = SyncStatus.SYNCED
                )
            )
            return Result.success(session)
        }

        // Offline Fallback for existing local session
        val localSession = getCurrentSession()
        return if (localSession != null && localSession.email == email) {
            val offlineSession = localSession.copy(isOffline = true)
            saveSessionLocally(offlineSession)
            Result.success(offlineSession)
        } else {
            Result.failure(remoteResult.exceptionOrNull() ?: IllegalStateException("Gagal masuk"))
        }
    }

    override suspend fun selectChildProfile(childUserId: String): Result<ChildProfile> {
        val profile = childProfileRepo.getChildProfile(childUserId)
        return if (profile != null) {
            Result.success(profile)
        } else {
            Result.failure(IllegalArgumentException("Profil anak tidak ditemukan"))
        }
    }

    override suspend fun logout() {
        authDao.clearAuthSessions()
    }

    override suspend fun restoreSession(): Result<AuthSession> {
        val session = getCurrentSession() ?: return Result.failure(IllegalStateException("Tidak ada sesi tersimpan"))
        return if (System.currentTimeMillis() <= session.expiresAt) {
            Result.success(session)
        } else {
            // Attempt remote restore
            val remoteResult = remoteUserDs.restoreSession(session.token)
            if (remoteResult.isSuccess) {
                val restored = remoteResult.getOrThrow()
                saveSessionLocally(restored)
                Result.success(restored)
            } else {
                Result.failure(IllegalStateException("Sesi telah kadaluarsa"))
            }
        }
    }

    private suspend fun saveSessionLocally(session: AuthSession) {
        authDao.insertAuthSession(
            AuthSessionEntity(
                userId = session.userId,
                email = session.email,
                token = session.token,
                role = session.role,
                expiresAt = session.expiresAt,
                isOffline = session.isOffline,
                lastActiveAt = System.currentTimeMillis()
            )
        )
    }

    private fun mapToDomain(entity: AuthSessionEntity): AuthSession {
        return AuthSession(
            userId = entity.userId,
            email = entity.email,
            token = entity.token,
            role = entity.role,
            expiresAt = entity.expiresAt,
            isOffline = entity.isOffline,
            lastActiveAt = entity.lastActiveAt
        )
    }
}