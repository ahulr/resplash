package com.codemybrainsout.imageviewer.viewmodel

import android.content.Context

import androidx.lifecycle.SavedStateHandle

import com.codemybrainsout.imageviewer.api.PhotoService
import com.codemybrainsout.imageviewer.mvi.MviEffect
import com.codemybrainsout.imageviewer.mvi.MviIntent
import com.codemybrainsout.imageviewer.mvi.MviState
import com.codemybrainsout.imageviewer.mvi.MviViewModel
import com.codemybrainsout.imageviewer.model.Photo
import com.codemybrainsout.imageviewer.model.User
import com.codemybrainsout.imageviewer.service.FileDownloadService

import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

sealed interface DetailIntent : MviIntent {
    data object LoadPhoto : DetailIntent
    data class DownloadPhoto(val url: String) : DetailIntent
    data class SetAsWallpaper(val url: String) : DetailIntent
    data class OpenUserDetails(val user: User) : DetailIntent
}

data class DetailUiState(
    val photo: Photo? = null,
    override val loading: Boolean = false
) : MviState<DetailUiState> {
    override fun withLoading(loading: Boolean): DetailUiState = copy(loading = loading)
}

sealed interface DetailEffect : MviEffect {
    data class OpenUser(val user: User) : DetailEffect
    data class ShowError(val message: String) : DetailEffect
}

@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val photoService: PhotoService,
    @ApplicationContext private val context: Context
) : MviViewModel<DetailIntent, DetailUiState, DetailEffect>(
    DetailUiState(photo = savedStateHandle[EXTRA_PHOTO])
) {

    private val photoArgument: Photo? = savedStateHandle[EXTRA_PHOTO]

    override fun errorEffect(message: String): DetailEffect = DetailEffect.ShowError(message)

    override suspend fun handleIntent(intent: DetailIntent) {
        when (intent) {
            DetailIntent.LoadPhoto -> loadPhoto()
            is DetailIntent.DownloadPhoto -> context.startService(FileDownloadService.getIntent(context, intent.url, false))
            is DetailIntent.SetAsWallpaper -> context.startService(FileDownloadService.getIntent(context, intent.url, true))
            is DetailIntent.OpenUserDetails -> emitEffect(DetailEffect.OpenUser(intent.user))
        }
    }

    private suspend fun loadPhoto() {
        val id = photoArgument?.id ?: return
        launchSafely(loading = true) {
            val photo = photoService.getSinglePhoto(id)
            setState { it.copy(photo = photo) }
        }
    }

    companion object {
        const val EXTRA_PHOTO = "photo_extra"
    }
}