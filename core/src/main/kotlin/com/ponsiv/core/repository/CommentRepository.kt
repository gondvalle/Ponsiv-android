package com.ponsiv.core.repository

import com.ponsiv.core.model.Comment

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
        parentID: String? = null
    ): Comment

    suspend fun deleteComment(
        commentID: String,
        resourceID: String,
        resourceType: Comment.ResourceType,
        requestingUserID: String
    )
}
