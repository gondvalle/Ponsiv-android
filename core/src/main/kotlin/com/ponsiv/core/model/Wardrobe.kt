package com.ponsiv.core.model

import kotlinx.serialization.Serializable

@Serializable
data class Wardrobe(
    val id: String,
    val name: String,
    val productIds: List<String> = emptyList(),
    val isAllWardrobe: Boolean = false,
    val coverImagePath: String? = null
)
