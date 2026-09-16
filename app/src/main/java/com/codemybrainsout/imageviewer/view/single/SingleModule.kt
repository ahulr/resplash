package com.codemybrainsout.imageviewer.view.single

import android.content.Context

import com.codemybrainsout.imageviewer.dagger.scope.ActivityScope
import com.codemybrainsout.imageviewer.view.photo.PhotoAdapter

import dagger.Module
import dagger.Provides

/**
 * Created by ahulr on 11-06-2017.
 */
@Module
class SingleModule(private val context: Context) {

    @ActivityScope
    @Provides
    fun context(): Context = context

    @ActivityScope
    @Provides
    fun photoAdapter(context: Context): PhotoAdapter = PhotoAdapter(context)
}