package com.freebuff.linkfix

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LinkFixerTest {

    private fun expect(input: String, expected: String?) = assertEquals(expected, LinkFixer.fix(input).fixed)

    private fun unchanged(vararg inputs: String) = inputs.forEach { assertNull(it, LinkFixer.fix(it).fixed) }

    @Test
    fun xAndTwitter() {
        expect("https://x.com/user/status/123", "https://vxtwitter.com/user/status/123")
        expect("https://twitter.com/user/status/123", "https://vxtwitter.com/user/status/123")
        expect("https://mobile.twitter.com/user/status/1", "https://vxtwitter.com/user/status/1")
        expect("https://x.com/user/status/1/photo/1", "https://vxtwitter.com/user/status/1/photo/1")
        expect("https://x.com/i/status/99", "https://vxtwitter.com/i/status/99")
    }

    @Test
    fun instagramAndCase() {
        expect("https://www.instagram.com/reel/ABC/?igsh=xyz", "https://kkinstagram.com/reel/ABC/?igsh=xyz")
        expect("instagram.com/p/ABC/", "kkinstagram.com/p/ABC/")
        expect("mira HTTPS://WWW.X.COM/u/status/1 please", "mira HTTPS://vxtwitter.com/u/status/1 please")
        expect("x.com/u/status/1 and instagram.com/reel/X/", "vxtwitter.com/u/status/1 and kkinstagram.com/reel/X/")
        expect(
            "x.com/a/status/1 e instagram.com/reel/X/ y x.com/b/status/2",
            "vxtwitter.com/a/status/1 e kkinstagram.com/reel/X/ y vxtwitter.com/b/status/2"
        )
    }

    @Test
    fun lookalikesAndNonPostsStay() {
        unchanged(
            "https://x.com.evil.com/u/status/1", "https://notx.com/u", "https://fake-x.com/u",
            "https://vxtwitter.com/u/status/1", "https://kkinstagram.com/reel/X/", "texto sin enlaces", "",
            "https://x.com/elonmusk", "https://twitter.com/elonmusk", "https://x.com/home",
            "https://x.com/user?next=/status/1", "https://instagram.com/username/",
            "https://instagram.com/stories/username/1/"
        )
    }

    @Test
    fun youtubeIsNoLongerConverted() {
        unchanged(
            "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
            "https://youtube.com/shorts/ABC123xyz",
            "https://youtu.be/dQw4w9WgXcQ?si=xyz",
            "mira youtube.com/shorts/ABC123xyz ahora"
        )
    }

    @Test
    fun blueskyTiktokFacebook() {
        expect("https://bsky.app/profile/user.bsky.social/post/3abcXYZ", "https://fxbsky.app/profile/user.bsky.social/post/3abcXYZ")
        expect("https://www.tiktok.com/@user/video/7374281606946671904", "https://www.tiktokfix.com/@user/video/7374281606946671904")
        expect("https://vm.tiktok.com/AbC123xY/", "https://vm.tiktokfix.com/AbC123xY/")
        expect("https://vt.tiktok.com/ZSGPyTjHB/", "https://vt.tiktokfix.com/ZSGPyTjHB/")
        expect("https://www.facebook.com/reel/2507028169813716", "https://embeds.now/facebook.com/reel/2507028169813716")
        expect("https://www.facebook.com/watch/?v=2507028169813716", "https://embeds.now/facebook.com/watch/?v=2507028169813716")
        expect("https://www.facebook.com/share/v/1FHuYwMnv6/", "https://embeds.now/facebook.com/share/v/1FHuYwMnv6/")
        unchanged(
            "https://bsky.app/profile/user.bsky.social", "https://www.tiktok.com/@user",
            "https://www.facebook.com/nasa", "https://fxbsky.app/profile/user.bsky.social/post/3abcXYZ",
            "https://www.tiktokfix.com/@user/video/123"
        )
    }

    @Test
    fun reddit() {
        expect(
            "https://www.reddit.com/r/ArgenGaming/comments/1yj8m4q/lograron/",
            "https://vxreddit.com/r/ArgenGaming/comments/1yj8m4q/lograron/"
        )
        expect("https://www.reddit.com/r/ArgenGaming/s/z7vTZpz9ut", "https://vxreddit.com/r/ArgenGaming/s/z7vTZpz9ut")
        unchanged(
            "https://www.reddit.com/r/PreguntasReddit/", "https://www.reddit.com/user/someone",
            "https://vxreddit.com/r/ArgenGaming/comments/1yj8m4q/x/"
        )
    }
}
