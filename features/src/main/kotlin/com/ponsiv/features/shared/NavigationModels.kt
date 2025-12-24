package com.ponsiv.features.shared

import com.ponsiv.core.model.Look
import com.ponsiv.core.model.Product
import com.ponsiv.core.model.Wardrobe
import java.util.UUID

sealed class LikedResource {
    data class ProductItem(val product: Product) : LikedResource()
    data class LookItem(val look: Look) : LikedResource()
}

data class FeedLaunch(
    val products: List<Product>,
    val startProductId: String
)

data class LooksFeedLaunch(
    val looks: List<Look>,
    val startLookId: String,
    val isFromProfile: Boolean = false
)

data class LikedFeedLaunch(
    val items: List<LikedResource>,
    val startID: String,
    val ownerID: UUID,
    val sourceWardrobe: Wardrobe? = null
)

sealed class FollowListKind {
    data class Followers(val userID: UUID) : FollowListKind()
    data class Following(val userID: UUID) : FollowListKind()

    val title: String
        get() = when (this) {
            is Followers -> "Seguidores"
            is Following -> "Siguiendo"
        }

    val userId: UUID
        get() = when (this) {
            is Followers -> userID
            is Following -> userID
        }
}
