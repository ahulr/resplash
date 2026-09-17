package com.codemybrainsout.imageviewer.viewmodel

import androidx.lifecycle.viewModelScope

import com.codemybrainsout.imageviewer.api.CollectionService
import com.codemybrainsout.imageviewer.api.PhotoService
import com.codemybrainsout.imageviewer.model.BaseModel
import com.codemybrainsout.imageviewer.model.Collection
import com.codemybrainsout.imageviewer.model.Footer
import com.codemybrainsout.imageviewer.model.Photo

import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

sealed interface HomeEvent {
    data class OpenPhoto(val photo: Photo) : HomeEvent
    data class OpenCollection(val collection: Collection) : HomeEvent
    data object OpenAllPhotos : HomeEvent
    data object OpenAllCollections : HomeEvent
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val photoService: PhotoService,
    private val collectionService: CollectionService
) : BaseViewModel() {

    // Null means "not loaded yet" — keeps the footers out of the UI until
    // their data actually arrives.
    private val _photos = MutableStateFlow<List<Photo>?>(null)
    private val _collections = MutableStateFlow<List<Collection>?>(null)

    private val _events = MutableSharedFlow<HomeEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<HomeEvent> = _events.asSharedFlow()

    val items: StateFlow<List<BaseModel>> =
        combine(_photos, _collections) { photos, collections ->
            buildList {
                photos?.let {
                    addAll(it)
                    add(Footer(Footer.Type.Photo))
                }
                collections?.let {
                    addAll(it)
                    add(Footer(Footer.Type.Collection))
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        loadPhotos()
    }

    fun loadPhotos(limit: Int = LIMIT, orderBy: String = ORDER_BY) {
        launchSafely(loading = true) {
            _photos.value = photoService.getPhotos(PAGE, limit, orderBy)
            loadCollections(limit)
        }
    }

    fun loadCollections(limit: Int = LIMIT) {
        launchSafely {
            _collections.value = collectionService.getCollections(PAGE, limit)
        }
    }

    fun openPhoto(photo: Photo) {
        _events.tryEmit(HomeEvent.OpenPhoto(photo))
    }

    fun openCollection(collection: Collection) {
        _events.tryEmit(HomeEvent.OpenCollection(collection))
    }

    fun viewAllPhotos() {
        _events.tryEmit(HomeEvent.OpenAllPhotos)
    }

    fun viewAllCollections() {
        _events.tryEmit(HomeEvent.OpenAllCollections)
    }

    companion object {
        private const val PAGE = 1
        private const val LIMIT = 6
        const val ORDER_BY = "latest"
    }
}