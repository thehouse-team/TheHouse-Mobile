package com.thehouse.app.presentation.landlord

import com.thehouse.app.domain.model.Building
import com.thehouse.app.domain.model.BuildingAddress
import com.thehouse.app.domain.model.BuildingDocuments
import com.thehouse.app.domain.model.BuildingLocation
import com.thehouse.app.domain.model.BuildingPatch
import com.thehouse.app.domain.model.AllowedTenants
import com.thehouse.app.domain.model.BuildingType
import com.thehouse.app.domain.model.LandlordProfile
import com.thehouse.app.domain.model.PagedBuildings
import com.thehouse.app.domain.model.PagedLandlordRoomStats
import com.thehouse.app.domain.model.PagedRooms
import com.thehouse.app.domain.model.PublicationStatus
import com.thehouse.app.domain.model.RentalMode
import com.thehouse.app.domain.model.Room
import com.thehouse.app.domain.model.RoomBase
import com.thehouse.app.domain.model.RoomPatch
import com.thehouse.app.domain.model.Service
import com.thehouse.app.domain.repository.LandlordRepository
import com.thehouse.app.domain.usecase.GetLandlordBuildingsUseCase
import com.thehouse.app.domain.usecase.GetLandlordProfileUseCase
import com.thehouse.app.domain.usecase.GetLandlordStatsRoomsUseCase
import com.thehouse.app.presentation.common.MutationSyncBus
import com.thehouse.app.testutil.TestMainDispatcherRule
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.io.File

class D24DashboardDedupRegressionTest {

    @get:Rule val mainDispatcherRule = TestMainDispatcherRule(kotlinx.coroutines.test.StandardTestDispatcher())

    private open class FakeLandlordRepo : LandlordRepository {
        override suspend fun createProfile(fullName: String, phone: String, rentalMode: RentalMode, rfc: String?, acceptedTermsVersion: String): Result<LandlordProfile> = error("u")
        override suspend fun getProfile(): Result<LandlordProfile?> = Result.success(LandlordProfile(fullName = "A", phone = "1", rentalMode = RentalMode.INDIVIDUAL, rfc = null, acceptedTermsVersion = "v1", createdAt = ""))
        override suspend fun createBuilding(type: BuildingType, name: String, address: BuildingAddress, location: BuildingLocation, nearestUniversityId: String, allowedTenants: AllowedTenants, services: List<Service>, rules: String?): Result<Building> = error("u")
        override suspend fun getBuildings(page: Int, pageSize: Int): Result<PagedBuildings> = Result.success(PagedBuildings(emptyList(), page, pageSize, 0, 0, null))
        override suspend fun getBuilding(id: String): Result<Building> = error("u")
        override suspend fun updateBuilding(id: String, version: Int, patch: BuildingPatch): Result<Building> = error("u")
        override suspend fun deleteBuilding(id: String, version: Int): Result<Unit> = error("u")
        override suspend fun generateRooms(buildingId: String, floors: Int, roomsPerFloor: List<Int>, base: RoomBase): Result<PagedRooms> = error("u")
        override suspend fun getRooms(buildingId: String, page: Int, pageSize: Int): Result<PagedRooms> = error("u")
        override suspend fun updateRoom(id: String, version: Int, patch: RoomPatch): Result<Room> = error("u")
        override suspend fun deleteRoom(id: String, version: Int): Result<Unit> = error("u")
        override suspend fun duplicateRoom(id: String): Result<Room> = error("u")
        override suspend fun copyFromRoom(id: String, version: Int, sourceRoomId: String): Result<Room> = error("u")
        override suspend fun pauseRoom(id: String): Result<Room> = error("u")
        override suspend fun resumeRoom(id: String): Result<Room> = error("u")
        override suspend fun getPublication(buildingId: String): Result<PublicationStatus> = error("u")
        override suspend fun publishBuilding(id: String): Result<Building> = error("u")
        override suspend fun uploadBuildingPhoto(buildingId: String, file: File, mimeType: String): Result<Unit> = error("u")
        override suspend fun deleteBuildingPhoto(buildingId: String): Result<Unit> = error("u")
        override suspend fun uploadRoomPhoto(roomId: String, file: File, mimeType: String): Result<Unit> = error("u")
        override suspend fun deleteRoomPhoto(roomId: String, photoId: String): Result<Unit> = error("u")
        override suspend fun uploadIneDocument(buildingId: String, file: File, mimeType: String): Result<Unit> = error("u")
        override suspend fun uploadPropertyProofDocument(buildingId: String, file: File, mimeType: String): Result<Unit> = error("u")
        override suspend fun getBuildingDocuments(buildingId: String): Result<BuildingDocuments> = error("u")
        override suspend fun getLandlordStatsRooms(from: String, to: String, buildingId: String?, page: Int, pageSize: Int): Result<PagedLandlordRoomStats> =
            Result.success(PagedLandlordRoomStats(emptyList(), page, pageSize, 0, 0))
    }

