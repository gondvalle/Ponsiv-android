package com.ponsiv.infrastructure.persistence.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ponsiv.core.model.Product
import java.math.BigDecimal

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey
    val id: String,
    val brand: String,
    val title: String,
    val price: String,
    val sizes: List<String>,
    val imagePaths: List<String>,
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
    fun toProduct(): Product = Product(
        id = id,
        brand = brand,
        title = title,
        price = BigDecimal(price),
        sizes = sizes,
        imagePaths = imagePaths,
        logoPath = logoPath,
        category = category,
        subcategory = subcategory,
        description = description,
        relatedProductIDs = relatedProductIDs,
        color = color,
        style = style,
        material = material,
        season = season,
        targetAudience = targetAudience
    )

    companion object {
        fun fromProduct(product: Product): ProductEntity = ProductEntity(
            id = product.id,
            brand = product.brand,
            title = product.title,
            price = product.price.toPlainString(),
            sizes = product.sizes,
            imagePaths = product.imagePaths,
            logoPath = product.logoPath,
            category = product.category,
            subcategory = product.subcategory,
            description = product.description,
            relatedProductIDs = product.relatedProductIDs,
            color = product.color,
            style = product.style,
            material = product.material,
            season = product.season,
            targetAudience = product.targetAudience
        )
    }
}
