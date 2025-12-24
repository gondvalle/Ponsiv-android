package com.ponsiv.infrastructure.assets

import android.content.Context
import com.ponsiv.core.model.Product
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import timber.log.Timber
import java.io.IOException
import java.math.BigDecimal

@Serializable
data class ProductInfo(
    val nombre: String? = null,
    val marca: String? = null,
    val precio: Double? = null,
    val tallas: List<String>? = null,
    val categoria: String? = null,
    val subcategoria: String? = null,
    val descripcion: String? = null,
    val relacionados: List<String>? = null,
    val color: String? = null,
    val estilo: String? = null,
    val material: String? = null,
    val temporada: String? = null,
    val publico_objetivo: String? = null
)

class AssetLoader(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun loadProducts(): List<Product> {
        val products = mutableListOf<Product>()
        val assetManager = context.assets

        try {
            val brandDirs = assetManager.list("productos") ?: return emptyList()

            for (brandDir in brandDirs) {
                val productDirs = assetManager.list("productos/$brandDir") ?: continue

                for (productDir in productDirs) {
                    try {
                        val product = loadProduct(brandDir, productDir)
                        if (product != null) {
                            products.add(product)
                        }
                    } catch (e: Exception) {
                        Timber.w(e, "Failed to load product: $brandDir/$productDir")
                    }
                }
            }
        } catch (e: IOException) {
            Timber.e(e, "Failed to list product directories")
        }

        return products.sortedWith(
            compareBy({ it.brand.lowercase() }, { it.title.lowercase() })
        )
    }

    private fun loadProduct(brandFolder: String, productFolder: String): Product? {
        val assetManager = context.assets
        val basePath = "productos/$brandFolder/$productFolder"

        return try {
            val infoPath = "$basePath/info.json"
            val infoJson = assetManager.open(infoPath).bufferedReader().use { it.readText() }
            val info = json.decodeFromString<ProductInfo>(infoJson)

            val imagePaths = loadImagePaths(basePath)
            val logoPath = loadLogoPath(info.marca ?: brandFolder)

            Product(
                id = productFolder,
                brand = info.marca ?: brandFolder,
                title = info.nombre ?: productFolder,
                price = BigDecimal(info.precio ?: 0.0),
                sizes = info.tallas ?: emptyList(),
                imagePaths = imagePaths,
                logoPath = logoPath,
                category = info.categoria,
                subcategory = info.subcategoria,
                description = info.descripcion,
                relatedProductIDs = info.relacionados ?: emptyList(),
                color = info.color,
                style = info.estilo,
                material = info.material,
                season = info.temporada,
                targetAudience = info.publico_objetivo
            )
        } catch (e: Exception) {
            Timber.w(e, "Failed to load product info: $basePath")
            null
        }
    }

    private fun loadImagePaths(basePath: String): List<String> {
        val assetManager = context.assets
        val fotosPath = "$basePath/fotos"

        return try {
            val files = assetManager.list(fotosPath) ?: emptyArray()
            files
                .filter { it.lowercase().endsWith(".jpg") ||
                         it.lowercase().endsWith(".jpeg") ||
                         it.lowercase().endsWith(".png") ||
                         it.lowercase().endsWith(".webp") }
                .sorted()
                .map { "$fotosPath/$it" }
        } catch (e: IOException) {
            Timber.w(e, "Failed to list images in: $fotosPath")
            emptyList()
        }
    }

    private fun loadLogoPath(brandName: String): String? {
        val assetManager = context.assets
        val extensions = listOf("png", "jpg", "jpeg", "webp", "svg")

        for (ext in extensions) {
            val logoPath = "logos/$brandName.$ext"
            try {
                assetManager.open(logoPath).close()
                return logoPath
            } catch (e: IOException) {
                // Logo not found with this extension, try next
            }
        }

        // Try lowercase
        for (ext in extensions) {
            val logoPath = "logos/${brandName.lowercase()}.$ext"
            try {
                assetManager.open(logoPath).close()
                return logoPath
            } catch (e: IOException) {
                // Logo not found with this extension, try next
            }
        }

        return null
    }

    fun loadLogos(): Map<String, String> {
        val logos = mutableMapOf<String, String>()
        val assetManager = context.assets

        try {
            val logoFiles = assetManager.list("logos") ?: return emptyMap()

            for (logoFile in logoFiles) {
                val brandName = logoFile.substringBeforeLast(".")
                logos[brandName] = "logos/$logoFile"
            }
        } catch (e: IOException) {
            Timber.e(e, "Failed to list logo files")
        }

        return logos
    }

    fun resolveAssetPath(path: String): String {
        return when {
            path.startsWith("http://") || path.startsWith("https://") -> path
            path.startsWith("file://") -> path
            path.startsWith("asset://") -> "file:///android_asset/${path.removePrefix("asset://")}"
            else -> "file:///android_asset/$path"
        }
    }
}
