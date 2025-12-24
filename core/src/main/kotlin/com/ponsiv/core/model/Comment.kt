package com.ponsiv.core.model

import kotlinx.serialization.Serializable

@Serializable
data class Comment(
    val id: String,
    val resourceID: String,
    val resourceType: ResourceType,
    val author: Author,
    val message: String,
    val parentID: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val likes: Int = 0,
    val replies: List<Comment> = emptyList()
) {
    @Serializable
    data class Author(
        val id: String,
        val name: String,
        val avatarPath: String? = null
    )

    @Serializable
    enum class ResourceType {
        PRODUCT,
        LOOK
    }
}
