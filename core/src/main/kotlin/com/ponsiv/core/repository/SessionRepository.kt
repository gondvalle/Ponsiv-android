package com.ponsiv.core.repository

interface SessionRepository {
    suspend fun loadSession(): java.util.UUID?
    suspend fun persistSession(id: java.util.UUID?)
}
