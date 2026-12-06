package com.example.poketrainer.data.remote

import com.example.poketrainer.data.local.TokenManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        // OkHttp corre esto en un hilo de fondo, por eso runBlocking es aceptable
        val token = runBlocking { tokenManager.token.first() }
        val request = chain.request().newBuilder()
            .header("Accept", "application/json")
            .apply { if (token != null) header("Authorization", "Bearer " + token) }
            .build()
        val response = chain.proceed(request)
        // 401 en cualquier ruta (menos login/registro): se borra el token y la navegación vuelve a Login
        val path = request.url.encodedPath
        if (response.code == 401 && !path.endsWith("login") && !path.endsWith("register")) {
            runBlocking { tokenManager.clear() }
        }
        return response
    }
}
