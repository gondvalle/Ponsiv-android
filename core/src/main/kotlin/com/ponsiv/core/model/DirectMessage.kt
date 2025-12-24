package com.ponsiv.core.model

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class DirectMessage(
    val id: @Serializable(with = UUIDSerializer::class) UUID = UUID.randomUUID(),
    val threadID: String,
    val senderID: @Serializable(with = UUIDSerializer::class) UUID,
    val recipientIDs: List<@Serializable(with = UUIDSerializer::class) UUID>,
    val text: String,
    val productID: String? = null,
    val lookID: String? = null,
    val imageKey: String? = null,
    @Serializable(with = InstantSerializer::class)
    val createdAt: Instant = Clock.System.now(),
    val readBy: List<@Serializable(with = UUIDSerializer::class) UUID> = emptyList(),
    val isSystemMessage: Boolean = false
) {
    val primaryRecipientID: UUID?
        get() = recipientIDs.firstOrNull()

    fun isRead(by: UUID): Boolean = readBy.contains(by)
}
