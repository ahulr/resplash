package com.codemybrainsout.imageviewer.viewmodel

import com.codemybrainsout.imageviewer.api.SearchService
import com.codemybrainsout.imageviewer.model.Photo
import com.codemybrainsout.imageviewer.model.User

import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

sealed interface SearchEvent {
    data class OpenPhoto(val photo: Photo) : SearchEvent
}

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchService: SearchService
) : BaseViewModel() {

    private val _photos = MutableStateFlow<List<Photo>>(emptyList())
    val photos: StateFlow<List<Photo>> = _photos.asStateFlow()

    private val _isFetchingMore = MutableStateFlow(false)
    val isFetchingMore: StateFlow<Boolean> = _isFetchingMore.asStateFlow()

    private val _events = MutableSharedFlow<SearchEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<SearchEvent> = _events.asSharedFlow()

    private var query: String = ""
    private var page = 1

    fun searchPhotos(query: String, limit: Int = LIMIT) {
        this.query = query
        page = 1
        launchSafely(loading = true) {
            _photos.value = searchService.searchPhoto(query, page, limit).results.orEmpty()
        }
    }

    /** Re-runs the last query, e.g. after a pull-to-refresh. */
    fun refresh(limit: Int = LIMIT) {
        if (query.isNotEmpty()) {
            searchPhotos(query, limit)
        }
    }

    fun searchMorePhotos(limit: Int = LIMIT) {
        if (query.isEmpty()) return
        if (_isFetchingMore.value) return
        launchSafely {
            try {
                _isFetchingMore.value = true
                val nextPage = page + 1
                val more = searchService.searchPhoto(query, nextPage, limit).results.orEmpty()
                page = nextPage
                _photos.value = _photos.value + more
            } finally {
                _isFetchingMore.value = false
            }
        }
    }

    fun openPhoto(photo: Photo) {
        _events.tryEmit(SearchEvent.OpenPhoto(photo))
    }

    companion object {
        private const val LIMIT = 20
    }
}