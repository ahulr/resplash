package com.codemybrainsout.imageviewer.viewmodel

import com.codemybrainsout.imageviewer.api.CollectionService
import com.codemybrainsout.imageviewer.api.PhotoService
import com.codemybrainsout.imageviewer.mvi.MviEffect
import com.codemybrainsout.imageviewer.mvi.MviIntent
import com.codemybrainsout.imageviewer.mvi.MviState
import com.codemybrainsout.imageviewer.mvi.MviViewModel
import com.codemybrainsout.imageviewer.model.BaseModel
import com.codemybrainsout.imageviewer.model.Collection
import com.codemybrainsout.imageviewer.model.Footer
import com.codemybrainsout.imageviewer.model.Photo

import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

sealed interface HomeIntent : MviIntent {
    data object LoadPhotos : HomeIntent
    data class OpenPhoto(val photo: Photo) : HomeIntent
    data class OpenCollection(val collection: Collection) : HomeIntent
    data object ViewAllPhotos : HomeIntent
    data object ViewAllCollections : HomeIntent
}

data class HomeUiState(
    val photos: List<Photo>? = null,
    val collections: List<Collection>? = null,
    val items: List<BaseModel> = emptyList(),
    override val loading: Boolean = false
) : MviState<HomeUiState> {
    override fun withLoading(loading: Boolean): HomeUiState = copy(loading = loading)
}

sealed interface HomeEffect : MviEffect {
    data class OpenPhoto(val photo: Photo) : HomeEffect
    data class OpenCollection(val collection: Collection) : HomeEffect
    data object OpenAllPhotos : HomeEffect
    data object OpenAllCollections : HomeEffect
    data class ShowError(val message: String) : HomeEffect
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val photoService: PhotoService,
    private val collectionService: CollectionService
) : MviViewModel<HomeIntent, HomeUiState, HomeEffect>(HomeUiState()) {

    override fun errorEffect(message: String): HomeEffect = HomeEffect.ShowError(message)

    override suspend fun handleIntent(intent: HomeIntent) {
        when (intent) {
            HomeIntent.LoadPhotos -> loadPhotos()
            is HomeIntent.OpenPhoto -> emitEffect(HomeEffect.OpenPhoto(intent.photo))
            is HomeIntent.OpenCollection -> emitEffect(HomeEffect.OpenCollection(intent.collection))
            HomeIntent.ViewAllPhotos -> emitEffect(HomeEffect.OpenAllPhotos)
            HomeIntent.ViewAllCollections -> emitEffect(HomeEffect.OpenAllCollections)
        }
    }

    private suspend fun loadPhotos(limit: Int = LIMIT, orderBy: String = ORDER_BY) {
        launchSafely(loading = true) {
            val photos = photoService.getPhotos(PAGE, limit, orderBy)
            setState { it.copy(photos = photos).withDerivedItems() }
            loadCollections(limit)
        }
    }

    private suspend fun loadCollections(limit: Int = LIMIT) {
        launchSafely {
            val collections = collectionService.getCollections(PAGE, limit)
            setState { it.copy(collections = collections).withDerivedItems() }
        }
    }

    private fun HomeUiState.withDerivedItems(): HomeUiState {
        val items = buildList {
            photos?.let {
                addAll(it)
                add(Footer(Footer.Type.Photo))
            }
            collections?.let {
                addAll(it)
                add(Footer(Footer.Type.Collection))
            }
        }
        return copy(items = items)
    }

    companion object {
        private const val PAGE = 1
        private const val LIMIT = 6
        const val ORDER_BY = "latest"
    }
}