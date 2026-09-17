package com.codemybrainsout.imageviewer.viewmodel

import com.codemybrainsout.imageviewer.api.PhotoService
import com.codemybrainsout.imageviewer.mvi.MviEffect
import com.codemybrainsout.imageviewer.mvi.MviIntent
import com.codemybrainsout.imageviewer.mvi.MviState
import com.codemybrainsout.imageviewer.mvi.MviViewModel
import com.codemybrainsout.imageviewer.model.Photo
import com.codemybrainsout.imageviewer.model.User

import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

sealed interface PhotoListIntent : MviIntent {
    data object LoadPhotos : PhotoListIntent
    data object LoadMorePhotos : PhotoListIntent
    data class OpenPhoto(val photo: Photo) : PhotoListIntent
    data class OpenUser(val user: User) : PhotoListIntent
}

data class PhotoListUiState(
    val photos: List<Photo> = emptyList(),
    override val loading: Boolean = false
) : MviState<PhotoListUiState> {
    override fun withLoading(loading: Boolean): PhotoListUiState = copy(loading = loading)
}

sealed interface PhotoListEffect : MviEffect {
    data class OpenPhoto(val photo: Photo) : PhotoListEffect
    data class OpenUser(val user: User) : PhotoListEffect
    data class ShowError(val message: String) : PhotoListEffect
}

@HiltViewModel
class PhotoListViewModel @Inject constructor(
    private val photoService: PhotoService
) : MviViewModel<PhotoListIntent, PhotoListUiState, PhotoListEffect>(PhotoListUiState()) {

    override fun errorEffect(message: String): PhotoListEffect = PhotoListEffect.ShowError(message)

    private var page = 1

    override suspend fun handleIntent(intent: PhotoListIntent) {
        when (intent) {
            PhotoListIntent.LoadPhotos -> loadPhotos()
            PhotoListIntent.LoadMorePhotos -> loadMorePhotos()
            is PhotoListIntent.OpenPhoto -> emitEffect(PhotoListEffect.OpenPhoto(intent.photo))
            is PhotoListIntent.OpenUser -> emitEffect(PhotoListEffect.OpenUser(intent.user))
        }
    }

    private suspend fun loadPhotos(limit: Int = LIMIT, orderBy: String = ORDER_BY) {
        page = 1
        launchSafely(loading = true) {
            val photos = photoService.getPhotos(page, limit, orderBy)
            setState { it.copy(photos = photos) }
        }
    }

    private suspend fun loadMorePhotos(limit: Int = LIMIT, orderBy: String = ORDER_BY) {
        launchSafely {
            val nextPage = page + 1
            val more = photoService.getPhotos(nextPage, limit, orderBy)
            page = nextPage
            setState { it.copy(photos = it.photos + more) }
        }
    }

    companion object {
        private const val LIMIT = 20
        const val ORDER_BY = "latest"
    }
}