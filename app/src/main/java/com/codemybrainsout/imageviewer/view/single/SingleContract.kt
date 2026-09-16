package com.codemybrainsout.imageviewer.view.single

import com.codemybrainsout.imageviewer.model.Collection
import com.codemybrainsout.imageviewer.model.Photo
import com.codemybrainsout.imageviewer.model.User
import com.codemybrainsout.imageviewer.view.base.BasePresenter
import com.codemybrainsout.imageviewer.view.base.BaseView

/**
 * Created by ahulr on 11-06-2017.
 */
interface SingleContract {

    interface Presenter : BasePresenter {

        fun openUser(user: User)

        fun openPhoto(photo: Photo)

        fun loadCollection(collection: Collection)

        fun loadPhotos(page: Int, limit: Int)

        fun loadMorePhotos(page: Int, limit: Int)
    }

    interface View : BaseView<Presenter> {

        fun showUser(user: User)

        fun showPhoto(photo: Photo)

        fun showCollectionDetails(collection: Collection)

        fun refreshPhotos(list: List<Photo>)

        fun addPhotos(list: List<Photo>)
    }
}