package com.ponsiv.infrastructure.assets

import android.content.Context

class AssetLocator(private val context: Context) {
    fun urlFor(relativePath: String): String? {
        return runCatching {
            context.assets.open(relativePath).close()
            "file:///android_asset/$relativePath"
        }.getOrNull()
    }
}
