package com.ponsiv.core.model

import kotlinx.serialization.Serializable
import java.math.BigDecimal

@Serializable
data class CartState(
    val quantities: Map<String, Int> = emptyMap()
) {
    fun update(productID: String, delta: Int): CartState {
        val next = (quantities[productID] ?: 0) + delta
        val updated = quantities.toMutableMap()
        if (next <= 0) {
            updated.remove(productID)
        } else {
            updated[productID] = next
        }
        return copy(quantities = updated)
    }

    fun remove(productID: String): CartState {
        val updated = quantities.toMutableMap()
        updated.remove(productID)
        return copy(quantities = updated)
    }

    fun clear(): CartState = copy(quantities = emptyMap())

    fun total(using: List<Product>): BigDecimal {
        val map = using.associateBy { it.id }
        var sum = BigDecimal.ZERO
        for ((id, qty) in quantities) {
            val product = map[id] ?: continue
            sum = sum.add(product.price.multiply(BigDecimal(qty)))
        }
        return sum
    }
}
