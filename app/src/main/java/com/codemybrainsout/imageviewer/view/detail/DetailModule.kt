package com.codemybrainsout.imageviewer.view.detail

import android.content.Context

import com.codemybrainsout.imageviewer.dagger.scope.ActivityScope

import dagger.Module
import dagger.Provides

/**
 * Created by ahulr on 09-06-2017.
 */
@Module
class DetailModule(private val context: Context) {

    @ActivityScope
    @Provides
    fun context(): Context = context
}