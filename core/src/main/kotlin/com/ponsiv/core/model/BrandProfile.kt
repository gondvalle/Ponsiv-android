package com.ponsiv.core.model

import kotlinx.serialization.Serializable

@Serializable
data class BrandProfile(
    val id: String,
    val name: String,
    val logoPath: String? = null,
    val description: String? = null,
    val followers: List<String> = emptyList(),
    val website: String? = null,
    val catalogProductIds: List<String> = emptyList()
)
