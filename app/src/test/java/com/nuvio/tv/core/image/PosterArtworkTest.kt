package com.nuvio.tv.core.image

import org.junit.Assert.assertEquals
import org.junit.Test

class PosterArtworkTest {
    private val metaHub = "https://images.metahub.space/poster/medium/tt0032138/img"
    private val tmdb = "https://image.tmdb.org/t/p/w500/abcd.jpg"

    @Test
    fun usesSmallerMetaHubPosterWhenItFillsTheCard() {
        val thumbnail = metaHub.replace("/medium/", "/small/")
        assertEquals(PosterArtwork(thumbnail, metaHub), posterArtworkForCard(metaHub, metaHub, 300, 450))
        assertEquals(PosterArtwork(metaHub), posterArtworkForCard(metaHub, null, 301, 452))
        assertEquals(PosterArtwork(metaHub), posterArtworkForCard(metaHub, null, 245, 451))
    }

    @Test
    fun tmdbSizeFitsBothDimensionsBeforeReducingTheDownload() {
        assertEquals(PosterArtwork(tmdb.replace("/w500/", "/w185/"), tmdb), posterArtworkForCard(tmdb, null, 152, 228))
        assertEquals(PosterArtwork(tmdb.replace("/w500/", "/w342/"), tmdb), posterArtworkForCard(tmdb, null, 175, 300))
        assertEquals(PosterArtwork(tmdb), posterArtworkForCard(tmdb, null, 360, 540))
        assertEquals(PosterArtwork(tmdb), posterArtworkForCard(tmdb, null, 406, 228))
    }

    @Test
    fun keepsCustomAndNonstandardArtworkAddresses() {
        val customFallback = "https://example.org/original.jpg"
        assertEquals(PosterArtwork(metaHub, customFallback), posterArtworkForCard(metaHub, customFallback, 152, 228))
        assertEquals(PosterArtwork(metaHub), posterArtworkForCard(metaHub, null, 200, 200))
        assertEquals(PosterArtwork(metaHub), posterArtworkForCard(metaHub, null, 0, 0))
        for (url in listOf("$metaHub?signature=abc", tmdb.replace(".jpg", ".png"), "https://example.org/t/p/w500/a.jpg")) {
            assertEquals(PosterArtwork(url), posterArtworkForCard(url, null, 152, 228))
        }
    }
}
