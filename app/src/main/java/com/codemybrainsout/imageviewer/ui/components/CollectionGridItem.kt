package com.codemybrainsout.imageviewer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.runtime.Composable
import androidx.core.graphics.toColorInt
import coil3.compose.AsyncImage
import com.codemybrainsout.imageviewer.model.Collection

@Composable
fun CollectionGridItem(
    collection: Collection,
    onClick: (Collection) -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = collection.coverPhoto?.color?.let { Color(it.toColorInt()) }
        ?: Color(0xFF888888)
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .background(backgroundColor)
            .clickable { onClick(collection) }
    ) {
        AsyncImage(
            model = collection.coverPhoto?.urls?.small,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}