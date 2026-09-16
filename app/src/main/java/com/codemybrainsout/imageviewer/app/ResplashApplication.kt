package com.codemybrainsout.imageviewer.app

import android.app.Application

import dagger.hilt.android.HiltAndroidApp
import io.github.inflationx.calligraphy3.CalligraphyConfig
import io.github.inflationx.calligraphy3.CalligraphyInterceptor
import io.github.inflationx.viewpump.ViewPump
import timber.log.Timber

/**
 * Created by ahulr on 06-06-2017.
 */
@HiltAndroidApp
class ResplashApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        initCalligraphy()
        Timber.plant(Timber.DebugTree())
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