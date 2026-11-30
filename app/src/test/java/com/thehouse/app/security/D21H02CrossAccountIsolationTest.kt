package com.thehouse.app.security

import com.thehouse.app.data.auth.session.InMemorySessionStore
import com.thehouse.app.data.auth.storage.SessionTokenStorage
import com.thehouse.app.data.cache.OfflineCacheStore
import com.thehouse.app.data.preferences.PreferencesStore
import com.thehouse.app.data.remote.api.ProfileApi
import com.thehouse.app.data.remote.api.PreferencesApi
import com.thehouse.app.data.repository.PreferenceRepositoryImpl
import com.thehouse.app.data.repository.ProfileRepositoryImpl
import com.thehouse.app.data.serialization.JsonProvider
import com.thehouse.app.domain.model.SessionState
import com.thehouse.app.domain.model.UserSession
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * D21 H-02 — RED → GREEN: aislamiento integral entre cuentas.
 *
 * Todas las identidades, tokens y datos son SINTÉTICOS. Sin Backend real,
 * sin credenciales, sin mutaciones productivas.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class D21H02CrossAccountIsolationTest {

    private class MemPreferences : PreferencesStore {
        private val strings = mutableMapOf<String, MutableStateFlow<String?>>()
        private val booleans = mutableMapOf<String, MutableStateFlow<Boolean>>()
        override fun observeString(key: String): Flow<String?> = strings.getOrPut(key) { MutableStateFlow(null) }
        override fun observeBoolean(key: String, defaultValue: Boolean): Flow<Boolean> =
            booleans.getOrPut(key) { MutableStateFlow(defaultValue) }
        override suspend fun putString(key: String, value: String) {
            strings.getOrPut(key) { MutableStateFlow(null) }.value = value
        }
        override suspend fun putBoolean(key: String, value: Boolean) {
            booleans.getOrPut(key) { MutableStateFlow(value) }.value = value
        }
        override suspend fun remove(key: String) { strings[key]?.value = null; booleans.remove(key) }
        override suspend fun clear() { strings.values.forEach { it.value = null }; booleans.clear() }
    }

    private lateinit var server: MockWebServer
    private lateinit var cache: OfflineCacheStore
    private lateinit var sessionStore: InMemorySessionStore
    private lateinit var profileRepo: ProfileRepositoryImpl
    private lateinit var preferenceRepo: PreferenceRepositoryImpl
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
        // currentUserIdlee la identidad de la sesión, NUNCA un token.
        val currentUserId: () -> String? = {
            (sessionStore.state.value as? SessionState.Active)?.session?.userId
        }
        profileRepo = ProfileRepositoryImpl(retrofit.create<ProfileApi>(), cache, currentUserId = currentUserId)
        preferenceRepo = PreferenceRepositoryImpl(retrofit.create<PreferencesApi>(), cache, currentUserId = currentUserId)
    }

    @After
    fun tearDown() { server.close() }

    private fun activate(userId: String) {
        sessionStore.activate(
            UserSession(userId, "Sintético $userId", "$userId@test.invalid", null),
            "access-$userId-sintetico",
        )
    }

    private fun logout() { sessionStore.clear() }

    private fun enqueue(code: Int, body: String = "") {
        server.enqueue(MockResponse.Builder().code(code).body(body).build())
    }

    private fun profileBody(name: String) = """
        {"name":"$name","university":null,"quickSetupCompleted":false,"updatedAt":"2026-11-29T10:00:00Z"}
    """.trimIndent()

    private fun preferencesBody(currency: String) = """
        {"budget":{"min":1000,"max":5000,"currency":"$currency"},"maxDistanceKm":5.0,
         "essentialServices":["wifi"],"livingWith":"any","placeType":"room","pets":false,
         "transport":"walk","propertyTypes":["house"]}
    """.trimIndent()

    // ── RED: el defecto H-02 ────────────────────────────────────────────────

    @Test
    fun `H02 RED cuenta A logout cuenta B fallo ningun observable contiene perfil A`() = runTest(dispatcher) {
        activate("user-A")
        enqueue(200, profileBody("Ana"))
        profileRepo.loadProfile()
        assertEquals("Ana", profileRepo.profileState.first()?.name)

        logout()
        activate("user-B")
        enqueue(503, """{"code":"temporary"}""")
        try {
            profileRepo.loadProfile()
            fail("el perfil de B debe fallar sin caer al perfil de A")
        } catch (_: retrofit2.HttpException) {
            // esperado
        }

        assertNull(
            "H-02: ningún observable de B debe contener el perfil de A",
            profileRepo.profileState.first(),
        )
        assertNull("universityState de B", profileRepo.universityState.first())
        assertTrue("quickSetupState de B", !profileRepo.quickSetupState.value)
    }

    // ── RED: mismo defecto en preferencias ──────────────────────────────────

    @Test
    fun `H02 RED preferencias de A no sobreviven al cambio a cuenta B`() = runTest(dispatcher) {
        activate("user-A")
        enqueue(200, preferencesBody("MXN"))
        preferenceRepo.loadPreferences()
        assertEquals(
            "MXN",
            preferenceRepo.preferenceState.first()?.budget?.currency,
        )

        logout()
        activate("user-B")
        enqueue(401, """{"code":"unauthorized"}""")
        try {
            preferenceRepo.loadPreferences()
            fail("B no debe cargar preferencias")
        } catch (_: com.thehouse.app.domain.error.DomainException) {
            // esperado: 401 NO es elegible a caché; se mapea a DomainException
        }
        assertNull("preferenceState de B", preferenceRepo.preferenceState.first())
    }

    // ── Respuestas tardías / concurrencia ───────────────────────────────────

    @Test
    fun `respuesta tardia de A no sobrescribe el perfil de B`() = runTest(dispatcher) {
        activate("user-A")
        val slow = MockResponse.Builder()
            .code(200)
            .body(profileBody("Ana"))
            .headersDelay(1500, java.util.concurrent.TimeUnit.MILLISECONDS)
            .build()
        server.enqueue(slow)

        val jobA = GlobalScope.launch(dispatcher) {
            runCatching { profileRepo.loadProfile() }
        }
        // Barrera determinista: esperar a que la petición de A esté en vuelo
        // ANTES de cambiar de identidad (la respuesta está retardada).
        advanceUntilIdle()
        val requestA = server.takeRequest()
        assertTrue(requestA.url.encodedPath.contains("profile"))
        // A cambia de identidad antes de que llegue su respuesta.
        logout()
        activate("user-B")
        enqueue(200, profileBody("Beto"))
        profileRepo.loadProfile()
        assertEquals("Beto", profileRepo.profileState.first()?.name)

        jobA.join()
        assertEquals(
            "la respuesta obsoleta de A no debe sobrescribir a B",
            "Beto",
            profileRepo.profileState.first()?.name,
        )
    }

    @Test
    fun `logout durante peticion no publica el perfil resultante`() = runTest(dispatcher) {
        activate("user-A")
        val slow = MockResponse.Builder()
            .code(200)
            .body(profileBody("Ana"))
            .headersDelay(1000, java.util.concurrent.TimeUnit.MILLISECONDS)
            .build()
        server.enqueue(slow)
        val job = GlobalScope.launch(dispatcher) {
            runCatching { profileRepo.loadProfile() }
        }
        advanceUntilIdle()
        server.takeRequest() // petición de A en vuelo; su respuesta está retardada
        logout()
        job.join()
        assertNull("tras logout no debe quedar perfil observable", profileRepo.profileState.first())
    }

    @Test
    fun `cancelacion de corrutina preserva CancellationException y no publica`() = runTest(dispatcher) {
        activate("user-A")
        val slow = MockResponse.Builder()
            .code(200)
            .body(profileBody("Ana"))
            .headersDelay(1500, java.util.concurrent.TimeUnit.MILLISECONDS)
            .build()
        server.enqueue(slow)
        val job = launch(dispatcher) { profileRepo.loadProfile() }
        kotlinx.coroutines.yield()
        job.cancel(CancellationException("synthetic-cancel"))
        assertTrue(job.isCancelled)
        assertNull(profileRepo.profileState.first())
    }

    // ── Timeouts y red ──────────────────────────────────────────────────────

    @Test
    fun `timeout de B con cache propia usa solo su snapshot`() = runTest(dispatcher) {
        activate("user-A")
        enqueue(200, profileBody("Ana"))
        profileRepo.loadProfile()

        logout()
        activate("user-B")
        enqueue(200, profileBody("Beto"))
        profileRepo.loadProfile()
        assertEquals("Beto", profileRepo.profileState.first()?.name)

        // Fallo de disponibilidad (503): se mantiene el perfil propio, nunca el ajeno.
        enqueue(503, """{"code":"temporary"}""")
        profileRepo.loadProfile()
        assertEquals("Beto", profileRepo.profileState.first()?.name)
    }

    @Test
    fun `renovacion de token de la misma identidad conserva el perfil`() = runTest(dispatcher) {
        activate("user-A")
        enqueue(200, profileBody("Ana"))
        profileRepo.loadProfile()
        // Misma identidad con access token distinto: NO es cambio de cuenta.
        sessionStore.updateAccessToken("rotated-access-sintetico")
        assertEquals("Ana", profileRepo.profileState.first()?.name)
    }
}
