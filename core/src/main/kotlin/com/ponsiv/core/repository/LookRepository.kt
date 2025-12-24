package com.ponsiv.core.repository

import com.ponsiv.core.model.Look

interface LookRepository {
    suspend fun loadLooks(): List<Look>
    suspend fun save(look: Look)
    suspend fun update(look: Look)
    suspend fun delete(lookID: String)
}
