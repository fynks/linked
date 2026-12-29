package com.fynks.linked.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LinkCanonicalizerTest {
    @Test
    fun normalizesHostDefaultPortAndRootPath() {
        assertEquals(
            "https://example.com/",
            LinkCanonicalizer.normalize("HTTPS://EXAMPLE.COM:443")
        )
        assertEquals(
            "http://example.com/path?a=1",
            LinkCanonicalizer.normalize("http://EXAMPLE.COM:80/path?a=1")
        )
    }

    @Test
    fun keepsPathQueryAndFragmentDistinct() {
        val first = LinkCanonicalizer.normalize("https://example.com/a?x=1#one")
        val second = LinkCanonicalizer.normalize("https://example.com/a?x=2#one")
        assertEquals(false, first == second)
    }

    @Test
    fun extractsUrlFromSharedText() {
        assertEquals(
            "https://example.com/article",
            LinkCanonicalizer.extractUrl("Read this: https://example.com/article.")
        )
        val draft = LinkCanonicalizer.fromShared("Example\nhttps://example.com/article")
        assertEquals("Example", draft?.title)
        assertEquals("https://example.com/article", draft?.url)
    }

    @Test
    fun rejectsNonWebAndMalformedUrls() {
        assertNull(LinkCanonicalizer.normalize("file:///tmp/example"))
        assertNull(LinkCanonicalizer.normalize("https://"))
        assertNull(LinkCanonicalizer.normalize("not a url"))
        assertNull(LinkCanonicalizer.fromShared("just some text"))
    }

    @Test
    fun createsReadableFallbackTitle() {
        assertEquals("example.com", LinkCanonicalizer.titleFor("https://www.example.com"))
        assertEquals("my article", LinkCanonicalizer.titleFor("https://example.com/my-article"))
    }
}
