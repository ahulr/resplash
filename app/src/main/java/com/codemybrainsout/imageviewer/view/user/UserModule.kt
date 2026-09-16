package com.codemybrainsout.imageviewer.view.user

import android.content.Context

import com.codemybrainsout.imageviewer.api.UserService
import com.codemybrainsout.imageviewer.dagger.scope.ActivityScope
import com.codemybrainsout.imageviewer.view.home.MultiViewAdapter

import dagger.Module
import dagger.Provides

/**
 * Created by ahulr on 10-06-2017.
 */
@Module
class UserModule(private val context: Context) {

    @ActivityScope
    @Provides
    fun context(): Context = context

    @ActivityScope
    @Provides
    fun multiViewAdapter(context: Context): MultiViewAdapter = MultiViewAdapter(context)

    @ActivityScope
    @Provides
    fun userPresenter(userService: UserService): UserPresenter =
        UserPresenter(userService, context as UserContract.View)
}