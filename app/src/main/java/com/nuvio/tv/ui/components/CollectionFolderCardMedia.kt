package com.nuvio.tv.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil3.Image
import coil3.compose.AsyncImage
import coil3.compose.rememberConstraintsSizeResolver
import coil3.request.ImageRequest
import coil3.size.SizeResolver
import com.nuvio.tv.core.image.cardArtworkSize
import com.nuvio.tv.core.image.collectionCover
import com.nuvio.tv.core.image.tvCardArtwork
import com.nuvio.tv.domain.model.CollectionFolder

fun collectionFolderCardImageUrl(
    folder: CollectionFolder,
    isFocused: Boolean
): String? {
    // GIF URL is only used as an animated overlay on focus (when focusGifEnabled is true).
    // When focusGifEnabled is off, fall back to cover image only — don't use the GIF
    // as a static poster since it would still animate via Coil's GIF decoder.
    return firstNonBlank(folder.coverImageUrl)
}

@Composable
internal fun CollectionFolderCover(
    url: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    onLoaded: (Image) -> Unit
) {
    val context = LocalContext.current
    val constraints = rememberConstraintsSizeResolver()
    val sizeResolver = remember(constraints) {
        SizeResolver { cardArtworkSize(constraints.size()) }
    }
    val request = remember(context, url, sizeResolver) {
        ImageRequest.Builder(context)
            .data(url)
            .collectionCover()
            .tvCardArtwork()
            .size(sizeResolver)
            .memoryCacheKeyExtra("tv_card_artwork", "true")
            .build()
    }
    AsyncImage(
        model = request,
        contentDescription = contentDescription,
        modifier = modifier.then(constraints),
        contentScale = ContentScale.FillBounds,
        onSuccess = { onLoaded(it.result.image) }
    )
}

private fun firstNonBlank(vararg candidates: String?): String? {
    return candidates.firstOrNull { !it.isNullOrBlank() }?.trim()
}
