package com.thehouse.app.domain.repository

import com.thehouse.app.domain.model.UserSession

/** D24 MFA — contrato Backend NV-27. No se inventan roles ni endpoints. */
data class MfaStatus(
    val enabled: Boolean,
    val enabledAt: String?,
    val recoveryCodesLeft: Int,
    val required: Boolean,
)

data class MfaSetup(
    val secret: String,
    val otpauthUri: String,
    val digits: Int,
    val period: Int,
    val algorithm: String,
)

data class MfaConfirm(
    val enabled: Boolean,
    val enabledAt: String,
    val recoveryCodes: List<String>,
)

/** Login HTTP 202. mfaToken temporal; NO es accessToken. No persistir innecesariamente. */
data class MfaChallenge(
    val mfaRequired: Boolean,
    val mfaToken: String,
    val expiresIn: Int,
)

/** Error tipado MFA. No se registran secretos/códigos. */
class MfaException(message: String, val code: Int? = null) : Exception(message)

interface MfaRepository {
    /** Segundo paso login. Establece sesión solo tras verificación correcta. */
    suspend fun verify(mfaToken: String, code: String?, recoveryCode: String?): Result<UserSession?>

    /** Requiere usuario autenticado + password. */
    suspend fun setup(password: String?): Result<MfaSetup>

    suspend fun confirm(code: String): Result<MfaConfirm>

    suspend fun status(): Result<MfaStatus>

    /** No permitido para staff según Backend; no llamar si no aplica. */
    suspend fun disable(password: String?, code: String?): Result<Unit>
}
