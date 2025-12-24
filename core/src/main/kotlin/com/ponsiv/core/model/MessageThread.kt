package com.ponsiv.core.model

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class MessageThread(
    val id: String,
    var participantIDs: List<@Serializable(with = UUIDSerializer::class) UUID>,
    var name: String? = null,
    var avatarKey: String? = null,
    var messages: List<DirectMessage> = emptyList()
) {
    val lastMessage: DirectMessage?
        get() = messages.lastOrNull()

    val isGroup: Boolean
        get() = id.startsWith("grp#") || participantIDs.toSet().size > 2
}
