package com.thehouse.app.data.visits

import com.thehouse.app.data.remote.api.VisitsApi
import com.thehouse.app.data.serialization.JsonProvider
import com.thehouse.app.data.visits.repository.VisitsRepositoryImpl
import com.thehouse.app.domain.error.DomainError
import com.thehouse.app.domain.error.VisitErrorCode
import com.thehouse.app.domain.model.VisitStatus
import com.thehouse.app.domain.model.LandlordVisitStatusFilter
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/** Contrato REAL de las acciones del arrendador sobre visitas (MockWebServer). */
class LandlordVisitsHttpIntegrationTest {

    private lateinit var server: MockWebServer
    private lateinit var repository: VisitsRepositoryImpl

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
        repository = VisitsRepositoryImpl(retrofit.create(VisitsApi::class.java), json)
    }

    @After
    fun tearDown() {
        server.close()
    }

    private fun response(code: Int, body: String) = MockResponse.Builder()
        .code(code)
        .addHeader("Content-Type", "application/json")
        .body(body)
        .build()

    /** Fixture SINTÉTICO con la forma exacta de `LandlordVisitResponse`. */
    private val visitJson = """
        {
          "id": "v1",
          "room": {"id":"r1","buildingId":"b1","title":"Cuarto 101","city":"Pachuca"},
          "scheduledAt": "2026-12-01T16:00:00-06:00",
          "previousScheduledAt": null,
          "timeZone": "America/Mexico_City",
          "status": "requested",
          "message": "Visita de prueba sintética",
          "student": {"name":"Ana","university":"UAEH"},
          "cancellation": null,
          "createdAt": "2026-11-28T10:00:00+00:00",
          "updatedAt": "2026-11-28T10:00:00+00:00",
          "confirmedAt": null,
          "cancelledAt": null
        }
    """.trimIndent()

    @Test
    fun `landlord calendar sends route query parameters and maps student summary`() = runTest {
        server.enqueue(
            response(
                200,
                """{"items":[$visitJson],"page":1,"pageSize":20,"totalItems":1,"totalPages":1}""",
            ),
        )
        val page = repository.getLandlordVisits(
            from = "2026-11-28",
            to = "2026-12-28",
            status = LandlordVisitStatusFilter.REQUESTED,
            roomId = "r1",
        ).getOrThrow()
        val request = server.takeRequest()
        assertEquals("GET", request.method)
        assertEquals("/api/v1/landlord/visits", request.url.encodedPath)
        assertEquals("2026-11-28", request.url.queryParameter("from"))
        assertEquals("2026-12-28", request.url.queryParameter("to"))
        assertEquals("requested", request.url.queryParameter("status"))
        assertEquals("r1", request.url.queryParameter("roomId"))
        assertEquals("1", request.url.queryParameter("page"))
        assertEquals("20", request.url.queryParameter("pageSize"))

        val visit = page.items.single()
        assertEquals("v1", visit.id)
        assertEquals("r1", visit.roomId)
        assertEquals("Ana", visit.studentName)
        assertEquals("UAEH", visit.studentUniversity)
        assertEquals(VisitStatus.REQUESTED, visit.status)
    }

    @Test
    fun `landlord calendar never exposes forbidden student fields`() = runTest {
        server.enqueue(
            response(
                200,
                """{"items":[$visitJson],"page":1,"pageSize":20,"totalItems":1,"totalPages":1}""",
            ),
        )
        val visit = repository.getLandlordVisits().getOrThrow().items.single()
        val rendered = listOfNotNull(
            visit.studentName, visit.studentUniversity, visit.message, visit.roomTitle,
        ).joinToString(" ")
        assertTrue(!rendered.contains("+52"))
        assertTrue(!rendered.contains("@"))
        assertTrue(!rendered.contains("Calle Privada"))
    }

    @Test
    fun `confirm visit uses POST on exact route without body and maps response`() = runTest {
        server.enqueue(response(200, visitJson))
        val updated = repository.confirmLandlordVisit("v1").getOrThrow()
        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/api/v1/landlord/visits/v1/confirm", request.url.encodedPath)
        assertEquals(VisitStatus.REQUESTED, updated.status)
    }

    @Test
    fun `reschedule visit sends exact multipart-free json body`() = runTest {
        server.enqueue(response(200, visitJson))
        repository.rescheduleLandlordVisit(
            "v1",
            "2026-12-02T10:15:00-06:00",
            "Nota sintética",
        ).getOrThrow()
        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/api/v1/landlord/visits/v1/reschedule", request.url.encodedPath)
        val body = request.body?.utf8().orEmpty()
        assertTrue(body.contains("\"scheduledAt\":\"2026-12-02T10:15:00-06:00\""))
        assertTrue(body.contains("\"note\":\"Nota sintética\""))
    }

    @Test
    fun `landlord cancel sends contractual reason and note`() = runTest {
        server.enqueue(response(200, visitJson))
        repository.cancelLandlordVisit("v1", "other", "Motivo sintético").getOrThrow()
        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/api/v1/landlord/visits/v1/cancel", request.url.encodedPath)
        val body = request.body?.utf8().orEmpty()
        assertTrue(body.contains("\"reason\":\"other\""))
        assertTrue(body.contains("\"note\":\"Motivo sintético\""))
    }

    @Test
    fun `landlord detail uses exact route`() = runTest {
        server.enqueue(response(200, visitJson))
        repository.getLandlordVisit("v1").getOrThrow()
        val request = server.takeRequest()
        assertEquals("GET", request.method)
        assertEquals("/api/v1/landlord/visits/v1", request.url.encodedPath)
    }

    @Test
    fun `visit state conflict is surfaced with contractual code`() = runTest {
        server.enqueue(
            response(409, """{"type":"about:blank","status":409,"code":"visit_state","detail":"Conflicto de estado."}"""),
        )
        val error = repository.confirmLandlordVisit("v1").exceptionOrNull()
        assertTrue(error is com.thehouse.app.domain.error.VisitException)
        assertEquals(VisitErrorCode.VISIT_STATE, (error as com.thehouse.app.domain.error.VisitException).code)
        assertEquals(DomainError.Conflict, error.domainError)
    }

    @Test
    fun `forbidden landlord_required 403 is surfaced`() = runTest {
        server.enqueue(
            response(403, """{"type":"about:blank","status":403,"code":"landlord_required","detail":"Requiere perfil."}"""),
        )
        val error = repository.getLandlordVisits().exceptionOrNull()
        assertTrue(error is com.thehouse.app.domain.error.VisitException)
        assertEquals(DomainError.Unauthorized, (error as com.thehouse.app.domain.error.VisitException).domainError)
    }

    @Test
    fun `invalid calendar range 400 is a failure not fake data`() = runTest {
        server.enqueue(response(400, """{"type":"about:blank","status":400,"code":"invalid_range"}"""))
        assertTrue(repository.getLandlordVisits(to = "2099-12-31").isFailure)
    }

    @Test
    fun `network failure is contained as domain error`() = runTest {
        server.close()
        val result = repository.getLandlordVisits()
        assertTrue(result.isFailure)
    }
}
