package com.freebuff.linkfix

data class FixResult(
    val original: String?,
    val fixed: String?,
    val platform: String?,
    val message: String?
)

/**
 * Same rules as the Windows LinkFixer repo (VuloB1/linkfixer).
 * Only post/video links convert. Surrounding text, case and query stay the same.
 */
object LinkFixer {

    private enum class Network(val label: String) {
        X("X"), INSTAGRAM("Instagram"), BLUESKY("Bluesky"),
        TIKTOK("TikTok"), FACEBOOK("Facebook"), REDDIT("Reddit")
    }

    private data class Rule(val from: String, val to: String, val network: Network)

    // Longest hosts first so www./mobile./vm. win over the bare host.
    private val REPLACEMENTS = listOf(
        Rule("www.instagram.com", "kkinstagram.com", Network.INSTAGRAM),
        Rule("mobile.twitter.com", "vxtwitter.com", Network.X),
        Rule("www.twitter.com", "vxtwitter.com", Network.X),
        Rule("www.x.com", "vxtwitter.com", Network.X),
        Rule("www.tiktok.com", "www.tiktokfix.com", Network.TIKTOK),
        Rule("vm.tiktok.com", "vm.tiktokfix.com", Network.TIKTOK),
        Rule("vt.tiktok.com", "vt.tiktokfix.com", Network.TIKTOK),
        Rule("www.facebook.com", "embeds.now/facebook.com", Network.FACEBOOK),
        Rule("instagram.com", "kkinstagram.com", Network.INSTAGRAM),
        Rule("m.tiktok.com", "m.tiktokfix.com", Network.TIKTOK),
        Rule("m.facebook.com", "embeds.now/facebook.com", Network.FACEBOOK),
        Rule("twitter.com", "vxtwitter.com", Network.X),
        Rule("tiktok.com", "tiktokfix.com", Network.TIKTOK),
        Rule("facebook.com", "embeds.now/facebook.com", Network.FACEBOOK),
        Rule("bsky.app", "fxbsky.app", Network.BLUESKY),
        Rule("www.reddit.com", "vxreddit.com", Network.REDDIT),
        Rule("old.reddit.com", "vxreddit.com", Network.REDDIT),
        Rule("np.reddit.com", "vxreddit.com", Network.REDDIT),
        Rule("reddit.com", "vxreddit.com", Network.REDDIT),
        Rule("x.com", "vxtwitter.com", Network.X)
    )

    private const val PREV_OK = "/:@\"'(<[=>,;"
    private const val NEXT_OK = "/?#:\"'<>)]},;"
    private const val URL_END = "\"'<>)]},;"

    private class Converted(val text: String, val last: Network?)

    fun fix(text: String): FixResult {
        val c = convert(text)
        val net = c.last
            ?: return FixResult(
                text, null, null,
                "No se pudo arreglar. Solo se convierten posts y videos de X, Instagram, Bluesky, TikTok, Facebook y Reddit."
            )
        return FixResult(text, c.text, net.label, null)
    }

    private fun prevOk(c: Char?) = c == null || c.isWhitespace() || c in PREV_OK
    private fun nextOk(c: Char?) = c == null || c.isWhitespace() || c in NEXT_OK
    private fun idStart(c: Char?) = c != null && (c.isLetterOrDigit() || c == '_' || c == '-')

    private fun pathIsPost(rest: String, net: Network, host: String): Boolean {
        if (net == Network.TIKTOK && (host.startsWith("vm.") || host.startsWith("vt."))) {
            if (!rest.startsWith("/")) return false
            val body = rest.substring(1).removeSuffix("/")
            return body.isNotEmpty() && !body.contains('/') && idStart(body[0])
        }
        if (!rest.startsWith("/")) return false
        val end = rest.indexOfFirst { it.isWhitespace() || it in "?#\"'<>)]},;" }.let { if (it < 0) rest.length else it }
        val path = rest.substring(0, end)
        fun segAfter(needle: String): Boolean {
            val idx = path.indexOf(needle)
            return idx >= 0 && idStart(path.getOrNull(idx + needle.length))
        }
        return when (net) {
            Network.X -> path.contains("/status/")
            Network.INSTAGRAM -> path.contains("/reel/") || path.contains("/p/")
            Network.BLUESKY -> path.startsWith("/profile/") && path.contains("/post/") && segAfter("/post/")
            Network.TIKTOK -> path.startsWith("/@") && (segAfter("/video/") || segAfter("/photo/"))
            Network.REDDIT -> segAfter("/comments/") || segAfter("/s/")
            Network.FACEBOOK -> {
                if (segAfter("/reel/") || segAfter("/videos/") || segAfter("/share/")) return true
                if (!rest.startsWith("/watch")) return false
                val qIdx = rest.indexOf('?')
                val query = if (qIdx < 0) "" else rest.substring(qIdx + 1)
                val qend = query.indexOfFirst { it.isWhitespace() || it in (URL_END + "#") }
                    .let { if (it < 0) query.length else it }
                query.substring(0, qend).split('&').any { it.length > 2 && it[0].equals('v', true) && it[1] == '=' }
            }
        }
    }

    private fun convert(text: String): Converted {
        // ASCII-only lowercase keeps char indexes aligned with the original text.
        val lower = CharArray(text.length) { i -> text[i].let { if (it in 'A'..'Z') it + 32 else it } }.concatToString()
        val out = StringBuilder(text.length)
        var last: Network? = null
        var copied = 0
        var i = 0
        while (i < lower.length) {
            val rule = REPLACEMENTS.firstOrNull { r ->
                lower.startsWith(r.from, i) &&
                    prevOk(text.getOrNull(i - 1)) &&
                    nextOk(text.getOrNull(i + r.from.length)) &&
                    pathIsPost(lower.substring(i + r.from.length), r.network, r.from)
            }
            if (rule != null) {
                out.append(text, copied, i)
                out.append(rule.to)
                last = rule.network
                i += rule.from.length
                copied = i
            } else {
                i++
            }
        }
        out.append(text, copied, text.length)
        return Converted(out.toString(), last)
    }
}
