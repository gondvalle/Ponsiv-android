package com.ponsiv.infrastructure.persistence.database.dao

import androidx.room.*
import com.ponsiv.infrastructure.persistence.database.entity.WardrobeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WardrobeDao {
    @Query("SELECT * FROM wardrobes WHERE userId = :userId ORDER BY createdAt DESC")
    suspend fun getWardrobesByUser(userId: String): List<WardrobeEntity>

    @Query("SELECT * FROM wardrobes WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeWardrobesByUser(userId: String): Flow<List<WardrobeEntity>>

    @Query("SELECT * FROM wardrobes WHERE id = :id")
    suspend fun getWardrobeById(id: String): WardrobeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWardrobe(wardrobe: WardrobeEntity)

    @Update
    suspend fun updateWardrobe(wardrobe: WardrobeEntity)

    @Delete
    suspend fun deleteWardrobe(wardrobe: WardrobeEntity)

    @Query("DELETE FROM wardrobes WHERE id = :id")
    suspend fun deleteWardrobeById(id: String)
}
