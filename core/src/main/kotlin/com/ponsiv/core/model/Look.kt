package com.ponsiv.core.model

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable

@Serializable
data class Look(
    val id: String,
    var title: String,
    var author: Author,
    var userId: String,
    var productIDs: List<String>,
    var coverPath: String,
    var galleryPaths: List<String> = emptyList(),
    var description: String? = null,
    @Serializable(with = InstantSerializer::class)
    var createdAt: Instant = Clock.System.now(),
    var productTags: List<ProductTag> = emptyList()
) {
    @Serializable
    data class Author(
        var name: String,
        var avatarPath: String? = null
    )

    @Serializable
    data class ProductTag(
        val id: String,
        var productID: String,
        var photoIndex: Int,
        var position: Position
    ) {
        @Serializable
        data class Position(
            var x: Double,
            var y: Double
        )
    }

    val referencedProductIDs: List<String>
        get() {
            val ordered = mutableListOf<String>()
            val seen = mutableSetOf<String>()
            fun append(ids: List<String>) {
                ids.filter { it.isNotBlank() }.forEach { id ->
                    if (seen.add(id)) ordered.add(id)
                }
            }
            append(productIDs)
            append(productTags.map { it.productID })
            return ordered
        }
}
