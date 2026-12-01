package com.thehouse.app.presentation.auth.mfa

import com.thehouse.app.domain.model.UserSession
import com.thehouse.app.domain.repository.MfaChallenge
import com.thehouse.app.domain.repository.MfaConfirm
import com.thehouse.app.domain.repository.MfaException
import com.thehouse.app.domain.repository.MfaRepository
import com.thehouse.app.domain.repository.MfaSetup
import com.thehouse.app.domain.repository.MfaStatus
import com.thehouse.app.testutil.TestMainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MfaChallengeViewModelTest {

    @get:Rule val mainDispatcherRule = TestMainDispatcherRule(kotlinx.coroutines.test.StandardTestDispatcher())

    private class FakeMfaRepository(
        var verifyResult: Result<UserSession?> = Result.success(UserSession("u1", "n", "e@e.com")),
    ) : MfaRepository {
        var lastMfaToken: String? = null
        var lastCode: String? = null
        var lastRecovery: String? = null
        override suspend fun verify(mfaToken: String, code: String?, recoveryCode: String?): Result<UserSession?> {
            lastMfaToken = mfaToken
            lastCode = code
            lastRecovery = recoveryCode
            return verifyResult
        }
        override suspend fun setup(password: String?): Result<MfaSetup> = Result.failure(MfaException("x"))
        override suspend fun confirm(code: String): Result<MfaConfirm> = Result.failure(MfaException("x"))
        override suspend fun status(): Result<MfaStatus> = Result.failure(MfaException("x"))
        override suspend fun disable(password: String?, code: String?): Result<Unit> = Result.failure(MfaException("x"))
    }

    private val challenge = MfaChallenge(mfaRequired = true, mfaToken = "temp-token", expiresIn = 300)

    @Test
    fun `verificacion exitosa navega a home`() = runTest {
        val repo = FakeMfaRepository()
        val vm = MfaChallengeViewModel(challenge, repo)
        vm.onEvent(MfaChallengeEvent.CodeChanged("123456"))
        vm.onEvent(MfaChallengeEvent.Submit)
        advanceUntilIdle()
        assertEquals(MfaChallengeEffect.NavigateHome, vm.effects.first())
        assertEquals("temp-token", repo.lastMfaToken)
        assertEquals("123456", repo.lastCode)
    }

    @Test
    fun `codigo incorrecto 401 muestra error y no navega`() = runTest {
        val repo = FakeMfaRepository(Result.failure(MfaException("mfa_verify_failed:401", 401)))
        val vm = MfaChallengeViewModel(challenge, repo)
        vm.onEvent(MfaChallengeEvent.CodeChanged("000000"))
        vm.onEvent(MfaChallengeEvent.Submit)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.error?.contains("válido") == true)
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun `429 muestra mensaje de espera`() = runTest {
        val repo = FakeMfaRepository(Result.failure(MfaException("mfa_verify_failed:429", 429)))
        val vm = MfaChallengeViewModel(challenge, repo)
        vm.onEvent(MfaChallengeEvent.CodeChanged("123456"))
        vm.onEvent(MfaChallengeEvent.Submit)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.error?.contains("Demasiados intentos") == true)
    }

    @Test
    fun `503 muestra servicio no disponible`() = runTest {
        val repo = FakeMfaRepository(Result.failure(MfaException("mfa_verify_failed:503", 503)))
        val vm = MfaChallengeViewModel(challenge, repo)
        vm.onEvent(MfaChallengeEvent.CodeChanged("123456"))
        vm.onEvent(MfaChallengeEvent.Submit)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.error?.contains("no está disponible") == true)
    }

    @Test
    fun `recovery code se envia como recoveryCode`() = runTest {
        val repo = FakeMfaRepository()
        val vm = MfaChallengeViewModel(challenge, repo)
        vm.onEvent(MfaChallengeEvent.ToggleRecoveryCode)
        vm.onEvent(MfaChallengeEvent.RecoveryCodeChanged("ABCD-EFGH"))
        vm.onEvent(MfaChallengeEvent.Submit)
        advanceUntilIdle()
        assertEquals(null, repo.lastCode)
        assertEquals("ABCD-EFGH", repo.lastRecovery)
    }

    @Test
    fun `cancelar vuelve a login`() = runTest {
        val vm = MfaChallengeViewModel(challenge, FakeMfaRepository())
        vm.onEvent(MfaChallengeEvent.Cancel)
        advanceUntilIdle()
        assertEquals(MfaChallengeEffect.BackToLogin, vm.effects.first())
    }

    @Test
    fun `desafio expirado 410 muestra error y no navega`() = runTest {
        val repo = FakeMfaRepository(Result.failure(MfaException("mfa_verify_failed:410", 410)))
        val vm = MfaChallengeViewModel(challenge, repo)
        vm.onEvent(MfaChallengeEvent.CodeChanged("123456"))
        vm.onEvent(MfaChallengeEvent.Submit)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.error?.contains("válido") == true)
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun `doble submit no dispara segunda verificacion`() = runTest {
        var calls = 0
        val repo = object : MfaRepository {
            override suspend fun verify(mfaToken: String, code: String?, recoveryCode: String?): Result<UserSession?> {
                calls++
                return Result.success(UserSession("u1", "n", "e@e.com"))
            }
            override suspend fun setup(password: String?): Result<MfaSetup> = Result.failure(MfaException("x"))
            override suspend fun confirm(code: String): Result<MfaConfirm> = Result.failure(MfaException("x"))
            override suspend fun status(): Result<MfaStatus> = Result.failure(MfaException("x"))
            override suspend fun disable(password: String?, code: String?): Result<Unit> = Result.failure(MfaException("x"))
        }
        val vm = MfaChallengeViewModel(challenge, repo)
        vm.onEvent(MfaChallengeEvent.CodeChanged("123456"))
        vm.onEvent(MfaChallengeEvent.Submit)
        vm.onEvent(MfaChallengeEvent.Submit)
        advanceUntilIdle()
        assertEquals(1, calls)
    }
}
