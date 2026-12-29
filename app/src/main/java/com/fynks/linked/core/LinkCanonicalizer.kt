package com.fynks.linked.core

import java.net.URI
import java.net.URLDecoder
import java.util.Locale

/** URL parsing and comparison kept separate from Android so it is easy to test. */
object LinkCanonicalizer {
    private val urlPattern = Regex("""(?i)\bhttps?://[^\s<>"']+""")
    private val trailingPunctuation = setOf('.', ',', ';', ':', '!', '?', ')', ']', '}')

    /** Finds a URL in the text shared by a browser, without including sentence punctuation. */
    fun extractUrl(text: String): String? {
        val match = urlPattern.find(text) ?: return null
        var candidate = match.value
        while (candidate.isNotEmpty() && candidate.last() in trailingPunctuation) {
            candidate = candidate.dropLast(1)
        }
        return candidate.takeIf { it.isNotEmpty() }
    }

    /**
     * Returns a stable comparison key while preserving the path, query and fragment.
     * Host case, the default port and an empty root path do not create duplicates.
     */
    fun normalize(rawUrl: String): String? {
        val value = rawUrl.trim()
        if (value.isEmpty() || value.any { it.isWhitespace() }) return null

        val uri = try {
            URI(value)
        } catch (_: Exception) {
            return null
        }
        val scheme = uri.scheme?.lowercase(Locale.ROOT) ?: return null
        if (scheme != "http" && scheme != "https") return null
        val host = uri.host?.lowercase(Locale.ROOT) ?: return null
        if (host.isBlank() || uri.rawUserInfo != null) return null

        val port = when {
            uri.port == -1 -> -1
            scheme == "http" && uri.port == 80 -> -1
            scheme == "https" && uri.port == 443 -> -1
            else -> uri.port
        }
        val path = uri.rawPath?.takeIf { it.isNotEmpty() } ?: "/"
        val authorityHost = if (host.contains(':') && !host.startsWith("[")) {
            "[$host]"
        } else {
            host
        }

        return buildString {
            append(scheme)
            append("://")
            append(authorityHost)
            if (port != -1) {
                append(':')
                append(port)
            }
            append(path)
            uri.rawQuery?.let {
                append('?')
                append(it)
            }
            uri.rawFragment?.let {
                append('#')
                append(it)
            }
        }
    }

    /** Builds a draft from ACTION_SEND text or a directly opened URL. */
    fun fromShared(text: String, explicitTitle: String? = null): LinkDraft? {
        val url = extractUrl(text) ?: return null
        if (normalize(url) == null) return null

        val title = explicitTitle?.trim()?.takeIf { it.isNotEmpty() }
            ?: titleFromSharedText(text, url)
            ?: titleFor(url)
        return LinkDraft(url = url, title = title.take(120))
    }

    /** A useful title when a share does not include one. */
    fun titleFor(rawUrl: String): String {
        val uri = try {
            URI(rawUrl)
        } catch (_: Exception) {
            return rawUrl
        }
        val host = uri.host?.lowercase(Locale.ROOT)?.removePrefix("www.") ?: return rawUrl
        val segment = uri.path?.split('/')?.lastOrNull { it.isNotBlank() }
        if (segment.isNullOrBlank()) return host

        val decoded = runCatching { URLDecoder.decode(segment, "UTF-8") }.getOrDefault(segment)
        val title = decoded.replace('-', ' ').replace('_', ' ').trim()
        return title.takeIf { it.isNotBlank() } ?: host
    }

    private fun titleFromSharedText(text: String, url: String): String? {
        val urlIndex = text.indexOf(url)
        if (urlIndex <= 0) return null
        val rawBefore = text.substring(0, urlIndex)
        if (rawBefore.length > 101 || !rawBefore.contains('\n')) return null
        val before = rawBefore.trim()
        return before.lines().lastOrNull()?.trim()?.takeIf {
            it.isNotEmpty() && !urlPattern.containsMatchIn(it)
        }
    }
}
