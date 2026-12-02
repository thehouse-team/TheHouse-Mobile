package com.thehouse.app.data.room

import com.thehouse.app.data.remote.api.RoomApi
import com.thehouse.app.data.remote.dto.room.ApproxLocationDto
import com.thehouse.app.data.remote.dto.room.PlaceItemDto
import com.thehouse.app.data.remote.dto.room.PlaceSearchResponseDto
import com.thehouse.app.data.remote.dto.room.RoomCountResponseDto
import com.thehouse.app.data.remote.dto.room.RoomMapResponseDto
import com.thehouse.app.data.remote.dto.room.RoomMarkerDto
import com.thehouse.app.data.remote.dto.room.RoomSearchResponseDto
import com.thehouse.app.domain.room.Bbox
import com.thehouse.app.domain.room.RoomSearchFilters
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomMapRepositoryTest {

    private class FakeRoomApi : RoomApi {
        var lastBbox: String? = null
        var mapCalls = 0
        override suspend fun getRoom(id: String) = error("unused")
        override suspend fun searchRooms(
            universityId: String, minPrice: Int?, maxPrice: Int?, roomType: String?, bathroom: String?,
            buildingType: String?, allowedTenants: String?, services: String?, maxDistanceKm: Double?,
            sort: String?, page: Int, pageSize: Int,
        ) = RoomSearchResponseDto()
        override suspend fun mapRooms(
            universityId: String, bbox: String, minPrice: Int?, maxPrice: Int?, roomType: String?,
            bathroom: String?, buildingType: String?, allowedTenants: String?, services: String?,
            maxDistanceKm: Double?, sort: String?,
        ): RoomMapResponseDto {
            mapCalls++
            lastBbox = bbox
            return RoomMapResponseDto(items = listOf(RoomMarkerDto("r1", 3500, ApproxLocationDto(19.4, -99.1), 1.2)))
        }
        override suspend fun countRooms(
            universityId: String, minPrice: Int?, maxPrice: Int?, roomType: String?, bathroom: String?,
            buildingType: String?, allowedTenants: String?, services: String?, maxDistanceKm: Double?, sort: String?,
        ) = RoomCountResponseDto(7)
        override suspend fun searchPlaces(query: String, universityId: String) =
            PlaceSearchResponseDto(listOf(PlaceItemDto("p1", "Centro", "neighborhood", ApproxLocationDto(19.4, -99.1), 0.5)))
    }

    @Test
    fun `bbox serializa en orden minLng minLat maxLng maxLat`() {
        val bbox = Bbox(minLng = -99.2, minLat = 19.3, maxLng = -99.0, maxLat = 19.5)
        assertEquals("-99.2,19.3,-99.0,19.5", bbox.toQueryValue())
    }

    @Test
    fun `bbox invalido por lado mayor a 0_3 grados`() {
        val bbox = Bbox(minLng = -99.5, minLat = 19.0, maxLng = -99.0, maxLat = 19.5)
        assertFalse(bbox.isValid())
    }

    @Test
    fun `bbox invalido por min mayor que max`() {
        val bbox = Bbox(minLng = -99.0, minLat = 19.5, maxLng = -99.2, maxLat = 19.3)
        assertFalse(bbox.isValid())
    }

    @Test
    fun `mapRooms mapea marcadores y precio desde DTO`() = runTest {
        val api = FakeRoomApi()
        val repo = RoomSearchRepositoryImpl(api)
        val result = repo.mapRooms(
            RoomSearchFilters(universityId = "u1"),
            Bbox(-99.2, 19.3, -99.0, 19.5),
        ).getOrThrow()
        assertEquals(1, result.items.size)
        assertEquals("r1", result.items[0].id)
        assertEquals(3500, result.items[0].price)
        assertEquals(19.4, result.items[0].approxLocation.lat, 0.0001)
    }

    @Test
    fun `mapRooms rechaza bbox invalido sin llamar API`() = runTest {
        val api = FakeRoomApi()
        val repo = RoomSearchRepositoryImpl(api)
        val result = repo.mapRooms(
            RoomSearchFilters(universityId = "u1"),
            Bbox(-99.5, 19.0, -99.0, 19.5),
        )
        assertTrue(result.isFailure)
        assertEquals(0, api.mapCalls)
    }

    @Test
    fun `countRooms devuelve conteo contractual`() = runTest {
        val repo = RoomSearchRepositoryImpl(FakeRoomApi())
        val result = repo.countRooms(RoomSearchFilters(universityId = "u1")).getOrThrow()
        assertEquals(7, result.count)
    }

    @Test
    fun `searchPlaces mapea respuesta contractual`() = runTest {
        val repo = RoomSearchRepositoryImpl(FakeRoomApi())
        val result = repo.searchPlaces("centro", "u1").getOrThrow()
        assertEquals(1, result.items.size)
        assertEquals("Centro", result.items[0].name)
    }
}
