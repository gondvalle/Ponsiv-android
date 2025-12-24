package com.ponsiv.core.model

import kotlinx.serialization.Serializable
import java.math.BigDecimal

@Serializable
data class CartState(
    val quantities: MutableMap<String, Int> = mutableMapOf()
) {
    fun update(productID: String, delta: Int): CartState {
        val newQuantities = quantities.toMutableMap()
        val next = (newQuantities[productID] ?: 0) + delta
        if (next <= 0) {
            newQuantities.remove(productID)
        } else {
            newQuantities[productID] = next
        }
        return copy(quantities = newQuantities)
    }

    fun remove(productID: String): CartState {
        val newQuantities = quantities.toMutableMap()
        newQuantities.remove(productID)
        return copy(quantities = newQuantities)
    }

    fun clear(): CartState {
        return CartState()
    }

    fun total(products: List<Product>): BigDecimal {
        val productMap = products.associateBy { it.id }
        var sum = BigDecimal.ZERO
        for ((id, qty) in quantities) {
            val product = productMap[id] ?: continue
            val line = product.price.multiply(BigDecimal(qty))
            sum = sum.add(line)
        }
        return sum
    }

    val itemCount: Int
        get() = quantities.values.sum()

    val isEmpty: Boolean
        get() = quantities.isEmpty()
}
