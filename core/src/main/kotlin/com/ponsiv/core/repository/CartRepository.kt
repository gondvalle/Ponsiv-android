package com.ponsiv.core.repository

import com.ponsiv.core.model.CartState

interface CartRepository {
    suspend fun loadCart(userID: String): CartState
    suspend fun saveCart(cart: CartState, userID: String)
    suspend fun clearCart(userID: String)
}
