package com.fynks.linked.core

/** Metadata read from a saved page. imageUrl is metadata only and is never downloaded. */
data class LinkMetadata(
    val title: String? = null,
    val description: String? = null,
    val imageUrl: String? = null,
    val siteName: String? = null
)

/** A link as it is shown in the library and written to the HTML export. */
data class SavedLink(
    val id: String,
    val url: String,
    val title: String,
    val canonicalUrl: String,
    val createdAt: Long,
    val description: String = "",
    val imageUrl: String? = null,
    val siteName: String = "",
    val metadataFetchedAt: Long = 0L
)

/** The parts collected from a share intent or the add-link dialog. */
data class LinkDraft(
    val url: String,
    val title: String
)

enum class SaveResult {
    SAVED,
    DUPLICATE,
    INVALID,
    ERROR
}
