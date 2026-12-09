package com.jptellez.musicapp.data.remote

import com.jptellez.musicapp.BuildConfig
import com.jptellez.musicapp.data.local.TokenManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object NetworkModule {

    fun createApi(tokenManager: TokenManager): MusicApiService {
        val httpClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val token = runBlocking {
                    tokenManager.token.first()
                }

                val requestBuilder = chain.request()
                    .newBuilder()
                    .header("Accept", "application/json")

                if (!token.isNullOrBlank()) {
                    requestBuilder.header("Authorization", "Bearer $token")
                }

                chain.proceed(requestBuilder.build())
            }
            .build()

        return Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MusicApiService::class.java)
    }
}