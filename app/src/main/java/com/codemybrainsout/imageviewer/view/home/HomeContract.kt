package com.codemybrainsout.imageviewer.view.home

import com.codemybrainsout.imageviewer.model.Collection
import com.codemybrainsout.imageviewer.model.Photo
import com.codemybrainsout.imageviewer.view.base.BasePresenter
import com.codemybrainsout.imageviewer.view.base.BaseView

/**
 * Created by ahulr on 10-06-2017.
 */
interface HomeContract {

    interface Presenter : BasePresenter {

        fun loadPhotos(limit: Int, orderBy: String)

        fun loadCollections(limit: Int)

        fun viewAllPhotos()

        fun viewAllCollections()

        fun openPhoto(photo: Photo)

        fun openCollection(collection: Collection)
    }

    interface View : BaseView<Presenter> {

        fun setPhotos(list: List<Photo>)

        fun setCollections(list: List<Collection>)

        fun openAllCollections()

        fun openAllPhotos()

        fun showPhoto(photo: Photo)

        fun showCollection(collection: Collection)
    }
}