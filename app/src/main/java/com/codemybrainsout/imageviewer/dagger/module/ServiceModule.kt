package com.codemybrainsout.imageviewer.dagger.module

import com.codemybrainsout.imageviewer.BuildConfig
import com.codemybrainsout.imageviewer.api.CollectionService
import com.codemybrainsout.imageviewer.api.PhotoService
import com.codemybrainsout.imageviewer.api.SearchService
import com.codemybrainsout.imageviewer.api.UserService
import com.codemybrainsout.imageviewer.dagger.scope.ApplicationScope

import dagger.Module
import dagger.Provides
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/**
 * Created by ahulr on 09-06-2017.
 */
@Module(includes = [NetworkModule::class])
class ServiceModule {

    @ApplicationScope
    @Provides
    fun retrofit(httpClient: OkHttpClient): Retrofit = provideRetrofit(httpClient)

    @ApplicationScope
    @Provides
    fun photoService(retrofit: Retrofit): PhotoService = retrofit.create(PhotoService::class.java)

    @ApplicationScope
    @Provides
    fun collectionService(retrofit: Retrofit): CollectionService =
        retrofit.create(CollectionService::class.java)

    @ApplicationScope
    @Provides
    fun userService(retrofit: Retrofit): UserService = retrofit.create(UserService::class.java)

    @ApplicationScope
    @Provides
    fun searchService(retrofit: Retrofit): SearchService = retrofit.create(SearchService::class.java)

    companion object {
        fun provideRetrofit(httpClient: OkHttpClient): Retrofit = Retrofit.Builder()
            .baseUrl(BuildConfig.ENDPOINT)
            .client(httpClient)
            .addConverterFactory(
                Json { ignoreUnknownKeys = true }.asConverterFactory("application/json".toMediaType())
            )
            .build()
    }
}