    @Test
    fun `building y publication en misma mutacion producen una sola recarga logica`() = runTest {
        var profileCalls = 0
        var buildingsCalls = 0
        var statsCalls = 0

        val repo = object : FakeLandlordRepo() {
            override suspend fun getProfile(): Result<LandlordProfile?> { profileCalls++; return super.getProfile() }
            override suspend fun getBuildings(page: Int, pageSize: Int): Result<PagedBuildings> { buildingsCalls++; return super.getBuildings(page, pageSize) }
            override suspend fun getLandlordStatsRooms(from: String, to: String, buildingId: String?, page: Int, pageSize: Int): Result<PagedLandlordRoomStats> { statsCalls++; return super.getLandlordStatsRooms(from, to, buildingId, page, pageSize) }
        }

        LandlordDashboardViewModel(
            getProfile = GetLandlordProfileUseCase(repo),
            getBuildings = GetLandlordBuildingsUseCase(repo),
            getLandlordStatsRooms = GetLandlordStatsRoomsUseCase(repo),
        )
        advanceUntilIdle()
        val baseProfile = profileCalls
        val baseBuildings = buildingsCalls
        val baseStats = statsCalls

        MutationSyncBus.emit(MutationSyncBus.Resource.BUILDING)
        MutationSyncBus.emit(MutationSyncBus.Resource.PUBLICATION)
        advanceUntilIdle()

        assertEquals(baseProfile + 1, profileCalls)
        assertEquals(baseBuildings + 1, buildingsCalls)
        assertEquals(baseStats + 1, statsCalls)
    }

    @Test
    fun `invalidaciones independientes durante una carga no se pierden`() = runTest {
        var profileCalls = 0
        var buildingsCalls = 0
        var statsCalls = 0
        val gate = CompletableDeferred<Unit>()

        val repo = object : FakeLandlordRepo() {
            override suspend fun getProfile(): Result<LandlordProfile?> {
                profileCalls++; return super.getProfile()
            }
            override suspend fun getBuildings(page: Int, pageSize: Int): Result<PagedBuildings> {
                buildingsCalls++
                if (buildingsCalls == 2) gate.await()
                return super.getBuildings(page, pageSize)
            }
            override suspend fun getLandlordStatsRooms(from: String, to: String, buildingId: String?, page: Int, pageSize: Int): Result<PagedLandlordRoomStats> {
                statsCalls++; return super.getLandlordStatsRooms(from, to, buildingId, page, pageSize)
            }
        }

        LandlordDashboardViewModel(
            getProfile = GetLandlordProfileUseCase(repo),
            getBuildings = GetLandlordBuildingsUseCase(repo),
            getLandlordStatsRooms = GetLandlordStatsRoomsUseCase(repo),
        )
        advanceUntilIdle()
        val baseBuildings = buildingsCalls

        MutationSyncBus.emit(MutationSyncBus.Resource.BUILDING)
        advanceUntilIdle() // entra a la recarga y se bloquea en getBuildings
        assertEquals(baseBuildings + 1, buildingsCalls)

        MutationSyncBus.emit(MutationSyncBus.Resource.ROOM) // llega durante la carga
        gate.complete(Unit)
        advanceUntilIdle()

        // La invalidación independiente durante la carga debe disparar otra recarga lógica.
        assertEquals(baseBuildings + 2, buildingsCalls)
        assertEquals(profileCalls, buildingsCalls) // misma cantidad de recargas lógicas completas
        assertEquals(statsCalls, buildingsCalls)
    }
}
