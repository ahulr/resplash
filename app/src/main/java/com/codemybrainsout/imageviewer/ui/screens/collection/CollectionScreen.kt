package com.codemybrainsout.imageviewer.ui.screens.collection

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle

import com.codemybrainsout.imageviewer.R
import com.codemybrainsout.imageviewer.model.Collection
import com.codemybrainsout.imageviewer.model.CoverPhoto
import com.codemybrainsout.imageviewer.model.ProfileImage
import com.codemybrainsout.imageviewer.model.Urls
import com.codemybrainsout.imageviewer.model.User
import com.codemybrainsout.imageviewer.ui.components.CollectionListItem
import com.codemybrainsout.imageviewer.ui.components.ResplashSnackbarHost
import com.codemybrainsout.imageviewer.ui.components.showError
import com.codemybrainsout.imageviewer.ui.theme.ColorPrimary
import com.codemybrainsout.imageviewer.ui.theme.ColorWhite
import com.codemybrainsout.imageviewer.ui.theme.ResplashTheme
import com.codemybrainsout.imageviewer.ui.theme.WindowBackground
import com.codemybrainsout.imageviewer.viewmodel.CollectionListViewModel

import kotlinx.coroutines.flow.distinctUntilChanged

@Composable
fun CollectionScreen(
    onBackClick: () -> Unit,
    onCollectionClick: (Collection) -> Unit,
    onUserClick: (User) -> Unit,
    viewModel: CollectionListViewModel = hiltViewModel()
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val collections by viewModel.collections.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val isFetchingMore by viewModel.isFetchingMore.collectAsStateWithLifecycle()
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
                isFetchingMore,
                collections.size,
                listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            )
        }
            .distinctUntilChanged()
            .collect { (fetchingMore, count, last) ->
                if (!fetchingMore && count > 0 && last >= count - 3) {
                    viewModel.loadMoreCollections()
                }
            }
    }

    CollectionContent(
        collections = collections,
        isRefreshing = loading,
        listState = listState,
        snackbarHostState = snackbarHostState,
        onBackClick = onBackClick,
        onRefresh = { viewModel.loadCollections() },
        onCollectionClick = onCollectionClick,
        onUserClick = onUserClick
    )
}

@Composable
private fun CollectionContent(
    collections: List<Collection>,
    isRefreshing: Boolean,
    listState: LazyListState,
    snackbarHostState: SnackbarHostState,
    onBackClick: () -> Unit,
    onRefresh: () -> Unit,
    onCollectionClick: (Collection) -> Unit,
    onUserClick: (User) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(WindowBackground)) {
        CollectionToolbar(
            title = stringResource(R.string.title_collection),
            onBackClick = onBackClick
        )
        Box(modifier = Modifier.fillMaxSize()) {
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize()
            ) {
                LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
                    items(collections) { collection ->
                        CollectionListItem(
                            collection = collection,
                            onCollectionClick = onCollectionClick,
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
private fun CollectionToolbar(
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

private val previewCollections = List(3) { index ->
    Collection(
        id = "preview-collection-$index",
        title = listOf("Nature", "Urban Exploration", "Fantasy and Magic")[index],
        description = listOf(
            "Wonders of the natural world",
            "Streets, architecture and city lights",
            "Aesthetics from another realm"
        )[index],
        totalPhotos = 25 + index,
        coverPhoto = CoverPhoto(
            id = "preview-cover-$index",
            color = listOf("#22CC88", "#222222", "#9E9E9E")[index],
            urls = Urls(regular = "https://images.unsplash.com/preview-cover-$index-regular.jpg")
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
private fun CollectionScreenLoadedPreview() {
    ResplashTheme {
        CollectionContent(
            collections = previewCollections,
            isRefreshing = false,
            listState = rememberLazyListState(),
            snackbarHostState = remember { SnackbarHostState() },
            onBackClick = {},
            onRefresh = {},
            onCollectionClick = {},
            onUserClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CollectionScreenRefreshingPreview() {
    ResplashTheme {
        CollectionContent(
            collections = emptyList(),
            isRefreshing = true,
            listState = rememberLazyListState(),
            snackbarHostState = remember { SnackbarHostState() },
            onBackClick = {},
            onRefresh = {},
            onCollectionClick = {},
            onUserClick = {}
        )
    }
}