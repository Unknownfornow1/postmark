
package com.plusorminustwo.postmark.domain.customization

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

/**
 * Loads Google's official Noto Emoji Animation catalog.
 *
 * The catalog is cached in private app storage, separately from the APK.
 * If the device is offline, the previously cached catalog can still be used.
 */
object NotoEmojiAnimationCatalog {

    private const val CATALOG_URL =
        "https://googlefonts.github.io/noto-emoji-animation/data/api.json"

    private const val CATALOG_FILE = "catalog.json"
    private const val STORAGE_DIRECTORY = "emoji-animations"

    private const val MAX_CATALOG_SIZE = 4 * 1024 * 1024
    private const val CONNECT_TIMEOUT_MS = 15_000
    private const val READ_TIMEOUT_MS = 20_000

    /**
     * Loads the catalog.
     *
     * It tries to refresh the catalog online first.
     * If that fails, it falls back to the locally cached copy.
     */
    suspend fun load(
        context: Context,
        forceRefresh: Boolean = false
    ): List<String> = withContext(Dispatchers.IO) {

        val catalogFile = getCatalogFile(context)

        if (forceRefresh || !catalogFile.isFile) {
            val downloadedCatalog = downloadCatalog()

            if (downloadedCatalog != null) {
                val emojis = parseCatalog(downloadedCatalog)

                if (emojis.isNotEmpty()) {
                    saveCatalog(catalogFile, downloadedCatalog)
                    return@withContext emojis
                }
            }
        }

        if (catalogFile.isFile) {
            return@withContext try {
                parseCatalog(catalogFile.readBytes())
            } catch (_: Exception) {
                emptyList()
            }
        }

        emptyList()
    }

    /**
     * Returns the number of animations listed in the cached catalog.
     */
    fun getCachedEmojiCount(context: Context): Int {
        val catalogFile = getCatalogFile(context)

        if (!catalogFile.isFile) return 0

        return try {
            parseCatalog(catalogFile.readBytes()).size
        } catch (_: Exception) {
            0
        }
    }

    private fun getCatalogFile(context: Context): File {
        val directory = File(
            context.filesDir,
            STORAGE_DIRECTORY
        )

        if (!directory.exists()) {
            directory.mkdirs()
        }

        return File(directory, CATALOG_FILE)
    }

    private fun downloadCatalog(): ByteArray? {
        var connection: HttpURLConnection? = null

        return try {
            connection = URL(CATALOG_URL)
                .openConnection() as HttpURLConnection

            connection.connectTimeout = CONNECT_TIMEOUT_MS
            connection.readTimeout = READ_TIMEOUT_MS
            connection.requestMethod = "GET"
            connection.setRequestProperty(
                "Accept",
                "application/json"
            )

            if (connection.responseCode !in 200..299) {
                return null
            }

            val contentLength = connection.contentLengthLong

            if (
                contentLength > MAX_CATALOG_SIZE ||
                contentLength == 0L
            ) {
                return null
            }

            val output = ByteArrayOutputStream()

            connection.inputStream.use { input ->
                val buffer = ByteArray(8 * 1024)
                var totalBytes = 0
                var count: Int

                while (input.read(buffer).also { count = it } != -1) {
                    totalBytes += count

                    if (totalBytes > MAX_CATALOG_SIZE) {
                        return null
                    }

                    output.write(buffer, 0, count)
                }
            }

            output.toByteArray()
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }

    private fun saveCatalog(
        destination: File,
        bytes: ByteArray
    ) {
        val temporaryFile = File(
            destination.parentFile,
            "$CATALOG_FILE.download"
        )

        try {
            FileOutputStream(temporaryFile).use { stream ->
                stream.write(bytes)
                stream.fd.sync()
            }

            if (destination.exists()) {
                destination.delete()
            }

            if (!temporaryFile.renameTo(destination)) {
                temporaryFile.copyTo(
                    destination,
                    overwrite = true
                )
                temporaryFile.delete()
            }
        } finally {
            if (temporaryFile.exists()) {
                temporaryFile.delete()
            }
        }
    }

    /**
     * Converts catalog names such as:
     * emoji_u1f600
     * emoji_u2764_fe0f_200d_1f525
     *
     * into their corresponding Unicode emoji strings.
     */
        private fun parseCatalog(bytes: ByteArray): List<String> {
        val json = JSONObject(
            bytes.toString(Charsets.UTF_8)
        )

        val icons = json.optJSONArray("icons")
            ?: return emptyList()

        val emojis = LinkedHashSet<String>()

        for (index in 0 until icons.length()) {
            val codePointSequence = icons
                .optJSONObject(index)
                ?.optString("codepoint")
                ?: continue

            if (
                !codePointSequence.matches(
                    Regex("[0-9a-fA-F]+(_[0-9a-fA-F]+)*")
                )
            ) {
                continue
            }

            val parts = codePointSequence.split("_")
            val codePoints = parts.mapNotNull { part ->
                part.toIntOrNull(16)
            }

            if (codePoints.size != parts.size || codePoints.isEmpty()) {
                continue
            }

            if (
                codePoints.any { codePoint ->
                    !Character.isValidCodePoint(codePoint) ||
                        codePoint in 0xD800..0xDFFF
                }
            ) {
                continue
            }

            val emoji = String(
                codePoints.toIntArray(),
                0,
                codePoints.size
            )

            emojis.add(emoji)
        }

        return emojis.toList()
        }

            val codePointSequence = name
                .removePrefix("emoji_u")

            if (
                !codePointSequence.matches(
                    Regex("[0-9a-fA-F]+(_[0-9a-fA-F]+)*")
                )
            ) {
                continue
            }

            val codePoints = codePointSequence
                .split("_")
                .mapNotNull { part ->
                    part.toIntOrNull(16)
                }

            if (codePoints.isEmpty()) {
                continue
            }

            if (codePoints.any { codePoint ->
                    !Character.isValidCodePoint(codePoint) ||
                        codePoint in 0xD800..0xDFFF
                }
            ) {
                continue
            }

            val emoji = String(
                codePoints.toIntArray(),
                0,
                codePoints.size
            )

            emojis.add(emoji)
        }

        return emojis.toList()
    }
}
