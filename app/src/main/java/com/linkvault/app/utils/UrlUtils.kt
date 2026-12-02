package com.linkvault.app.utils

/**
 * Finds and normalises Facebook URLs inside arbitrary text.
 * Pure Kotlin (no Android classes) so it can be unit-tested on the JVM.
 */
object UrlUtils {

    private const val MAX_LENGTH = 2048

    /** Matches facebook.com / fb.com / fb.watch (and subdomains) followed by a path. */
    private val candidate = Regex(
        """(?i)(?<![\w.@/-])(?:https?://)?(?:[a-z0-9-]+\.)*(?:facebook\.com|fb\.watch|fb\.com)/[^\s<>"'`]+"""
    )

    private val trailingPunctuation = charArrayOf('.', ',', ';', ':', '!', '?', ')', ']', '}', '>')

    private val trackingParams = setOf("fbclid", "mibextid", "sfnsn")

    /** Returns every distinct, valid Facebook URL found in [text] (in order of appearance). */
    fun extractFacebookLinks(text: String?): List<String> {
        if (text.isNullOrBlank()) return emptyList()
        return candidate.findAll(text)
            .mapNotNull { normalize(it.value) }
            .distinct()
            .toList()
    }

    /** Returns the canonical form of a Facebook URL, or null if it is not a valid one. */
    fun normalize(raw: String): String? {
        val cleaned = raw.trim().substringBefore('#').trimEnd(*trailingPunctuation)
        if (cleaned.isEmpty() || cleaned.length > MAX_LENGTH) return null

        val lower = cleaned.lowercase()
        val withoutScheme = when {
            lower.startsWith("https://") -> cleaned.substring(8)
            lower.startsWith("http://") -> cleaned.substring(7)
            else -> cleaned
        }

        val slash = withoutScheme.indexOf('/')
        if (slash <= 0) return null

        val host = withoutScheme.substring(0, slash).lowercase()
        if (!isFacebookHost(host)) return null

        val pathAndQuery = withoutScheme.substring(slash)
        val path = pathAndQuery.substringBefore('?').trimEnd('/')
        if (path.isEmpty()) return null

        val query = if ('?' in pathAndQuery) {
            pathAndQuery.substringAfter('?')
                .split('&')
                .filter { it.isNotEmpty() && !isTracking(it.substringBefore('=')) }
                .joinToString("&")
        } else {
            ""
        }

        return buildString {
            append("https://")
            append(host)
            append(path)
            if (query.isNotEmpty()) {
                append('?')
                append(query)
            }
        }
    }

    fun isFacebookHost(host: String): Boolean =
        host == "facebook.com" || host.endsWith(".facebook.com") ||
            host == "fb.com" || host.endsWith(".fb.com") ||
            host == "fb.watch"

    private fun isTracking(key: String): Boolean {
        val k = key.lowercase()
        return k in trackingParams || k.startsWith("utm_")
    }
}
