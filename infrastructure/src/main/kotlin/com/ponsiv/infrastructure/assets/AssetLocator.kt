package com.ponsiv.infrastructure.assets

/**
 * Placeholder that mirrors the Swift AssetLocator behavior.
 * For now it returns the original path so Compose screens can resolve bundled assets.
 */
object AssetLocator {
    fun resolve(path: String?): String? = path
}
