package com.thehouse.app.data.image

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import java.util.concurrent.TimeUnit

/**
 * D23: cliente HTTP dedicado a imágenes.
 *
 * - Las fotografías públicas no reciben Authorization.
 * - Las fotografías privadas (`/api/v1/media/{id}/private`) reciben Bearer
 *   únicamente cuando el host coincide con el API configurado.
 * - No hay authenticator de refresh: un 401 de imagen no dispara refresh.
 * - No se configura caché de disco; el servidor controla caché mediante
 *   Cache-Control / ETag.
 */
object ImageHttpClientFactory {
    fun create(
        apiBaseUrl: String,
        accessTokenProvider: () -> String?,
    ): OkHttpClient {
        val apiHost = runCatching { java.net.URI(apiBaseUrl).host }.getOrNull()
        val interceptor = Interceptor { chain ->
            val request = chain.request()
            val url = request.url
            val isPrivateMedia = url.encodedPath.matches(Regex(".*/media/[^/]+/private/?")) ||
                url.encodedPath.matches(Regex(".*/media/[^/]+/private"))
            val apiUri = runCatching { java.net.URI(apiBaseUrl) }.getOrNull()
            val isApiHost = apiUri != null &&
                url.scheme.equals(apiUri.scheme, ignoreCase = true) &&
                url.host.equals(apiUri.host, ignoreCase = true) &&
                url.port == apiUri.port
            val newRequest = if (isPrivateMedia && isApiHost) {
                val token = accessTokenProvider()
                if (!token.isNullOrBlank() && request.header("Authorization") == null) {
                    request.newBuilder()
                        .header("Authorization", "Bearer $token")
                        .build()
                } else {
                    request
                }
            } else {
                // Nunca filtrar un Bearer preexistente a destinos no API ni a media pública.
                if (request.header("Authorization") != null) {
                    request.newBuilder().removeHeader("Authorization").build()
                } else {
                    request
                }
            }
            chain.proceed(newRequest)
        }
        return OkHttpClient.Builder()
            .addInterceptor(interceptor)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }
}
