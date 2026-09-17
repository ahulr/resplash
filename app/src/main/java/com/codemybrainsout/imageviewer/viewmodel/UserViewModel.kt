package com.codemybrainsout.imageviewer.viewmodel

import androidx.lifecycle.SavedStateHandle

import com.codemybrainsout.imageviewer.api.UserService
import com.codemybrainsout.imageviewer.mvi.MviEffect
import com.codemybrainsout.imageviewer.mvi.MviIntent
import com.codemybrainsout.imageviewer.mvi.MviState
import com.codemybrainsout.imageviewer.mvi.MviViewModel
import com.codemybrainsout.imageviewer.model.Photo
import com.codemybrainsout.imageviewer.model.User

import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

sealed interface UserIntent : MviIntent {
    data object LoadUser : UserIntent
    data object LoadMorePhotos : UserIntent
    data class OpenPhoto(val photo: Photo) : UserIntent
}

data class UserUiState(
    val user: User? = null,
    val photos: List<Photo> = emptyList(),
    override val loading: Boolean = false
) : MviState<UserUiState> {
    override fun withLoading(loading: Boolean): UserUiState = copy(loading = loading)
}

sealed interface UserEffect : MviEffect {
    data class OpenPhoto(val photo: Photo) : UserEffect
    data class ShowError(val message: String) : UserEffect
}

@HiltViewModel
class UserViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val userService: UserService
) : MviViewModel<UserIntent, UserUiState, UserEffect>(UserUiState()) {

    private val username: String? = savedStateHandle.get<User>(EXTRA_USER)?.username

    override fun errorEffect(message: String): UserEffect = UserEffect.ShowError(message)

    private var page = 1

    override suspend fun handleIntent(intent: UserIntent) {
        when (intent) {
            UserIntent.LoadUser -> loadUser()
            UserIntent.LoadMorePhotos -> loadMorePhotos()
            is UserIntent.OpenPhoto -> emitEffect(UserEffect.OpenPhoto(intent.photo))
        }
    }

    private suspend fun loadUser() {
        val name = username ?: return
        launchSafely(loading = true) {
            val user = userService.getUser(name)
            setState { it.copy(user = user) }
            loadPhotos(name)
        }
    }

    private suspend fun loadPhotos(name: String, limit: Int = LIMIT) {
        page = 1
        launchSafely {
            val photos = userService.getUserPhotos(name, page, limit)
            setState { it.copy(photos = photos) }
        }
    }

    private suspend fun loadMorePhotos(limit: Int = LIMIT) {
        val name = username ?: return
        launchSafely {
            val nextPage = page + 1
            val more = userService.getUserPhotos(name, nextPage, limit)
            page = nextPage
            setState { it.copy(photos = it.photos + more) }
        }
    }

    companion object {
        const val EXTRA_USER = "extra_user"
        private const val LIMIT = 20
    }
}