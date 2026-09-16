package com.codemybrainsout.imageviewer.view.collection

import android.content.Context

import com.codemybrainsout.imageviewer.api.CollectionService
import com.codemybrainsout.imageviewer.dagger.scope.ActivityScope

import dagger.Module
import dagger.Provides

/**
 * Created by ahulr on 10-06-2017.
 */
@Module
class CollectionModule(private val context: Context) {

    @ActivityScope
    @Provides
    fun context(): Context = context

    @ActivityScope
    @Provides
    fun collectionAdapter(context: Context): CollectionAdapter = CollectionAdapter(context)

    @ActivityScope
    @Provides
    fun collectionPresenter(collectionService: CollectionService): CollectionPresenter =
        CollectionPresenter(collectionService, context as CollectionContract.View)
}