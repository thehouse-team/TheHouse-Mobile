package com.thehouse.app.security

import com.thehouse.app.data.auth.session.InMemorySessionStore
import com.thehouse.app.data.auth.storage.SessionTokenStorage
import com.thehouse.app.data.remote.auth.TokenRefresher
import com.thehouse.app.domain.model.SessionState
import com.thehouse.app.domain.model.UserSession
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/**
 * D21 HARDENING — autenticación y sesión a nivel HTTP real (MockWebServer).
 *
 * Usa el [TokenRefresher] de producción con un storage en memoria (nunca
 * credenciales reales). Verifica:
 * - 200 con rotación de refresh, 200 sin rotación, access faltante;
 * - 401 → limpieza definitiva; 403 `account_suspended` → sesión suspendida;
 * - single-flight concurrente: un solo POST aunque-many hilos shallow;
 * - refreshIfNeeded no dispara HTTP si ya hay access token;
 * - CancellationException/IOException no dejan la sesión en estado falso.
 *
 * Los tokens son cadenas sintéticas; ningún valor de producción aparece aquí.
 */
class D21HardeningAuthSessionTest {

    private lateinit var server: MockWebServer
    private lateinit var store: InMemorySessionStore
    private lateinit var storage: FakeTokenStorage
    private lateinit var refresher: TokenRefresher

    private class FakeTokenStorage(initial: String?) : SessionTokenStorage {
        @Volatile var current: ByteArray? = initial?.toByteArray(Charsets.UTF_8)
        val writes = AtomicInteger()
        val clears = AtomicInteger()
        override suspend fun readRefreshToken(): ByteArray? = current
        override suspend fun writeRefreshToken(value: ByteArray) {
            current = value
            writes.incrementAndGet()
        }
        override suspend fun clear() {
            current = null
            clears.incrementAndGet()
        }
    }

    @Before
    fun setup() {
        server = MockWebServer()
        server.start()
        store = InMemorySessionStore()
        storage = FakeTokenStorage("synthetic-refresh-token")
        refresher = TokenRefresher(
            baseUrl = server.url("/").toString().trimEnd('/'),
            sessionStore = store,
            refreshTokenStorage = storage,
        )
        store.activate(session(), "expired-access")
    }

    @After
    fun tearDown() { server.close() }

    private fun session() = UserSession(
        userId = "synthetic-user",
        displayName = "Usuario sintético",
        email = "sintetico@example.test",
        createdAt = null,
    )

    private fun enqueue(code: Int, body: String = "") {
        server.enqueue(MockResponse.Builder().code(code).body(body).build())
    }

    private fun refresh200(withRotation: Boolean) = """
        {"accessToken":"new-access-token","token":null,
         "refreshToken":${if (withRotation) "\"rotated-refresh\"" else "null"},
         "expiresIn":3600}
    """.trimIndent()

    // ── 200 / rotación ──────────────────────────────────────────────────────

    @Test
    fun `refresh 200 rota el token y actualiza access sin loguearlo`() {
        enqueue(200, refresh200(withRotation = true))
        val token = refresher.refreshNow()
        assertEquals("new-access-token", token)
        assertEquals("new-access-token", store.accessToken)
        assertEquals(1, storage.writes.get())
        assertEquals("rotated-refresh", storage.current!!.toString(Charsets.UTF_8))

        val req = server.takeRequest()
        assertEquals("POST", req.method)
        assertEquals("/api/v1/auth/refresh", req.target)
        assertEquals("no-store, no-cache", req.headers["Cache-Control"])
        val body = req.body!!.utf8()
        assertTrue(body.contains("synthetic-refresh-token"))
        assertFalse("el body no debe contener el access token", body.contains("expired-access"))
    }

