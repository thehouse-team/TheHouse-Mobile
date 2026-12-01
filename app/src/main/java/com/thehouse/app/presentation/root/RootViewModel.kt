package com.thehouse.app.presentation.root

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.thehouse.app.di.AppContainer
import com.thehouse.app.domain.model.SessionState
import com.thehouse.app.presentation.navigation.AppRoutes
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * MVVM + UDF: decisión de la pantalla inicial según sesión y onboarding.
 *
 * Reglas U2 + D3 (sesión persistente) + D4 (Guest):
 * - Active + onboarding pendiente → Onboarding (3 pantallas → bienvenida → inicio).
 * - Active + onboarding completado → Home (shell con bottom nav).
 * - Anonymous + onboarding completado (clave local, p. ej. tras Omitir)
 *   → Home como Guest (inicio/explorar/smart_match; favoritos con muro).
 * - Anonymous + onboarding pendiente → Onboarding (primer uso; Inicia sesión
 *   sigue disponible dentro del onboarding).
 * - D3: al iniciar, `RootViewModel` dispara UNA restauración de sesión
 *   (refresh 200 + /me 200 → Active; refresh 401 / sin refresh → Anonymous).
 *   No se inventa sesión offline. Logout → caída a Guest/Onboarding
 *   según la marca local (sin forzar Login); las acciones protegidas
 *   llevan a Login explícitamente.
 */
data class RootUiState(
    val isResolving: Boolean = true,
    val targetRoute: String? = null,
    val isLoggingOut: Boolean = false,
    /** Destino protegido solicitado por un invitado; se consume tras login exitoso. */
    val pendingAfterLogin: String? = null,
)

class RootViewModel(
    container: AppContainer,
) : ViewModel() {

    private val session = container.sessionStore.state
    private val onboardingRepository = container.onboardingRepository
    private val restoreSession = container.restoreSession
    private val logout = container.logout

    private val mutableState = MutableStateFlow(RootUiState())
    val state: StateFlow<RootUiState> = mutableState.asStateFlow()

    /**
     * NV-15: tras eliminar la cuenta, la sesión cae a Anonymous. El root debe
     * llevar a Login (no a Home como Guest) y la sesión no debe restaurarse.
     */
    private var accountDeleted = false
    private var restoreFinished = false

    init {
        viewModelScope.launch {
            // Restauración silenciosa al arranque. Mientras no termina, un
            // SessionState.Anonymous inicial no debe interpretarse como Guest.
            runCatching { restoreSession() }
            restoreFinished = true
            resolve(session.value)
        }
    }

    fun collect(sessionFlow: Flow<SessionState>) {
        viewModelScope.launch {
            sessionFlow.collect { value ->
                if (value is SessionState.Active || restoreFinished) {
                    resolve(value)
                }
            }
        }
    }

    /** Acción protegida iniciada como invitado: recordar destino tras autenticarse. */
    fun setPendingAfterLogin(route: String) {
        mutableState.update { it.copy(pendingAfterLogin = route) }
    }

    /** Devuelve y limpia el destino pendiente (una sola navegación). */
    fun consumePendingAfterLogin(): String? {
        val route = mutableState.value.pendingAfterLogin
        if (route != null) mutableState.update { it.copy(pendingAfterLogin = null) }
        return route
    }

    /** Llamado por la UI cuando el Backend confirmó la eliminación de cuenta. */
    fun onAccountDeleted() {
        accountDeleted = true
        updateTarget(AppRoutes.login.route)
    }

    private suspend fun resolve(value: SessionState) {
        if (accountDeleted) {
            accountDeleted = false
            if (value is SessionState.Anonymous) {
                updateTarget(AppRoutes.login.route)
                return
            }
            // Si el usuario vuelve a autenticarse, se retoma la decisión normal.
        }
        if (value is SessionState.Suspended) {
            // Pantalla global, sin navegar a Login ni destruir la sesión.
            mutableState.update { it.copy(isResolving = false) }
            return
        }
        val userKeyDerived = onboardingRepository.keyFor(sessionUserId(value))
        when (value) {
            SessionState.Anonymous -> {
                // Guest: si ya se completó/omitió el onboarding local, el
                // shell de Home abre sin exigir cuenta. Si es primer uso,
                // el onboarding ofrece Omitir (Guest) o Inicia sesión.
                val guestCompleted = runCatching {
                    onboardingRepository.isCompleted(onboardingRepository.keyFor(null))
                }.getOrDefault(false)
                updateTarget(
                    if (guestCompleted) AppRoutes.home.route else AppRoutes.onboarding.route,
                )
            }
            is SessionState.Active -> {
                val completed = runCatching {
                    onboardingRepository.isCompleted(userKeyDerived)
                }.getOrDefault(false)
                val target = if (completed) AppRoutes.home.route else AppRoutes.onboarding.route
                updateTarget(target)
            }
            is SessionState.Suspended -> Unit
        }
    }

    fun logoutSuspendedAccount() {
        if (session.value !is SessionState.Suspended || state.value.isLoggingOut) return
        mutableState.update { it.copy(isLoggingOut = true) }
        viewModelScope.launch {
            try {
                logout()
            } finally {
                mutableState.update { it.copy(isLoggingOut = false) }
            }
        }
    }

    fun sessionUserId(state: SessionState): String? =
        (state as? SessionState.Active)?.session?.userId

    fun userId(): String? = sessionUserId(session.value)

    private fun updateTarget(route: String) {
        mutableState.update { it.copy(isResolving = false, targetRoute = route) }
    }
}
