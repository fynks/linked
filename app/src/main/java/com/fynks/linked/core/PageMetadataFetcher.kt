package com.fynks.linked.core

import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.nio.charset.Charset
import java.util.concurrent.TimeUnit

/** Fetches a bounded HTML response for card metadata. Call from a background dispatcher. */
class PageMetadataFetcher(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .writeTimeout(5, TimeUnit.SECONDS)
        .callTimeout(10, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()
) {
    fun fetch(url: String): LinkMetadata? {
        return try {
            val normalizedUrl = LinkCanonicalizer.normalize(url) ?: return null
            val request = Request.Builder()
                .url(normalizedUrl)
                .header("User-Agent", "linked/1.0 (Android)")
                .header("Accept", "text/html,application/xhtml+xml")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null
                val contentType = response.header("Content-Type").orEmpty()
                if (contentType.isNotBlank() && !contentType.contains("html", ignoreCase = true)) {
                    return null
                }
                val body = response.body ?: return null
                val bytes = body.byteStream().use { input -> readLimited(input, MAX_BYTES) }
                val charset = charsetFrom(contentType)
                PageMetadataParser.parse(String(bytes, charset), response.request.url.toString())
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun readLimited(input: InputStream, maxBytes: Int): ByteArray {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        var total = 0
        while (total < maxBytes) {
            val count = input.read(buffer, 0, minOf(buffer.size, maxBytes - total))
            if (count < 0) break
            if (count == 0) continue
            output.write(buffer, 0, count)
            total += count
        }
        return output.toByteArray()
    }

    private fun charsetFrom(contentType: String): Charset {
        val match = Regex("charset=([^;\\s]+)", RegexOption.IGNORE_CASE).find(contentType)
        val name = match?.groupValues?.get(1)?.trim('"', '\'')
        return try {
            if (name.isNullOrBlank()) Charsets.UTF_8 else Charset.forName(name)
        } catch (_: Exception) {
            Charsets.UTF_8
        }
    }

    private companion object {
        const val MAX_BYTES = 512 * 1024
    }
}
