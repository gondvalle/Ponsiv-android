package com.ponsiv.core.model

import kotlinx.serialization.Serializable

@Serializable
data class CreateUserRequest(
    val email: String,
    val password: String,
    val name: String,
    val handle: String,
    val avatarPath: String? = null,
    val age: Int? = null,
    val city: String? = null,
    val sex: String? = null,
    val bio: String? = null
)
