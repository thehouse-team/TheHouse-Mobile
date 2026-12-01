package com.thehouse.app.data.mfa

import com.thehouse.app.data.remote.api.MfaApi
import com.thehouse.app.data.remote.dto.auth.AuthResponseDto
import com.thehouse.app.data.remote.dto.auth.MfaConfirmRequestDto
import com.thehouse.app.data.remote.dto.auth.MfaDisableRequestDto
import com.thehouse.app.data.remote.dto.auth.MfaSetupRequestDto
import com.thehouse.app.data.remote.dto.auth.MfaVerifyRequestDto
import com.thehouse.app.domain.model.UserSession
import com.thehouse.app.domain.repository.MfaConfirm
import com.thehouse.app.domain.repository.MfaException
import com.thehouse.app.domain.repository.MfaRepository
import com.thehouse.app.domain.repository.MfaSetup
import com.thehouse.app.domain.repository.MfaStatus
import kotlinx.coroutines.CancellationException
import retrofit2.Response

/**
 * D24 MFA — implementación Data. No registra mfaToken, secret, otpauthUri ni
 * códigos de recuperación. No persiste desafío temporal. No crea proveedor MFA.
 */
class MfaRepositoryImpl(
    private val api: MfaApi,
    private val establishSession: suspend (Response<AuthResponseDto>) -> Result<UserSession?>,
) : MfaRepository {

    override suspend fun verify(mfaToken: String, code: String?, recoveryCode: String?): Result<UserSession?> =
        runCatching {
            val response = api.verify(
                MfaVerifyRequestDto(mfaToken = mfaToken, code = code, recoveryCode = recoveryCode),
            )
            if (!response.isSuccessful) throw MfaException("mfa_verify_failed:${response.code()}", response.code())
            establishSession(response).getOrThrow()
        }.rethrowCancellation()

    override suspend fun setup(password: String?): Result<MfaSetup> = runCatching {
        val response = api.setup(MfaSetupRequestDto(password = password))
        if (!response.isSuccessful) throw MfaException("mfa_setup_failed:${response.code()}", response.code())
        val b = response.body() ?: throw MfaException("mfa_setup_empty")
        MfaSetup(secret = b.secret, otpauthUri = b.otpauthUri, digits = b.digits, period = b.period, algorithm = b.algorithm)
    }.rethrowCancellation()

    override suspend fun confirm(code: String): Result<MfaConfirm> = runCatching {
        val response = api.confirm(MfaConfirmRequestDto(code = code))
        if (!response.isSuccessful) throw MfaException("mfa_confirm_failed:${response.code()}", response.code())
        val b = response.body() ?: throw MfaException("mfa_confirm_empty")
        MfaConfirm(enabled = b.enabled, enabledAt = b.enabledAt, recoveryCodes = b.recoveryCodes)
    }.rethrowCancellation()

    override suspend fun status(): Result<MfaStatus> = runCatching {
        val response = api.status()
        if (!response.isSuccessful) throw MfaException("mfa_status_failed:${response.code()}", response.code())
        val b = response.body() ?: throw MfaException("mfa_status_empty")
        MfaStatus(enabled = b.enabled, enabledAt = b.enabledAt, recoveryCodesLeft = b.recoveryCodesLeft, required = b.required)
    }.rethrowCancellation()

    override suspend fun disable(password: String?, code: String?): Result<Unit> = runCatching {
        val response = api.disable(MfaDisableRequestDto(password = password, code = code))
        if (!response.isSuccessful) throw MfaException("mfa_disable_failed:${response.code()}", response.code())
        Unit
    }.rethrowCancellation()

    private fun <T> Result<T>.rethrowCancellation(): Result<T> =
        onFailure { if (it is CancellationException) throw it }
}
