package com.ponsiv.core.repository

import com.ponsiv.core.model.CreateUserRequest
import com.ponsiv.core.model.User

interface UserRepository {
    suspend fun createUser(request: CreateUserRequest): User
    suspend fun authenticate(email: String, password: String): User
    suspend fun currentUser(): User?
    suspend fun updateCurrentUser(update: (User) -> Unit): User
    suspend fun logout()
    suspend fun setCurrentUser(user: User?)
    suspend fun allUsers(): List<User>
}
