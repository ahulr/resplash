package com.codemybrainsout.imageviewer.view.home

import android.content.Context

import com.codemybrainsout.imageviewer.api.CollectionService
import com.codemybrainsout.imageviewer.api.PhotoService
import com.codemybrainsout.imageviewer.dagger.scope.ActivityScope

import dagger.Module
import dagger.Provides

/**
 * Created by ahulr on 10-06-2017.
 */
@Module
class HomeModule(private val context: Context) {

    @ActivityScope
    @Provides
    fun context(): Context = context

    @ActivityScope
    @Provides
    fun multiViewAdapter(context: Context): MultiViewAdapter = MultiViewAdapter(context)

    @ActivityScope
    @Provides
    fun homePresenter(photoService: PhotoService, collectionService: CollectionService): HomePresenter =
        HomePresenter(photoService, collectionService, context as HomeContract.View)
}