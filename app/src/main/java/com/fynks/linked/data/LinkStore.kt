package com.fynks.linked.data

import android.annotation.SuppressLint
import android.content.Context
import com.fynks.linked.core.LinkCanonicalizer
import com.fynks.linked.core.LinkDraft
import com.fynks.linked.core.SaveResult
import com.fynks.linked.core.SavedLink
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Small on-device store. The list is intentionally kept in SharedPreferences:
 * linked has no account, database migrations or background sync to maintain.
 * All public methods are synchronized and called from the IO dispatcher.
 */
@SuppressLint("ApplySharedPref")
class LinkStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    @Synchronized
    fun all(): List<SavedLink> = readLinks()

    @Synchronized
    fun add(draft: LinkDraft): SaveResult {
        val canonical = LinkCanonicalizer.normalize(draft.url) ?: return SaveResult.INVALID
        val current = readLinks()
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

    @Synchronized
    fun remove(id: String): Boolean {
        val current = readLinks()
        val updated = current.filterNot { it.id == id }
        return if (updated.size == current.size) true else writeLinks(updated)
    }

    @Synchronized
    fun clear(): Boolean = prefs.edit().remove(KEY_LINKS).commit()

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
                    createdAt = obj.optLong("created", 0L)
                )
            }.sortedByDescending { it.createdAt }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun writeLinks(links: List<SavedLink>): Boolean {
        val array = JSONArray()
        links.forEach { link ->
            array.put(
                JSONObject()
                    .put("id", link.id)
                    .put("url", link.url)
                    .put("title", link.title)
                    .put("canonical", link.canonicalUrl)
                    .put("created", link.createdAt)
            )
        }
        return prefs.edit().putString(KEY_LINKS, array.toString()).commit()
    }

    private companion object {
        const val PREFS_NAME = "linked_links"
        const val KEY_LINKS = "links"
    }
}
