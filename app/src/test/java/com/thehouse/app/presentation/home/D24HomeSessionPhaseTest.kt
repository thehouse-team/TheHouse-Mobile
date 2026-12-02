package com.thehouse.app.presentation.home

import com.thehouse.app.domain.model.SessionState
import com.thehouse.app.domain.model.University
import com.thehouse.app.domain.model.UserSession
import com.thehouse.app.domain.repository.AuthRepository
import com.thehouse.app.domain.repository.LoginOutcome
import com.thehouse.app.domain.usecase.LogoutUseCase
import com.thehouse.app.testutil.TestMainDispatcherRule
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * D24 P0 — restauración sin contenido Guest/DEMO transitorio.
 *
 * Ejercita el [HomeViewModel] REAL (no un HomeUiState prefabricado):
 * sesión + perfil async, perfil lento, universidad pendiente, usuario
 * autenticado sin universidad, invitado legítimo, error temporal.
 */
class D24HomeSessionPhaseTest {

    @get:Rule
    val mainDispatcherRule = TestMainDispatcherRule(StandardTestDispatcher())

    private class FakeAuthRepository : AuthRepository {
        private val state = MutableStateFlow<SessionState>(SessionState.Anonymous)
        override val session: StateFlow<SessionState> = state
        override suspend fun register(name: String, email: String, password: String, acceptedTerms: Boolean, acceptedPrivacy: Boolean): Result<UserSession?> = Result.success(null)
        override suspend fun login(email: String, password: String): Result<LoginOutcome> = Result.success(LoginOutcome.Authenticated(null))
        override suspend fun logout(): Result<Unit> = Result.success(Unit)
        override suspend fun refreshAccessToken(): Result<String?> = Result.success(null)
        override suspend fun getCurrentUser(): Result<UserSession?> = Result.success(null)
        override suspend fun restoreSession(): Result<UserSession?> = Result.success(null)
    }

    private fun active(userId: String = "u1", name: String = "Carlos") =
        SessionState.Active(UserSession(userId = userId, displayName = name, email = "c@correo.mx"))

    private fun vm(
        session: MutableStateFlow<SessionState>,
        restoring: MutableStateFlow<Boolean> = MutableStateFlow(false),
        profileUniversity: MutableStateFlow<University?> = MutableStateFlow(null),
        refreshProfile: suspend () -> Unit = {},
    ) = HomeViewModel(
        logoutUseCase = LogoutUseCase(FakeAuthRepository()),
        sessionState = session,
        profileUniversityState = profileUniversity,
        refreshProfile = refreshProfile,
        sessionRestoring = restoring,
    )

    @Test
    fun `mientras se restaura no se marca Guest ni se afirma falta de universidad`() = runTest {
        val session = MutableStateFlow<SessionState>(SessionState.Anonymous)
        val restoring = MutableStateFlow(true)
        val viewModel = vm(session, restoring)

        runCurrent()

        val s = viewModel.uiState.value
        assertEquals(HomeSessionPhase.RESTORING, s.sessionPhase)
        assertFalse(s.sessionResolved)
        assertFalse(s.isGuest)
        assertFalse(s.isAuthenticated)
        assertEquals(HomeUniversityPhase.LOADING, s.universityPhase)
    }

    @Test
    fun `sesion y perfil async no renderizan Guest transitorio`() = runTest {
        val session = MutableStateFlow<SessionState>(SessionState.Anonymous)
        val restoring = MutableStateFlow(true)
        val profile = MutableStateFlow<University?>(null)
        val gate = CompletableDeferred<Unit>()
        val viewModel = vm(session, restoring, profile, refreshProfile = { gate.await() })

        runCurrent()
        assertEquals(HomeSessionPhase.RESTORING, viewModel.uiState.value.sessionPhase)

        // Sesión se restaura a Active; perfil todavía cargando.
        session.value = active()
        restoring.value = false
        runCurrent()
        assertEquals(HomeSessionPhase.AUTHENTICATED, viewModel.uiState.value.sessionPhase)
        assertTrue(viewModel.uiState.value.sessionResolved)
        assertFalse(viewModel.uiState.value.isGuest)
        assertEquals(HomeUniversityPhase.LOADING, viewModel.uiState.value.universityPhase)

        // Perfil lento llega; universidad disponible.
        gate.complete(Unit)
        profile.value = University(id = "uni-1", code = "UNAM", name = "UNAM", city = "CDMX", country = "MX", createdAt = "")
        runCurrent()
        assertEquals(HomeUniversityPhase.AVAILABLE, viewModel.uiState.value.universityPhase)
        assertEquals("uni-1", viewModel.uiState.value.selectedUniversityId)
    }

    @Test
    fun `usuario autenticado realmente sin universidad`() = runTest {
        val session = MutableStateFlow<SessionState>(active())
        val viewModel = vm(session, restoring = MutableStateFlow(false))
        runCurrent()
        assertEquals(HomeSessionPhase.AUTHENTICATED, viewModel.uiState.value.sessionPhase)
        assertEquals(HomeUniversityPhase.NONE, viewModel.uiState.value.universityPhase)
        assertFalse(viewModel.uiState.value.isGuest)
    }

    @Test
    fun `invitado legitimo`() = runTest {
        val session = MutableStateFlow<SessionState>(SessionState.Anonymous)
        val viewModel = vm(session, restoring = MutableStateFlow(false))
        runCurrent()
        assertEquals(HomeSessionPhase.GUEST, viewModel.uiState.value.sessionPhase)
        assertTrue(viewModel.uiState.value.isGuest)
        assertTrue(viewModel.uiState.value.sessionResolved)
    }

    @Test
    fun `aislamiento al cambiar de cuenta no mezcla identidad`() = runTest {
        val session = MutableStateFlow<SessionState>(active("u1", "Ana"))
        val viewModel = vm(session, restoring = MutableStateFlow(false))
        runCurrent()
        assertEquals(HomeSessionPhase.AUTHENTICATED, viewModel.uiState.value.sessionPhase)

        session.value = active("u2", "Beto")
        runCurrent()
        assertTrue(viewModel.uiState.value.isAuthenticated)
        // No se hereda universidad de la cuenta anterior.
        assertEquals(null, viewModel.uiState.value.selectedUniversityId)
    }
}
