package com.codemybrainsout.imageviewer.view.search

import android.content.Context

import com.codemybrainsout.imageviewer.api.SearchService
import com.codemybrainsout.imageviewer.dagger.scope.ActivityScope
import com.codemybrainsout.imageviewer.view.home.MultiViewAdapter

import dagger.Module
import dagger.Provides

/**
 * Created by ahulr on 11-06-2017.
 */
@Module
class SearchModule(private val context: Context) {

    @ActivityScope
    @Provides
    fun context(): Context = context

    @ActivityScope
    @Provides
    fun multiViewAdapter(context: Context): MultiViewAdapter = MultiViewAdapter(context)

    @ActivityScope
    @Provides
    fun searchPresenter(searchService: SearchService): SearchPresenter =
        SearchPresenter(searchService, context as SearchContract.View)
}