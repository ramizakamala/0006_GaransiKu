package com.example.garansiku.data

import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val tokenStore: TokenStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val token = runBlocking { tokenStore.accessToken() }

        if (token.isNullOrEmpty() || request.header("Authorization") != null) {
            return chain.proceed(request)
        }

        val baru = request.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()

        return chain.proceed(baru)
    }
}
