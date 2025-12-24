package com.ponsiv.infrastructure.persistence.database.dao

import androidx.room.*
import com.ponsiv.infrastructure.persistence.database.entity.FollowEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SocialGraphDao {
    @Query("SELECT followerId FROM follows WHERE followingId = :userId ORDER BY createdAt DESC")
    suspend fun getFollowers(userId: String): List<String>

    @Query("SELECT followerId FROM follows WHERE followingId = :userId ORDER BY createdAt DESC")
    fun observeFollowers(userId: String): Flow<List<String>>

    @Query("SELECT followingId FROM follows WHERE followerId = :userId ORDER BY createdAt DESC")
    suspend fun getFollowing(userId: String): List<String>

    @Query("SELECT followingId FROM follows WHERE followerId = :userId ORDER BY createdAt DESC")
    fun observeFollowing(userId: String): Flow<List<String>>

    @Query("SELECT EXISTS(SELECT 1 FROM follows WHERE followerId = :followerId AND followingId = :followingId)")
    suspend fun isFollowing(followerId: String, followingId: String): Boolean

    @Query("SELECT COUNT(*) FROM follows WHERE followingId = :userId")
    suspend fun getFollowerCount(userId: String): Int

    @Query("SELECT COUNT(*) FROM follows WHERE followerId = :userId")
    suspend fun getFollowingCount(userId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFollow(follow: FollowEntity)

    @Query("DELETE FROM follows WHERE followerId = :followerId AND followingId = :followingId")
    suspend fun deleteFollow(followerId: String, followingId: String)
}
