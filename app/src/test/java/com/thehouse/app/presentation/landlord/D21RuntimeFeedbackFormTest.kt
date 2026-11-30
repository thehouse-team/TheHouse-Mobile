package com.thehouse.app.presentation.landlord

import com.thehouse.app.data.landlord.repository.LandlordRepositoryImpl
import com.thehouse.app.data.remote.api.LandlordApi
import com.thehouse.app.data.serialization.JsonProvider
import com.thehouse.app.domain.location.DeviceLocation
import com.thehouse.app.domain.location.DeviceLocationProvider
import com.thehouse.app.domain.location.LocationResult
import com.thehouse.app.domain.model.AllowedTenants
import com.thehouse.app.domain.model.BuildingType
import com.thehouse.app.domain.model.PagedResult
import com.thehouse.app.domain.model.Service
import com.thehouse.app.domain.model.University
import com.thehouse.app.domain.repository.NearbyUniversity
import com.thehouse.app.domain.usecase.CreateBuildingUseCase
import com.thehouse.app.domain.usecase.GetLandlordBuildingUseCase
import com.thehouse.app.domain.usecase.GetUniversitiesUseCase
import com.thehouse.app.domain.usecase.SearchNearbyUniversitiesUseCase
import com.thehouse.app.domain.usecase.UpdateBuildingUseCase
import com.thehouse.app.testutil.TestMainDispatcherRule
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockWebServer
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/**
 * D21 correcciones derivadas de certificación funcional:
 * GPS fuera de cobertura y respuestas de universidad obsoletas.
 * Datos sintéticos; sin credenciales ni mutaciones productivas.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class D21RuntimeFeedbackFormTest {

    private val dispatcher = StandardTestDispatcher()
    @get:Rule val mainRule = TestMainDispatcherRule(dispatcher)

    private lateinit var server: MockWebServer
    private var locationResult: LocationResult = LocationResult.Unavailable
    private var nearbyCalls = 0
    private var nearbyResponder: (suspend (Double, Double) -> Result<List<NearbyUniversity>>)? = null
    private var manualSelection = false

    @Before
    fun setup() {
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() { server.close() }

    private fun viewModel(): BuildingFormViewModel {
        nearbyCalls = 0
        val json = JsonProvider.create()
        val retrofit = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(OkHttpClient.Builder().build())
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
        val repository = LandlordRepositoryImpl(retrofit.create(LandlordApi::class.java), json)
        val catalog = PagedResult(
            items = listOf(University("uaeh", "UAEH", "UAEH Este", "Pachuca", "MX", "2026-01-01T00:00:00Z")),
            page = 1, pageSize = 20, totalItems = 1, totalPages = 1,
        )
        val universityRepository = object : com.thehouse.app.domain.repository.UniversityRepository {
            override suspend fun getUniversities(page: Int, pageSize: Int): Result<PagedResult<University>> = Result.success(catalog)
            override suspend fun getUniversityById(id: String): Result<University> = error("no usado")
            override suspend fun searchNearbyUniversities(lat: Double, lng: Double): Result<List<NearbyUniversity>> {
                nearbyCalls++
                return nearbyResponder?.invoke(lat, lng)
                    ?: Result.success(listOf(NearbyUniversity("uaeh", "UAEH", "UAEH Este", "Pachuca", 0.4)))
            }
        }
        return BuildingFormViewModel(
            buildingId = null,
            createBuilding = CreateBuildingUseCase(repository),
            updateBuilding = UpdateBuildingUseCase(repository),
            getBuilding = GetLandlordBuildingUseCase(repository),
            getUniversities = GetUniversitiesUseCase(universityRepository),
            searchNearbyUniversities = SearchNearbyUniversitiesUseCase(universityRepository),
            deviceLocationProvider = object : DeviceLocationProvider {
                override suspend fun currentLocation(fineGranted: Boolean, coarseGranted: Boolean, timeoutMillis: Long): LocationResult = locationResult
            },
        )
    }

    @Test
    fun `gps fuera de Mexico no reemplaza coordenadas validas`() = runTest {
        locationResult = LocationResult.Success(DeviceLocation(lat = 37.421998333333, lng = -122.084))
        val vm = viewModel()
        advanceUntilIdle()
        vm.onEvent(BuildingFormEvent.LatChanged("19.9185"))
        vm.onEvent(BuildingFormEvent.LngChanged("-99.3645"))
        advanceUntilIdle()
        val callsBeforeGps = nearbyCalls
        vm.onEvent(BuildingFormEvent.UseCurrentLocationClicked)
        vm.onEvent(BuildingFormEvent.LocationPermissionResult(true, true))
        advanceUntilIdle()

        assertEquals("19.9185", vm.uiState.value.lat)
        assertEquals("-99.3645", vm.uiState.value.lng)
        assertTrue(vm.uiState.value.locationMessage!!.contains("cobertura"))
        assertEquals(callsBeforeGps, nearbyCalls)
    }

    @Test
    fun `respuesta obsoleta de universidades no sobrescribe coordenadas vigentes`() = runTest {
        val releaseOld = CompletableDeferred<Unit>()
        nearbyResponder = { lat, lng ->
            if (lat == 20.0 && lng == -98.0) {
                releaseOld.await()
                Result.success(listOf(NearbyUniversity("old", "OLD", "Obsoleta", "X", 1.0)))
            } else {
                Result.success(listOf(NearbyUniversity("current", "CUR", "Vigente", "Y", 0.5)))
            }
        }
        val vm = viewModel()
        advanceUntilIdle()
        vm.onEvent(BuildingFormEvent.LatChanged("20"))
        vm.onEvent(BuildingFormEvent.LngChanged("-98"))
        advanceUntilIdle()
        // Se cambia la ubicación mientras la respuesta antigua aún está en vuelo.
        vm.onEvent(BuildingFormEvent.LatChanged("19.9185"))
        vm.onEvent(BuildingFormEvent.LngChanged("-99.3645"))
        advanceUntilIdle()
        releaseOld.complete(Unit)
        advanceUntilIdle()

        assertEquals("current", vm.uiState.value.universityId)
        assertTrue(vm.uiState.value.nearbyUniversities.none { it.id == "old" })
    }

    @Test
    fun `gps dentro de Mexico aplica coordenadas y avisa`() = runTest {
        locationResult = LocationResult.Success(DeviceLocation(lat = 20.0, lng = -98.0))
        val vm = viewModel()
        advanceUntilIdle()
        vm.onEvent(BuildingFormEvent.UseCurrentLocationClicked)
        vm.onEvent(BuildingFormEvent.LocationPermissionResult(true, true))
        advanceUntilIdle()

        assertEquals("20.0", vm.uiState.value.lat)
        assertEquals("-98.0", vm.uiState.value.lng)
        assertTrue(vm.uiState.value.locationMessage!!.contains("coordenadas"))
        assertTrue(nearbyCalls >= 1)
    }
}
