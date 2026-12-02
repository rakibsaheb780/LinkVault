package com.linkvault.app

import com.linkvault.app.utils.UrlUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UrlUtilsTest {

    @Test
    fun extractsReelAndStripsTracking() {
        val result = UrlUtils.extractFacebookLinks(
            "Look at this https://www.facebook.com/reel/12345/?mibextid=xyz now"
        )
        assertEquals(listOf("https://www.facebook.com/reel/12345"), result)
    }

    @Test
    fun supportsFbWatchAndMobileHosts() {
        assertEquals(listOf("https://fb.watch/abc"), UrlUtils.extractFacebookLinks("https://fb.watch/abc/"))
        assertEquals(
            listOf("https://m.facebook.com/story.php?story_fbid=1&id=2"),
            UrlUtils.extractFacebookLinks("m.facebook.com/story.php?story_fbid=1&id=2")
        )
    }

    @Test
    fun addsSchemeToBareLinks() {
        assertEquals(listOf("https://facebook.com/reel/1"), UrlUtils.extractFacebookLinks("facebook.com/reel/1"))
    }

    @Test
    fun rejectsNonFacebookLinks() {
        assertTrue(UrlUtils.extractFacebookLinks("https://example.com/facebook.com/x").isEmpty())
        assertTrue(UrlUtils.extractFacebookLinks("https://notfacebook.com/x").isEmpty())
        assertTrue(UrlUtils.extractFacebookLinks("https://facebook.com").isEmpty())
        assertTrue(UrlUtils.extractFacebookLinks("hello world").isEmpty())
        assertTrue(UrlUtils.extractFacebookLinks(null).isEmpty())
    }

    @Test
    fun removesDuplicatesWithinText() {
        val text = "https://fb.watch/abc/ and again https://fb.watch/abc"
        assertEquals(listOf("https://fb.watch/abc"), UrlUtils.extractFacebookLinks(text))
    }
}
