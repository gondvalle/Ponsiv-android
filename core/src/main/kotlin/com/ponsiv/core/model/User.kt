package com.ponsiv.core.model

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: String,
    val name: String,
    val username: String,
    val email: String? = null,
    val avatarPath: String? = null,
    val bio: String? = null,
    val followers: List<String> = emptyList(),
    val following: List<String> = emptyList(),
    val wardrobes: List<Wardrobe> = emptyList(),
    val brandProfile: BrandProfile? = null
)