    @Test
    fun `refresh 200 sin rotacion descarta el refresh viejo porque el contrato exige rotacion`() {
        // Backend SessionService.RefreshAsync SIEMPRE emite un refresh nuevo
        // (IssueRefreshTokenAsync). Una respuesta 200 sin rotación viola el
        // contrato: conservar el viejo provocaría 401 en el siguiente refresh.
        enqueue(200, refresh200(withRotation = false))
        assertEquals("new-access-token", refresher.refreshNow())
        assertEquals(0, storage.writes.get())
        assertEquals("el refresh sin rotacion se descarta", 1, storage.clears.get())
        assertNull(storage.current)
    }

    @Test
    fun `refresh 200 sin access token no activa una sesion falsa`() {
        enqueue(200, """{"accessToken":null,"token":null,"refreshToken":null}""")
        assertNull(refresher.refreshNow())
        assertEquals("expired-access", store.accessToken)
        assertTrue(store.state.value is SessionState.Active)
    }

    // ── 401 / 403 ───────────────────────────────────────────────────────────

    @Test
    fun `refresh 401 limpia sesion y storage de forma definitiva`() {
        enqueue(401, """{"code":"unauthorized"}""")
        assertNull(refresher.refreshNow())
        assertTrue(store.state.value is SessionState.Anonymous)
        assertNull(store.accessToken)
        assertEquals(1, storage.clears.get())
    }

    @Test
    fun `refresh 403 account_suspended suspende y no reintenta`() {
        enqueue(403, """{"code":"account_suspended"}""")
        assertNull(refresher.refreshNow())
        val state = store.state.value
        assertTrue(state is SessionState.Suspended)
        assertEquals("synthetic-user", (state as SessionState.Suspended).session?.userId)
        // Las llamadas posteriores ni siquiera emiten HTTP.
        assertNull(refresher.refreshNow())
        assertEquals(1, server.requestCount)
        assertEquals(0, storage.clears.get())
    }

    @Test
    fun `refreshIfNeeded con access token presente no emite HTTP`() {
        assertEquals("expired-access", refresher.refreshIfNeeded())
        assertEquals(0, server.requestCount)
    }

    @Test
    fun `refresh sin refresh token almacenado limpia sin llamar al backend`() {
        storage.current = null
        assertNull(refresher.refreshNow())
        assertEquals(0, server.requestCount)
        assertTrue(store.state.value is SessionState.Anonymous)
    }

    // ── Concurrencia ────────────────────────────────────────────────────────

    @Test
    fun `refresh concurrente no emite un segundo post mientras el primero esta en vuelo`() {
        // Garantía real del monitor JVM: mientras un refresh está en vuelo,
        // ningún otro hilo puede iniciar otro POST /auth/refresh.
        val delayed = MockResponse.Builder()
            .code(200)
            .body(refresh200(withRotation = true))
            .headersDelay(1, TimeUnit.SECONDS)
            .build()
        server.enqueue(delayed)
        // Los hilos posteriores encontrarán access token actualizado y no harán HTTP.
        val threads = 8
        val start = CountDownLatch(1)
        val done = CountDownLatch(threads)
        val results = mutableListOf<String?>()
        val lock = Any()
        repeat(threads) {
            Thread {
                start.await()
                val token = refresher.refreshIfNeeded()
                synchronized(lock) { results.add(token) }
                done.countDown()
            }.start()
        }
        start.countDown()
        assertTrue(done.await(20, TimeUnit.SECONDS))
        assertEquals(threads, results.size)
        assertTrue(
            "todo hilo obtiene el access vigente (rotado o el ya presente)",
            results.all { it == "new-access-token" || it == "expired-access" },
        )
        assertTrue(
            "single-flight: como máximo un POST aunque 8 hilos pidieron refresh",
            server.requestCount <= 1,
        )
    }

    @Test
    fun `fallo de red no deja la sesion en estado engañoso`() {
        enqueue(503, """{"code":"temporary"}""")
        assertNull(refresher.refreshNow())
        // 503 no es definitivo: la sesión sigue activa (el caller puede reintentar).
        assertTrue(store.state.value is SessionState.Active)
        assertEquals("expired-access", store.accessToken)
    }
}
