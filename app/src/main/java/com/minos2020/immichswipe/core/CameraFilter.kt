package com.minos2020.immichswipe.core

import com.minos2020.immichswipe.domain.model.Asset

/**
 * A camera as reported by EXIF (make + model), used to exclude assets from sorting.
 */
data class CameraOption(val make: String, val model: String) {
    val key: String get() = CameraFilter.key(make, model)
    val label: String get() = CameraFilter.label(make, model)
}

/**
 * Excludes assets whose EXIF make/model match one of the user's excluded cameras.
 * Assets without camera EXIF (screenshots, downloads...) are never excluded.
 */
object CameraFilter {
    private const val SEPARATOR = "\u001F"

    /** Stable, case-insensitive key stored in preferences. */
    fun key(make: String?, model: String?): String =
        "${normalize(make)}$SEPARATOR${normalize(model)}"

    /** Display label; avoids "Canon Canon EOS R5" when the model already starts with the make. */
    fun label(make: String, model: String): String {
        val m = make.trim()
        val mod = model.trim()
        return when {
            m.isEmpty() -> mod
            mod.isEmpty() -> m
            mod.startsWith(m, ignoreCase = true) -> mod
            else -> "$m $mod"
        }
    }

    fun isExcluded(asset: Asset, excludedKeys: Set<String>): Boolean {
        if (excludedKeys.isEmpty()) return false
        val exif = asset.exifInfo ?: return false
        if (exif.make.isNullOrBlank() && exif.model.isNullOrBlank()) return false
        return excludedKeys.contains(key(exif.make, exif.model))
    }

    private fun normalize(value: String?): String = value?.trim()?.lowercase() ?: ""
}
