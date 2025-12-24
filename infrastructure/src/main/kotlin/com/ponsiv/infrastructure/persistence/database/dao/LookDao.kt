package com.ponsiv.infrastructure.persistence.database.dao

import androidx.room.*
import com.ponsiv.infrastructure.persistence.database.entity.LookEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LookDao {
    @Query("SELECT * FROM looks ORDER BY createdAt DESC")
    suspend fun getAllLooks(): List<LookEntity>

    @Query("SELECT * FROM looks ORDER BY createdAt DESC")
    fun observeAllLooks(): Flow<List<LookEntity>>

    @Query("SELECT * FROM looks WHERE id = :id")
    suspend fun getLookById(id: String): LookEntity?

    @Query("SELECT * FROM looks WHERE userId = :userId ORDER BY createdAt DESC")
    suspend fun getLooksByUser(userId: String): List<LookEntity>

    @Query("SELECT * FROM looks WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeLooksByUser(userId: String): Flow<List<LookEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLook(look: LookEntity)

    @Update
    suspend fun updateLook(look: LookEntity)

    @Delete
    suspend fun deleteLook(look: LookEntity)

    @Query("DELETE FROM looks WHERE id = :id")
    suspend fun deleteLookById(id: String)
}
