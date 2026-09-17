package com.codemybrainsout.imageviewer.ui.screens.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle

import com.codemybrainsout.imageviewer.R
import com.codemybrainsout.imageviewer.model.Photo
import com.codemybrainsout.imageviewer.model.Urls
import com.codemybrainsout.imageviewer.ui.components.PhotoGridItem
import com.codemybrainsout.imageviewer.ui.components.ResplashSnackbarHost
import com.codemybrainsout.imageviewer.ui.components.showError
import com.codemybrainsout.imageviewer.ui.theme.ColorWhite
import com.codemybrainsout.imageviewer.ui.theme.IconTint
import com.codemybrainsout.imageviewer.ui.theme.ResplashTheme
import com.codemybrainsout.imageviewer.ui.theme.TextColorDark
import com.codemybrainsout.imageviewer.ui.theme.WindowBackground
import com.codemybrainsout.imageviewer.utility.PrefHelper
import com.codemybrainsout.imageviewer.viewmodel.SearchViewModel

import kotlinx.coroutines.flow.distinctUntilChanged

private const val SEARCH_KEY = "search"
private const val MAX_SUGGESTIONS = 5

@Composable
fun SearchScreen(
    onBackClick: () -> Unit,
    onPhotoClick: (Photo) -> Unit,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val photos by viewModel.photos.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val isFetchingMore by viewModel.isFetchingMore.collectAsStateWithLifecycle()
    val gridState = rememberLazyStaggeredGridState()

    val context = LocalContext.current
    val keyboard = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
    var query by rememberSaveable { mutableStateOf("") }
    var suggestions by remember { mutableStateOf(PrefHelper.loadList(context, SEARCH_KEY).toList()) }

    // The legacy bar opened itself on the recent searches as soon as the
    // screen appeared (performClick in onCreate); focus does the same here.
    LaunchedEffect(focusRequester) {
        focusRequester.requestFocus()
        keyboard?.show()
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.error.collect { snackbarHostState.showError(it) }
        }
    }

    LaunchedEffect(gridState) {
        snapshotFlow {
            Triple(
                isFetchingMore,
                photos.size,
                gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            )
        }
            .distinctUntilChanged()
            .collect { (fetchingMore, count, last) ->
                if (!fetchingMore && count > 0 && last >= count - 3) {
                    viewModel.searchMorePhotos()
                }
            }
    }

    fun search(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        query = trimmed
        viewModel.searchPhotos(trimmed)
        suggestions = buildList {
            add(trimmed)
            addAll(suggestions.filterNot { it.equals(trimmed, ignoreCase = true) })
        }.take(MAX_SUGGESTIONS)
        PrefHelper.storeList(context, SEARCH_KEY, suggestions)
        keyboard?.hide()
    }

    SearchContent(
        query = query,
        suggestions = suggestions,
        photos = photos,
        isRefreshing = loading,
        gridState = gridState,
        snackbarHostState = snackbarHostState,
        focusRequester = focusRequester,
        onBackClick = onBackClick,
        onQueryChange = { query = it },
        onSearchClick = { search(query) },
        onSuggestionClick = { search(it) },
        onClearClick = {
            query = ""
            keyboard?.show()
        },
        onRefresh = { viewModel.refresh() },
        onPhotoClick = onPhotoClick
    )
}

