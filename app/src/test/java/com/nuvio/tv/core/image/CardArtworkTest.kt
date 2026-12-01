package com.nuvio.tv.core.image

import coil3.size.Dimension
import coil3.size.Size
import org.junit.Assert.assertEquals
import org.junit.Test

class CardArtworkTest {
    @Test
    fun `poster and landscape cover decodes have headroom for focus scaling`() {
        assertEquals(Size(270, 405), cardArtworkSize(180, 270))
        assertEquals(Size(480, 270), cardArtworkSize(Size(320, 180)))
        assertEquals(Size(300, 300), cardArtworkSize(200, 200))
    }

    @Test
    fun `large requests are bounded without changing aspect ratio`() {
        assertEquals(Size(1024, 576), cardArtworkSize(1600, 900))
        assertEquals(Size(683, 1024), cardArtworkSize(800, 1200))
    }

    @Test
    fun `unbounded requests retain their layout constraints`() {
        val widthOnly = Size(Dimension(384), Dimension.Undefined)
        assertEquals(widthOnly, cardArtworkSize(widthOnly))
    }
}
