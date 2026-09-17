package com.codemybrainsout.imageviewer.ui.screens.singlecollection

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle

import com.codemybrainsout.imageviewer.R
import com.codemybrainsout.imageviewer.model.Photo
import com.codemybrainsout.imageviewer.model.ProfileImage
import com.codemybrainsout.imageviewer.model.Urls
import com.codemybrainsout.imageviewer.model.User
import com.codemybrainsout.imageviewer.ui.components.PhotoListItem
import com.codemybrainsout.imageviewer.ui.components.ResplashSnackbarHost
import com.codemybrainsout.imageviewer.ui.components.showError
import com.codemybrainsout.imageviewer.ui.theme.ColorPrimary
import com.codemybrainsout.imageviewer.ui.theme.ColorWhite
import com.codemybrainsout.imageviewer.ui.theme.ResplashTheme
import com.codemybrainsout.imageviewer.ui.theme.WindowBackground
import com.codemybrainsout.imageviewer.viewmodel.SingleCollectionViewModel

import kotlinx.coroutines.flow.distinctUntilChanged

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

    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.error.collect { snackbarHostState.showError(it) }
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow {
            Triple(
                loading,
                photos.size,
                listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            )
        }
            .distinctUntilChanged()
            .collect { (isLoading, count, last) ->
                if (!isLoading && count > 0 && last >= count - 3) {
                    viewModel.loadMorePhotos()
                }
            }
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
        SingleCollectionToolbar(title = title, onBackClick = onBackClick)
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

@Composable
private fun SingleCollectionToolbar(
    title: String,
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(ColorPrimary),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBackClick) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = null,
                tint = ColorWhite
            )
        }
        Text(
            text = title,
            color = ColorWhite,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1
        )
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