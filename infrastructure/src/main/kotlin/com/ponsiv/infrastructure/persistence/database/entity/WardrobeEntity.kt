package com.ponsiv.infrastructure.persistence.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ponsiv.core.model.Wardrobe
import java.util.UUID

@Entity(tableName = "wardrobes")
data class WardrobeEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val name: String,
    val productIDs: List<String>,
    val createdAt: Long = System.currentTimeMillis(),
    val coverProductID: String? = null,
    val coverImagePath: String? = null
) {
    fun toWardrobe(): Wardrobe = Wardrobe(
        id = UUID.fromString(id),
        name = name,
        productIDs = productIDs,
        createdAt = createdAt,
        coverProductID = coverProductID,
        coverImagePath = coverImagePath
    )

    companion object {
        fun fromWardrobe(wardrobe: Wardrobe, userId: String): WardrobeEntity = WardrobeEntity(
            id = wardrobe.id.toString(),
            userId = userId,
            name = wardrobe.name,
            productIDs = wardrobe.productIDs,
            createdAt = wardrobe.createdAt,
            coverProductID = wardrobe.coverProductID,
            coverImagePath = wardrobe.coverImagePath
        )
    }
}
