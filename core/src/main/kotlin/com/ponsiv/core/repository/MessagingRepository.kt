package com.ponsiv.core.repository

import com.ponsiv.core.model.DirectMessage
import com.ponsiv.core.model.MessageThread
import java.util.UUID

interface MessagingRepository {
    suspend fun loadThreads(forUserID: UUID): List<MessageThread>
    suspend fun loadThread(betweenUserID: UUID, andOtherUserID: UUID): MessageThread?
    suspend fun loadThread(id: String): MessageThread?
    suspend fun createThread(participantIDs: List<UUID>, name: String?, createdBy: UUID): MessageThread

    suspend fun sendMessage(
        senderID: UUID,
        recipientID: UUID,
        text: String?,
        productID: String? = null,
        lookID: String? = null,
        imageData: ByteArray? = null,
        isSystemMessage: Boolean = false
    ): DirectMessage

    suspend fun sendMessage(
        threadID: String,
        senderID: UUID,
        text: String?,
        productID: String? = null,
        lookID: String? = null,
        imageData: ByteArray? = null,
        isSystemMessage: Boolean = false
    ): DirectMessage

    suspend fun markThreadAsRead(threadID: String, userID: UUID)

    suspend fun updateThread(
        id: String,
        name: String?,
        avatarKey: String?,
        participantIDs: List<UUID>?
    ): MessageThread

    suspend fun deleteMessage(
        messageID: UUID,
        threadID: String,
        requestingUserID: UUID
    )
}
