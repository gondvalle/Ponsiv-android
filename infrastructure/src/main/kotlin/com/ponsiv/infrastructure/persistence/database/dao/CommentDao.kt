package com.ponsiv.infrastructure.persistence.database.dao

import androidx.room.*
import com.ponsiv.infrastructure.persistence.database.entity.CommentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CommentDao {
    @Query("SELECT * FROM comments WHERE resourceID = :resourceID AND resourceType = :resourceType ORDER BY createdAt ASC")
    suspend fun getCommentsByResource(resourceID: String, resourceType: String): List<CommentEntity>

    @Query("SELECT * FROM comments WHERE resourceID = :resourceID AND resourceType = :resourceType ORDER BY createdAt ASC")
    fun observeCommentsByResource(resourceID: String, resourceType: String): Flow<List<CommentEntity>>

    @Query("SELECT * FROM comments WHERE id = :id")
    suspend fun getCommentById(id: String): CommentEntity?

    @Query("SELECT * FROM comments WHERE parentID = :parentID ORDER BY createdAt ASC")
    suspend fun getReplies(parentID: String): List<CommentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: CommentEntity)

    @Delete
    suspend fun deleteComment(comment: CommentEntity)

    @Query("DELETE FROM comments WHERE id = :id")
    suspend fun deleteCommentById(id: String)

    @Query("DELETE FROM comments WHERE parentID = :parentID")
    suspend fun deleteReplies(parentID: String)

    @Query("DELETE FROM comments WHERE resourceID = :resourceID AND resourceType = :resourceType")
    suspend fun deleteCommentsByResource(resourceID: String, resourceType: String)
}
