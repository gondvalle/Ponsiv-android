package com.ponsiv.core.repository

import com.ponsiv.core.model.Order
import java.util.UUID

interface OrderRepository {
    suspend fun loadOrders(forUserID: UUID): List<Order>
    suspend fun save(orders: List<Order>, forUserID: UUID)
}
