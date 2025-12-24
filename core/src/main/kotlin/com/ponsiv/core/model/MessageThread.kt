package com.ponsiv.core.model

import kotlinx.serialization.Serializable

@Serializable
data class MessageThread(
    val id: String,
    val participantIds: List<String>,
    val name: String? = null,
    val isGroup: Boolean = false,
    val lastMessage: DirectMessage? = null,
    val unreadCount: Int = 0
)
