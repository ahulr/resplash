package com.codemybrainsout.imageviewer.viewmodel

import androidx.lifecycle.SavedStateHandle

import com.codemybrainsout.imageviewer.api.UserService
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

sealed interface UserEvent {
    data class OpenPhoto(val photo: Photo) : UserEvent
}

@HiltViewModel
class UserViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val userService: UserService
) : BaseViewModel() {

    private val username: String? = savedStateHandle.get<User>(EXTRA_USER)?.username
        ?: savedStateHandle.get<String>("username")

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()

    private val _photos = MutableStateFlow<List<Photo>>(emptyList())
    val photos: StateFlow<List<Photo>> = _photos.asStateFlow()

    private val _isFetchingMore = MutableStateFlow(false)
    val isFetchingMore: StateFlow<Boolean> = _isFetchingMore.asStateFlow()

    private val _events = MutableSharedFlow<UserEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<UserEvent> = _events.asSharedFlow()

    private var page = 1

    init {
        username?.let { loadUser(it) }
    }

    fun loadUser(username: String) {
        launchSafely(loading = true) {
            _user.value = userService.getUser(username)
            loadPhotos(username)
        }
    }

    fun loadPhotos(username: String, limit: Int = LIMIT) {
        page = 1
        launchSafely {
            _photos.value = userService.getUserPhotos(username, page, limit)
        }
    }

    fun loadMorePhotos(limit: Int = LIMIT) {
        val currentUsername = username ?: return
        if (_isFetchingMore.value) return
        launchSafely {
            try {
                _isFetchingMore.value = true
                val nextPage = page + 1
                val more = userService.getUserPhotos(currentUsername, nextPage, limit)
                page = nextPage
                _photos.value = _photos.value + more
            } finally {
                _isFetchingMore.value = false
            }
        }
    }

    fun openPhoto(photo: Photo) {
        _events.tryEmit(UserEvent.OpenPhoto(photo))
    }

    companion object {
        const val EXTRA_USER = "extra_user"
        private const val LIMIT = 20
    }
}