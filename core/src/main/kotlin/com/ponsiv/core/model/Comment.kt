package com.ponsiv.core.model

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class Comment(
    val id: @Serializable(with = UUIDSerializer::class) UUID = UUID.randomUUID(),
    var resourceID: String,
    var resourceType: ResourceType,
    var author: Author,
    var parentID: @Serializable(with = UUIDSerializer::class) UUID? = null,
    var message: String,
    @Serializable(with = InstantSerializer::class)
    var createdAt: Instant = Clock.System.now()
) {
    @Serializable
    data class Author(
        val id: @Serializable(with = UUIDSerializer::class) UUID,
        val name: String,
        val avatarPath: String? = null
    )

    @Serializable
    enum class ResourceType {
        LOOK,
        PRODUCT,
        POST,
        OTHER
    }
}
