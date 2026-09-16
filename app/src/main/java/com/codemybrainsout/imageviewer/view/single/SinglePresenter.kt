package com.codemybrainsout.imageviewer.view.single

import com.codemybrainsout.imageviewer.api.CollectionService
import com.codemybrainsout.imageviewer.model.Collection
import com.codemybrainsout.imageviewer.model.Photo
import com.codemybrainsout.imageviewer.model.User
import com.codemybrainsout.imageviewer.view.base.BaseCoroutinePresenter

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Created by ahulr on 11-06-2017.
 */
class SinglePresenter(
    val mCollectionService: CollectionService,
    val mView: SingleContract.View,
    private val collection: Collection
) : BaseCoroutinePresenter(), SingleContract.Presenter {

    override fun openUser(user: User) {
        mView.showUser(user)
    }

    override fun openPhoto(photo: Photo) {
        mView.showPhoto(photo)
    }

    override fun loadCollection(collection: Collection) {
        mView.showCollectionDetails(collection)
    }

    override fun loadPhotos(page: Int, limit: Int) {
        mView.showLoading()
        scope.launch {
            try {
                val photos = mCollectionService.getSingleCollection(collection.id.orEmpty(), page, limit)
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

    override fun loadMorePhotos(page: Int, limit: Int) {
        mView.showLoading()
        scope.launch {
            try {
                val photos = mCollectionService.getSingleCollection(collection.id.orEmpty(), page, limit)
                mView.addPhotos(photos)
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
}