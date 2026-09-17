package com.codemybrainsout.imageviewer.ui.screens.user

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import coil3.compose.AsyncImage

import com.codemybrainsout.imageviewer.model.Photo
import com.codemybrainsout.imageviewer.model.ProfileImage
import com.codemybrainsout.imageviewer.model.Urls
import com.codemybrainsout.imageviewer.model.User
import com.codemybrainsout.imageviewer.ui.components.EndlessScrollEffect
import com.codemybrainsout.imageviewer.ui.components.ErrorSnackbarEffect
import com.codemybrainsout.imageviewer.ui.components.PhotoGridItem
import com.codemybrainsout.imageviewer.ui.components.ResplashSnackbarHost
import com.codemybrainsout.imageviewer.ui.components.ResplashToolbar
import com.codemybrainsout.imageviewer.ui.theme.BlackTint
import com.codemybrainsout.imageviewer.ui.theme.ColorPrimary
import com.codemybrainsout.imageviewer.ui.theme.ColorWhite
import com.codemybrainsout.imageviewer.ui.theme.ResplashTheme
import com.codemybrainsout.imageviewer.ui.theme.WindowBackground
import com.codemybrainsout.imageviewer.viewmodel.UserViewModel

@Composable
fun UserScreen(
    onBackClick: () -> Unit,
    onPhotoClick: (Photo) -> Unit,
    viewModel: UserViewModel = hiltViewModel()
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val user by viewModel.user.collectAsStateWithLifecycle()
    val photos by viewModel.photos.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val isFetchingMore by viewModel.isFetchingMore.collectAsStateWithLifecycle()
    val gridState = rememberLazyStaggeredGridState()

    ErrorSnackbarEffect(error = viewModel.error, snackbarHostState = snackbarHostState)

    EndlessScrollEffect(
        state = gridState,
        isFetchingMore = isFetchingMore,
        itemCount = photos.size
    ) {
        viewModel.loadMorePhotos()
    }

    UserContent(
        user = user,
        photos = photos,
        loading = loading,
        gridState = gridState,
        snackbarHostState = snackbarHostState,
        onBackClick = onBackClick,
        onPhotoClick = onPhotoClick
    )
}

@Composable
private fun UserContent(
    user: User?,
    photos: List<Photo>,
    loading: Boolean,
    gridState: LazyStaggeredGridState,
    snackbarHostState: SnackbarHostState,
    onBackClick: () -> Unit,
    onPhotoClick: (Photo) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(WindowBackground)) {
        LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Fixed(2),
            state = gridState,
            modifier = Modifier.fillMaxSize()
        ) {
            item(span = StaggeredGridItemSpan.FullLine) {
                UserProfileHeader(user = user)
            }
            items(photos) { photo ->
                PhotoGridItem(
                    photo = photo,
                    onClick = onPhotoClick,
                    modifier = Modifier.padding(2.dp)
                )
            }
        }
        val density = LocalDensity.current
        val toolbarHeightPx = with(density) { 56.dp.toPx() }
        var headerHeightPx by remember { mutableIntStateOf(0) }
        val collapsed by remember(headerHeightPx) {
            derivedStateOf {
                gridState.firstVisibleItemIndex > 0 ||
                    gridState.firstVisibleItemScrollOffset > (headerHeightPx - toolbarHeightPx).coerceAtLeast(0f)
            }
        }
        UserTopBar(
            collapsed = collapsed,
            title = user?.name.orEmpty(),
            onBackClick = onBackClick,
            modifier = Modifier.align(Alignment.TopCenter)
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
private fun UserProfileHeader(user: User?) {
    val reveal = remember { Animatable(0f) }
    val profileImage = user?.profileImage?.large
    LaunchedEffect(profileImage) {
        if (!profileImage.isNullOrEmpty()) {
            reveal.animateTo(1f, animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing))
        }
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 250.dp)
    ) {
        if (!profileImage.isNullOrEmpty()) {
            AsyncImage(
                model = profileImage,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .blur(15.dp)
                    .drawWithContent {
                        if (reveal.value < 1f) {
                            val center = Offset(size.width / 2f, 0f)
                            val path = Path()
                            path.addOval(Rect(center, size.width * reveal.value))
                            clipPath(path) {
                                this@drawWithContent.drawContent()
                            }
                        } else {
                            drawContent()
                        }
                    }
            )
        }
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(BlackTint)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 30.dp, bottom = 15.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
            ) {
                val avatarUrl = user?.profileImage?.large
                if (!avatarUrl.isNullOrEmpty()) {
                    AsyncImage(
                        model = avatarUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            Text(
                text = user?.name.orEmpty(),
                color = ColorWhite,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                modifier = Modifier.padding(top = 10.dp)
            )
            Row(
                modifier = Modifier.padding(top = 5.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${user?.followersCount ?: 0} Followers",
                    color = ColorWhite,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "|",
                    color = ColorWhite,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 5.dp)
                )
                Text(
                    text = "${user?.followingCount ?: 0} Following",
                    color = ColorWhite,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Text(
                text = user?.bio.orEmpty(),
                color = ColorWhite,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 3,
                modifier = Modifier.padding(top = 10.dp, start = 15.dp, end = 15.dp)
            )
        }
    }
}

@Composable
private fun UserTopBar(
    collapsed: Boolean,
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrimColor by animateColorAsState(
        targetValue = if (collapsed) ColorPrimary else Color.Transparent,
        label = "userToolbarScrim"
    )
    val titleAlpha by animateFloatAsState(
        targetValue = if (collapsed) 1f else 0f,
        label = "userToolbarTitle"
    )
    ResplashToolbar(
        title = title,
        onBackClick = onBackClick,
        modifier = modifier,
        containerColor = scrimColor,
        titleAlpha = titleAlpha
    )
}

private val previewUser = User(
    id = "preview-user-id",
    username = "codemybrainsout",
    name = "Rahul Juneja",
    bio = "Android developer, photographer and traveler. Sharing stories through pictures from around the world.",
    followersCount = 1240,
    followingCount = 356,
    profileImage = ProfileImage(
        medium = "https://images.unsplash.com/preview-profile-medium.jpg",
        large = "https://images.unsplash.com/preview-profile-large.jpg"
    )
)

private val previewPhotos = List(6) { index ->
    Photo(
        id = "preview-photo-$index",
        color = listOf("#22CC88", "#222222", "#1E1E1E", "#9E9E9E", "#A0A0A0", "#7A7A7A")[index],
        urls = Urls(small = "https://images.unsplash.com/preview-photo-$index-small.jpg")
    )
}

@Preview(showBackground = true)
@Composable
private fun UserScreenLoadedPreview() {
    ResplashTheme {
        UserContent(
            user = previewUser,
            photos = previewPhotos,
            loading = false,
            gridState = rememberLazyStaggeredGridState(),
            snackbarHostState = remember { SnackbarHostState() },
            onBackClick = {},
            onPhotoClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun UserScreenLoadingPreview() {
    ResplashTheme {
        UserContent(
            user = null,
            photos = emptyList(),
            loading = true,
            gridState = rememberLazyStaggeredGridState(),
            snackbarHostState = remember { SnackbarHostState() },
            onBackClick = {},
            onPhotoClick = {}
        )
    }
}