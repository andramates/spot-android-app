package com.example.spot.core.data.remote

import okhttp3.Interceptor
import okhttp3.Response

class TokenInterceptor : Interceptor {
    @Volatile
    var token: String? = null

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        if (original.header("Authorization") != null) return chain.proceed(original)
        val currentToken = token ?: return chain.proceed(original)

        val request = original.newBuilder()
            .header("Authorization", "Bearer $currentToken")
            .build()

        return chain.proceed(request)
    }
}
