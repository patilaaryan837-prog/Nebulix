package com.nebulix.app.di

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.nebulix.app.BuildConfig
import com.nebulix.app.data.remote.CatalogApi
import com.nebulix.app.data.remote.PexelsApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    private val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }

    @Provides @Singleton
    fun provideOkHttp(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val req = chain.request()
            // The Pexels key is only ever sent to the Pexels API host.
            val out = if (req.url.host == "api.pexels.com")
                req.newBuilder().header("Authorization", BuildConfig.PEXELS_API_KEY).build() else req
            chain.proceed(out)
        }.build()

    private fun retrofit(base: String, client: OkHttpClient) = Retrofit.Builder()
        .baseUrl(base).client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    @Provides @Singleton
    fun providePexelsApi(client: OkHttpClient): PexelsApi =
        retrofit("https://api.pexels.com/", client).create(PexelsApi::class.java)

    @Provides @Singleton
    fun provideCatalogApi(client: OkHttpClient): CatalogApi =
        retrofit(BuildConfig.CATALOG_BASE_URL, client).create(CatalogApi::class.java)
}
