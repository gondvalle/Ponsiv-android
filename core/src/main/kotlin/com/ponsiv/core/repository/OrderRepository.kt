package com.ponsiv.core.repository

import com.ponsiv.core.model.Order

interface OrderRepository {
    suspend fun loadOrders(userID: String): List<Order>
    suspend fun save(orders: List<Order>, userID: String)
}
