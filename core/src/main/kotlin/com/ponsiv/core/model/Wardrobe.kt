package com.ponsiv.core.model

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class Wardrobe(
    val id: @Serializable(with = UUIDSerializer::class) UUID,
    var name: String,
    var productIDs: List<String>,
    @Serializable(with = InstantSerializer::class)
    var createdAt: Instant = Clock.System.now(),
    var coverProductID: String? = null,
    var coverImagePath: String? = null
)
