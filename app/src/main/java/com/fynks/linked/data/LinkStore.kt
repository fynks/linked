package com.fynks.linked.data

import android.annotation.SuppressLint
import android.content.Context
import com.fynks.linked.core.LinkCanonicalizer
import com.fynks.linked.core.LinkDraft
import com.fynks.linked.core.LinkMetadata
import com.fynks.linked.core.SaveResult
import com.fynks.linked.core.SavedLink
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Small on-device store. The list is intentionally kept in SharedPreferences:
 * linked has no account, database migrations or background sync to maintain.
 * The parsed list is cached in memory because one ViewModel owns this store.
 * All public methods are synchronized and called from the IO dispatcher.
 */
@SuppressLint("ApplySharedPref")
class LinkStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private var cachedLinks: List<SavedLink>? = null

    @Synchronized
    fun all(): List<SavedLink> = cachedLinks ?: readLinks().also { cachedLinks = it }

    @Synchronized
    fun add(draft: LinkDraft): SaveResult {
        val canonical = LinkCanonicalizer.normalize(draft.url) ?: return SaveResult.INVALID
        val current = all()
        if (current.any { it.canonicalUrl == canonical }) return SaveResult.DUPLICATE

        val title = draft.title.trim().ifBlank { LinkCanonicalizer.titleFor(draft.url) }.take(120)
        val saved = SavedLink(
            id = UUID.randomUUID().toString(),
            url = draft.url.trim(),
            title = title,
            canonicalUrl = canonical,
            createdAt = System.currentTimeMillis()
        )
        return if (writeLinks(listOf(saved) + current)) SaveResult.SAVED else SaveResult.ERROR
    }

    /** Saves metadata only if the link still exists. Existing custom titles are preserved. */
    @Synchronized
    fun updateMetadata(id: String, metadata: LinkMetadata): Boolean {
        val current = all()
        val index = current.indexOfFirst { it.id == id }
        if (index < 0) return false

        val link = current[index]
        val fallbackTitle = LinkCanonicalizer.titleFor(link.url)
        val updated = link.copy(
            title = if (link.title == fallbackTitle && !metadata.title.isNullOrBlank()) {
                metadata.title.orEmpty().take(160)
            } else {
                link.title
            },
            description = metadata.description.orEmpty().take(300),
            imageUrl = metadata.imageUrl,
            siteName = metadata.siteName.orEmpty().take(80),
            metadataFetchedAt = System.currentTimeMillis()
        )
        val updatedLinks = current.toMutableList().apply { set(index, updated) }
        return writeLinks(updatedLinks)
    }

    @Synchronized
    fun remove(id: String): Boolean {
        val current = all()
        val updated = current.filterNot { it.id == id }
        return if (updated.size == current.size) true else writeLinks(updated)
    }

    /** Restores a recently deleted link without replacing a newer duplicate. */
    @Synchronized
    fun restore(link: SavedLink): Boolean {
        val current = all()
        if (current.any { it.id == link.id || it.canonicalUrl == link.canonicalUrl }) return false
        return writeLinks(listOf(link) + current)
    }

    @Synchronized
    fun clear(): Boolean {
        val cleared = prefs.edit().remove(KEY_LINKS).commit()
        if (cleared) cachedLinks = emptyList()
        return cleared
    }

    private fun readLinks(): List<SavedLink> {
        val raw = prefs.getString(KEY_LINKS, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                val obj = array.optJSONObject(index) ?: return@mapNotNull null
                val url = obj.optString("url").trim()
                val canonical = obj.optString("canonical").ifBlank {
                    LinkCanonicalizer.normalize(url) ?: ""
                }
                if (url.isEmpty() || canonical.isEmpty()) return@mapNotNull null
                SavedLink(
                    id = obj.optString("id").ifBlank { url.hashCode().toString() },
                    url = url,
                    title = obj.optString("title").ifBlank { LinkCanonicalizer.titleFor(url) },
                    canonicalUrl = canonical,
                    createdAt = obj.optLong("created", 0L),
                    description = obj.optString("description"),
                    imageUrl = obj.optString("image").takeIf { it.isNotBlank() },
                    siteName = obj.optString("site"),
                    metadataFetchedAt = obj.optLong("metadataFetched", 0L)
                )
            }.sortedByDescending { it.createdAt }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun writeLinks(links: List<SavedLink>): Boolean {
        val ordered = links.sortedByDescending { it.createdAt }
        val array = JSONArray()
        ordered.forEach { link ->
            array.put(
                JSONObject()
                    .put("id", link.id)
                    .put("url", link.url)
                    .put("title", link.title)
                    .put("canonical", link.canonicalUrl)
                    .put("created", link.createdAt)
                    .put("description", link.description)
                    .put("image", link.imageUrl.orEmpty())
                    .put("site", link.siteName)
                    .put("metadataFetched", link.metadataFetchedAt)
            )
        }
        val written = prefs.edit().putString(KEY_LINKS, array.toString()).commit()
        if (written) cachedLinks = ordered
        return written
    }

    private companion object {
        const val PREFS_NAME = "linked_links"
        const val KEY_LINKS = "links"
    }
}
