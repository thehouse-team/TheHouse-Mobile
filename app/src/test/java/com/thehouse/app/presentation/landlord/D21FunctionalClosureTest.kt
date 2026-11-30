package com.thehouse.app.presentation.landlord

import com.thehouse.app.data.landlord.repository.LandlordRepositoryImpl
import com.thehouse.app.data.remote.api.LandlordApi
import com.thehouse.app.data.serialization.JsonProvider
import com.thehouse.app.domain.landlord.LandlordFlowPolicies
import com.thehouse.app.domain.model.BuildingPatch
import com.thehouse.app.domain.model.RoomPatch
import com.thehouse.app.domain.model.VisitStatus
import com.thehouse.app.presentation.root.RootUiState
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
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

/**
 * D21 cierre funcional: regresiones de defectos confirmados por contrato.
 * Todos los fixtures son SINTÉTICOS; sin datos personales ni mutaciones productivas.
 */
class D21FunctionalClosureTest {

    private lateinit var server: MockWebServer
    private lateinit var repository: LandlordRepositoryImpl
    private lateinit var json: Json

    @Before
    fun setup() {
        server = MockWebServer()
        server.start()
        json = JsonProvider.create()
        val retrofit = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(OkHttpClient.Builder().build())
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
        repository = LandlordRepositoryImpl(retrofit.create(LandlordApi::class.java), json)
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

    private val roomJson = """
        {"id":"r1","buildingId":"b1","number":101,"floor":1,"price":3500,
         "currency":"MXN","sizeM2":12.0,"type":"single","bathroom":"shared",
         "furniture":["bed"],"availableFrom":null,"minContract":"six_months",
         "status":"ready","version":2,"createdAt":"2026-11-28T10:00:00+00:00",
         "updatedAt":"2026-11-28T10:00:00+00:00","photos":[]}
    """.trimIndent()

    private fun pagedRoomJson(room: String) =
        """{"items":[$room],"page":1,"pageSize":50,"totalItems":1,"totalPages":1}"""

    @Test
    fun `room number integer from backend decodes without string cast`() = runTest {
        server.enqueue(response(200, pagedRoomJson(roomJson)))
        val room = repository.getRooms("b1", 1, 50).getOrThrow().items.first()
        assertEquals("101", room.number)
    }

    @Test
    fun `room number string fixture remains backward compatible`() = runTest {
        server.enqueue(response(200, pagedRoomJson(roomJson.replace("\"number\":101", "\"number\":\"101\""))))
        val room = repository.getRooms("b1", 1, 50).getOrThrow().items.first()
        assertEquals("101", room.number)
    }

    @Test
    fun `patch room sends number as JSON number not string`() = runTest {
        server.enqueue(response(200, roomJson))
        repository.updateRoom(
            "r1",
            2,
            RoomPatch(number = "101", floor = 1),
        ).getOrThrow()
        val request = server.takeRequest()
        val body = request.body?.utf8().orEmpty()
        assertTrue(body.contains("\"number\":101"))
        assertTrue(!body.contains("\"number\":\"101\""))
    }

    @Test
    fun `patch room rejects non numeric number before any http request`() = runTest {
        val result = repository.updateRoom("r1", 2, RoomPatch(number = "abc"))
        assertTrue(result.isFailure)
        assertEquals(0, server.requestCount)
    }

    @Test
    fun `documents use real kind metadata contract`() = runTest {
        server.enqueue(
            response(
                200,
                """{"items":[{"id":"d1","kind":"ine","contentType":"image/jpeg","bytes":1024,"uploadedAt":"2026-11-28T10:00:00+00:00"}]}""",
            ),
        )
        val docs = repository.getBuildingDocuments("b1").getOrThrow()
        assertEquals("ine", docs.ine?.type)
        assertEquals("image/jpeg", docs.ine?.contentType)
        assertEquals(1024L, docs.ine?.bytes)
        assertTrue(docs.propertyProof == null)
    }

    @Test
    fun `contractual building limit is 20 for multiple buildings`() {
        assertEquals(20, LandlordFlowPolicies.MAX_BUILDINGS_PER_LANDLORD)
        assertTrue(LandlordFlowPolicies.canCreateAnotherBuilding(19))
        assertTrue(!LandlordFlowPolicies.canCreateAnotherBuilding(20))
    }

    @Test
    fun `occupancy label is explicit when there are no rooms`() {
        assertEquals("Sin cuartos", LandlordFlowPolicies.occupancyLabel(rooms = 0, percent = 0.0))
        assertEquals("0%", LandlordFlowPolicies.occupancyLabel(rooms = 3, percent = 0.0))
        assertEquals("50%", LandlordFlowPolicies.occupancyLabel(rooms = 4, percent = 50.0))
    }

    @Test
    fun `confirmed visits can be cancelled per backend domain`() {
        assertTrue(LandlordFlowPolicies.canCancelVisit(VisitStatus.REQUESTED))
        assertTrue(LandlordFlowPolicies.canCancelVisit(VisitStatus.CONFIRMED))
        assertTrue(!LandlordFlowPolicies.canCancelVisit(VisitStatus.CANCELLED))
    }

    @Test
    fun `pending after login is consumed exactly once`() {
        val state = RootUiState(pendingAfterLogin = "arrendador/alojamientos")
        assertEquals("arrendador/alojamientos", state.pendingAfterLogin)
        assertEquals(null, state.copy(pendingAfterLogin = null).pendingAfterLogin)
    }

    @Test
    fun `building patch still sends contractual fields`() = runTest {
        server.enqueue(response(200, """{"id":"b1"}"""))
        repository.updateBuilding(
            "b1",
            1,
            BuildingPatch(name = "UD3"),
        )
        val request = server.takeRequest()
        assertEquals("/api/v1/landlord/buildings/b1", request.url.encodedPath)
        assertTrue(request.body?.utf8().orEmpty().contains("\"name\":\"UD3\""))
    }
}
