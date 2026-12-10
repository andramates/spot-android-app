package com.example.spot.core.data.remote
import com.example.spot.BuildConfig
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
object Api {
    val tokenInterceptor = TokenInterceptor()
    val retrofit: Retrofit = Retrofit.Builder().baseUrl(BuildConfig.API_URL)
        .client(OkHttpClient.Builder().addInterceptor(tokenInterceptor).build())
        .addConverterFactory(GsonConverterFactory.create()).build()
}