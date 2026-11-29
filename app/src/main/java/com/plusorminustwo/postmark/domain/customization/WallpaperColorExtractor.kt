
package com.plusorminustwo.postmark.domain.customization

import kotlin.math.sqrt

/**
 * A compact palette extracted from a chat wallpaper image.
 *
 * All colours use opaque packed ARGB values. The dominant colour represents
 * the overall image character; the accent colour is a more saturated colour
 * suitable for coordinating small interface details.
 */
data class WallpaperColorPalette(
    val dominantArgb: Int,
    val accentArgb: Int,
    val isDark: Boolean
)

/**
 * Extracts a lightweight, representative palette from sampled wallpaper pixels.
 *
 * This class is deliberately free of Android and Compose dependencies. Bitmap
 * decoding and pixel sampling happen in the service layer; this class only
 * analyses the supplied pixels and is therefore straightforward to unit-test.
 */
object WallpaperColorExtractor {

    private const val COLOR_BITS = 5
    private const val CHANNEL_LEVELS = 1 shl COLOR_BITS
    private const val CHANNEL_MASK = CHANNEL_LEVELS - 1

    /**
     * Returns null when no usable pixels are supplied.
     *
     * The input should be a reasonably distributed sample of the displayed
     * wallpaper, rather than every pixel of a full-resolution photograph.
     */
    fun extract(pixels: IntArray): WallpaperColorPalette? {
        if (pixels.isEmpty()) return null

        val buckets = HashMap<Int, Bucket>()

        for (pixel in pixels) {
            val alpha = (pixel ushr 24) and 0xFF
            if (alpha < 128) continue

            val red = (pixel ushr 16) and 0xFF
            val green = (pixel ushr 8) and 0xFF
            val blue = pixel and 0xFF

            val key = ((red shr 3) shl 10) or
                ((green shr 3) shl 5) or
                (blue shr 3)

            val bucket = buckets.getOrPut(key) { Bucket() }
            bucket.add(red, green, blue)
        }

        if (buckets.isEmpty()) return null

        val dominant = buckets.values.maxByOrNull { it.count } ?: return null

        val accent = buckets.values
            .asSequence()
            .filter { it.count > 0 }
            .maxByOrNull { bucket ->
                val saturation = bucket.saturation()
                val brightness = bucket.brightness()

                // Prefer colours with visible saturation and usable brightness.
                // Frequency still matters, but a small amount of vivid colour
                // can provide a better accent than a large neutral area.
                val brightnessSuitability = 1f -
                    (kotlin.math.abs(brightness - 0.58f) / 0.58f)
                        .coerceIn(0f, 1f)

                saturation *
                    brightnessSuitability *
                    sqrt(bucket.count.toFloat())
            } ?: dominant

        val dominantArgb = dominant.toArgb()
        val accentArgb = accent.toArgb()

        return WallpaperColorPalette(
            dominantArgb = dominantArgb,
            accentArgb = accentArgb,
            isDark = relativeLuminance(dominantArgb) < 0.5
        )
    }

    private fun relativeLuminance(argb: Int): Double {
        fun linear(channel: Int): Double {
            val value = channel / 255.0
            return if (value <= 0.04045) {
                value / 12.92
            } else {
                Math.pow((value + 0.055) / 1.055, 2.4)
            }
        }

        val red = linear((argb ushr 16) and 0xFF)
        val green = linear((argb ushr 8) and 0xFF)
        val blue = linear(argb and 0xFF)

        return 0.2126 * red + 0.7152 * green + 0.0722 * blue
    }

    private class Bucket {
        var count: Int = 0
            private set

        private var redTotal = 0L
        private var greenTotal = 0L
        private var blueTotal = 0L

        fun add(red: Int, green: Int, blue: Int) {
            count++
            redTotal += red
            greenTotal += green
            blueTotal += blue
        }

        private fun red(): Int = (redTotal / count).toInt()
        private fun green(): Int = (greenTotal / count).toInt()
        private fun blue(): Int = (blueTotal / count).toInt()

        fun brightness(): Float =
            maxOf(red(), green(), blue()) / 255f

        fun saturation(): Float {
            val maximum = maxOf(red(), green(), blue())
            val minimum = minOf(red(), green(), blue())
            return if (maximum == 0) 0f
            else (maximum - minimum).toFloat() / maximum
        }

        fun toArgb(): Int =
            (0xFF shl 24) or
                (red() shl 16) or
                (green() shl 8) or
                blue()
    }
}
