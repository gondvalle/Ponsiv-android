package com.ponsiv.core.repository

import com.ponsiv.core.model.CartState
import java.util.UUID

interface CartRepository {
    suspend fun loadCart(forUserID: UUID): CartState
    suspend fun saveCart(cart: CartState, forUserID: UUID)
    suspend fun clearCart(forUserID: UUID)
}
