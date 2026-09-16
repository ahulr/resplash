package com.codemybrainsout.imageviewer.view.detail

import android.content.Context

import com.codemybrainsout.imageviewer.api.PhotoService
import com.codemybrainsout.imageviewer.model.Exif
import com.codemybrainsout.imageviewer.model.Photo
import com.codemybrainsout.imageviewer.model.User
import com.codemybrainsout.imageviewer.service.FileDownloadService
import com.codemybrainsout.imageviewer.view.base.BaseCoroutinePresenter

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Created by ahulr on 09-06-2017.
 */
class DetailPresenter(
    private val mPhotoService: PhotoService,
    private val mView: DetailContract.View,
    private val mPhoto: Photo
) : BaseCoroutinePresenter(), DetailContract.Presenter {

    override fun loadPhoto() {
        mView.showLoading()
        scope.launch {
            try {
                val photo = mPhotoService.getSinglePhoto(mPhoto.id.orEmpty())
                mView.showPhoto(photo)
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

    override fun downloadPhoto(context: Context, url: String) {
        val intent = FileDownloadService.getIntent(context, url, false)
        context.startService(intent)
    }

    override fun setAsWallpaper(context: Context, url: String) {
        val intent = FileDownloadService.getIntent(context, url, true)
        context.startService(intent)
    }

    override fun showExif(exif: Exif) {
        mView.showExif(exif)
    }

    override fun openUserDetails(user: User) {
        mView.showUserDetails(user)
    }
}