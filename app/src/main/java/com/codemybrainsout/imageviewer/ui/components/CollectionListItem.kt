package com.codemybrainsout.imageviewer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import coil3.compose.AsyncImage
import com.codemybrainsout.imageviewer.model.Collection
import com.codemybrainsout.imageviewer.model.User
import com.codemybrainsout.imageviewer.ui.theme.CardBackground
import com.codemybrainsout.imageviewer.ui.theme.ColorWhite

@Composable
fun CollectionListItem(
    collection: Collection,
    onCollectionClick: (Collection) -> Unit,
    onUserClick: (User) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(1.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { collection.user?.let(onUserClick) }
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(35.dp)
                        .clip(CircleShape)
                ) {
                    val avatarUrl = collection.user?.profileImage?.medium.orEmpty()
                    if (avatarUrl.isNotEmpty()) {
                        AsyncImage(
                            model = avatarUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f).padding(start = 10.dp)) {
                    Text(
                        text = collection.user?.name.orEmpty(),
                        color = ColorWhite,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = collection.user?.username?.let { "@$it" }.orEmpty(),
                        color = ColorWhite,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            val backgroundColor = collection.coverPhoto?.color?.let { Color(it.toColorInt()) }
                ?: Color(0xFF9E9E9E)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 200.dp)
                    .background(backgroundColor)
                    .clickable { onCollectionClick(collection) }
            ) {
                val imageUrl = collection.coverPhoto?.urls?.regular.orEmpty()
                if (imageUrl.isNotEmpty()) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = null,
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                Text(
                    text = collection.title.orEmpty(),
                    color = ColorWhite,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = collection.description.orEmpty(),
                    color = ColorWhite,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 5.dp)
                )
            }
        }
    }
}