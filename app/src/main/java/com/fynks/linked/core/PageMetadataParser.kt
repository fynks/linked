package com.fynks.linked.core

import org.jsoup.Jsoup
import java.net.URI

/** Extracts the small set of page metadata used by linked cards. */
object PageMetadataParser {
    fun parse(html: String, baseUrl: String): LinkMetadata {
        val document = Jsoup.parse(html, baseUrl)
        val title = meta(document, "og:title", "twitter:title")
            ?: document.title().trim().takeIf { it.isNotEmpty() }
        val description = meta(document, "og:description", "twitter:description", "description")
        val imageUrl = sequenceOf("og:image:secure_url", "og:image", "twitter:image")
            .mapNotNull { key -> meta(document, key) }
            .mapNotNull { value -> resolveHttpUrl(baseUrl, value) }
            .firstOrNull()
        val siteName = meta(document, "og:site_name")

        return LinkMetadata(
            title = clean(title, 160),
            description = clean(description, 300),
            imageUrl = imageUrl,
            siteName = clean(siteName, 80)
        )
    }

    private fun meta(document: org.jsoup.nodes.Document, vararg keys: String): String? {
        val elements = document.select("meta[property], meta[name]")
        keys.forEach { wanted ->
            elements.firstOrNull { element ->
                val key = element.attr("property").ifBlank { element.attr("name") }
                key.equals(wanted, ignoreCase = true) && element.attr("content").isNotBlank()
            }?.let { return it.attr("content").trim() }
        }
        return null
    }

    private fun resolveHttpUrl(baseUrl: String, value: String): String? {
        if (value.isBlank() || value.startsWith("data:", ignoreCase = true)) return null
        return try {
            val resolved = URI(baseUrl).resolve(value.trim()).toString()
            LinkCanonicalizer.normalize(resolved)
                ?.takeIf {
                    it.startsWith("http://", ignoreCase = true) ||
                        it.startsWith("https://", ignoreCase = true)
                }
        } catch (_: Exception) {
            null
        }
    }

    private fun clean(value: String?, maxLength: Int): String? {
        if (value.isNullOrBlank()) return null
        val text = Jsoup.parse(value).text().replace(Regex("\\s+"), " ").trim()
        return text.takeIf { it.isNotEmpty() }?.take(maxLength)
    }
}
