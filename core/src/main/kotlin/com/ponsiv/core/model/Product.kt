package com.ponsiv.core.model

import com.ponsiv.core.model.BigDecimalSerializer
import com.ponsiv.core.model.FormatterUtils
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.math.BigDecimal

@Serializable
data class Product(
    val id: String,
    val brand: String,
    val title: String,
    @SerialName("precio")
    val price: @Serializable(with = BigDecimalSerializer::class) BigDecimal,
    val sizes: List<String> = emptyList(),
    @SerialName("imagePaths")
    val imagePaths: List<String> = emptyList(),
    val logoPath: String? = null,
    val category: String? = null,
    val subcategory: String? = null,
    val description: String? = null,
    val relatedProductIDs: List<String> = emptyList(),
    val color: String? = null,
    val style: String? = null,
    val material: String? = null,
    val season: String? = null,
    val targetAudience: String? = null
) {
    val displayPrice: String
        get() = FormatterUtils.formatPrice(price)
}
