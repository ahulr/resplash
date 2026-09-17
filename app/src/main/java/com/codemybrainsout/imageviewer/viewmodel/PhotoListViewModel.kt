package com.codemybrainsout.imageviewer.viewmodel

import com.codemybrainsout.imageviewer.api.PhotoService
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

sealed interface PhotoListEvent {
    data class OpenPhoto(val photo: Photo) : PhotoListEvent
    data class OpenUser(val user: User) : PhotoListEvent
}

@HiltViewModel
class PhotoListViewModel @Inject constructor(
    private val photoService: PhotoService
) : BaseViewModel() {

    private val _photos = MutableStateFlow<List<Photo>>(emptyList())
    val photos: StateFlow<List<Photo>> = _photos.asStateFlow()

    private val _isFetchingMore = MutableStateFlow(false)
    val isFetchingMore: StateFlow<Boolean> = _isFetchingMore.asStateFlow()

    private val _events = MutableSharedFlow<PhotoListEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<PhotoListEvent> = _events.asSharedFlow()

    private var page = 1

    init {
        loadPhotos()
    }

    fun loadPhotos(limit: Int = LIMIT, orderBy: String = ORDER_BY) {
        page = 1
        launchSafely(loading = true) {
            _photos.value = photoService.getPhotos(page, limit, orderBy)
        }
    }

    fun loadMorePhotos(limit: Int = LIMIT, orderBy: String = ORDER_BY) {
        if (_isFetchingMore.value) return
        launchSafely {
            try {
                _isFetchingMore.value = true
                val nextPage = page + 1
                val more = photoService.getPhotos(nextPage, limit, orderBy)
                page = nextPage
                _photos.value = _photos.value + more
            } finally {
                _isFetchingMore.value = false
            }
        }
    }

    fun openPhoto(photo: Photo) {
        _events.tryEmit(PhotoListEvent.OpenPhoto(photo))
    }

    fun openUser(user: User) {
        _events.tryEmit(PhotoListEvent.OpenUser(user))
    }

    companion object {
        private const val LIMIT = 20
        const val ORDER_BY = "latest"
    }
}