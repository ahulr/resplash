package com.codemybrainsout.imageviewer.view.user

import com.codemybrainsout.imageviewer.api.UserService
import com.codemybrainsout.imageviewer.model.Photo
import com.codemybrainsout.imageviewer.model.User
import com.codemybrainsout.imageviewer.view.base.BaseCoroutinePresenter

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Created by ahulr on 10-06-2017.
 */
class UserPresenter(
    private val mUserService: UserService,
    private val mView: UserContract.View
) : BaseCoroutinePresenter(), UserContract.Presenter {

    override fun loadUser(username: String) {
        mView.showLoading()
        scope.launch {
            try {
                val user = mUserService.getUser(username)
                mView.showUser(user)
                mView.hideLoading()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e)
                mView.showError(e.message ?: e.toString())
                mView.hideLoading()
            }
        }
    }

    override fun loadPhotos(username: String, page: Int, limit: Int) {
        scope.launch {
            try {
                val photos = mUserService.getUserPhotos(username, page, limit)
                mView.refreshPhotos(photos)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e)
                mView.showError(e.message ?: e.toString())
            }
        }
    }

    override fun loadMorePhotos(username: String, page: Int, limit: Int) {
        scope.launch {
            try {
                val photos = mUserService.getUserPhotos(username, page, limit)
                mView.addPhotos(photos)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e)
                mView.showError(e.message ?: e.toString())
            }
        }
    }

    override fun openPhotoDetails(photo: Photo) {
        mView.showPhotoDetails(photo)
    }
}