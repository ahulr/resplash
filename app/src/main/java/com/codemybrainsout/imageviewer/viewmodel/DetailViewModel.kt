package com.codemybrainsout.imageviewer.viewmodel

import android.content.Context

import androidx.lifecycle.SavedStateHandle

import com.codemybrainsout.imageviewer.api.PhotoService
import com.codemybrainsout.imageviewer.model.Photo
import com.codemybrainsout.imageviewer.model.User
import com.codemybrainsout.imageviewer.service.FileDownloadService

import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

sealed interface DetailEvent {
    data class OpenUser(val user: User) : DetailEvent
}

/**
 * The photo is published from the intent arguments immediately, then
 * refreshed from the network, so the View can render right away.
 */
@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val photoService: PhotoService,
    @ApplicationContext private val context: Context
) : BaseViewModel() {

    private val photoArgument: Photo? = savedStateHandle[EXTRA_PHOTO]
    private val photoRouteId: String? = savedStateHandle.get<String>("photoId")

    private val _photo = MutableStateFlow(photoArgument)
    val photo: StateFlow<Photo?> = _photo.asStateFlow()

    private val _events = MutableSharedFlow<DetailEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<DetailEvent> = _events.asSharedFlow()

    init {
        val id = photoArgument?.id ?: photoRouteId
        id?.let { loadPhoto(it) }
    }

    fun loadPhoto(id: String) {
        launchSafely(loading = true) {
            _photo.value = photoService.getSinglePhoto(id)
        }
    }

    fun downloadPhoto(url: String) {
        context.startService(FileDownloadService.getIntent(context, url, false))
    }

    fun setAsWallpaper(url: String) {
        context.startService(FileDownloadService.getIntent(context, url, true))
    }

    fun openUserDetails(user: User) {
        _events.tryEmit(DetailEvent.OpenUser(user))
    }

    companion object {
        const val EXTRA_PHOTO = "photo_extra"
    }
}