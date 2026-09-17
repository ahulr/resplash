package com.codemybrainsout.imageviewer.viewmodel

import androidx.lifecycle.SavedStateHandle

import com.codemybrainsout.imageviewer.api.CollectionService
import com.codemybrainsout.imageviewer.model.Collection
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

sealed interface SingleCollectionEvent {
    data class OpenPhoto(val photo: Photo) : SingleCollectionEvent
    data class OpenUser(val user: User) : SingleCollectionEvent
}

@HiltViewModel
class SingleCollectionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val collectionService: CollectionService
) : BaseViewModel() {

    val collection: Collection? = savedStateHandle[EXTRA_COLLECTION]
    private val collectionId: String? = collection?.id ?: savedStateHandle.get<String>("collectionId")

    private val _photos = MutableStateFlow<List<Photo>>(emptyList())
    val photos: StateFlow<List<Photo>> = _photos.asStateFlow()

    private val _events = MutableSharedFlow<SingleCollectionEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<SingleCollectionEvent> = _events.asSharedFlow()

    private var page = 1

    init {
        collectionId?.let { loadPhotos() }
    }

    fun loadPhotos(limit: Int = LIMIT) {
        val id = collectionId ?: return
        page = 1
        launchSafely(loading = true) {
            _photos.value = collectionService.getSingleCollection(id, page, limit)
        }
    }

    fun loadMorePhotos(limit: Int = LIMIT) {
        val id = collectionId ?: return
        launchSafely(loading = true) {
            val nextPage = page + 1
            val more = collectionService.getSingleCollection(id, nextPage, limit)
            page = nextPage
            _photos.value = _photos.value + more
        }
    }

    fun openPhoto(photo: Photo) {
        _events.tryEmit(SingleCollectionEvent.OpenPhoto(photo))
    }

    fun openUser(user: User) {
        _events.tryEmit(SingleCollectionEvent.OpenUser(user))
    }

    companion object {
        const val EXTRA_COLLECTION = "extra_collection"
        private const val LIMIT = 20
    }
}