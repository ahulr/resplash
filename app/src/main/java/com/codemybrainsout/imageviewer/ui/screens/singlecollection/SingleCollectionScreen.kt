package com.codemybrainsout.imageviewer.ui.screens.singlecollection

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.codemybrainsout.imageviewer.model.Photo
import com.codemybrainsout.imageviewer.model.ProfileImage
import com.codemybrainsout.imageviewer.model.Urls
import com.codemybrainsout.imageviewer.model.User
import com.codemybrainsout.imageviewer.ui.components.EndlessScrollEffect
import com.codemybrainsout.imageviewer.ui.components.ErrorSnackbarEffect
import com.codemybrainsout.imageviewer.ui.components.PhotoListItem
import com.codemybrainsout.imageviewer.ui.components.ResplashSnackbarHost
import com.codemybrainsout.imageviewer.ui.components.ResplashToolbar
import com.codemybrainsout.imageviewer.ui.theme.ResplashTheme
import com.codemybrainsout.imageviewer.ui.theme.WindowBackground
import com.codemybrainsout.imageviewer.viewmodel.SingleCollectionViewModel

@Composable
fun SingleCollectionScreen(
    title: String,
    onBackClick: () -> Unit,
    onPhotoClick: (Photo) -> Unit,
    onUserClick: (User) -> Unit,
    viewModel: SingleCollectionViewModel = hiltViewModel()
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val photos by viewModel.photos.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    ErrorSnackbarEffect(error = viewModel.error, snackbarHostState = snackbarHostState)

    EndlessScrollEffect(
        state = listState,
        isFetchingMore = loading,
        itemCount = photos.size
    ) {
        viewModel.loadMorePhotos()
    }

    SingleCollectionContent(
        title = title,
        photos = photos,
        isRefreshing = loading,
        listState = listState,
        snackbarHostState = snackbarHostState,
        onBackClick = onBackClick,
        onRefresh = { viewModel.loadPhotos() },
        onPhotoClick = onPhotoClick,
        onUserClick = onUserClick
    )
}

@Composable
private fun SingleCollectionContent(
    title: String,
    photos: List<Photo>,
    isRefreshing: Boolean,
    listState: LazyListState,
    snackbarHostState: SnackbarHostState,
    onBackClick: () -> Unit,
    onRefresh: () -> Unit,
    onPhotoClick: (Photo) -> Unit,
    onUserClick: (User) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(WindowBackground)) {
        ResplashToolbar(title = title, onBackClick = onBackClick)
        Box(modifier = Modifier.fillMaxSize()) {
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize()
            ) {
                LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
                    items(photos) { photo ->
                        PhotoListItem(
                            photo = photo,
                            onPhotoClick = onPhotoClick,
                            onUserClick = onUserClick,
                            modifier = Modifier.padding(start = 5.dp, top = 5.dp, end = 5.dp)
                        )
                    }
                }
            }
            ResplashSnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

private val previewPhotos = List(4) { index ->
    Photo(
        id = "preview-photo-$index",
        color = listOf("#22CC88", "#222222", "#1E1E1E", "#9E9E9E")[index],
        likes = 100 + index,
        urls = Urls(
            regular = "https://images.unsplash.com/preview-photo-$index-regular.jpg",
            small = "https://images.unsplash.com/preview-photo-$index-small.jpg"
        ),
        user = User(
            id = "preview-user-$index",
            username = "codemybrainsout",
            name = "Rahul Juneja",
            profileImage = ProfileImage(medium = "https://images.unsplash.com/preview-profile.jpg")
        )
    )
}

@Preview(showBackground = true)
@Composable
private fun SingleCollectionScreenLoadedPreview() {
    ResplashTheme {
        SingleCollectionContent(
            title = "Nature",
            photos = previewPhotos,
            isRefreshing = false,
            listState = rememberLazyListState(),
            snackbarHostState = remember { SnackbarHostState() },
            onBackClick = {},
            onRefresh = {},
            onPhotoClick = {},
            onUserClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SingleCollectionScreenRefreshingPreview() {
    ResplashTheme {
        SingleCollectionContent(
            title = "Nature",
            photos = emptyList(),
            isRefreshing = true,
            listState = rememberLazyListState(),
            snackbarHostState = remember { SnackbarHostState() },
            onBackClick = {},
            onRefresh = {},
            onPhotoClick = {},
            onUserClick = {}
        )
    }
}