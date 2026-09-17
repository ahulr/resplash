package com.codemybrainsout.imageviewer.viewmodel

import com.codemybrainsout.imageviewer.api.CollectionService
import com.codemybrainsout.imageviewer.mvi.MviEffect
import com.codemybrainsout.imageviewer.mvi.MviIntent
import com.codemybrainsout.imageviewer.mvi.MviState
import com.codemybrainsout.imageviewer.mvi.MviViewModel
import com.codemybrainsout.imageviewer.model.Collection
import com.codemybrainsout.imageviewer.model.User

import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

sealed interface CollectionListIntent : MviIntent {
    data object LoadCollections : CollectionListIntent
    data object LoadMoreCollections : CollectionListIntent
    data class OpenCollection(val collection: Collection) : CollectionListIntent
    data class OpenUser(val user: User) : CollectionListIntent
}

data class CollectionListUiState(
    val collections: List<Collection> = emptyList(),
    override val loading: Boolean = false
) : MviState<CollectionListUiState> {
    override fun withLoading(loading: Boolean): CollectionListUiState = copy(loading = loading)
}

sealed interface CollectionListEffect : MviEffect {
    data class OpenCollection(val collection: Collection) : CollectionListEffect
    data class OpenUser(val user: User) : CollectionListEffect
    data class ShowError(val message: String) : CollectionListEffect
}

@HiltViewModel
class CollectionListViewModel @Inject constructor(
    private val collectionService: CollectionService
) : MviViewModel<CollectionListIntent, CollectionListUiState, CollectionListEffect>(CollectionListUiState()) {

    override fun errorEffect(message: String): CollectionListEffect = CollectionListEffect.ShowError(message)

    private var page = 1

    override suspend fun handleIntent(intent: CollectionListIntent) {
        when (intent) {
            CollectionListIntent.LoadCollections -> loadCollections()
            CollectionListIntent.LoadMoreCollections -> loadMoreCollections()
            is CollectionListIntent.OpenCollection -> emitEffect(CollectionListEffect.OpenCollection(intent.collection))
            is CollectionListIntent.OpenUser -> emitEffect(CollectionListEffect.OpenUser(intent.user))
        }
    }

    private suspend fun loadCollections(limit: Int = LIMIT) {
        page = 1
        launchSafely(loading = true) {
            val collections = collectionService.getCollections(page, limit)
            setState { it.copy(collections = collections) }
        }
    }

    private suspend fun loadMoreCollections(limit: Int = LIMIT) {
        launchSafely {
            val nextPage = page + 1
            val more = collectionService.getCollections(nextPage, limit)
            page = nextPage
            setState { it.copy(collections = it.collections + more) }
        }
    }

    companion object {
        private const val LIMIT = 20
    }
}