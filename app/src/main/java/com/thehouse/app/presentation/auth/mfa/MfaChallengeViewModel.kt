package com.thehouse.app.presentation.auth.mfa

import com.thehouse.app.domain.model.UserSession
import com.thehouse.app.domain.repository.MfaChallenge
import com.thehouse.app.domain.repository.MfaException
import com.thehouse.app.domain.repository.MfaRepository
import com.thehouse.app.presentation.common.BaseViewModel
import com.thehouse.app.presentation.common.UiEffect
import com.thehouse.app.presentation.common.UiEvent
import kotlinx.coroutines.launch

data class MfaChallengeUiState(
    val code: String = "",
    val recoveryCode: String = "",
    val useRecoveryCode: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val expiresInSeconds: Int = 300,
)

sealed interface MfaChallengeEvent : UiEvent {
    data class CodeChanged(val value: String) : MfaChallengeEvent
    data class RecoveryCodeChanged(val value: String) : MfaChallengeEvent
    data object ToggleRecoveryCode : MfaChallengeEvent
    data object Submit : MfaChallengeEvent
    data object Cancel : MfaChallengeEvent
}

sealed interface MfaChallengeEffect : UiEffect {
    data object NavigateHome : MfaChallengeEffect
    data object BackToLogin : MfaChallengeEffect
}

class MfaChallengeViewModel(
    private val challenge: MfaChallenge,
    private val mfaRepository: MfaRepository,
) : BaseViewModel<MfaChallengeUiState, MfaChallengeEvent, MfaChallengeEffect>(
    MfaChallengeUiState(expiresInSeconds = challenge.expiresIn),
) {

    override fun onEvent(event: MfaChallengeEvent) {
        when (event) {
            is MfaChallengeEvent.CodeChanged -> updateState {
                it.copy(code = event.value.filter { c -> c.isDigit() }.take(8), error = null)
            }
            is MfaChallengeEvent.RecoveryCodeChanged -> updateState {
                it.copy(recoveryCode = event.value.trim().take(64), error = null)
            }
            MfaChallengeEvent.ToggleRecoveryCode -> updateState {
                it.copy(useRecoveryCode = !it.useRecoveryCode, error = null)
            }
            MfaChallengeEvent.Submit -> submit()
            MfaChallengeEvent.Cancel -> sendEffect(MfaChallengeEffect.BackToLogin)
        }
    }

    private fun submit() {
        val current = uiState.value
        if (current.isLoading) return
        val code = if (current.useRecoveryCode) null else current.code.trim()
        val recovery = if (current.useRecoveryCode) current.recoveryCode.trim() else null
        if (!current.useRecoveryCode && code.isNullOrBlank()) {
            updateState { it.copy(error = "Ingresa el código de verificación.") }
            return
        }
        if (current.useRecoveryCode && recovery.isNullOrBlank()) {
            updateState { it.copy(error = "Ingresa un código de recuperación.") }
            return
        }
        updateState { it.copy(isLoading = true, error = null) }
        launch {
            mfaRepository.verify(challenge.mfaToken, code, recovery).fold(
                onSuccess = { _: UserSession? ->
                    updateState { it.copy(isLoading = false) }
                    sendEffect(MfaChallengeEffect.NavigateHome)
                },
                onFailure = { failure ->
                    updateState { it.copy(isLoading = false, error = failure.toMfaErrorText()) }
                },
            )
        }
    }
}

fun Throwable.toMfaErrorText(): String {
    val mfa = this as? MfaException
    return when (mfa?.code) {
        401, 410 -> "El código o el desafío no es válido. Verifica e intenta de nuevo."
        429 -> "Demasiados intentos. Espera un momento antes de volver a intentar."
        503 -> "El servicio no está disponible temporalmente. Intenta más tarde."
        400 -> "La solicitud no es válida. Verifica el código ingresado."
        else -> "No se pudo verificar el código. Intenta de nuevo."
    }
}
