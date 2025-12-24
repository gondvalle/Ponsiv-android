package com.ponsiv.infrastructure.persistence.database.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ponsiv.core.model.Look
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Entity(tableName = "looks")
data class LookEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val authorName: String,
    val authorAvatarPath: String? = null,
    val userId: String,
    val productIDs: List<String>,
    val coverPath: String,
    val galleryPaths: List<String> = emptyList(),
    val description: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val productTagsJson: String = "[]"
) {
    fun toLook(): Look {
        val json = Json { ignoreUnknownKeys = true }
        val tags = try {
            json.decodeFromString<List<ProductTagDto>>(productTagsJson)
        } catch (e: Exception) {
            emptyList()
        }

        return Look(
            id = id,
            title = title,
            author = Look.Author(
                name = authorName,
                avatarPath = authorAvatarPath
            ),
            userId = userId,
            productIDs = productIDs,
            coverPath = coverPath,
            galleryPaths = galleryPaths,
            description = description,
            createdAt = createdAt,
            productTags = tags.map { dto ->
                Look.ProductTag(
                    id = dto.id,
                    productID = dto.productID,
                    photoIndex = dto.photoIndex,
                    position = Look.ProductTag.Position(x = dto.positionX, y = dto.positionY)
                )
            }
        )
    }

    companion object {
        fun fromLook(look: Look): LookEntity {
            val json = Json { ignoreUnknownKeys = true }
            val tagsJson = json.encodeToString(look.productTags.map { tag ->
                ProductTagDto(
                    id = tag.id,
                    productID = tag.productID,
                    photoIndex = tag.photoIndex,
                    positionX = tag.position.x,
                    positionY = tag.position.y
                )
            })

            return LookEntity(
                id = look.id,
                title = look.title,
                authorName = look.author.name,
                authorAvatarPath = look.author.avatarPath,
                userId = look.userId,
                productIDs = look.productIDs,
                coverPath = look.coverPath,
                galleryPaths = look.galleryPaths,
                description = look.description,
                createdAt = look.createdAt,
                productTagsJson = tagsJson
            )
        }
    }
}

@Serializable
data class ProductTagDto(
    val id: String,
    val productID: String,
    val photoIndex: Int,
    val positionX: Double,
    val positionY: Double
)
