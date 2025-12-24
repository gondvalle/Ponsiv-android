package com.ponsiv.infrastructure.persistence.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "threads")
data class ThreadEntity(
    @PrimaryKey
    val id: String,
    val participantIDs: List<String>,
    val name: String? = null,
    val avatarKey: String? = null,
    val createdBy: String,
    val createdAt: Long = System.currentTimeMillis()
)
