package com.ponsiv.infrastructure.network

import com.ponsiv.core.util.ApiRecoItem
import com.ponsiv.core.util.FeedbackEvent
import com.ponsiv.core.util.RecoItem
import com.ponsiv.core.util.RecommendResponse
import com.ponsiv.core.util.RecommendationContext
import com.ponsiv.core.util.RecommendationsApi
import java.math.BigDecimal

/**
 * Lightweight in-memory implementation of the recommendations API.
 * Replace with Retrofit when wiring the real backend.
 */
class RecommendationsApiImpl : RecommendationsApi {
    override suspend fun recommend(
        userId: String,
        sessionId: String,
        topK: Int,
        exclude: List<String>,
        context: RecommendationContext,
        allowExplore: Boolean
    ): List<RecoItem> {
        // Provide deterministic placeholder data so UI can render.
        val items = listOf(
            ApiRecoItem(
                itemId = "p-1",
                score = 0.98,
                reasons = listOf("popular", "similar a tu estilo"),
                sponsored = false,
                imagePath = "assets/images/jacket.png",
                brand = "Ponsiv",
                price = 149.99
            )
        ).filterNot { exclude.contains(it.itemId) }
        return RecommendResponse(items).items.map { api ->
            RecoItem(
                id = api.itemId,
                score = api.score,
                reasons = api.reasons,
                isSponsored = api.sponsored,
                imageUrl = api.imagePath,
                brand = api.brand,
                price = api.price?.let { BigDecimal(it) }
            )
        }
    }

    override suspend fun sendFeedback(feedback: FeedbackEvent) {
        // No-op placeholder. Wire to Retrofit when backend is available.
    }
}
