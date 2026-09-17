package com.codemybrainsout.imageviewer.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.codemybrainsout.imageviewer.R
import com.codemybrainsout.imageviewer.model.BaseModel
import com.codemybrainsout.imageviewer.model.Collection
import com.codemybrainsout.imageviewer.model.CoverPhoto
import com.codemybrainsout.imageviewer.model.Footer
import com.codemybrainsout.imageviewer.model.Photo
import com.codemybrainsout.imageviewer.model.Urls
import com.codemybrainsout.imageviewer.ui.components.CollectionGridItem
import com.codemybrainsout.imageviewer.ui.components.ErrorSnackbarEffect
import com.codemybrainsout.imageviewer.ui.components.PhotoGridItem
import com.codemybrainsout.imageviewer.ui.components.ResplashSnackbarHost
import com.codemybrainsout.imageviewer.ui.theme.CardBackground
import com.codemybrainsout.imageviewer.ui.theme.ColorWhite
import com.codemybrainsout.imageviewer.ui.theme.ResplashTheme
import com.codemybrainsout.imageviewer.ui.theme.TextColorLight
import com.codemybrainsout.imageviewer.ui.theme.WindowBackground
import com.codemybrainsout.imageviewer.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    onPhotoClick: (Photo) -> Unit,
    onCollectionClick: (Collection) -> Unit,
    onViewAllPhotos: () -> Unit,
    onViewAllCollections: () -> Unit,
    onSearchClick: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val items by viewModel.items.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()

    ErrorSnackbarEffect(error = viewModel.error, snackbarHostState = snackbarHostState)

    HomeContent(
        items = items,
        loading = loading,
        snackbarHostState = snackbarHostState,
        onPhotoClick = onPhotoClick,
        onCollectionClick = onCollectionClick,
        onViewAllPhotos = onViewAllPhotos,
        onViewAllCollections = onViewAllCollections,
        onSearchClick = onSearchClick
    )
}

@Composable
private fun HomeContent(
    items: List<BaseModel>,
    loading: Boolean,
    snackbarHostState: SnackbarHostState,
    onPhotoClick: (Photo) -> Unit,
    onCollectionClick: (Collection) -> Unit,
    onViewAllPhotos: () -> Unit,
    onViewAllCollections: () -> Unit,
    onSearchClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(WindowBackground)) {
        LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Fixed(2),
            state = rememberLazyStaggeredGridState(),
            contentPadding = PaddingValues(2.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(
                items = items,
                span = { item ->
                    if (item is Footer) StaggeredGridItemSpan.FullLine
                    else StaggeredGridItemSpan.SingleLane
                }
            ) { item ->
                when (item) {
                    is Photo -> PhotoGridItem(
                        photo = item,
                        onClick = onPhotoClick,
                        modifier = Modifier.padding(2.dp)
                    )

                    is Collection -> CollectionGridItem(
                        collection = item,
                        onClick = onCollectionClick,
                        modifier = Modifier.padding(2.dp)
                    )

                    is Footer -> HomeFooter(
                        footer = item,
                        onClick = if (item.type == Footer.Type.Collection) {
                            onViewAllCollections
                        } else {
                            onViewAllPhotos
                        },
                        modifier = Modifier.padding(2.dp)
                    )
                }
            }
        }
        SearchCard(
            onClick = onSearchClick,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(20.dp)
        )
        if (loading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = ColorWhite)
            }
        }
        ResplashSnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun SearchCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(4.dp),
        colors = CardDefaults.cardColors(containerColor = ColorWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .clickable(onClick = onClick)
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_search),
                contentDescription = null,
                tint = TextColorLight,
                modifier = Modifier.size(30.dp)
            )
            Text(
                text = stringResource(R.string.search),
                color = TextColorLight,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 8.dp, end = 8.dp)
            )
        }
    }
}

@Composable
private fun HomeFooter(
    footer: Footer,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(CardBackground)
            .clickable(onClick = onClick)
            .padding(15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (footer.type == Footer.Type.Collection) {
                stringResource(R.string.browse_all_collections)
            } else {
                stringResource(R.string.browse_all_photos)
            },
            color = ColorWhite,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Icon(
            painter = painterResource(R.drawable.ic_arrow),
            contentDescription = null,
            tint = ColorWhite,
            modifier = Modifier.size(25.dp)
        )
    }
}

private val previewPhotos = List(2) { index ->
    Photo(
        id = "preview-photo-$index",
        color = listOf("#22CC88", "#222222")[index],
        urls = Urls(small = "https://images.unsplash.com/preview-photo-$index-small.jpg")
    )
}

private val previewCollections = List(2) { index ->
    Collection(
        id = "preview-collection-$index",
        title = "Nature",
        coverPhoto = CoverPhoto(
            id = "preview-cover-$index",
            color = listOf("#1E1E1E", "#9E9E9E")[index],
            urls = Urls(small = "https://images.unsplash.com/preview-cover-$index-small.jpg")
        )
    )
}

private val previewItems: List<BaseModel> = buildList {
    addAll(previewPhotos)
    add(Footer(Footer.Type.Photo))
    addAll(previewCollections)
    add(Footer(Footer.Type.Collection))
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenLoadedPreview() {
    ResplashTheme {
        HomeContent(
            items = previewItems,
            loading = false,
            snackbarHostState = remember { SnackbarHostState() },
            onPhotoClick = {},
            onCollectionClick = {},
            onViewAllPhotos = {},
            onViewAllCollections = {},
            onSearchClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenLoadingPreview() {
    ResplashTheme {
        HomeContent(
            items = emptyList(),
            loading = true,
            snackbarHostState = remember { SnackbarHostState() },
            onPhotoClick = {},
            onCollectionClick = {},
            onViewAllPhotos = {},
            onViewAllCollections = {},
            onSearchClick = {}
        )
    }
}