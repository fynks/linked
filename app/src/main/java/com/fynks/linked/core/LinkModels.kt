package com.fynks.linked.core

/** A link as it is shown in the library and written to the HTML export. */
data class SavedLink(
    val id: String,
    val url: String,
    val title: String,
    val canonicalUrl: String,
    val createdAt: Long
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
