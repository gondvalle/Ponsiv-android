package com.ponsiv.features.shared

import kotlinx.serialization.Serializable

@Serializable
data class UserPreferences(
    val followedBrands: List<String> = emptyList()
)
