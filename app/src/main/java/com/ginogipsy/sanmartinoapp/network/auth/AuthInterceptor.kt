package com.ginogipsy.sanmartinoapp.network.auth

import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenProvider: TokenProvider,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val encodedPath = original.url.encodedPath
        if (PUBLIC_AUTH_PATHS.any { encodedPath.endsWith(it) }) {
            return chain.proceed(original)
        }

        val token = tokenProvider.currentToken()
        val request = if (token.isNullOrBlank()) {
            original
        } else {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }
        return chain.proceed(request)
    }

    companion object {
        // Endpoint pubblici OIDC: non allegare mai un token scaduto in cache, altrimenti
        // Quarkus (proactive authentication) rifiuterebbe la richiesta con 401 prima di @PermitAll.
        private val PUBLIC_AUTH_PATHS = setOf(
            "/v1/auth/login",
            "/v1/auth/register",
            "/v1/auth/refresh",
            "/api/auth/login",
            "/api/auth/register",
            "/api/auth/refresh",
        )
    }
}
