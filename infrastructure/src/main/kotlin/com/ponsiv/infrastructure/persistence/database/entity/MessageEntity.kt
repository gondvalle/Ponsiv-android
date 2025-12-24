package com.ponsiv.infrastructure.persistence.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ponsiv.core.model.DirectMessage
import java.util.UUID

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey
    val id: String,
    val threadID: String,
    val senderID: String,
    val recipientIDs: List<String>,
    val text: String,
    val productID: String? = null,
    val lookID: String? = null,
    val imageKey: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val readBy: List<String> = emptyList(),
    val isSystemMessage: Boolean = false
) {
    fun toDirectMessage(): DirectMessage = DirectMessage(
        id = UUID.fromString(id),
        threadID = threadID,
        senderID = UUID.fromString(senderID),
        recipientIDs = recipientIDs.map { UUID.fromString(it) },
        text = text,
        productID = productID,
        lookID = lookID,
        imageKey = imageKey,
        createdAt = createdAt,
        readBy = readBy.map { UUID.fromString(it) },
        isSystemMessage = isSystemMessage
    )

    companion object {
        fun fromDirectMessage(message: DirectMessage): MessageEntity = MessageEntity(
            id = message.id.toString(),
            threadID = message.threadID,
            senderID = message.senderID.toString(),
            recipientIDs = message.recipientIDs.map { it.toString() },
            text = message.text,
            productID = message.productID,
            lookID = message.lookID,
            imageKey = message.imageKey,
            createdAt = message.createdAt,
            readBy = message.readBy.map { it.toString() },
            isSystemMessage = message.isSystemMessage
        )
    }
}
