package com.codemybrainsout.imageviewer.viewmodel

import com.codemybrainsout.imageviewer.api.CollectionService
import com.codemybrainsout.imageviewer.model.Collection
import com.codemybrainsout.imageviewer.model.User

import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

sealed interface CollectionListEvent {
    data class OpenCollection(val collection: Collection) : CollectionListEvent
    data class OpenUser(val user: User) : CollectionListEvent
}

@HiltViewModel
class CollectionListViewModel @Inject constructor(
    private val collectionService: CollectionService
) : BaseViewModel() {

    private val _collections = MutableStateFlow<List<Collection>>(emptyList())
    val collections: StateFlow<List<Collection>> = _collections.asStateFlow()

    private val _isFetchingMore = MutableStateFlow(false)
    val isFetchingMore: StateFlow<Boolean> = _isFetchingMore.asStateFlow()

    private val _events = MutableSharedFlow<CollectionListEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<CollectionListEvent> = _events.asSharedFlow()

    private var page = 1

    init {
        loadCollections()
    }

    fun loadCollections(limit: Int = LIMIT) {
        page = 1
        launchSafely(loading = true) {
            _collections.value = collectionService.getCollections(page, limit)
        }
    }

    fun loadMoreCollections(limit: Int = LIMIT) {
        if (_isFetchingMore.value) return
        launchSafely {
            try {
                _isFetchingMore.value = true
                val nextPage = page + 1
                val more = collectionService.getCollections(nextPage, limit)
                page = nextPage
                _collections.value = _collections.value + more
            } finally {
                _isFetchingMore.value = false
            }
        }
    }

    fun openCollection(collection: Collection) {
        _events.tryEmit(CollectionListEvent.OpenCollection(collection))
    }

    fun openUser(user: User) {
        _events.tryEmit(CollectionListEvent.OpenUser(user))
    }

    companion object {
        private const val LIMIT = 20
    }
}