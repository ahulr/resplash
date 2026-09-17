package com.codemybrainsout.imageviewer.viewmodel

import androidx.lifecycle.SavedStateHandle

import com.codemybrainsout.imageviewer.api.CollectionService
import com.codemybrainsout.imageviewer.mvi.MviEffect
import com.codemybrainsout.imageviewer.mvi.MviIntent
import com.codemybrainsout.imageviewer.mvi.MviState
import com.codemybrainsout.imageviewer.mvi.MviViewModel
import com.codemybrainsout.imageviewer.model.Collection
import com.codemybrainsout.imageviewer.model.Photo
import com.codemybrainsout.imageviewer.model.User

import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

sealed interface SingleCollectionIntent : MviIntent {
    data object LoadPhotos : SingleCollectionIntent
    data object LoadMorePhotos : SingleCollectionIntent
    data class OpenPhoto(val photo: Photo) : SingleCollectionIntent
    data class OpenUser(val user: User) : SingleCollectionIntent
}

data class SingleCollectionUiState(
    val collection: Collection? = null,
    val photos: List<Photo> = emptyList(),
    override val loading: Boolean = false
) : MviState<SingleCollectionUiState> {
    override fun withLoading(loading: Boolean): SingleCollectionUiState = copy(loading = loading)
}

sealed interface SingleCollectionEffect : MviEffect {
    data class OpenPhoto(val photo: Photo) : SingleCollectionEffect
    data class OpenUser(val user: User) : SingleCollectionEffect
    data class ShowError(val message: String) : SingleCollectionEffect
}

@HiltViewModel
class SingleCollectionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val collectionService: CollectionService
) : MviViewModel<SingleCollectionIntent, SingleCollectionUiState, SingleCollectionEffect>(
    SingleCollectionUiState(collection = savedStateHandle[EXTRA_COLLECTION])
) {

    private val collection: Collection? = savedStateHandle[EXTRA_COLLECTION]

    override fun errorEffect(message: String): SingleCollectionEffect = SingleCollectionEffect.ShowError(message)

    private var page = 1

    override suspend fun handleIntent(intent: SingleCollectionIntent) {
        when (intent) {
            SingleCollectionIntent.LoadPhotos -> loadPhotos()
            SingleCollectionIntent.LoadMorePhotos -> loadMorePhotos()
            is SingleCollectionIntent.OpenPhoto -> emitEffect(SingleCollectionEffect.OpenPhoto(intent.photo))
            is SingleCollectionIntent.OpenUser -> emitEffect(SingleCollectionEffect.OpenUser(intent.user))
        }
    }

    private suspend fun loadPhotos(limit: Int = LIMIT) {
        val collectionId = collection?.id ?: return
        page = 1
        launchSafely(loading = true) {
            val photos = collectionService.getSingleCollection(collectionId, page, limit)
            setState { it.copy(photos = photos) }
        }
    }

    private suspend fun loadMorePhotos(limit: Int = LIMIT) {
        val collectionId = collection?.id ?: return
        launchSafely(loading = true) {
            val nextPage = page + 1
            val more = collectionService.getSingleCollection(collectionId, nextPage, limit)
            page = nextPage
            setState { it.copy(photos = it.photos + more) }
        }
    }

    companion object {
        const val EXTRA_COLLECTION = "extra_collection"
        private const val LIMIT = 20
    }
}