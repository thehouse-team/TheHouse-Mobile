package com.thehouse.app.data.auth.repository

import com.thehouse.app.data.auth.session.InMemorySessionStore
import com.thehouse.app.data.auth.storage.SessionTokenStorage
import com.thehouse.app.data.remote.api.AuthApi
import com.thehouse.app.data.serialization.JsonProvider
import com.thehouse.app.domain.model.SessionState
import com.thehouse.app.domain.repository.LoginOutcome
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import okhttp3.MediaType.Companion.toMediaType
import java.util.concurrent.TimeUnit

class AuthRepositoryMfaTest {

    private lateinit var server: MockWebServer
    private lateinit var repository: AuthRepositoryImpl
    private lateinit var sessionStore: InMemorySessionStore
    private lateinit var refreshStorage: InMemoryTokenStorage

    private class InMemoryTokenStorage : SessionTokenStorage {
        private var bytes: ByteArray? = null
        override suspend fun writeRefreshToken(token: ByteArray) { bytes = token.copyOf() }
        override suspend fun readRefreshToken(): ByteArray? = bytes?.copyOf()
        override suspend fun clear() { bytes = null }
    }

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        sessionStore = InMemorySessionStore()
        refreshStorage = InMemoryTokenStorage()
        val json = JsonProvider.create()
        val api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(OkHttpClient.Builder().readTimeout(5, TimeUnit.SECONDS).build())
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(AuthApi::class.java)
        repository = AuthRepositoryImpl(api, sessionStore, refreshStorage)
    }

    @After fun tearDown() { server.close() }

    @Test
    fun `login 202 devuelve MfaRequired y no crea sesion`() = runTest {
        server.enqueue(MockResponse.Builder().code(202).addHeader("Content-Type", "application/json")
            .body("""{"mfaRequired":true,"mfaToken":"temp-123","expiresIn":300}""").build())
        val result = repository.login("u@c.mx", "Password123!")
        assertTrue(result.isSuccess)
        val outcome = result.getOrThrow()
        assertTrue(outcome is LoginOutcome.MfaRequired)
        val challenge = (outcome as LoginOutcome.MfaRequired).challenge
        assertEquals("temp-123", challenge.mfaToken)
        assertEquals(300, challenge.expiresIn)
        assertTrue(sessionStore.state.value is SessionState.Anonymous)
        assertEquals(null, sessionStore.accessToken)
        assertEquals(null, refreshStorage.readRefreshToken())
    }

    @Test
    fun `login 200 mantiene flujo autenticado`() = runTest {
        server.enqueue(MockResponse.Builder().code(200).addHeader("Content-Type", "application/json")
            .body("""{"accessToken":"a1","refreshToken":"r1","tokenType":"Bearer","expiresIn":900}""").build())
        server.enqueue(MockResponse.Builder().code(200).addHeader("Content-Type", "application/json")
            .body("""{"id":"u1","email":"u@c.mx","createdAt":"2026-01-01T00:00:00Z"}""").build())
        val result = repository.login("u@c.mx", "Password123!")
        assertTrue(result.getOrThrow() is LoginOutcome.Authenticated)
        assertTrue(sessionStore.state.value is SessionState.Active)
    }
}
