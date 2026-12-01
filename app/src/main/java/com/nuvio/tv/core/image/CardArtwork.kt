package com.nuvio.tv.core.image

import coil3.request.ImageRequest
import coil3.request.allowRgb565
import coil3.request.maxBitmapSize
import coil3.size.Precision
import coil3.size.Scale
import coil3.size.Size
import coil3.size.pxOrElse
import kotlin.math.roundToInt

private const val CARD_DECODE_SCALE = 1.5
private const val MAX_CARD_BITMAP_SIDE = 1024
private val maxCardBitmapSize = Size(MAX_CARD_BITMAP_SIDE, MAX_CARD_BITMAP_SIDE)

internal fun cardArtworkSize(widthPx: Int, heightPx: Int): Size {
    val width = widthPx.coerceAtLeast(1)
    val height = heightPx.coerceAtLeast(1)
    val scale = minOf(CARD_DECODE_SCALE, MAX_CARD_BITMAP_SIDE.toDouble() / maxOf(width, height))

    // Allow for focus scaling while limiting the decode size on large displays.
    return Size(
        (width * scale).roundToInt().coerceAtLeast(1),
        (height * scale).roundToInt().coerceAtLeast(1)
    )
}

internal fun cardArtworkSize(size: Size): Size {
    val width = size.width.pxOrElse { return size }
    val height = size.height.pxOrElse { return size }
    return cardArtworkSize(width, height)
}

internal fun ImageRequest.Builder.tvCardArtwork(): ImageRequest.Builder =
    scale(Scale.FILL)
        .precision(Precision.INEXACT)
        .allowRgb565(false)
        .maxBitmapSize(maxCardBitmapSize)

internal fun ImageRequest.Builder.tvCardArtwork(widthPx: Int, heightPx: Int): ImageRequest.Builder =
    tvCardArtwork().size(cardArtworkSize(widthPx, heightPx))
