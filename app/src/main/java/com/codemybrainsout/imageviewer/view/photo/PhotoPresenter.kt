package com.codemybrainsout.imageviewer.view.photo

import com.codemybrainsout.imageviewer.api.PhotoService
import com.codemybrainsout.imageviewer.model.Photo
import com.codemybrainsout.imageviewer.model.User
import com.codemybrainsout.imageviewer.view.base.BaseCoroutinePresenter

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Created by ahulr on 09-06-2017.
 */
class PhotoPresenter(
    private val mPhotoService: PhotoService,
    private val mView: PhotoContract.View
) : BaseCoroutinePresenter(), PhotoContract.Presenter {

    override fun openUser(user: User) {
        mView.showUser(user)
    }

    override fun openPhoto(photo: Photo) {
        mView.showPhoto(photo)
    }

    override fun loadPhotos(page: Int, limit: Int, orderBy: String) {
        mView.showLoading()
        scope.launch {
            try {
                val photos = mPhotoService.getPhotos(page, limit, orderBy)
                mView.refreshPhotos(photos)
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

    override fun loadMorePhotos(page: Int, limit: Int, orderBy: String) {
        scope.launch {
            try {
                val photos = mPhotoService.getPhotos(page, limit, orderBy)
                mView.addPhotos(photos)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e)
                mView.showError(e.message ?: e.toString())
            }
        }
    }
}