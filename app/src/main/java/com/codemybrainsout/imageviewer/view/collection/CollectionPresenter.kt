package com.codemybrainsout.imageviewer.view.collection

import com.codemybrainsout.imageviewer.api.CollectionService
import com.codemybrainsout.imageviewer.model.Collection
import com.codemybrainsout.imageviewer.model.User
import com.codemybrainsout.imageviewer.view.base.BaseCoroutinePresenter

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Created by ahulr on 09-06-2017.
 */
class CollectionPresenter(
    private val mCollectionService: CollectionService,
    private val mView: CollectionContract.View
) : BaseCoroutinePresenter(), CollectionContract.Presenter {

    override fun openUser(user: User) {
        mView.showUser(user)
    }

    override fun loadCollections(page: Int, limit: Int) {
        mView.showLoading()
        scope.launch {
            try {
                val collections = mCollectionService.getCollections(page, limit)
                mView.refreshCollections(collections)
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

    override fun loadMoreCollections(page: Int, limit: Int) {
        scope.launch {
            try {
                val collections = mCollectionService.getCollections(page, limit)
                mView.addCollections(collections)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e)
                mView.showError(e.message ?: e.toString())
            }
        }
    }

    override fun openCollection(collection: Collection) {
        mView.showCollection(collection)
    }
}