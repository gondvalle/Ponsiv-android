package com.ponsiv.core.repository

import com.ponsiv.core.model.Comment
import java.util.UUID

interface CommentRepository {
    suspend fun loadComments(
        resourceID: String,
        resourceType: Comment.ResourceType
    ): List<Comment>

    suspend fun createComment(
        resourceID: String,
        resourceType: Comment.ResourceType,
        author: Comment.Author,
        message: String,
        parentID: UUID? = null
    ): Comment

    suspend fun deleteComment(
        commentID: UUID,
        resourceID: String,
        resourceType: Comment.ResourceType,
        requestingUserID: UUID
    )

    suspend fun toggleLike(commentID: UUID, userID: UUID): Boolean

    suspend fun likedCommentIDs(userID: UUID): List<UUID>

    suspend fun likeCounts(commentIDs: List<UUID>): Map<UUID, Int>
}
