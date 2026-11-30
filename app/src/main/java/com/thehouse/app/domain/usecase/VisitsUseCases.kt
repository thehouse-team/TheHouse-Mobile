package com.thehouse.app.domain.usecase

import com.thehouse.app.domain.model.LandlordVisit
import com.thehouse.app.domain.model.LandlordVisitStatusFilter
import com.thehouse.app.domain.model.PagedResult
import com.thehouse.app.domain.model.Visit
import com.thehouse.app.domain.model.VisitCreation
import com.thehouse.app.domain.model.VisitStatus
import com.thehouse.app.domain.repository.VisitsRepository

class CreateRoomVisitUseCase(private val repository: VisitsRepository) {
    suspend operator fun invoke(
        roomId: String,
        scheduledAt: String,
        message: String?,
        idempotencyKey: String,
    ): Result<VisitCreation> = repository.createRoomVisit(roomId, scheduledAt, message, idempotencyKey)
}

class CreateVisitUseCase(private val repository: VisitsRepository) {
    suspend operator fun invoke(
        propertyId: String,
        scheduledAt: String,
        message: String?,
        idempotencyKey: String,
    ): Result<VisitCreation> = repository.createVisit(propertyId, scheduledAt, message, idempotencyKey)
}

class GetVisitsUseCase(private val repository: VisitsRepository) {
    suspend operator fun invoke(
        status: VisitStatus? = null,
        page: Int = 1,
        pageSize: Int = 20,
    ): Result<PagedResult<Visit>> = repository.getVisits(status, page, pageSize)
}

class GetVisitUseCase(private val repository: VisitsRepository) {
    suspend operator fun invoke(id: String): Result<Visit> = repository.getVisit(id)
}

class CancelVisitUseCase(private val repository: VisitsRepository) {
    suspend operator fun invoke(id: String, reason: String? = null): Result<Visit> =
        repository.cancelVisit(id, reason)
}

class GetLandlordVisitsUseCase(private val repository: VisitsRepository) {
    suspend operator fun invoke(
        from: String? = null,
        to: String? = null,
        status: LandlordVisitStatusFilter? = null,
        roomId: String? = null,
        page: Int = 1,
        pageSize: Int = 20,
    ): Result<PagedResult<LandlordVisit>> =
        repository.getLandlordVisits(from, to, status, roomId, page, pageSize)
}

class GetLandlordVisitUseCase(private val repository: VisitsRepository) {
    suspend operator fun invoke(id: String): Result<LandlordVisit> = repository.getLandlordVisit(id)
}

class ConfirmLandlordVisitUseCase(private val repository: VisitsRepository) {
    suspend operator fun invoke(id: String): Result<LandlordVisit> = repository.confirmLandlordVisit(id)
}

class RescheduleLandlordVisitUseCase(private val repository: VisitsRepository) {
    suspend operator fun invoke(
        id: String,
        scheduledAt: String,
        note: String? = null,
    ): Result<LandlordVisit> = repository.rescheduleLandlordVisit(id, scheduledAt, note)
}

class CancelLandlordVisitUseCase(private val repository: VisitsRepository) {
    suspend operator fun invoke(
        id: String,
        reason: String,
        note: String? = null,
    ): Result<LandlordVisit> = repository.cancelLandlordVisit(id, reason, note)
}
