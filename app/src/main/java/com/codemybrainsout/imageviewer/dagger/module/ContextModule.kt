package com.codemybrainsout.imageviewer.dagger.module

import android.content.Context

import com.codemybrainsout.imageviewer.dagger.scope.ApplicationScope

import dagger.Module
import dagger.Provides

/**
 * Created by ahulr on 09-06-2017.
 */
@Module
class ContextModule(private val context: Context) {

    @ApplicationScope
    @Provides
    fun context(): Context = context
}