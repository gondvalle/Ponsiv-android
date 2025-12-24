package com.ponsiv.infrastructure.support

import android.content.Context
import com.ponsiv.core.model.Look
import com.ponsiv.core.model.Product
import com.ponsiv.infrastructure.assets.AssetLocator
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import java.io.File

@Singleton
class AssetService @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val locator = AssetLocator(context)

    fun url(key: String?): String? {
        if (key.isNullOrBlank()) return null
        if (key.startsWith("http")) return key
        if (key.startsWith("file://")) return key
        if (key.startsWith("file:")) return resolveFile(key)
        if (key.startsWith("asset:")) return locator.urlFor(key.removePrefix("asset:"))
        return locator.urlFor(key)
    }

    fun urls(keys: List<String>): List<String> = keys.mapNotNull { url(it) }

    fun productImageURLs(product: Product): List<String> = urls(product.imagePaths)

    fun logoURL(product: Product): String? = url(product.logoPath)

    fun coverURL(look: Look): String? = url(look.coverPath)

    fun galleryURLs(look: Look): List<String> = urls(look.galleryPaths)

    private fun resolveFile(key: String): String? {
        val relative = key.removePrefix("file:")
        val base = File(context.filesDir, "PonsivMedia")
        val candidate = File(base, relative)
        if (candidate.exists()) return candidate.toURI().toString()

        val legacy = File(context.filesDir, "Looks")
        val legacyCandidate = File(legacy, relative)
        return if (legacyCandidate.exists()) legacyCandidate.toURI().toString() else null
    }
}
