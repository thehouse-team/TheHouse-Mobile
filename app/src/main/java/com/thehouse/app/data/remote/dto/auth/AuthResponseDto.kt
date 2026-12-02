package com.thehouse.app.data.remote.dto.auth

import kotlinx.serialization.Serializable

/**
 * DTOs de autenticación del backend TheHouse.
 *
 * Solo se declaran los endpoints confirmados:
 * POST /api/v1/auth/register, POST /api/v1/auth/login, POST /api/v1/auth/logout.
 * La respuesta se modela de forma tolerante (campos opcionales) porque el
 * contrato detallado de respuesta aún no se capturó: no se inventan campos
 * obligatorios ni endpoints adicionales.
 */
/**
 * Contrato real confirmado del backend (POST /api/v1/auth/register):
 * body con EXACTAMENTE `email` y `password`. Campos extra NO permitidos:
 * no se envía `name` ni consentimientos (seman en la UI, no viajan al backend).
 */
@Serializable
data class RegisterRequestDto(
    val email: String,
    val password: String,
)

@Serializable
data class LoginRequestDto(
    val email: String,
    val password: String,
)

/**
 * Contrato real confirmado del backend (POST /api/v1/auth/refresh):
 * body con EXACTAMENTE `refreshToken`. Respuesta 200 con el mismo shape
 * que login: `accessToken`, `refreshToken` (rotación obligatoria),
 * `tokenType`, `expiresIn`. El cliente SIEMPRE reemplaza el refreshToken
 * anterior al recibir 200.
 */
@Serializable
data class RefreshRequestDto(
    val refreshToken: String,
)

/**
 * Contrato real confirmado del backend (GET /api/v1/users/me):
 * respuesta con EXACTAMENTE `id`, `email` y `createdAt`.
 * No se inventan `name`, `badge`, `landlordEnabled` ni `emailVerified`.
 */
@Serializable
data class CurrentUserDto(
    val id: String,
    val email: String,
    val createdAt: String,
    /** D19: aceptación legal vigente del usuario (puede ser null). */
    val legal: LegalAcceptanceDto? = null,
    val legalUpToDate: Boolean = true,
)

@Serializable
data class LegalAcceptanceDto(
    val termsVersion: String? = null,
    val privacyVersion: String? = null,
    val acceptedAt: String? = null,
)

/**
 * Respuesta tolerante de register/login/refresh.
 *
 * - `token`/`accessToken`: access token devuelto por el backend, si existe.
 * - `refreshToken`: si existe, se cifra (AES-GCM + Keystore) antes de persistir.
 * - `user`: objeto anidado opcional con los datos del usuario.
 * - `mfaRequired`/`mfaToken`: solo presentes en HTTP 202 (desafío MFA). NO son sesión.
 */
@Serializable
data class AuthResponseDto(
    val id: String? = null,
    val userId: String? = null,
    val name: String? = null,
    val displayName: String? = null,
    val email: String? = null,
    val token: String? = null,
    val accessToken: String? = null,
    val refreshToken: String? = null,
    /** Contrato real confirmado 2026-11-05: "Bearer". */
    val tokenType: String? = null,
    /** Contrato real confirmado 2026-11-05: 900 (segundos). */
    val expiresIn: Long? = null,
    val user: AuthUserDto? = null,
    /** D24 MFA: true cuando el login requiere segundo factor (HTTP 202). */
    val mfaRequired: Boolean? = null,
    /** D24 MFA: token temporal de desafío; NUNCA es accessToken. */
    val mfaToken: String? = null,
)

@Serializable
data class AuthUserDto(
    val id: String? = null,
    val userId: String? = null,
    val name: String? = null,
    val email: String? = null,
)

/**
 * RFC 9457 Problem Details (errores del backend, como los que retorna .NET 10).
 */
@Serializable
data class ProblemDetailsDto(
    val type: String? = null,
    val title: String? = null,
    val status: Int? = null,
    val detail: String? = null,
)
