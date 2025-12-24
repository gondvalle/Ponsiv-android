package com.ponsiv.infrastructure.persistence.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ponsiv.core.model.Order
import java.util.UUID

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val productID: String,
    val brand: String,
    val title: String,
    val size: String,
    val status: String,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun toOrder(): Order = Order(
        id = UUID.fromString(id),
        productID = productID,
        brand = brand,
        title = title,
        size = size,
        status = Order.Status.entries.find { it.name == status } ?: Order.Status.PROCESSING,
        createdAt = createdAt
    )

    companion object {
        fun fromOrder(order: Order, userId: String): OrderEntity = OrderEntity(
            id = order.id.toString(),
            userId = userId,
            productID = order.productID,
            brand = order.brand,
            title = order.title,
            size = order.size,
            status = order.status.name,
            createdAt = order.createdAt
        )
    }
}
