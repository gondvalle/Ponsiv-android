package com.ponsiv.core.repository

interface SocialGraphRepository {
    suspend fun followers(userID: String): List<String>
    suspend fun following(userID: String): List<String>
    suspend fun follow(userID: String, targetUserID: String)
    suspend fun unfollow(userID: String, targetUserID: String)
}
