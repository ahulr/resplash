package com.codemybrainsout.imageviewer.viewmodel

import com.codemybrainsout.imageviewer.api.SearchService
import com.codemybrainsout.imageviewer.mvi.MviEffect
import com.codemybrainsout.imageviewer.mvi.MviIntent
import com.codemybrainsout.imageviewer.mvi.MviState
import com.codemybrainsout.imageviewer.mvi.MviViewModel
import com.codemybrainsout.imageviewer.model.Photo

import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

sealed interface SearchIntent : MviIntent {
    data class SearchPhotos(val query: String) : SearchIntent
    data object LoadMorePhotos : SearchIntent
    data object Refresh : SearchIntent
    data class OpenPhoto(val photo: Photo) : SearchIntent
}

data class SearchUiState(
    val photos: List<Photo> = emptyList(),
    override val loading: Boolean = false
) : MviState<SearchUiState> {
    override fun withLoading(loading: Boolean): SearchUiState = copy(loading = loading)
}

sealed interface SearchEffect : MviEffect {
    data class OpenPhoto(val photo: Photo) : SearchEffect
    data class ShowError(val message: String) : SearchEffect
}

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchService: SearchService
) : MviViewModel<SearchIntent, SearchUiState, SearchEffect>(SearchUiState()) {

    override fun errorEffect(message: String): SearchEffect = SearchEffect.ShowError(message)

    private var query: String = ""
    private var page = 1

    override suspend fun handleIntent(intent: SearchIntent) {
        when (intent) {
            is SearchIntent.SearchPhotos -> searchPhotos(intent.query)
            SearchIntent.LoadMorePhotos -> searchMorePhotos()
            SearchIntent.Refresh -> refresh()
            is SearchIntent.OpenPhoto -> emitEffect(SearchEffect.OpenPhoto(intent.photo))
        }
    }

    private suspend fun searchPhotos(query: String, limit: Int = LIMIT) {
        this.query = query
        page = 1
        launchSafely(loading = true) {
            val photos = searchService.searchPhoto(query, page, limit).results.orEmpty()
            setState { it.copy(photos = photos) }
        }
    }

    private suspend fun refresh(limit: Int = LIMIT) {
        if (query.isNotEmpty()) {
            searchPhotos(query, limit)
        }
    }

    private suspend fun searchMorePhotos(limit: Int = LIMIT) {
        if (query.isEmpty()) return
        launchSafely {
            val nextPage = page + 1
            val more = searchService.searchPhoto(query, nextPage, limit).results.orEmpty()
            page = nextPage
            setState { it.copy(photos = it.photos + more) }
        }
    }

    companion object {
        private const val LIMIT = 20
    }
}