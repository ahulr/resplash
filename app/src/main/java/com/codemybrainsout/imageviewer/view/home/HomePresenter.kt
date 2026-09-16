package com.codemybrainsout.imageviewer.view.home

import com.codemybrainsout.imageviewer.api.CollectionService
import com.codemybrainsout.imageviewer.api.PhotoService
import com.codemybrainsout.imageviewer.model.Collection
import com.codemybrainsout.imageviewer.model.Photo
import com.codemybrainsout.imageviewer.view.base.BaseCoroutinePresenter

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Created by ahulr on 10-06-2017.
 */
class HomePresenter(
    private val photoService: PhotoService,
    private val collectionService: CollectionService,
    private val mView: HomeContract.View
) : BaseCoroutinePresenter(), HomeContract.Presenter {

    var page = 1

    override fun loadPhotos(limit: Int, orderBy: String) {
        mView.showLoading()
        scope.launch {
            try {
                val photos = photoService.getPhotos(page, limit, orderBy)
                mView.hideLoading()
                mView.setPhotos(photos)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e)
                mView.hideLoading()
                mView.showError(e.message ?: e.toString())
            }
        }
    }

    override fun loadCollections(limit: Int) {
        scope.launch {
            try {
                val collections = collectionService.getCollections(page, limit)
                mView.setCollections(collections)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e)
                mView.showError(e.message ?: e.toString())
            }
        }
    }

    override fun viewAllPhotos() {
        mView.openAllPhotos()
    }

    override fun viewAllCollections() {
        mView.openAllCollections()
    }

    override fun openPhoto(photo: Photo) {
        mView.showPhoto(photo)
    }

    override fun openCollection(collection: Collection) {
        mView.showCollection(collection)
    }
}