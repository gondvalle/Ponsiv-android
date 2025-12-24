package com.ponsiv.infrastructure.persistence.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ponsiv.core.model.User
import java.util.UUID

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val id: String,
    val email: String,
    val passwordHash: String,
    val name: String,
    val handle: String,
    val avatarPath: String? = null,
    val age: Int? = null,
    val city: String? = null,
    val bio: String? = null,
    val sex: String? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun toUser(): User = User(
        id = UUID.fromString(id),
        email = email,
        passwordHash = passwordHash,
        name = name,
        handle = handle,
        avatarPath = avatarPath,
        age = age,
        city = city,
        bio = bio,
        sex = sex,
        createdAt = createdAt
    )

    companion object {
        fun fromUser(user: User): UserEntity = UserEntity(
            id = user.id.toString(),
            email = user.email.lowercase(),
            passwordHash = user.passwordHash,
            name = user.name,
            handle = user.handle,
            avatarPath = user.avatarPath,
            age = user.age,
            city = user.city,
            bio = user.bio,
            sex = user.sex,
            createdAt = user.createdAt
        )
    }
}
