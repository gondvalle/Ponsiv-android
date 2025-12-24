package com.ponsiv.core.repository

interface SocialGraphRepository {
    suspend fun followers(ofUserID: java.util.UUID): List<java.util.UUID>
    suspend fun following(ofUserID: java.util.UUID): List<java.util.UUID>
    suspend fun follow(userID: java.util.UUID, targetUserID: java.util.UUID)
    suspend fun unfollow(userID: java.util.UUID, targetUserID: java.util.UUID)
}
