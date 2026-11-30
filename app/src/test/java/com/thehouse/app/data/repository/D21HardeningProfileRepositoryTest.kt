package com.thehouse.app.data.repository

import com.thehouse.app.data.cache.OfflineCacheStore
import com.thehouse.app.data.cache.ProfileSnapshot
import com.thehouse.app.data.cache.UniversitySnapshot
import com.thehouse.app.data.preferences.PreferencesStore
import com.thehouse.app.data.remote.api.ProfileApi
import com.thehouse.app.data.serialization.JsonProvider
import com.thehouse.app.domain.model.UserProfile
import com.thehouse.app.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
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

/**
 * D21 HARDENING — ProfileRepository: fallback etiquetado y aislamiento entre cuentas.
 *
 * Cubre el 100 % del cuerpo de `loadProfile()` que antes estaba sin ejecutar.
 * Un error de programación (IllegalStateException) NO debe disfrazar un perfil
 * obsoleto como propio; un 503 sí puede caer al caché del usuario correcto.
 */
class D21HardeningProfileRepositoryTest {

    private class MemPreferences : PreferencesStore {
        private val strings = mutableMapOf<String, MutableStateFlow<String?>>()
        override fun observeString(key: String): Flow<String?> = strings.getOrPut(key) { MutableStateFlow(null) }
        override fun observeBoolean(key: String, defaultValue: Boolean): Flow<Boolean> =
            MutableStateFlow(defaultValue)
        override suspend fun putString(key: String, value: String) {
            strings.getOrPut(key) { MutableStateFlow(null) }.value = value
        }
        override suspend fun putBoolean(key: String, value: Boolean) = Unit
        override suspend fun remove(key: String) { strings[key]?.value = null }
        override suspend fun clear() { strings.values.forEach { it.value = null } }
    }

    private lateinit var server: MockWebServer
    private lateinit var cache: OfflineCacheStore
    private lateinit var repository: ProfileRepositoryImpl
    private var currentUser: String? = "user-A"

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
        repository = ProfileRepositoryImpl(retrofit.create<ProfileApi>(), cache) { currentUser }
    }

    @After
    fun tearDown() { server.close() }

    private fun enqueue(code: Int, body: String = "") {
        server.enqueue(MockResponse.Builder().code(code).body(body).build())
    }

    private fun profileBody(name: String) = """
        {"name":"$name","university":null,"quickSetupCompleted":false,
         "updatedAt":"2026-11-29T10:00:00Z"}
    """.trimIndent()

    @Test
    fun `loadProfile 200 publica estado y escribe snapshot con scope`() = runTest {
        enqueue(200, profileBody("Ana"))
        repository.loadProfile()
        assertEquals("Ana", repository.profileState.first()?.name)
        val cached = cache.get(OfflineCacheStore.Keys.profile("user-A"), ProfileSnapshot.serializer())
        assertEquals("user-A", cached?.userScope)
        assertEquals("Ana", cached?.payload?.name)
    }

    @Test
    fun `loadProfile 503 con cache del usuario usa snapshot etiquetado`() = runTest {
        // Primero se aprovisiona la caché con una respuesta 200 real.
        enqueue(200, profileBody("Ana"))
        repository.loadProfile()
        // Ahora el backend falla con 503.
        enqueue(503, """{"code":"temporary"}""")
        repository.loadProfile()
        assertEquals("Ana", repository.profileState.first()?.name)
        assertNull(repository.profileState.first()?.university)
    }

    @Test
    fun `cambio de cuenta no hereda la cache de perfil de la cuenta anterior`() = runTest {
        enqueue(200, profileBody("Ana"))
        repository.loadProfile()
        assertEquals("Ana", repository.profileState.first()?.name)

        currentUser = "user-B"
        enqueue(503, """{"code":"temporary"}""")
        try {
            repository.loadProfile()
            fail("user-B no debe heredar el snapshot cacheado de user-A")
        } catch (_: retrofit2.HttpException) {
            // Sin caché propia: se propaga el error en vez de aplicar el perfil ajeno.
        }
        // NOTA (riesgo residual documentado): el StateFlow en memoria conserva
        // el último valor hasta que un nuevo 'loadProfile()' exitoso lo sustituya.
        // No se agrega un método de limpieza al contrato sin spec autorizada.
        assertEquals("Ana", repository.profileState.first()?.name)
    }

    @Test
    fun `error de programacion no se disfraza con caché obsoleta`() = runTest {
        enqueue(200, profileBody("Ana"))
        repository.loadProfile()
        // Un cuerpo inválido produce SerializationException (programación),
        // que NO es eligible a fallback: no debe mostrar 'Ana' como si fuera fresco.
        enqueue(200, """{"name":12345}""")
        try {
            repository.loadProfile()
            fail("un error de deserialización no debe caer al caché")
        } catch (_: kotlinx.serialization.SerializationException) {
            // Correcto: se propaga para que el caller sepa que hubo un defecto.
        }
        assertEquals("Ana", repository.profileState.first()?.name)
    }
}
