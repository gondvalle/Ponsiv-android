package com.ponsiv.infrastructure.persistence.database.dao

import androidx.room.*
import com.ponsiv.infrastructure.persistence.database.entity.LikeEntity
import com.ponsiv.infrastructure.persistence.database.entity.WardrobeProductEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EngagementDao {
    // Likes
    @Query("SELECT * FROM likes WHERE userId = :userId ORDER BY createdAt DESC")
    suspend fun getLikesByUser(userId: String): List<LikeEntity>

    @Query("SELECT * FROM likes WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeLikesByUser(userId: String): Flow<List<LikeEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM likes WHERE userId = :userId AND productId = :productId)")
    suspend fun isLiked(userId: String, productId: String): Boolean

    @Query("SELECT productId FROM likes WHERE userId = :userId ORDER BY createdAt DESC")
    suspend fun getLikedProductIds(userId: String): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLike(like: LikeEntity)

    @Query("DELETE FROM likes WHERE userId = :userId AND productId = :productId")
    suspend fun deleteLike(userId: String, productId: String)

    @Query("SELECT productId, COUNT(*) as count FROM likes GROUP BY productId")
    suspend fun getLikeCounts(): List<LikeCount>

    // Wardrobe Products
    @Query("SELECT * FROM wardrobe_products WHERE userId = :userId ORDER BY createdAt DESC")
    suspend fun getWardrobeProductsByUser(userId: String): List<WardrobeProductEntity>

    @Query("SELECT * FROM wardrobe_products WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeWardrobeProductsByUser(userId: String): Flow<List<WardrobeProductEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM wardrobe_products WHERE userId = :userId AND productId = :productId)")
    suspend fun isInWardrobe(userId: String, productId: String): Boolean

    @Query("SELECT productId FROM wardrobe_products WHERE userId = :userId ORDER BY createdAt DESC")
    suspend fun getWardrobeProductIds(userId: String): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWardrobeProduct(wardrobeProduct: WardrobeProductEntity)

    @Query("DELETE FROM wardrobe_products WHERE userId = :userId AND productId = :productId")
    suspend fun deleteWardrobeProduct(userId: String, productId: String)
}

data class LikeCount(
    val productId: String,
    val count: Int
)
