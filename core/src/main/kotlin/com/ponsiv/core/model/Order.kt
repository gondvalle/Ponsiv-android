package com.ponsiv.core.model

import kotlinx.serialization.Serializable
import java.math.BigDecimal
import com.ponsiv.core.model.BigDecimalSerializer

@Serializable
data class Order(
    val id: String,
    val userId: String,
    val items: List<CartItem>,
    @Serializable(with = BigDecimalSerializer::class)
    val total: BigDecimal,
    val status: OrderStatus = OrderStatus.Pending,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
data class CartItem(
    val product: Product,
    val quantity: Int,
    val size: String? = null
) {
    val lineTotal: BigDecimal
        get() = product.price.multiply(BigDecimal(quantity))
}

@Serializable
enum class OrderStatus {
    Pending,
    Paid,
    Shipped,
    Delivered,
    Cancelled
}