@Composable
private fun SearchContent(
    query: String,
    suggestions: List<String>,
    photos: List<Photo>,
    isRefreshing: Boolean,
    gridState: LazyStaggeredGridState,
    snackbarHostState: SnackbarHostState,
    focusRequester: FocusRequester,
    onBackClick: () -> Unit,
    onQueryChange: (String) -> Unit,
    onSearchClick: () -> Unit,
    onSuggestionClick: (String) -> Unit,
    onClearClick: () -> Unit,
    onRefresh: () -> Unit,
    onPhotoClick: (Photo) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(WindowBackground)) {
        Column(modifier = Modifier.fillMaxSize()) {
            SearchBar(
                query = query,
                focusRequester = focusRequester,
                onBackClick = onBackClick,
                onQueryChange = onQueryChange,
                onSearchClick = onSearchClick,
                onClearClick = onClearClick
            )
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize()
            ) {
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Fixed(2),
                    state = gridState,
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(photos) { photo ->
                        PhotoGridItem(
                            photo = photo,
                            onClick = onPhotoClick,
                            modifier = Modifier.padding(2.dp)
                        )
                    }
                }
            }
        }
        if (query.isEmpty() && suggestions.isNotEmpty()) {
            RecentSearchesPanel(
                suggestions = suggestions,
                onSuggestionClick = onSuggestionClick,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 66.dp, start = 16.dp, end = 16.dp)
            )
        }
        ResplashSnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun SearchBar(
    query: String,
    focusRequester: FocusRequester,
    onBackClick: () -> Unit,
    onQueryChange: (String) -> Unit,
    onSearchClick: () -> Unit,
    onClearClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, top = 10.dp, end = 16.dp, bottom = 10.dp)
            .height(56.dp)
            .background(ColorWhite, RoundedCornerShape(4.dp)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBackClick, modifier = Modifier.size(48.dp)) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = null,
                tint = TextColorDark
            )
        }
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester),
            textStyle = MaterialTheme.typography.titleLarge.copy(color = TextColorDark),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearchClick() }),
            cursorBrush = SolidColor(TextColorDark),
            decorationBox = { innerTextField ->
                Box {
                    if (query.isEmpty()) {
                        Text(
                            text = stringResource(R.string.search),
                            color = IconTint,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    innerTextField()
                }
            }
        )
        if (query.isNotEmpty()) {
            IconButton(onClick = onClearClick) {
                Icon(
                    painter = painterResource(R.drawable.ic_close),
                    contentDescription = null,
                    tint = IconTint
                )
            }
        }
    }
}

@Composable
private fun RecentSearchesPanel(
    suggestions: List<String>,
    onSuggestionClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .shadow(elevation = 4.dp, shape = RoundedCornerShape(4.dp))
            .background(ColorWhite, RoundedCornerShape(4.dp))
    ) {
        suggestions.forEachIndexed { index, suggestion ->
            if (index > 0) {
                HorizontalDivider(color = IconTint.copy(alpha = 0.2f))
            }
            Text(
                text = suggestion,
                color = TextColorDark,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSuggestionClick(suggestion) }
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            )
        }
    }
}

private val previewPhotos = List(4) { index ->
    Photo(
        id = "preview-photo-$index",
        color = listOf("#22CC88", "#222222", "#1E1E1E", "#9E9E9E")[index],
        urls = Urls(small = "https://images.unsplash.com/preview-photo-$index-small.jpg")
    )
}

private val previewSuggestions = listOf("stars", "mountains", "ocean", "forest", "city")

@Preview(showBackground = true)
@Composable
private fun SearchScreenEmptyPreview() {
    ResplashTheme {
        SearchContent(
            query = "",
            suggestions = previewSuggestions,
            photos = emptyList(),
            isRefreshing = false,
            gridState = rememberLazyStaggeredGridState(),
            snackbarHostState = remember { SnackbarHostState() },
            focusRequester = remember { FocusRequester() },
            onBackClick = {},
            onQueryChange = {},
            onSearchClick = {},
            onSuggestionClick = {},
            onClearClick = {},
            onRefresh = {},
            onPhotoClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchScreenLoadedPreview() {
    ResplashTheme {
        SearchContent(
            query = "stars",
            suggestions = emptyList(),
            photos = previewPhotos,
            isRefreshing = false,
            gridState = rememberLazyStaggeredGridState(),
            snackbarHostState = remember { SnackbarHostState() },
            focusRequester = remember { FocusRequester() },
            onBackClick = {},
            onQueryChange = {},
            onSearchClick = {},
            onSuggestionClick = {},
            onClearClick = {},
            onRefresh = {},
            onPhotoClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchScreenRefreshingPreview() {
    ResplashTheme {
        SearchContent(
            query = "stars",
            suggestions = emptyList(),
            photos = emptyList(),
            isRefreshing = true,
            gridState = rememberLazyStaggeredGridState(),
            snackbarHostState = remember { SnackbarHostState() },
            focusRequester = remember { FocusRequester() },
            onBackClick = {},
            onQueryChange = {},
            onSearchClick = {},
            onSuggestionClick = {},
            onClearClick = {},
            onRefresh = {},
            onPhotoClick = {}
        )
    }
}