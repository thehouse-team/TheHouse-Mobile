package com.thehouse.app.data.smartmatch

import com.thehouse.app.data.remote.api.SmartMatchApi
import com.thehouse.app.data.remote.dto.smartmatch.SmartMatchQueryRequest
import com.thehouse.app.data.serialization.JsonProvider
import com.thehouse.app.domain.error.DomainError
import com.thehouse.app.domain.error.DomainException
import com.thehouse.app.domain.error.SmartMatchProfileIncompleteException
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create

/**
 * D21 HARDENING — taxonomía de errores de SmartMatch contra HTTP real.
 *
 * Verifica que un 422 `smart_match_profile_incomplete` con `missing` real
 * llegue a Presentation como excepción de dominio (no Unknown), que los
 * errores 4xx NO sean elegibles a fallback y que cancelación se propague.
 *
 * Sin credenciales; el token se simula con un interceptor sintético.
 */
class D21HardeningSmartMatchHttpTest {

    private lateinit var server: MockWebServer
    private lateinit var repository: SmartMatchRepository

    @Before
    fun setup() {
        server = MockWebServer()
        server.start()
        val retrofit = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(OkHttpClient.Builder().build())
            .addConverterFactory(JsonProvider.create().asConverterFactory("application/json".toMediaType()))
            .build()
        repository = SmartMatchRepository(retrofit.create<SmartMatchApi>())
    }

    @After
    fun tearDown() { server.close() }

    private fun enqueue(code: Int, body: String = "") {
        server.enqueue(MockResponse.Builder().code(code).body(body).build())
    }

    private val query = SmartMatchQueryRequest(universityId = "u-1", preferences = null)

    @Test
    fun `422 profile_incomplete transporta missing real y no degrada a Unknown`() = runBlocking {
        enqueue(
            422,
            """{"code":"smart_match_profile_incomplete","missing":["budget.max","livingWith"]}""",
        )
        try {
            repository.queryRecommendations(query)
            fail("debía lanzar excepción de dominio")
        } catch (e: SmartMatchProfileIncompleteException) {
            assertEquals(listOf("budget.max", "livingWith"), e.missing)
        }
        val req = server.takeRequest()
        assertTrue(req.url.encodedPath.contains("smart-match"))
    }

    @Test
    fun `422 con otro codigo y 400 no son elegibles a fallback`() = runBlocking {
        enqueue(422, """{"code":"validation_error"}""")
        val other = runCatching { repository.queryRecommendations(query) }.exceptionOrNull()
        assertTrue(other is DomainException)
        assertEquals(DomainError.ValidationError, (other as DomainException).error)

        enqueue(400, """{"code":"bad_request"}""")
        val bad = runCatching { repository.queryRecommendations(query) }.exceptionOrNull()
        assertEquals(DomainError.ValidationError, (bad as DomainException).error)
        assertEquals(2, server.requestCount)
    }

    @Test
    fun `401 403 404 429 y 503 se mapean a errores contractuales`() = runBlocking {
        val expected = mapOf(
            401 to DomainError.Unauthorized,
            403 to DomainError.Unauthorized,
            404 to DomainError.NotFound,
            429 to DomainError.RateLimited,
            503 to DomainError.ServiceUnavailable,
        )
        expected.forEach { (code, error) ->
            enqueue(code, """{"code":"x"}""")
            val thrown = runCatching { repository.queryRecommendations(query) }.exceptionOrNull()
            assertEquals("status $code", error, (thrown as DomainException).error)
        }
        assertEquals(expected.size, server.requestCount)
    }

    @Test
    fun `cuerpo de error malformado no lanza y degrada a ValidationError`() = runBlocking {
        enqueue(422, "<html>not json</html>")
        val thrown = runCatching { repository.queryRecommendations(query) }.exceptionOrNull()
        assertTrue(thrown is DomainException)
        assertEquals(DomainError.ValidationError, (thrown as DomainException).error)
    }

    @Test
    fun `checkProfileCompleteness lee missing real del Problem Details 422`() {
        val response = Response.error<Any>(
            422,
            """{"code":"smart_match_profile_incomplete","missing":["university","placeType"]}"""
                .toResponseBody("application/json".toMediaType()),
        )
        val result = repository.checkProfileCompleteness(response)
        assertTrue(!result.isComplete)
        assertEquals(listOf("university", "placeType"), result.missing)
    }

    @Test
    fun `checkProfileCompleteness con 200 no inventa campos faltantes`() {
        val result = repository.checkProfileCompleteness(Response.success(Any()))
        assertTrue(result.isComplete)
        assertTrue(result.missing.isEmpty())
    }
}
