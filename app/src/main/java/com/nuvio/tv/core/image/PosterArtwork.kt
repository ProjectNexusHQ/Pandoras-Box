package com.nuvio.tv.core.image

internal data class PosterArtwork(val url: String, val fallbackUrl: String? = null)

private val metaHubMediumPoster =
    Regex("https://images[.]metahub[.]space/poster/medium/tt[0-9]+/img")
private val tmdbPoster =
    Regex("https://image[.]tmdb[.]org/t/p/(w185|w342|w500|w780|original)/[A-Za-z0-9_.-]+[.]jpg")
private val tmdbThumbnailWidths = listOf(185, 342, 500, 780)

internal fun posterArtworkForCard(
    url: String,
    fallbackUrl: String?,
    width: Int,
    height: Int,
): PosterArtwork {
    if (!fallbackUrl.isNullOrBlank() && fallbackUrl != url) return PosterArtwork(url, fallbackUrl)
    if (width <= 0 || height <= width) return PosterArtwork(url)

    val resized = when {
        width <= 300 && height <= 450 && metaHubMediumPoster.matches(url) ->
            url.replace("/poster/medium/", "/poster/small/")
        url.startsWith("https://image.tmdb.org/t/p/") -> smallerTmdbPoster(url, width, height)
        else -> url
    }
    return PosterArtwork(resized, url.takeIf { resized != url })
}

private fun smallerTmdbPoster(url: String, width: Int, height: Int): String {
    val match = tmdbPoster.matchEntire(url) ?: return url
    val size = requireNotNull(match.groups[1])
    val currentWidth = size.value.removePrefix("w").toIntOrNull() ?: Int.MAX_VALUE
    // Poster variants are near 2:3. Choose enough pixels to fill the card after cropping.
    val requiredWidth = maxOf(width.toLong(), (height * 2L + 2L) / 3L)
    val smallerWidth = tmdbThumbnailWidths.firstOrNull { it >= requiredWidth && it < currentWidth }
        ?: return url
    return url.replaceRange(size.range, "w$smallerWidth")
}
