package com.ponsiv.core.repository

interface SessionRepository {
    suspend fun loadSession(): String?
    suspend fun persistSession(id: String?)
}
