package com.ponsiv.infrastructure.persistence.database.dao

import androidx.room.*
import com.ponsiv.infrastructure.persistence.database.entity.ThreadEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ThreadDao {
    @Query("SELECT * FROM threads")
    suspend fun getAllThreads(): List<ThreadEntity>

    @Query("SELECT * FROM threads")
    fun observeAllThreads(): Flow<List<ThreadEntity>>

    @Query("SELECT * FROM threads WHERE id = :id")
    suspend fun getThreadById(id: String): ThreadEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertThread(thread: ThreadEntity)

    @Update
    suspend fun updateThread(thread: ThreadEntity)

    @Delete
    suspend fun deleteThread(thread: ThreadEntity)

    @Query("DELETE FROM threads WHERE id = :id")
    suspend fun deleteThreadById(id: String)
}
