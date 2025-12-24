package com.ponsiv.core.repository

import com.ponsiv.core.model.DirectMessage
import com.ponsiv.core.model.MessageThread

interface MessagingRepository {
    suspend fun loadThreads(userID: String): List<MessageThread>
    suspend fun loadThread(userID: String, otherUserID: String): MessageThread?
    suspend fun loadThread(id: String): MessageThread?
    suspend fun createThread(participantIDs: List<String>, name: String?, createdBy: String): MessageThread
    suspend fun threads(): List<MessageThread>
    suspend fun thread(id: String): MessageThread?
    suspend fun messages(threadId: String): List<DirectMessage>

    suspend fun sendMessage(
        senderID: String,
        recipientID: String,
        text: String?,
        productID: String? = null,
        lookID: String? = null,
        imageData: ByteArray? = null,
        isSystemMessage: Boolean = false
    ): DirectMessage

    suspend fun sendMessage(
        threadID: String,
        senderID: String,
        text: String?,
        productID: String? = null,
        lookID: String? = null,
        imageData: ByteArray? = null,
        isSystemMessage: Boolean = false
    ): DirectMessage

    suspend fun markThreadAsRead(threadID: String, userID: String)

    suspend fun updateThread(
        id: String,
        name: String?,
        avatarKey: String?,
        participantIDs: List<String>?
    ): MessageThread

    suspend fun deleteMessage(
        messageID: String,
        threadID: String,
        requestingUserID: String
    )
}
