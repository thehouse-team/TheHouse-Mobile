package com.thehouse.app.data.account.repository

import com.thehouse.app.data.remote.api.AccountApi
import com.thehouse.app.data.serialization.JsonProvider
import com.thehouse.app.domain.error.AccountDeletionError
import com.thehouse.app.domain.error.AccountDeletionException
import com.thehouse.app.domain.error.DomainError
import com.thehouse.app.domain.error.DomainException
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

class AccountRepositoryImplIntegrationTest {

    private lateinit var server: MockWebServer
    private lateinit var repo: AccountRepositoryImpl

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        val json = JsonProvider.create()
        val api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(OkHttpClient.Builder().readTimeout(5, TimeUnit.SECONDS).build())
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(AccountApi::class.java)
        repo = AccountRepositoryImpl(api, json)
    }

    @After
    fun tearDown() { server.close() }

    @Test
    fun `GET deletion preview 200 mapea canDelete blockers y effects`() = runTest {
        server.enqueue(
            MockResponse.Builder().code(200).addHeader("Content-Type", "application/json")
                .body(
                    """
                    {"canDelete":false,"blockers":[{"code":"pending_agreements","count":1}],
                     "effects":{"buildings":1,"rooms":2,"upcomingVisits":1,"openRequests":0,"pendingAgreements":1,"conversations":3,"reviews":0,"favorites":4,"roommateProfile":true}}
                    """.trimIndent(),
                ).build(),
        )
        val result = repo.getDeletionPreview()
        assertTrue(result.isSuccess)
        val preview = result.getOrThrow()
        assertFalse(preview.canDelete)
        assertEquals("pending_agreements", preview.blockers.first().code)
        assertEquals(2, preview.effects.rooms)
        assertEquals(true, preview.effects.roommateProfile)
        val req = server.takeRequest()
        assertEquals("GET", req.method)
        assertTrue(req.url.encodedPath.contains("/api/v1/users/me/deletion"))
    }

    @Test
    fun `POST deletion 204 con password y ELIMINAR es exito`() = runTest {
        server.enqueue(MockResponse.Builder().code(204).build())
        val result = repo.deleteAccount("Password123!")
        assertTrue(result.isSuccess)
        val req = server.takeRequest()
        assertEquals("POST", req.method)
        assertTrue(req.url.encodedPath.contains("/api/v1/users/me/deletion"))
        val body = req.body?.utf8().orEmpty()
        assertTrue(body.contains("Password123!"))
        assertTrue(body.contains("ELIMINAR"))
    }

    @Test
    fun `403 password_mismatch no es falso exito`() = runTest {
        server.enqueue(
            MockResponse.Builder().code(403).addHeader("Content-Type", "application/problem+json")
                .body("""{"type":"about:blank","status":403,"code":"password_mismatch"}""").build(),
        )
        val result = repo.deleteAccount("bad")
        assertTrue(result.isFailure)
        val ex = result.exceptionOrNull() as? AccountDeletionException
        assertEquals(AccountDeletionError.PasswordMismatch, ex?.reason)
    }

    @Test
    fun `409 deletion_blocked no es falso exito`() = runTest {
        server.enqueue(
            MockResponse.Builder().code(409).addHeader("Content-Type", "application/problem+json")
                .body("""{"type":"about:blank","status":409,"code":"deletion_blocked"}""").build(),
        )
        val result = repo.deleteAccount("Password123!")
        assertTrue(result.isFailure)
        assertEquals(AccountDeletionError.DeletionBlocked, (result.exceptionOrNull() as? AccountDeletionException)?.reason)
    }

    @Test
    fun `409 legal_version_outdated no es falso exito`() = runTest {
        server.enqueue(
            MockResponse.Builder().code(409).addHeader("Content-Type", "application/problem+json")
                .body("""{"type":"about:blank","status":409,"code":"legal_version_outdated"}""").build(),
        )
        val result = repo.deleteAccount("Password123!")
        assertTrue(result.isFailure)
        assertEquals(AccountDeletionError.LegalVersionOutdated, (result.exceptionOrNull() as? AccountDeletionException)?.reason)
    }

    @Test
    fun `429 rate limited no es falso exito`() = runTest {
        server.enqueue(MockResponse.Builder().code(429).addHeader("Content-Type", "application/problem+json").body("{}").build())
        val result = repo.deleteAccount("Password123!")
        assertTrue(result.isFailure)
        assertEquals(AccountDeletionError.RateLimited, (result.exceptionOrNull() as? AccountDeletionException)?.reason)
    }

    @Test
    fun `503 deletion_incomplete no es falso exito`() = runTest {
        server.enqueue(
            MockResponse.Builder().code(503).addHeader("Content-Type", "application/problem+json")
                .body("""{"type":"about:blank","status":503,"code":"deletion_incomplete"}""").build(),
        )
        val result = repo.deleteAccount("Password123!")
        assertTrue(result.isFailure)
        assertEquals(AccountDeletionError.Incomplete, (result.exceptionOrNull() as? AccountDeletionException)?.reason)
    }
}
