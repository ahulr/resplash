package com.codemybrainsout.imageviewer.view.search

import com.codemybrainsout.imageviewer.api.SearchService
import com.codemybrainsout.imageviewer.model.Photo
import com.codemybrainsout.imageviewer.model.User
import com.codemybrainsout.imageviewer.view.base.BaseCoroutinePresenter

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Created by ahulr on 11-06-2017.
 */
class SearchPresenter(
    private val searchService: SearchService,
    private val view: SearchContract.View
) : BaseCoroutinePresenter(), SearchContract.Presenter {

    override fun openUser(user: User) {
        view.showUser(user)
    }

    override fun openPhoto(photo: Photo) {
        view.showPhoto(photo)
    }

    override fun searchPhotos(query: String, page: Int, limit: Int) {
        view.showLoading()
        scope.launch {
            try {
                val search = searchService.searchPhoto(query, page, limit)
                view.refreshPhotos(search.results.orEmpty())
                view.hideLoading()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e)
                view.showError(e.message ?: e.toString())
                view.hideLoading()
            }
        }
    }

    override fun searchMorePhotos(query: String, page: Int, limit: Int) {
        scope.launch {
            try {
                val search = searchService.searchPhoto(query, page, limit)
                view.addPhotos(search.results.orEmpty())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e)
                view.showError(e.message ?: e.toString())
            }
        }
    }
}