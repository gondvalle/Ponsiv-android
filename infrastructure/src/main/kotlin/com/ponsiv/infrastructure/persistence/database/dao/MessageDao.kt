package com.ponsiv.infrastructure.persistence.database.dao

import androidx.room.*
import com.ponsiv.infrastructure.persistence.database.entity.MessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages WHERE threadID = :threadID ORDER BY createdAt ASC")
    suspend fun getMessagesByThread(threadID: String): List<MessageEntity>

    @Query("SELECT * FROM messages WHERE threadID = :threadID ORDER BY createdAt ASC")
    fun observeMessagesByThread(threadID: String): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE id = :id")
    suspend fun getMessageById(id: String): MessageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<MessageEntity>)

    @Update
    suspend fun updateMessage(message: MessageEntity)

    @Delete
    suspend fun deleteMessage(message: MessageEntity)

    @Query("DELETE FROM messages WHERE id = :id")
    suspend fun deleteMessageById(id: String)

    @Query("DELETE FROM messages WHERE threadID = :threadID")
    suspend fun deleteMessagesByThread(threadID: String)
}
