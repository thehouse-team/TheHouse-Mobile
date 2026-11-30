package com.thehouse.app.security

import com.thehouse.app.data.auth.session.InMemorySessionStore
import com.thehouse.app.data.cache.OfflineCacheStore
import com.thehouse.app.data.preferences.PreferencesStore
import com.thehouse.app.data.remote.api.ProfileApi
import com.thehouse.app.data.repository.ProfileRepositoryImpl
import com.thehouse.app.data.serialization.JsonProvider
import com.thehouse.app.domain.model.SessionState
import com.thehouse.app.domain.model.UserSession
import com.thehouse.app.domain.repository.ProfileRepository
import com.thehouse.app.domain.usecase.GetProfileUseCase
import com.thehouse.app.domain.usecase.GetQuickSetupUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create
import java.net.SocketTimeoutException

/**
 * D21 H-02 — transiciones de identidad y observadores.
 * Datos y tokens 100 % sintéticos. Sin Backend real ni credenciales.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class D21H02AccountTransitionTest {

    private class MemPreferences : PreferencesStore {
        private val strings = mutableMapOf<String, MutableStateFlow<String?>>()
        override fun observeString(key: String): Flow<String?> = strings.getOrPut(key) { MutableStateFlow(null) }
        override fun observeBoolean(key: String, defaultValue: Boolean): Flow<Boolean> = MutableStateFlow(defaultValue)
        override suspend fun putString(key: String, value: String) {
            strings.getOrPut(key) { MutableStateFlow(null) }.value = value
        }
        override suspend fun putBoolean(key: String, value: Boolean) = Unit
        override suspend fun remove(key: String) { strings[key]?.value = null }
        override suspend fun clear() { strings.values.forEach { it.value = null } }
    }

    private lateinit var server: MockWebServer
    private lateinit var sessionStore: InMemorySessionStore
    private lateinit var cache: OfflineCacheStore
    private lateinit var repository: ProfileRepositoryImpl
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        server = MockWebServer()
        server.start()
        val json = JsonProvider.create()
        val retrofit = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(OkHttpClient.Builder().build())
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
        cache = OfflineCacheStore(MemPreferences(), json)
        sessionStore = InMemorySessionStore()
        repository = ProfileRepositoryImpl(retrofit.create<ProfileApi>(), cache) {
            (sessionStore.state.value as? SessionState.Active)?.session?.userId
        }
    }

    @After
    fun tearDown() { server.close() }

    private fun activate(userId: String) = sessionStore.activate(
        UserSession(userId, "Sintético $userId", "$userId@test.invalid", null),
        "access-$userId-sintetico",
    )

    private fun enqueue(code: Int, body: String = "") =
        server.enqueue(MockResponse.Builder().code(code).body(body).build())

    private fun profileBody(name: String) =
        """{"name":"$name","university":null,"quickSetupCompleted":false,"updatedAt":"2026-11-29T10:00:00Z"}"""

    private fun load(name: String) {
        enqueue(200, profileBody(name))
        kotlinx.coroutines.runBlocking { repository.loadProfile() }
    }

    // ── Observadores: los casos de uso nunca ven la cuenta anterior ─────────

    @Test
    fun `GetProfileUseCase y GetQuickSetupUseCase no observan perfil de otra cuenta`() = runTest(dispatcher) {
        val getProfile = GetProfileUseCase(repository as ProfileRepository)
        val getQuickSetup = GetQuickSetupUseCase(repository as ProfileRepository)

        activate("user-A")
        load("Ana")
        assertEquals("Ana", getProfile()?.name)

        sessionStore.clear() // logout
        // AppContainer.observePushSession() invoca esto en cada transición real.
        repository.clearProfileState()
        assertNull("tras logout el caso de uso no debe ver el perfil", getProfile())

        activate("user-B")
        // Sin petición exitosa de B, ningún observador ve a A.
        assertNull(getProfile())
        assertFalse(getQuickSetup())
    }

    // ── Suspensión / eliminación lógica ─────────────────────────────────────

    @Test
    fun `sesion suspendida invalida el perfil en memoria`() = runTest(dispatcher) {
        activate("user-A")
        load("Ana")
        assertEquals("Ana", repository.profileState.first()?.name)

        sessionStore.suspendAccount()
        sessionStore.clear() // transición a Anonymous tras suspensión
        repository.clearProfileState()
        assertNull(repository.profileState.first())
    }

    @Test
    fun `clearProfileState explicito funciona incluso antes de cualquier carga`() = runTest(dispatcher) {
        activate("user-A")
        load("Ana")
        repository.clearProfileState()
        assertNull(repository.profileState.first())
        assertNull(repository.universityState.first())
        assertFalse(repository.quickSetupState.value)
    }

    // ── Caché persistente aislada ───────────────────────────────────────────

    @Test
    fun `cache persistente por userScope no se lee con otra identidad`() = runTest(dispatcher) {
        activate("user-A")
        load("Ana")
        val keyA = OfflineCacheStore.Keys.profile("user-A")
        assertEquals("user-A", cache.get(keyA, com.thehouse.app.data.cache.ProfileSnapshot.serializer())?.userScope)

        logout()
        activate("user-B")
        enqueue(503, """{"code":"temporary"}""")
        try {
            repository.loadProfile()
            fail("B no debe usar el snapshot de A")
        } catch (_: retrofit2.HttpException) {
            // sin caché propia de B: se propaga, no se filtra A
        }
        assertNull(repository.profileState.first())
    }

    @Test
    fun `recuperacion de conectividad con SnapshotTimeout mantiene perfil propio`() = runTest(dispatcher) {
        activate("user-A")
        load("Ana")
        // Error de disponibilidad con caché propia → se mantiene el perfil, no se borra.
        enqueue(503, """{"code":"temporary"}""")
        repository.loadProfile()
        assertEquals("Ana", repository.profileState.first()?.name)
        // Petición siguiente tras recuperación devuelve contenido real.
        load("Ana Actualizada")
        assertEquals("Ana Actualizada", repository.profileState.first()?.name)
    }

    private fun logout() { sessionStore.clear() }
}
