package dev.fixupx.clipfix

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LinkRewriterTest {
    private val want = "https://fixupx.com/Fleskore/status/2117978273216958662"

    @Test fun basic() = assertEquals(want, LinkRewriter.rewrite("https://x.com/Fleskore/status/2117978273216958662?s=20&t=abc"))
    @Test fun twitter() = assertEquals(want, LinkRewriter.rewrite("https://twitter.com/Fleskore/status/2117978273216958662"))
    @Test fun www() = assertEquals(want, LinkRewriter.rewrite("https://www.twitter.com/Fleskore/status/2117978273216958662?s=1"))
    @Test fun mobile() = assertEquals(want, LinkRewriter.rewrite("https://mobile.x.com/Fleskore/status/2117978273216958662#frag"))
    @Test fun surrounding() = assertEquals("look: $want, wow", LinkRewriter.rewrite("look: https://x.com/Fleskore/status/2117978273216958662?s=20, wow"))
    @Test fun parenTrailing() = assertEquals("($want).", LinkRewriter.rewrite("(https://x.com/Fleskore/status/2117978273216958662?s=20)."))
    @Test fun multiple() = assertEquals("$want and https://fixupx.com/a", LinkRewriter.rewrite("https://x.com/Fleskore/status/2117978273216958662?x=1 and https://twitter.com/a"))
    @Test fun noLoop() = assertNull(LinkRewriter.rewrite(want))
    @Test fun fixupxWithQuery() = assertNull(LinkRewriter.rewrite("https://fixupx.com/a/status/1?s=2"))
    @Test fun lookalikes() {
        assertNull(LinkRewriter.rewrite("https://x.com.evil.com/a"))
        assertNull(LinkRewriter.rewrite("https://notx.com/a"))
        assertNull(LinkRewriter.rewrite("hello world"))
    }
}
