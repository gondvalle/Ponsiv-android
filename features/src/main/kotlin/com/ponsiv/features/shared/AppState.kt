package com.ponsiv.features.shared

import com.ponsiv.core.model.BrandProfile
import com.ponsiv.core.model.CartState
import com.ponsiv.core.model.Comment
import com.ponsiv.core.model.Look
import com.ponsiv.core.model.MessageThread
import com.ponsiv.core.model.Order
import com.ponsiv.core.model.Product
import com.ponsiv.core.model.User
import com.ponsiv.core.model.Wardrobe
import java.util.UUID

enum class AppPhase {
    LOADING,
    NEEDS_AUTHENTICATION,
    READY,
    FAILED
}

data class AppState(
    val phase: AppPhase = AppPhase.LOADING,
    val user: User? = null,
    val products: List<Product> = emptyList(),
    val looks: List<Look> = emptyList(),
    val cart: CartState = CartState(),
    val likedProductIDs: List<String> = emptyList(),
    val wardrobeProductIDs: List<String> = emptyList(),
    val likedProductIDsByUser: Map<UUID, List<String>> = emptyMap(),
    val wardrobeProductIDsByUser: Map<UUID, List<String>> = emptyMap(),
    val wardrobesByUser: Map<UUID, List<Wardrobe>> = emptyMap(),
    val orders: List<Order> = emptyList(),
    val likeCounts: Map<String, Int> = emptyMap(),
    val userPreferences: UserPreferences = UserPreferences(),
    val commentThreads: Map<String, List<Comment>> = emptyMap(),
    val users: List<User> = emptyList(),
    val followersByUser: Map<UUID, List<UUID>> = emptyMap(),
    val followingByUser: Map<UUID, List<UUID>> = emptyMap(),
    val followedBrands: Set<String> = emptySet(),
    val messageThreads: List<MessageThread> = emptyList(),
    val unreadThreadIDs: Set<String> = emptySet(),
    val brandSession: BrandSession? = null,
    val brandProfiles: Map<String, BrandProfile> = emptyMap(),
    val errorMessage: String? = null
)

data class BrandSession(val brandName: String)
