package com.thehouse.app.security

import com.thehouse.app.data.cache.OfflineCacheStore
import com.thehouse.app.data.preferences.PreferencesStore
import com.thehouse.app.data.remote.api.ProfileApi
import com.thehouse.app.data.remote.api.PreferencesApi
import com.thehouse.app.data.repository.PreferenceRepositoryImpl
import com.thehouse.app.data.repository.ProfileRepositoryImpl
import com.thehouse.app.data.serialization.JsonProvider
import com.thehouse.app.domain.model.SessionState
import com.thehouse.app.domain.model.UserSession
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.MediaType.Companion.toMediaType
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create
import java.util.concurrent.atomic.AtomicLong

/**
 * D21 adenda H-02 puntual: mesmo usuario, nueva generación de sesión.
 *
 * Escenario: A inicia petición de perfil/preferencias → logout → A inicia sesión
 * nueva → la respuesta tardía de la sesión anterior NO debe sobrescribir el
 * estado de la sesión nueva. Identidad (userId) es la misma; la generación
 * de sesión es distinta. La rotación normal del access token NO cambia generación.
 *
 * Todos los datos son SINTÉTICOS. Sin Backend real ni credenciales.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class D21H02SameUserReloginTest {

    private class MemPreferences : PreferencesStore {
        private val strings = mutableMapOf<String, MutableStateFlow<String?>>()
        private val booleans = mutableMapOf<String, MutableStateFlow<Boolean>>()
        override fun observeString(key: String): Flow<String?> = strings.getOrPut(key) { MutableStateFlow(null) }
        override fun observeBoolean(key: String, defaultValue: Boolean): Flow<Boolean> =
            booleans.getOrPut(key) { MutableStateFlow(defaultValue) }
        override suspend fun putString(key: String, value: String) { strings.getOrPut(key) { MutableStateFlow(null) }.value = value }
        override suspend fun putBoolean(key: String, value: Boolean) { booleans.getOrPut(key) { MutableStateFlow(value) }.value = value }
        override suspend fun remove(key: String) { strings[key]?.value = null; booleans.remove(key) }
        override suspend fun clear() { strings.values.forEach { it.value = null }; booleans.clear() }
    }

    @Serializable
    data class FakeProfile(
        val id: String,
        val displayName: String,
        val email: String,
        val createdAt: String? = null,
        val university: String? = null,
        val preferences: String? = null,
        val quickSetupCompleted: Boolean = false,
    )

    private lateinit var server: MockWebServer
    private lateinit var cache: OfflineCacheStore
    private lateinit var session: MutableStateFlow<SessionState>
    private val epoch = AtomicLong(0)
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
            .client(okhttp3.OkHttpClient.Builder().build())
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
        cache = OfflineCacheStore(MemPreferences(), json)
        session = MutableStateFlow(SessionState.Anonymous)
        val currentUserId: () -> String? = {
            (session.value as? SessionState.Active)?.session?.userId
        }
        profileRepo = ProfileRepositoryImpl(
            api = retrofit.create<ProfileApi>(),
            cache = cache,
            currentUserId = currentUserId,
            sessionEpoch = { epoch.get() },
        )
        preferenceRepo = PreferenceRepositoryImpl(
            api = retrofit.create<PreferencesApi>(),
            cache = cache,
            currentUserId = currentUserId,
            sessionEpoch = { epoch.get() },
        )
    }

    @After
    fun tearDown() { server.close() }

    private fun activateSameUser(generation: Long) {
        session.value = SessionState.Active(
            UserSession("user-same", "Sintético", "same@test.invalid", null)
        )
        // Transición de generación: logout→login de la MISMA identidad.
        epoch.set(generation)
        profileRepo.clearProfileState()
        preferenceRepo.clearPreferenceState()
    }

    @Test
    fun `respuesta tardia de sesion anterior no sobrescribe perfil de nueva sesion misma cuenta`() = runTest(dispatcher) {
        activateSameUser(1)
        server.enqueue(MockResponse.Builder().code(200).body("""{"name":"A-viejo","university":null,"quickSetupCompleted":true}""").build())
        val stale = GlobalScope.launch { profileRepo.loadProfile() }
        // La petición antigua YA está en vuelo antes del cambio de generación.
        withContext(kotlinx.coroutines.Dispatchers.Default) {
            server.takeRequest(2, java.util.concurrent.TimeUnit.SECONDS)
        }

        // A cierra sesión y vuelve a entrar como la MISMA cuenta (nueva generación).
        session.value = SessionState.Anonymous
        epoch.incrementAndGet()
        activateSameUser(2)
        server.enqueue(MockResponse.Builder().code(200).body("""{"name":"A-nuevo","university":null,"quickSetupCompleted":true}""").build())
        profileRepo.loadProfile()
        stale.join()

        val visible = profileRepo.profileState.first()
        assertEquals("A-nuevo", visible?.name)
    }

    @Test
    fun `respuesta tardia de sesion anterior no sobrescribe preferencias de nueva sesion misma cuenta`() = runTest(dispatcher) {
        activateSameUser(1)
        server.enqueue(MockResponse.Builder().code(200).body(PREFERENCES_BODY).build())
        val stale = GlobalScope.launch { preferenceRepo.loadPreferences() }
        withContext(kotlinx.coroutines.Dispatchers.Default) {
            server.takeRequest(2, java.util.concurrent.TimeUnit.SECONDS)
        }

        session.value = SessionState.Anonymous
        epoch.incrementAndGet()
        activateSameUser(2)
        server.enqueue(MockResponse.Builder().code(200).body(PREFERENCES_BODY_NEW).build())
        preferenceRepo.loadPreferences()
        stale.join()

        val visible = preferenceRepo.preferenceState.first()
        // La nueva sesión conserva SUS datos (min=7000); la respuesta tardía de
        // la generación anterior (min=1000) NO debe sobrescribirlos.
        assertEquals(7000.0, visible?.budget?.min)
    }

    companion object {
        const val PREFERENCES_BODY = """{"budget":{"min":1000,"max":5000,"currency":"MXN"},"placeType":"any","livingWith":"any","transport":"any","pets":false}"""
        const val PREFERENCES_BODY_NEW = """{"budget":{"min":7000,"max":9000,"currency":"MXN"},"placeType":"any","livingWith":"any","transport":"any","pets":false}"""
    }
}

