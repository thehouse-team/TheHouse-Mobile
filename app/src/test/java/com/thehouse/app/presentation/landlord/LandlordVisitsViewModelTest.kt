package com.thehouse.app.presentation.landlord

import com.thehouse.app.domain.error.DomainError
import com.thehouse.app.domain.error.VisitErrorCode
import com.thehouse.app.domain.error.VisitException
import com.thehouse.app.domain.model.LandlordVisit
import com.thehouse.app.domain.model.LandlordVisitStatusFilter
import com.thehouse.app.domain.model.PagedResult
import com.thehouse.app.domain.model.VisitStatus
import com.thehouse.app.domain.repository.VisitsRepository
import com.thehouse.app.domain.usecase.CancelLandlordVisitUseCase
import com.thehouse.app.domain.usecase.ConfirmLandlordVisitUseCase
import com.thehouse.app.domain.usecase.GetLandlordVisitsUseCase
import com.thehouse.app.domain.usecase.RescheduleLandlordVisitUseCase
import com.thehouse.app.testutil.TestMainDispatcherRule
import java.time.Instant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

private fun sampleVisit(
    id: String = "v1",
    status: VisitStatus = VisitStatus.REQUESTED,
) = LandlordVisit(
    id = id,
    roomId = "r1",
    roomTitle = "Cuarto 101",
    scheduledAt = Instant.parse("2026-12-01T22:00:00Z"),
    timeZone = "America/Mexico_City",
    status = status,
    studentName = "Ana",
    studentUniversity = "UAEH",
)

@OptIn(ExperimentalCoroutinesApi::class)
class LandlordVisitsViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @get:Rule
    val mainDispatcherRule = TestMainDispatcherRule(dispatcher)

    private class FakeRepo : VisitsRepository {
        var listResult: Result<PagedResult<LandlordVisit>> =
            Result.success(PagedResult(listOf(sampleVisit()), 1, 20, 1, 1))
        var confirmResult: Result<LandlordVisit>? = null
        var rescheduleResult: Result<LandlordVisit>? = null
        var cancelResult: Result<LandlordVisit>? = null
        var listCalls = 0

        override suspend fun getLandlordVisits(
            from: String?, to: String?, status: LandlordVisitStatusFilter?, roomId: String?,
            page: Int, pageSize: Int,
        ): Result<PagedResult<LandlordVisit>> {
            listCalls++
            return listResult
        }

        override suspend fun getLandlordVisit(id: String) = Result.success(sampleVisit(id))
        override suspend fun confirmLandlordVisit(id: String): Result<LandlordVisit> {
            val result = confirmResult ?: Result.success(sampleVisit(id, VisitStatus.CONFIRMED))
            result.getOrNull()?.let { updated -> listResult = listResult.withUpdated(updated) }
            return result
        }
        override suspend fun rescheduleLandlordVisit(
            id: String, scheduledAt: String, note: String?,
        ): Result<LandlordVisit> {
            val result = rescheduleResult ?: Result.success(sampleVisit(id, VisitStatus.CONFIRMED))
            result.getOrNull()?.let { updated -> listResult = listResult.withUpdated(updated) }
            return result
        }
        override suspend fun cancelLandlordVisit(
            id: String, reason: String, note: String?,
        ): Result<LandlordVisit> {
            val result = cancelResult ?: Result.success(sampleVisit(id, VisitStatus.CANCELLED))
            result.getOrNull()?.let { updated -> listResult = listResult.withUpdated(updated) }
            return result
        }

        private fun Result<PagedResult<LandlordVisit>>.withUpdated(
            updated: LandlordVisit,
        ): Result<PagedResult<LandlordVisit>> = getOrNull()?.let { page ->
            Result.success(page.copy(items = page.items.map { if (it.id == updated.id) updated else it }))
        } ?: this
        override suspend fun createVisit(
            propertyId: String, scheduledAt: String, message: String?, idempotencyKey: String,
        ) = error("no usado")
        override suspend fun getVisits(status: VisitStatus?, page: Int, pageSize: Int) = error("no usado")
        override suspend fun getVisit(id: String) = error("no usado")
        override suspend fun cancelVisit(id: String, reason: String?) = error("no usado")
    }

    private fun vm(repo: FakeRepo) = LandlordVisitsViewModel(
        getLandlordVisits = GetLandlordVisitsUseCase(repo),
        confirmVisit = ConfirmLandlordVisitUseCase(repo),
        rescheduleVisit = RescheduleLandlordVisitUseCase(repo),
        cancelVisit = CancelLandlordVisitUseCase(repo),
    )

    @Test
    fun `loads real calendar and shows permitted student summary only`() = runTest(dispatcher) {
        val repo = FakeRepo()
        val viewModel = vm(repo)
        runCurrent()
        assertEquals(1, viewModel.uiState.value.items.size)
        assertEquals("Ana", viewModel.uiState.value.items.first().studentName)
        assertEquals("UAEH", viewModel.uiState.value.items.first().studentUniversity)
        assertEquals(1, repo.listCalls)
    }

    @Test
    fun `confirm updates item from backend and reloads calendar`() = runTest(dispatcher) {
        val repo = FakeRepo()
        val viewModel = vm(repo)
        runCurrent()
        viewModel.onEvent(LandlordVisitsEvent.Confirm("v1"))
        runCurrent()
        assertEquals(VisitStatus.CONFIRMED, viewModel.uiState.value.items.first().status)
        assertEquals("Visita confirmada.", viewModel.uiState.value.infoMessage)
        assertTrue(repo.listCalls >= 2)
    }

    @Test
    fun `reschedule failure keeps error and does not fake success`() = runTest(dispatcher) {
        val repo = FakeRepo().apply {
            rescheduleResult = Result.failure(
                VisitException(DomainError.ValidationError, VisitErrorCode.TOO_SOON),
            )
        }
        val viewModel = vm(repo)
        runCurrent()
        viewModel.onEvent(LandlordVisitsEvent.Reschedule("v1", "malformed", null))
        runCurrent()
        assertEquals(VisitErrorCode.TOO_SOON, viewModel.uiState.value.errorCode)
        assertNotNull(viewModel.uiState.value.errorMessage)
        assertEquals(VisitStatus.REQUESTED, viewModel.uiState.value.items.first().status)
    }

    @Test
    fun `cancel failure releases busy state`() = runTest(dispatcher) {
        val repo = FakeRepo().apply {
            cancelResult = Result.failure(
                VisitException(DomainError.Conflict, VisitErrorCode.VISIT_STATE),
            )
        }
        val viewModel = vm(repo)
        runCurrent()
        viewModel.onEvent(LandlordVisitsEvent.Cancel("v1", "not_available", null))
        runCurrent()
        assertEquals(null, viewModel.uiState.value.busyId)
        assertEquals(VisitErrorCode.VISIT_STATE, viewModel.uiState.value.errorCode)
    }

    @Test
    fun `filter change reloads with contractual status`() = runTest(dispatcher) {
        val repo = FakeRepo().apply {
            listResult = Result.success(PagedResult(emptyList(), 1, 20, 0, 0))
        }
        val viewModel = vm(repo)
        runCurrent()
        viewModel.onEvent(LandlordVisitsEvent.FilterChanged(LandlordVisitStatusFilter.CONFIRMED))
        runCurrent()
        assertEquals(LandlordVisitStatusFilter.CONFIRMED, viewModel.uiState.value.statusFilter)
        assertTrue(repo.listCalls >= 2)
    }
}
