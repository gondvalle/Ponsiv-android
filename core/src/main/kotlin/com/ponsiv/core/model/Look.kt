package com.ponsiv.core.model

import kotlinx.serialization.Serializable

@Serializable
data class Look(
    val id: String,
    val title: String,
    val description: String? = null,
    val authorId: String,
    val productIds: List<String> = emptyList(),
    val coverImagePath: String? = null,
    val galleryImagePaths: List<String> = emptyList(),
    val tags: List<String> = emptyList(),
    val likedBy: List<String> = emptyList(),
    val savedBy: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)
