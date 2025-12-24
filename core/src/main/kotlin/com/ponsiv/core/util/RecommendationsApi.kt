package com.ponsiv.core.util

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.math.BigDecimal

@Serializable
data class RecommendationContext(
    val hour: Int? = null,
    val weekday: Int? = null,
    val device: String? = null,
    @SerialName("scroll_speed")
    val scrollSpeed: Double? = null
)

@Serializable
data class FeedbackEvent(
    @SerialName("user_id")
    val userId: String,
    @SerialName("item_id")
    val itemId: String,
    @SerialName("view_ms")
    val viewMilliseconds: Int? = null,
    @SerialName("complete_view")
    val completeView: Boolean = false,
    val like: Boolean = false,
    val save: Boolean = false,
    val have: Boolean = false,
    val cart: Boolean = false,
    val buy: Boolean = false,
    @SerialName("ar_try")
    val arTry: Boolean = false,
    @SerialName("not_interested")
    val notInterested: Boolean = false,
    val replays: Int = 0,
    @SerialName("ts")
    val timestamp: Long
)

data class RecoItem(
    val id: String,
    val score: Double,
    val reasons: List<String>,
    val isSponsored: Boolean,
    val imageUrl: String?,
    val brand: String?,
    val price: BigDecimal?
)

@Serializable
data class RecommendRequest(
    @SerialName("user_id")
    val userId: String,
    @SerialName("session_id")
    val sessionId: String,
    @SerialName("top_k")
    val topK: Int,
    @SerialName("exclude_item_ids")
    val excludeItemIds: List<String>,
    val context: RecommendationContext,
    @SerialName("allow_explore")
    val allowExplore: Boolean
)

@Serializable
data class RecommendResponse(
    val items: List<ApiRecoItem>
)

@Serializable
data class ApiRecoItem(
    @SerialName("item_id")
    val itemId: String,
    val score: Double,
    @SerialName("razones")
    val reasons: List<String> = emptyList(),
    @SerialName("patrocinado")
    val sponsored: Boolean = false,
    @SerialName("image_path")
    val imagePath: String? = null,
    @SerialName("marca")
    val brand: String? = null,
    @SerialName("precio")
    val price: Double? = null
)

interface RecommendationsApi {
    suspend fun recommend(
        userId: String,
        sessionId: String,
        topK: Int,
        exclude: List<String>,
        context: RecommendationContext,
        allowExplore: Boolean
    ): List<RecoItem>

    suspend fun sendFeedback(feedback: FeedbackEvent)
}
