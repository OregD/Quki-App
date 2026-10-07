package com.prototype001.app.data.local.dao

import androidx.room.*
import com.prototype001.app.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface QukiAuthDao {
    @Query("SELECT * FROM auth_sessions LIMIT 1")
    suspend fun getActiveAuthSession(): AuthSessionEntity?

    @Query("SELECT * FROM auth_sessions LIMIT 1")
    fun observeActiveAuthSession(): Flow<AuthSessionEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuthSession(session: AuthSessionEntity)

    @Query("DELETE FROM auth_sessions")
    suspend fun clearAuthSessions()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParentChildRelationship(relationship: ParentChildRelationshipEntity)

    @Query("SELECT * FROM parent_child_relationships WHERE parentUserId = :parentUserId")
    suspend fun getChildRelationships(parentUserId: String): List<ParentChildRelationshipEntity>

    @Query("SELECT * FROM content_versions WHERE bookId = :bookId LIMIT 1")
    suspend fun getContentVersion(bookId: String): ContentVersionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContentVersion(version: ContentVersionEntity)
}