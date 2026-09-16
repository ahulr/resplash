package com.codemybrainsout.imageviewer.view.photo

import android.content.Context

import com.codemybrainsout.imageviewer.api.PhotoService
import com.codemybrainsout.imageviewer.dagger.scope.ActivityScope

import dagger.Module
import dagger.Provides

/**
 * Created by ahulr on 10-06-2017.
 */
@Module
class PhotoModule(private val context: Context) {

    @ActivityScope
    @Provides
    fun context(): Context = context

    @ActivityScope
    @Provides
    fun photoAdapter(context: Context): PhotoAdapter = PhotoAdapter(context)

    @ActivityScope
    @Provides
    fun photoPresenter(photoService: PhotoService): PhotoPresenter =
        PhotoPresenter(photoService, context as PhotoContract.View)
}