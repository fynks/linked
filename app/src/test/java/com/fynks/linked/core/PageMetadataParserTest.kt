package com.fynks.linked.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PageMetadataParserTest {
    @Test
    fun readsOpenGraphMetadataAndResolvesRelativeImage() {
        val html = """
            <html><head>
              <meta content="A &amp; B" property="og:title">
              <meta property="og:description" content="A useful description">
              <meta property="og:image" content="/cover.jpg">
              <meta property="og:site_name" content="Example site">
            </head><body></body></html>
        """.trimIndent()

        val metadata = PageMetadataParser.parse(html, "https://example.com/articles/one")

        assertEquals("A & B", metadata.title)
        assertEquals("A useful description", metadata.description)
        assertEquals("https://example.com/cover.jpg", metadata.imageUrl)
        assertEquals("Example site", metadata.siteName)
    }

    @Test
    fun fallsBackToDocumentTitleAndDescription() {
        val html = "<html><head><title>Example page</title>" +
            "<meta name=\"description\" content=\"Page description\"></head></html>"

        val metadata = PageMetadataParser.parse(html, "https://example.com/page")

        assertEquals("Example page", metadata.title)
        assertEquals("Page description", metadata.description)
        assertNull(metadata.imageUrl)
    }

    @Test
    fun ignoresUnsafeOrNonHttpsImages() {
        val html = "<meta property=\"og:image\" content=\"javascript:alert(1)\">" +
            "<meta property=\"og:image\" content=\"http://example.com/image.jpg\">"

        val metadata = PageMetadataParser.parse(html, "https://example.com/page")

        assertNull(metadata.imageUrl)
    }
}
