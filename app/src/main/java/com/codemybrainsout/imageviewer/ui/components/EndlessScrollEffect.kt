package com.codemybrainsout.imageviewer.ui.components

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow

import kotlinx.coroutines.flow.distinctUntilChanged

private const val LOAD_MORE_THRESHOLD = 3

@Composable
fun EndlessScrollEffect(
    state: LazyListState,
    isFetchingMore: Boolean,
    itemCount: Int,
    threshold: Int = LOAD_MORE_THRESHOLD,
    loadMore: () -> Unit
) {
    LaunchedEffect(state, isFetchingMore, itemCount, threshold) {
        snapshotFlow { state.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1 }
            .distinctUntilChanged()
            .collect { lastVisibleIndex ->
                if (!isFetchingMore && itemCount > 0 && lastVisibleIndex >= itemCount - threshold) {
                    loadMore()
                }
            }
    }
}

@Composable
fun EndlessScrollEffect(
    state: LazyStaggeredGridState,
    isFetchingMore: Boolean,
    itemCount: Int,
    threshold: Int = LOAD_MORE_THRESHOLD,
    loadMore: () -> Unit
) {
    LaunchedEffect(state, isFetchingMore, itemCount, threshold) {
        snapshotFlow { state.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1 }
            .distinctUntilChanged()
            .collect { lastVisibleIndex ->
                if (!isFetchingMore && itemCount > 0 && lastVisibleIndex >= itemCount - threshold) {
                    loadMore()
                }
            }
    }
}