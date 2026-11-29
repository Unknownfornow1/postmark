package com.plusorminustwo.postmark.domain.customization

import android.content.Context
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

/**
 * Stores animated Noto Emoji Lottie files in Postmark's private app data.
 *
 * Once an animation has been installed, it can be loaded without internet.
 * Animation files are deliberately kept outside the APK.
 */
object OfflineEmojiAnimationStore {

    private const val SOURCE_URL =
        "https://fonts.gstatic.com/s/e/notoemoji/latest/"

    private const val ANIMATION_FILE = "lottie.json"
    private const val MAX_ANIMATION_SIZE = 5 * 1024 * 1024

    private const val CONNECT_TIMEOUT_MS = 15_000
    private const val READ_TIMEOUT_MS = 20_000

    private const val STORAGE_DIRECTORY = "emoji-animations"

    data class InstallReport(
        val total: Int,
        val installed: Int,
        val alreadyInstalled: Int,
        val failed: Int
    ) {
        val successful: Int
            get() = installed + alreadyInstalled

        val isComplete: Boolean
            get() = failed == 0 && successful == total
    }

    /**
     * Returns the stable local filename key for an emoji.
     *
     * Supports multi-code-point emoji sequences, including ZWJ emoji
     * and skin-tone variants.
     */
    fun getAnimationKey(emoji: String): String? {
        if (emoji.isBlank()) return null

        val codePoints = emoji.codePoints()
            .toArray()
            .filter { it != 0xFE0F && it != 0xFE0E }

        if (codePoints.isEmpty()) return null

        return codePoints.joinToString("-") {
            it.toString(16)
        }
    }

    private fun getStorageDirectory(context: Context): File {
        return File(
            context.filesDir,
            STORAGE_DIRECTORY
        ).apply {
            if (!exists()) {
                mkdirs()
            }
        }
    }

    private fun getAnimationFile(
        context: Context,
        key: String
    ): File {
        return File(
            getStorageDirectory(context),
            "$key.json"
        )
    }

    /**
     * Returns an installed animation file, or null if it is not
     * available locally.
     *
     * This method never accesses the network.
     */
    fun getLocalAnimation(
        context: Context,
        emoji: String
    ): File? {
        val key = getAnimationKey(emoji) ?: return null

        return getAnimationFile(context, key)
            .takeIf { it.isFile && it.length() > 0L }
    }

    /**
     * Checks whether an animation is already installed locally.
     */
    fun isInstalled(
        context: Context,
        emoji: String
    ): Boolean {
        return getLocalAnimation(context, emoji) != null
    }

    /**
     * Installs one animation into private app storage.
     *
     * Existing valid local animations are reused without downloading.
     */
    suspend fun installAnimation(
        context: Context,
        emoji: String
    ): File? = withContext(Dispatchers.IO) {
        val key = getAnimationKey(emoji) ?: return@withContext null

        val destination = getAnimationFile(context, key)

        if (destination.isFile && isValidAnimation(destination)) {
            return@withContext destination
        }

        val temporaryFile = File(
            destination.parentFile,
            "$key.download"
        )

        var connection: HttpURLConnection? = null

        try {
            val animationUrl = URL(
                "$SOURCE_URL$key/$ANIMATION_FILE"
            )

            connection = animationUrl.openConnection()
                as HttpURLConnection

            connection.connectTimeout = CONNECT_TIMEOUT_MS
            connection.readTimeout = READ_TIMEOUT_MS
            connection.requestMethod = "GET"
            connection.setRequestProperty(
                "Accept",
                "application/json"
            )

            val responseCode = connection.responseCode

            if (responseCode !in 200..299) {
                return@withContext null
            }

            val contentLength = connection.contentLengthLong

            if (
                contentLength > MAX_ANIMATION_SIZE ||
                contentLength == 0L
            ) {
                return@withContext null
            }

            val output = ByteArrayOutputStream()

            connection.inputStream.use { input ->
                val buffer = ByteArray(8 * 1024)
                var totalBytes = 0
                var count: Int

                while (input.read(buffer).also { count = it } != -1) {
                    totalBytes += count

                    if (totalBytes > MAX_ANIMATION_SIZE) {
                        return@withContext null
                    }

                    output.write(buffer, 0, count)
                }
            }

            val animationBytes = output.toByteArray()

            if (!isValidAnimation(animationBytes)) {
                return@withContext null
            }

            FileOutputStream(temporaryFile).use { stream ->
                stream.write(animationBytes)
                stream.fd.sync()
            }

            if (!isValidAnimation(temporaryFile)) {
                return@withContext null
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

            destination.takeIf {
                it.isFile && it.length() > 0L
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()

            if (temporaryFile.exists()) {
                temporaryFile.delete()
            }
        }
    }

    /**
     * Installs every emoji supplied by the animation catalog.
     *
     * Already-installed files are skipped, so interrupted installations
     * can be resumed without downloading successful files again.
     */
    suspend fun installPack(
        context: Context,
        emojis: Collection<String>,
        onProgress: ((completed: Int, total: Int) -> Unit)? = null
    ): InstallReport = withContext(Dispatchers.IO) {

        val uniqueEmojis = emojis.distinctBy {
            getAnimationKey(it)
        }.filter {
            getAnimationKey(it) != null
        }

        var installed = 0
        var alreadyInstalled = 0
        var failed = 0
        var completed = 0

        for (emoji in uniqueEmojis) {
                    for (emoji in uniqueEmojis) {
            val key = getAnimationKey(emoji)!!
            val localFile = getAnimationFile(context, key)

            if (localFile.isFile && isValidAnimation(localFile)) {
                alreadyInstalled++
            } else {
                val result = installAnimation(context, emoji)

                if (result != null) {
                    installed++
                } else {
                    failed++
                }
            }

            completed++
            onProgress?.invoke(completed, uniqueEmojis.size)
        }

        InstallReport(
            total = uniqueEmojis.size,
            installed = installed,
            alreadyInstalled = alreadyInstalled,
            failed = failed
        )
    }

    /**
     * Counts valid animation files currently stored on the device.
     */
    fun getInstalledAnimationCount(context: Context): Int {
        return getStorageDirectory(context)
            .listFiles()
            ?.count {
                it.isFile &&
                    it.extension == "json" &&
                    isValidAnimation(it)
            } ?: 0
    }

    private fun isValidAnimation(file: File): Boolean {
        return try {
            file.isFile &&
                file.length() > 0L &&
                file.length() <= MAX_ANIMATION_SIZE &&
                isValidAnimation(file.readBytes())
        } catch (_: Exception) {
            false
        }
    }

    private fun isValidAnimation(bytes: ByteArray): Boolean {
        return try {
            val json = JSONObject(
                bytes.toString(Charsets.UTF_8)
            )

            json.has("layers") &&
                json.has("v") &&
                json.has("fr") &&
                json.has("ip") &&
                json.has("op")
        } catch (_: Exception) {
            false
        }
    }
}
