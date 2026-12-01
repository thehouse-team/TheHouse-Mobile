package com.thehouse.app.data.remote.api

import com.thehouse.app.data.remote.dto.auth.AuthResponseDto
import com.thehouse.app.data.remote.dto.auth.MfaConfirmRequestDto
import com.thehouse.app.data.remote.dto.auth.MfaConfirmResponseDto
import com.thehouse.app.data.remote.dto.auth.MfaDisableRequestDto
import com.thehouse.app.data.remote.dto.auth.MfaSetupRequestDto
import com.thehouse.app.data.remote.dto.auth.MfaSetupResponseDto
import com.thehouse.app.data.remote.dto.auth.MfaStatusResponseDto
import com.thehouse.app.data.remote.dto.auth.MfaVerifyRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.Headers
import retrofit2.http.POST

/** D24 MFA — endpoints confirmados Backend NV-27. No se inventan. */
interface MfaApi {

    @Headers("Cache-Control: no-store, no-cache")
    @POST("api/v1/auth/mfa/verify")
    suspend fun verify(@Body body: MfaVerifyRequestDto): Response<AuthResponseDto>

    @Headers("Cache-Control: no-store, no-cache")
    @POST("api/v1/users/me/mfa/setup")
    suspend fun setup(@Body body: MfaSetupRequestDto): Response<MfaSetupResponseDto>

    @Headers("Cache-Control: no-store, no-cache")
    @POST("api/v1/users/me/mfa/confirm")
    suspend fun confirm(@Body body: MfaConfirmRequestDto): Response<MfaConfirmResponseDto>

    @Headers("Cache-Control: no-store, no-cache")
    @GET("api/v1/users/me/mfa")
    suspend fun status(): Response<MfaStatusResponseDto>

    @Headers("Cache-Control: no-store, no-cache")
    @HTTP(method = "DELETE", path = "api/v1/users/me/mfa", hasBody = true)
    suspend fun disable(@Body body: MfaDisableRequestDto): Response<Unit>
}
