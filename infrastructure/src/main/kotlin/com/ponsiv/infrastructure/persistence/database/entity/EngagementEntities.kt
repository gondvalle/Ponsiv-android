package com.ponsiv.infrastructure.persistence.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "likes",
    indices = [Index(value = ["userId", "productId"], unique = true)]
)
data class LikeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: String,
    val productId: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "wardrobe_products",
    indices = [Index(value = ["userId", "productId"], unique = true)]
)
data class WardrobeProductEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: String,
    val productId: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "follows",
    indices = [Index(value = ["followerId", "followingId"], unique = true)]
)
data class FollowEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val followerId: String,
    val followingId: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "cart_items",
    indices = [Index(value = ["userId", "productId"], unique = true)]
)
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: String,
    val productId: String,
    val quantity: Int,
    val size: String? = null
)
