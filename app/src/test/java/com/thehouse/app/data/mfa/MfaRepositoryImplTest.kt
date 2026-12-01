package com.thehouse.app.data.mfa

import com.thehouse.app.data.remote.api.MfaApi
import com.thehouse.app.data.remote.dto.auth.AuthResponseDto
import com.thehouse.app.data.serialization.JsonProvider
import com.thehouse.app.domain.model.UserSession
import com.thehouse.app.domain.repository.MfaException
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
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

class MfaRepositoryImplTest {

    private lateinit var server: MockWebServer
    private lateinit var api: MfaApi
    private var establishSessionCalls = 0
    private var establishSessionResult: Result<UserSession?> = Result.success(UserSession("u1", "n", "e@e.com"))

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        val json = JsonProvider.create()
        api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(OkHttpClient.Builder().readTimeout(5, TimeUnit.SECONDS).build())
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(MfaApi::class.java)
        establishSessionCalls = 0
        establishSessionResult = Result.success(UserSession("u1", "n", "e@e.com"))
    }

    @After
    fun tearDown() {
        server.close()
    }

    private fun repo(): MfaRepositoryImpl = MfaRepositoryImpl(api) { response: Response<AuthResponseDto> ->
        establishSessionCalls++
        establishSessionResult
    }

    @Test
    fun `verify exitoso establece sesion mediante callback`() = runTest {
        server.enqueue(
            MockResponse.Builder().code(200).addHeader("Content-Type", "application/json")
                .body("""{"accessToken":"a1","refreshToken":"r1","tokenType":"Bearer","expiresIn":900}""").build(),
        )
        val result = repo().verify("temp-token", "123456", null)
        assertTrue(result.isSuccess)
        assertEquals(1, establishSessionCalls)
        val req = server.takeRequest()
        assertTrue(req.target.contains("/api/v1/auth/mfa/verify"))
        val body = req.body?.utf8().orEmpty()
        assertTrue(body.contains("temp-token"))
        assertTrue(body.contains("123456"))
        assertFalse("no debe enviar recoveryCode con valor", body.contains("\"recoveryCode\":\""))
    }

    @Test
    fun `verify codigo incorrecto 401 no establece sesion`() = runTest {
        server.enqueue(MockResponse.Builder().code(401).addHeader("Content-Type", "application/json").body("{}").build())
        val result = repo().verify("temp-token", "000000", null)
        assertTrue(result.isFailure)
        assertEquals(0, establishSessionCalls)
        assertEquals(401, (result.exceptionOrNull() as? MfaException)?.code)
    }

    @Test
    fun `verify desafio expirado 410 no establece sesion`() = runTest {
        server.enqueue(MockResponse.Builder().code(410).addHeader("Content-Type", "application/json").body("{}").build())
        val result = repo().verify("temp-token", "123456", null)
        assertTrue(result.isFailure)
        assertEquals(0, establishSessionCalls)
        assertEquals(410, (result.exceptionOrNull() as? MfaException)?.code)
    }

    @Test
    fun `verify con recovery code envia recoveryCode`() = runTest {
        server.enqueue(
            MockResponse.Builder().code(200).addHeader("Content-Type", "application/json")
                .body("""{"accessToken":"a1","refreshToken":"r1","tokenType":"Bearer","expiresIn":900}""").build(),
        )
        repo().verify("temp-token", null, "ABCD-EFGH")
        val body = server.takeRequest().body?.utf8().orEmpty()
        assertTrue(body.contains("ABCD-EFGH"))
        assertFalse("no debe enviar code vacío", body.contains("\"code\":\"\""))
    }

    @Test
    fun `setup devuelve datos sin persistir secretos`() = runTest {
        server.enqueue(
            MockResponse.Builder().code(200).addHeader("Content-Type", "application/json")
                .body("""{"secret":"S3CRET","otpauthUri":"otpauth://totp/x","digits":6,"period":30,"algorithm":"SHA1"}""").build(),
        )
        val result = repo().setup("Password123!")
        assertTrue(result.isSuccess)
        val setup = result.getOrThrow()
        assertEquals("S3CRET", setup.secret)
        assertEquals(6, setup.digits)
        val req = server.takeRequest()
        assertTrue(req.target.contains("/api/v1/users/me/mfa/setup"))
    }

    @Test
    fun `confirm devuelve recovery codes`() = runTest {
        server.enqueue(
            MockResponse.Builder().code(200).addHeader("Content-Type", "application/json")
                .body("""{"enabled":true,"enabledAt":"2026-01-01T00:00:00Z","recoveryCodes":["RC-1","RC-2"]}""").build(),
        )
        val result = repo().confirm("123456")
        assertTrue(result.isSuccess)
        assertEquals(true, result.getOrThrow().enabled)
        assertEquals(listOf("RC-1", "RC-2"), result.getOrThrow().recoveryCodes)
        assertTrue(server.takeRequest().target.contains("/api/v1/users/me/mfa/confirm"))
    }

    @Test
    fun `status devuelve estado MFA`() = runTest {
        server.enqueue(
            MockResponse.Builder().code(200).addHeader("Content-Type", "application/json")
                .body("""{"enabled":true,"enabledAt":"2026-01-01T00:00:00Z","recoveryCodesLeft":3,"required":false}""").build(),
        )
        val result = repo().status()
        assertTrue(result.isSuccess)
        assertEquals(3, result.getOrThrow().recoveryCodesLeft)
        assertTrue(server.takeRequest().target.contains("/api/v1/users/me/mfa"))
    }

    @Test
    fun `disable exitoso no expone secretos`() = runTest {
        server.enqueue(MockResponse.Builder().code(204).build())
        val result = repo().disable("Password123!", "123456")
        assertTrue("Disable falló: ${result.exceptionOrNull()?.javaClass?.name}: ${result.exceptionOrNull()?.message}", result.isSuccess)
        val req = server.takeRequest()
        assertEquals("DELETE", req.method)
        val path = req.url.encodedPath
        assertTrue(path.contains("/api/v1/users/me/mfa"))
    }

    @Test
    fun `disable fallido propaga error`() = runTest {
        server.enqueue(MockResponse.Builder().code(401).addHeader("Content-Type", "application/json").body("{}").build())
        val result = repo().disable("bad", "000000")
        assertTrue(result.isFailure)
        val ex = result.exceptionOrNull()
        assertTrue("Esperaba MfaException pero fue ${ex?.javaClass?.name}: ${ex?.message}", ex is MfaException)
        assertEquals(401, (ex as MfaException).code)
    }
}
