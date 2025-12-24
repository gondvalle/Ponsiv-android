package com.ponsiv.core.model

import kotlinx.serialization.Serializable
import java.math.BigDecimal

@Serializable
data class Cart(
    val items: List<CartItem> = emptyList()
) {
    val total: BigDecimal
        get() = items.fold(BigDecimal.ZERO) { acc, item ->
            acc.add(item.product.price.multiply(BigDecimal(item.quantity)))
        }
}
