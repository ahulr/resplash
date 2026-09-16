package com.codemybrainsout.imageviewer.app

import android.app.Application

import com.codemybrainsout.imageviewer.dagger.component.AppComponent
import com.codemybrainsout.imageviewer.dagger.component.DaggerAppComponent
import com.codemybrainsout.imageviewer.dagger.module.ContextModule

import io.github.inflationx.calligraphy3.CalligraphyConfig
import io.github.inflationx.calligraphy3.CalligraphyInterceptor
import io.github.inflationx.viewpump.ViewPump
import timber.log.Timber

/**
 * Created by ahulr on 06-06-2017.
 */
class ResplashApplication : Application() {

    lateinit var component: AppComponent
        private set

    override fun onCreate() {
        super.onCreate()
        initCalligraphy()
        Timber.plant(Timber.DebugTree())
        component = DaggerAppComponent.builder()
            .contextModule(ContextModule(this))
            .build()
    }

    private fun initCalligraphy() {
        ViewPump.init(
            ViewPump.builder()
                .addInterceptor(
                    CalligraphyInterceptor(
                        CalligraphyConfig.Builder()
                            .setDefaultFontPath("fonts/Roboto-Light.ttf")
                            .setFontAttrId(io.github.inflationx.calligraphy3.R.attr.fontPath)
                            .build()
                    )
                )
                .build()
        )
    }
}