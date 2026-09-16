package com.codemybrainsout.imageviewer.view.photo

import com.codemybrainsout.imageviewer.dagger.component.AppComponent
import com.codemybrainsout.imageviewer.dagger.scope.ActivityScope

import dagger.Component

/**
 * Created by ahulr on 10-06-2017.
 */
@ActivityScope
@Component(modules = [PhotoModule::class], dependencies = [AppComponent::class])
interface PhotoComponent {

    fun inject(photoActivity: PhotoActivity)
}