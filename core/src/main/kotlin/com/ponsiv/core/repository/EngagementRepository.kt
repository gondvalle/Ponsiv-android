package com.ponsiv.core.repository

import com.ponsiv.core.model.Wardrobe
import java.util.UUID

interface EngagementRepository {
    suspend fun isLiked(productID: String, userID: UUID): Boolean
    suspend fun toggleLike(productID: String, userID: UUID): Boolean
    suspend fun likedIDs(userID: UUID): List<String>
    suspend fun isInWardrobe(productID: String, userID: UUID): Boolean
    suspend fun toggleWardrobe(productID: String, userID: UUID): Boolean
    suspend fun wardrobeIDs(userID: UUID): List<String>
    suspend fun wardrobes(userID: UUID): List<Wardrobe>
    suspend fun createWardrobe(name: String, userID: UUID, initialProductIDs: List<String>): Wardrobe
    suspend fun updateWardrobeMembership(productID: String, wardrobeIDs: List<UUID>, userID: UUID): List<Wardrobe>
    suspend fun removeProductFromAllWardrobes(productID: String, userID: UUID)
    suspend fun updateWardrobe(wardrobe: Wardrobe, userID: UUID): Wardrobe
    suspend fun deleteWardrobe(id: UUID, userID: UUID)
    suspend fun setWardrobeCover(wardrobeID: UUID, productID: String?, imagePath: String?, userID: UUID): Wardrobe
}
