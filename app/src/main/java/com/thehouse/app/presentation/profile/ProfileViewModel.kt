package com.thehouse.app.presentation.profile

import com.thehouse.app.domain.error.DomainError
import com.thehouse.app.domain.error.DomainException
import com.thehouse.app.domain.model.SessionState
import com.thehouse.app.domain.model.University
import com.thehouse.app.domain.model.UserProfile
import com.thehouse.app.domain.repository.MfaConfirm
import com.thehouse.app.domain.repository.MfaRepository
import com.thehouse.app.domain.repository.MfaSetup
import com.thehouse.app.domain.repository.MfaStatus
import com.thehouse.app.domain.repository.ProfileRepository
import com.thehouse.app.domain.usecase.GetProfileUseCase
import com.thehouse.app.domain.usecase.GetUniversitiesUseCase
import com.thehouse.app.domain.usecase.SelectUserUniversityUseCase
import com.thehouse.app.domain.usecase.UpdateProfileUseCase
import com.thehouse.app.presentation.auth.mfa.toMfaErrorText
import com.thehouse.app.presentation.common.BaseViewModel
import com.thehouse.app.presentation.common.UiEffect
import com.thehouse.app.presentation.common.UiEvent
import com.thehouse.app.presentation.common.toSafeUiMessage
import com.thehouse.app.profile.flow.ProfileFlowLogger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.StateFlow

/**
 * Estado de la pantalla de perfil.
 *
 * Solo expone datos reales del contrato D11: nombre, universidad y el flag de
 * Quick Setup. El correo se lee de la sesión activa (dato real de identidad),
 * nunca de tokens ni identificadores técnicos.
 */
data class ProfileUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val profile: UserProfile? = null,
    val email: String? = null,
    val nameDraft: String = "",
    val isEditingName: Boolean = false,
    val isSavingName: Boolean = false,
    val isSavingUniversity: Boolean = false,
    val universities: List<University> = emptyList(),
    val universitiesLoading: Boolean = false,
    val universitiesError: String? = null,
    val showUniversityPicker: Boolean = false,
    val message: String? = null,
    val actionError: String? = null,
    // D24 MFA
    val mfaStatus: MfaStatus? = null,
    val mfaLoading: Boolean = false,
    val mfaError: String? = null,
    val mfaPassword: String = "",
    val mfaCode: String = "",
    val mfaSetup: MfaSetup? = null,
    val mfaRecoveryCodes: List<String>? = null,
    val mfaShowDisable: Boolean = false,
) {
    val quickSetupCompleted: Boolean
        get() = profile?.quickSetupCompleted == true
}

sealed interface ProfileEvent : UiEvent {
    data object Load : ProfileEvent
    data object Retry : ProfileEvent
    data object EditName : ProfileEvent
    data object CancelEditName : ProfileEvent
    data class NameChanged(val value: String) : ProfileEvent
    data object SaveName : ProfileEvent
    data object OpenUniversityPicker : ProfileEvent
    data object DismissUniversityPicker : ProfileEvent
    data class SelectUniversity(val universityId: String) : ProfileEvent
    data object RetryUniversities : ProfileEvent
    data object ClearMessages : ProfileEvent
    // D24 MFA
    data object LoadMfaStatus : ProfileEvent
    data class MfaPasswordChanged(val value: String) : ProfileEvent
    data class MfaCodeChanged(val value: String) : ProfileEvent
    data object MfaSetupRequested : ProfileEvent
    data object MfaConfirmRequested : ProfileEvent
    data object MfaDisableRequested : ProfileEvent
    data object MfaShowDisable : ProfileEvent
    data object MfaHideDisable : ProfileEvent
    data object MfaClearRecoveryCodes : ProfileEvent
}

/** Efectos one-shot del perfil (D19: 401 definitivo → login). */
sealed interface ProfileEffect : UiEffect {
    data object RequireLogin : ProfileEffect
}

