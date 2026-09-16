package com.codemybrainsout.imageviewer.dagger.module

import android.content.Context

import com.codemybrainsout.imageviewer.BuildConfig
import com.codemybrainsout.imageviewer.dagger.scope.ApplicationScope
import com.codemybrainsout.imageviewer.utility.NetworkUtils

import java.io.File
import java.util.concurrent.TimeUnit

import dagger.Module
import dagger.Provides
import okhttp3.Cache
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor

/**
 * Created by ahulr on 09-06-2017.
 */
@Module(includes = [ContextModule::class])
class NetworkModule {

    @ApplicationScope
    @Provides
    fun file(context: Context): File = File(context.cacheDir, "cache")

    @ApplicationScope
    @Provides
    fun cache(file: File): Cache = Cache(file, 10 * 1024 * 1024)

    @ApplicationScope
    @Provides
    fun interceptor(context: Context): Interceptor = Interceptor { chain ->
        val original = chain.request()

        val builder = if (NetworkUtils.hasNetwork(context)) {
            val maxAge = 60 // read from cache for 1 minute
            original.newBuilder()
                .addHeader("Content-Type", "application/json")
                .addHeader("Accept-Version", BuildConfig.API_VERSION)
                .addHeader("Authorization", "Client-ID " + BuildConfig.UNSPLASH_APPLICATION_ID)
                .removeHeader("Pragma")
                .removeHeader("Cache-Control")
                .header("Cache-Control", "public, max-age=$maxAge")
        } else {
            val maxStale = 60 * 60 * 24 * 7 // tolerate 7 days stale
            original.newBuilder()
                .addHeader("Content-Type", "application/json")
                .addHeader("Accept-Version", BuildConfig.API_VERSION)
                .addHeader("Authorization", "Client-ID " + BuildConfig.UNSPLASH_APPLICATION_ID)
                .removeHeader("Pragma")
                .removeHeader("Cache-Control")
                .header("Cache-Control", "public, only-if-cached, max-stale=$maxStale")
        }

        chain.proceed(builder.build())
    }

    @ApplicationScope
    @Provides
    fun httpLoggingInterceptor(): HttpLoggingInterceptor =
        HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY)

    @ApplicationScope
    @Provides
    fun okHttpClient(
        interceptor: Interceptor,
        httpLoggingInterceptor: HttpLoggingInterceptor,
        cache: Cache
    ): OkHttpClient = OkHttpClient.Builder()
        .readTimeout(BuildConfig.DEFAULT_TIMEOUT.toLong(), TimeUnit.SECONDS)
        .connectTimeout(BuildConfig.DEFAULT_TIMEOUT.toLong(), TimeUnit.SECONDS)
        .addNetworkInterceptor(interceptor)
        .addInterceptor(httpLoggingInterceptor)
        .cache(cache)
        .build()
}