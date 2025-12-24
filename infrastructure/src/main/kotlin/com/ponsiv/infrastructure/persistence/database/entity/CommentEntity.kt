package com.ponsiv.infrastructure.persistence.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ponsiv.core.model.Comment
import java.util.UUID

@Entity(tableName = "comments")
data class CommentEntity(
    @PrimaryKey
    val id: String,
    val resourceID: String,
    val resourceType: String,
    val authorId: String,
    val authorName: String,
    val authorAvatarPath: String? = null,
    val message: String,
    val parentID: String? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun toComment(): Comment = Comment(
        id = UUID.fromString(id),
        resourceID = resourceID,
        resourceType = Comment.ResourceType.valueOf(resourceType),
        author = Comment.Author(
            id = UUID.fromString(authorId),
            name = authorName,
            avatarPath = authorAvatarPath
        ),
        message = message,
        parentID = parentID?.let { UUID.fromString(it) },
        createdAt = createdAt
    )

    companion object {
        fun fromComment(comment: Comment): CommentEntity = CommentEntity(
            id = comment.id.toString(),
            resourceID = comment.resourceID,
            resourceType = comment.resourceType.name,
            authorId = comment.author.id.toString(),
            authorName = comment.author.name,
            authorAvatarPath = comment.author.avatarPath,
            message = comment.message,
            parentID = comment.parentID?.toString(),
            createdAt = comment.createdAt
        )
    }
}
