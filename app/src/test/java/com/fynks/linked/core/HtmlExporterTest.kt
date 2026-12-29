package com.fynks.linked.core

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HtmlExporterTest {
    private val link = SavedLink(
        id = "one",
        url = "https://example.com/?a=1&b=2",
        title = "A <safe> title",
        canonicalUrl = "https://example.com/?a=1&b=2",
        createdAt = 0L
    )

    @Test
    fun exportsClickableEscapedHtml() {
        val html = HtmlExporter.export(listOf(link), now = 0L)
        assertTrue(html.startsWith("<!doctype html>"))
        assertTrue(html.contains("href=\"https://example.com/?a=1&amp;b=2\""))
        assertTrue(html.contains("A &lt;safe&gt; title"))
        assertFalse(html.contains("<safe>"))
        assertTrue(html.contains("1 link"))
    }

    @Test
    fun createsDatedFileName() {
        assertTrue(HtmlExporter.fileName(now = 0L).startsWith("linked-"))
        assertTrue(HtmlExporter.fileName(now = 0L).endsWith(".html"))
    }
}
