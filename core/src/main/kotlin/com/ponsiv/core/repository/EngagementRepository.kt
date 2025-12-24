package com.ponsiv.core.repository

import com.ponsiv.core.model.Wardrobe

interface EngagementRepository {
    suspend fun isLiked(productID: String, userID: String): Boolean
    suspend fun toggleLike(productID: String, userID: String): Boolean
    suspend fun likedIDs(userID: String): List<String>
    suspend fun isInWardrobe(productID: String, userID: String): Boolean
    suspend fun toggleWardrobe(productID: String, userID: String): Boolean
    suspend fun wardrobeIDs(userID: String): List<String>
    suspend fun wardrobes(userID: String): List<Wardrobe>
    suspend fun createWardrobe(name: String, userID: String, initialProductIDs: List<String>): Wardrobe
    suspend fun updateWardrobeMembership(productID: String, wardrobeIDs: List<String>, userID: String): List<Wardrobe>
    suspend fun removeProductFromAllWardrobes(productID: String, userID: String)
    suspend fun updateWardrobe(wardrobe: Wardrobe, userID: String): Wardrobe
    suspend fun deleteWardrobe(id: String, userID: String)
    suspend fun setWardrobeCover(wardrobeID: String, productID: String?, imagePath: String?, userID: String): Wardrobe
}
