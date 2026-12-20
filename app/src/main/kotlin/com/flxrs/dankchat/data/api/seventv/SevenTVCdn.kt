package com.flxrs.dankchat.data.api.seventv

/** Custom fork: configurable 7TV emote CDN host. */
object SevenTVCdn {
    const val DEFAULT_HOST = "cdn.lilb.dev"
    const val OFFICIAL_HOST = "cdn.7tv.app"

    /** Strips scheme, path and whitespace so users can paste a full URL. Blank falls back to [OFFICIAL_HOST]. */
    fun normalizeHost(input: String): String = input
        .trim()
        .substringAfter("://")
        .removePrefix("//")
        .substringBefore('/')
        .trim()
        .ifBlank { OFFICIAL_HOST }

    /** Replaces the host of a 7TV host url like `//cdn.7tv.app/emote/<id>` with [host]. */
    fun rewrite(url: String, host: String): String {
        val normalized = normalizeHost(host)
        val withoutScheme = url.substringAfter("://").removePrefix("//")
        val path = withoutScheme.substringAfter('/', missingDelimiterValue = "")
        return "https://$normalized/$path".removeSuffix("/")
    }
}