class ProfileViewModel(
    private val profileRepository: ProfileRepository,
    private val getProfile: GetProfileUseCase,
    private val updateProfile: UpdateProfileUseCase,
    private val selectUserUniversity: SelectUserUniversityUseCase,
    private val getUniversities: GetUniversitiesUseCase,
    private val sessionState: StateFlow<SessionState>,
    private val mfaRepository: MfaRepository? = null,
) : BaseViewModel<ProfileUiState, ProfileEvent, ProfileEffect>(ProfileUiState()) {

    init {
        launch {
            sessionState.collect { state ->
                val email = (state as? SessionState.Active)?.session?.email
                updateState { it.copy(email = email) }
            }
        }
    }

    override fun onEvent(event: ProfileEvent) {
        when (event) {
            ProfileEvent.Load,
            ProfileEvent.Retry -> load()

            ProfileEvent.EditName -> updateState {
                it.copy(
                    isEditingName = true,
                    nameDraft = it.profile?.name.orEmpty(),
                    message = null,
                    actionError = null,
                )
            }

            ProfileEvent.CancelEditName -> updateState {
                it.copy(
                    isEditingName = false,
                    nameDraft = it.profile?.name.orEmpty(),
                    actionError = null,
                )
            }

            is ProfileEvent.NameChanged -> updateState {
                it.copy(nameDraft = event.value, actionError = null, message = null)
            }

            ProfileEvent.SaveName -> saveName()

            ProfileEvent.OpenUniversityPicker -> {
                updateState {
                    it.copy(
                        showUniversityPicker = true,
                        message = null,
                        actionError = null,
                    )
                }
                if (uiState.value.universities.isEmpty() && !uiState.value.universitiesLoading) {
                    loadUniversities()
                }
            }

            ProfileEvent.DismissUniversityPicker -> updateState {
                it.copy(showUniversityPicker = false)
            }

            is ProfileEvent.SelectUniversity -> selectUniversity(event.universityId)

            ProfileEvent.RetryUniversities -> loadUniversities()

            ProfileEvent.ClearMessages -> updateState {
                it.copy(message = null, actionError = null)
            }
            ProfileEvent.LoadMfaStatus -> loadMfaStatus()
            is ProfileEvent.MfaPasswordChanged -> updateState { it.copy(mfaPassword = event.value, mfaError = null) }
            is ProfileEvent.MfaCodeChanged -> updateState { it.copy(mfaCode = event.value.filter { c -> c.isDigit() }.take(8), mfaError = null) }
            ProfileEvent.MfaSetupRequested -> setupMfa()
            ProfileEvent.MfaConfirmRequested -> confirmMfa()
            ProfileEvent.MfaDisableRequested -> disableMfa()
            ProfileEvent.MfaShowDisable -> updateState { it.copy(mfaShowDisable = true, mfaError = null) }
            ProfileEvent.MfaHideDisable -> updateState { it.copy(mfaShowDisable = false, mfaPassword = "", mfaCode = "", mfaError = null) }
            ProfileEvent.MfaClearRecoveryCodes -> updateState { it.copy(mfaRecoveryCodes = null) }
        }
    }

    private fun load() {
        ProfileFlowLogger.loadStart()
        updateState {
            it.copy(
                isLoading = true,
                error = null,
                message = null,
                actionError = null,
            )
        }
        ProfileFlowLogger.state("Loading")
        launch {
            try {
                ProfileFlowLogger.requestStart()
                profileRepository.loadProfile()
                val profile = getProfile()
                ProfileFlowLogger.deserializationResult("success")
                ProfileFlowLogger.mappingResult("success")
                updateState {
                    it.copy(
                        isLoading = false,
                        profile = profile,
                        nameDraft = profile?.name.orEmpty(),
                        isEditingName = false,
                        error = null,
                    )
                }
                ProfileFlowLogger.state("Content")
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (throwable: Throwable) {
                val unauthorized = (throwable as? DomainException)?.error == DomainError.Unauthorized
                if (throwable is kotlinx.serialization.SerializationException) {
                    ProfileFlowLogger.deserializationResult("error")
                }
                ProfileFlowLogger.exception(throwable, "load")
                updateState {
                    it.copy(
                        isLoading = false,
                        // D19: un 401 definitivo NO es un error genérico; la UI
                        // navega a Login mediante el efecto RequireLogin.
                        error = if (unauthorized) null else throwable.toSafeUiMessage(),
                    )
                }
                ProfileFlowLogger.state(if (unauthorized) "RequiresAuth" else "Error")
                if (unauthorized) sendEffect(ProfileEffect.RequireLogin)
            }
        }
        loadUniversities()
    }

    private fun loadUniversities() {
        if (uiState.value.universitiesLoading) return
        updateState { it.copy(universitiesLoading = true, universitiesError = null) }
        launch {
            getUniversities(page = 1, pageSize = MAX_UNIVERSITIES).fold(
                onSuccess = { paged ->
                    updateState {
                        it.copy(
                            universities = paged.items,
                            universitiesLoading = false,
                            universitiesError = null,
                        )
                    }
                },
                onFailure = { throwable ->
                    updateState {
                        it.copy(
                            universitiesLoading = false,
                            universitiesError = throwable.toSafeUiMessage(),
                        )
                    }
                },
            )
        }
    }

    private fun saveName() {
        val current = uiState.value
        if (current.isSavingName) return
        val trimmed = current.nameDraft.trim()
        if (trimmed == current.profile?.name.orEmpty()) {
            updateState {
                it.copy(
                    isEditingName = false,
                    actionError = null,
                    message = null,
                )
            }
            return
        }
        updateState {
            it.copy(
                isSavingName = true,
                message = null,
                actionError = null,
            )
        }
        launch {
            try {
                updateProfile(trimmed.ifBlank { null })
                val profile = getProfile() ?: current.profile
                updateState {
                    it.copy(
                        isSavingName = false,
                        isEditingName = false,
                        profile = profile,
                        nameDraft = profile?.name.orEmpty(),
                        message = "Perfil actualizado.",
                    )
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (throwable: Throwable) {
                updateState {
                    it.copy(
                        isSavingName = false,
                        actionError = throwable.toSafeUiMessage(),
                    )
                }
            }
        }
    }

    private fun selectUniversity(universityId: String) {
        val current = uiState.value
        if (current.isSavingUniversity) return
        updateState {
            it.copy(
                isSavingUniversity = true,
                message = null,
                actionError = null,
            )
        }
        launch {
            try {
                selectUserUniversity(universityId)
                val profile = getProfile() ?: current.profile
                updateState {
                    it.copy(
                        isSavingUniversity = false,
                        showUniversityPicker = false,
                        profile = profile,
                        message = "Universidad actualizada.",
                    )
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (throwable: Throwable) {
                updateState {
                    it.copy(
                        isSavingUniversity = false,
                        actionError = throwable.toSafeUiMessage(),
                    )
                }
            }
        }
    }

    private fun loadMfaStatus() {
        val repo = mfaRepository ?: return
        updateState { it.copy(mfaLoading = true, mfaError = null) }
        launch {
            repo.status().fold(
                onSuccess = { status -> updateState { it.copy(mfaLoading = false, mfaStatus = status) } },
                onFailure = { e -> updateState { it.copy(mfaLoading = false, mfaError = e.toMfaErrorText()) } },
            )
        }
    }

    private fun setupMfa() {
        val repo = mfaRepository ?: return
        val pwd = uiState.value.mfaPassword
        if (pwd.isBlank()) {
            updateState { it.copy(mfaError = "Ingresa tu contraseña para continuar.") }
            return
        }
        updateState { it.copy(mfaLoading = true, mfaError = null) }
        launch {
            repo.setup(pwd).fold(
                onSuccess = { setup: MfaSetup ->
                    updateState { it.copy(mfaLoading = false, mfaSetup = setup, mfaPassword = "", mfaCode = "") }
                },
                onFailure = { e -> updateState { it.copy(mfaLoading = false, mfaError = e.toMfaErrorText()) } },
            )
        }
    }

    private fun confirmMfa() {
        val repo = mfaRepository ?: return
        val code = uiState.value.mfaCode.trim()
        if (code.isBlank()) {
            updateState { it.copy(mfaError = "Ingresa el código de tu autenticador.") }
            return
        }
        updateState { it.copy(mfaLoading = true, mfaError = null) }
        launch {
            repo.confirm(code).fold(
                onSuccess = { confirm: MfaConfirm ->
                    updateState {
                        it.copy(
                            mfaLoading = false,
                            mfaSetup = null,
                            mfaCode = "",
                            mfaRecoveryCodes = confirm.recoveryCodes,
                            mfaStatus = MfaStatus(enabled = confirm.enabled, enabledAt = confirm.enabledAt, recoveryCodesLeft = confirm.recoveryCodes.size, required = it.mfaStatus?.required == true),
                            message = "Autenticación en dos pasos activada.",
                        )
                    }
                },
                onFailure = { e -> updateState { it.copy(mfaLoading = false, mfaError = e.toMfaErrorText()) } },
            )
        }
    }

    private fun disableMfa() {
        val repo = mfaRepository ?: return
        val pwd = uiState.value.mfaPassword
        val code = uiState.value.mfaCode.trim()
        if (pwd.isBlank() || code.isBlank()) {
            updateState { it.copy(mfaError = "Ingresa tu contraseña y el código para desactivar MFA.") }
            return
        }
        updateState { it.copy(mfaLoading = true, mfaError = null) }
        launch {
            repo.disable(pwd, code).fold(
                onSuccess = {
                    updateState {
                        it.copy(
                            mfaLoading = false,
                            mfaShowDisable = false,
                            mfaPassword = "",
                            mfaCode = "",
                            mfaSetup = null,
                            mfaStatus = it.mfaStatus?.copy(enabled = false) ?: MfaStatus(false, null, 0, false),
                            message = "Autenticación en dos pasos desactivada.",
                        )
                    }
                },
                onFailure = { e -> updateState { it.copy(mfaLoading = false, mfaError = e.toMfaErrorText()) } },
            )
        }
    }

    private companion object {
        /** pageSize máximo confirmado por el contrato de universidades. */
        const val MAX_UNIVERSITIES = 50
    }
}
