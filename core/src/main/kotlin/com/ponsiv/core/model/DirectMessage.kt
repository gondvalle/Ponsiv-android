package com.ponsiv.core.model

import kotlinx.serialization.Serializable

@Serializable
data class DirectMessage(
    val id: String,
    val threadId: String,
    val senderId: String,
    val content: String,
    val attachments: List<String> = emptyList(),
    val productIds: List<String> = emptyList(),
    val lookIds: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val readBy: List<String> = emptyList()
)
