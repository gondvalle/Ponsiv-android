package com.ponsiv.core.model

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class User(
    val id: @Serializable(with = UUIDSerializer::class) UUID = UUID.randomUUID(),
    var email: String,
    var passwordHash: String,
    var name: String,
    var handle: String,
    var avatarPath: String? = null,
    var age: Int? = null,
    var city: String? = null,
    var bio: String? = null,
    var sex: String? = null,
    @Serializable(with = InstantSerializer::class)
    var createdAt: Instant = Clock.System.now()
) {
    val initials: String
        get() {
            val parts = name.trim().split(" ")
            val first = parts.firstOrNull()?.firstOrNull()?.toString() ?: ""
            val last = parts.drop(1).firstOrNull()?.firstOrNull()?.toString() ?: ""
            return (first + last).uppercase()
        }
}
