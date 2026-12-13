package com.huanshankeji.web.cors

import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AllowedOriginPatternTest {
    @Test
    fun matchesOnlyListedOrigins() {
        val pattern = Regex(corsAllowedOriginPattern(false, listOf("example.org", "www.example.org"), 8080))
        assertTrue(pattern.matches("http://example.org:8080"))
        assertTrue(pattern.matches("http://www.example.org:8080"))
        assertFalse(pattern.matches("http://wwwXexample.org:8080"))
        assertFalse(pattern.matches("http://example.org.evil.org:8080"))
        assertFalse(pattern.matches("https://example.org:8080"))
        assertFalse(pattern.matches("http://example.org"))
        assertFailsWith<IllegalArgumentException> { corsAllowedOriginPattern(true, emptyList()) }
    }
}