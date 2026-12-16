package com.turbobrowser.app

import com.turbobrowser.app.util.UrlUtils
import org.junit.Assert.assertEquals
import org.junit.Test

class UrlUtilsTest {
    @Test
    fun normalize_plainDomain() {
        assertEquals("https://example.com", UrlUtils.normalizeOrSearch("example.com", "Google"))
    }

    @Test
    fun normalize_searchQuery() {
        assertEquals("https://www.google.com/search?q=hello%20world", UrlUtils.normalizeOrSearch("hello world", "Google"))
    }
}
