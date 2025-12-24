package com.ponsiv.core.model

import kotlinx.serialization.Serializable

@Serializable
data class BrandProfile(
    val id: String,
    var description: String = "",
    var highlightedProductIDs: List<String> = emptyList(),
    var claim: String? = null,
    var socialLinks: List<BrandSocialLink> = emptyList(),
    var theme: String? = null
)

@Serializable
data class BrandSocialLink(
    val platform: String,
    val url: String
)
