package com.thehouse.app.data.remote.dto.auth

import kotlinx.serialization.Serializable

/** D24 MFA — contrato real Backend NV-27 (no se inventan campos). */
@Serializable
data class MfaSetupRequestDto(val password: String? = null)

@Serializable
data class MfaSetupResponseDto(
    val secret: String,
    val otpauthUri: String,
    val digits: Int,
    val period: Int,
    val algorithm: String,
)

@Serializable
data class MfaConfirmRequestDto(val code: String? = null)

@Serializable
data class MfaConfirmResponseDto(
    val enabled: Boolean,
    val enabledAt: String,
    val recoveryCodes: List<String>,
)

@Serializable
data class MfaStatusResponseDto(
    val enabled: Boolean,
    val enabledAt: String? = null,
    val recoveryCodesLeft: Int,
    val required: Boolean,
)

@Serializable
data class MfaDisableRequestDto(
    val password: String? = null,
    val code: String? = null,
)

@Serializable
data class MfaVerifyRequestDto(
    val mfaToken: String? = null,
    val code: String? = null,
    val recoveryCode: String? = null,
)

/** HTTP 202 login con MFA. mfaToken temporal; NO es accessToken. */
@Serializable
data class MfaChallengeResponseDto(
    val mfaRequired: Boolean,
    val mfaToken: String,
    val expiresIn: Int,
)
