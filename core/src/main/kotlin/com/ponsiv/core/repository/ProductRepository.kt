package com.ponsiv.core.repository

import com.ponsiv.core.model.Product

interface ProductRepository {
    suspend fun loadProducts(): List<Product>
    suspend fun likeCounts(): Map<String, Int>
}
