package com.ponsiv.features.shared

import com.ponsiv.core.model.CartState
import com.ponsiv.core.model.Look
import com.ponsiv.core.model.MessageThread
import com.ponsiv.core.model.Product
import com.ponsiv.core.model.User

enum class AppPhase {
    LOADING,
    NEEDS_AUTHENTICATION,
    READY,
    FAILED
}

data class AppState(
    val phase: AppPhase = AppPhase.LOADING,
    val user: User? = null,
    val products: List<Product> = emptyList(),
    val looks: List<Look> = emptyList(),
    val cart: CartState = CartState(),
    val threads: List<MessageThread> = emptyList(),
    val errorMessage: String? = null
)
