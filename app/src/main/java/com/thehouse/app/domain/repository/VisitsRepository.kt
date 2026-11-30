package com.thehouse.app.domain.repository

import com.thehouse.app.domain.error.DomainError
import com.thehouse.app.domain.error.VisitException
import com.thehouse.app.domain.model.LandlordVisit
import com.thehouse.app.domain.model.LandlordVisitStatusFilter
import com.thehouse.app.domain.model.PagedResult
import com.thehouse.app.domain.model.Visit
import com.thehouse.app.domain.model.VisitCreation
import com.thehouse.app.domain.model.VisitStatus

interface VisitsRepository {
    /** Flujo nuevo D20: SOLO roomId (XOR), nunca propertyId. */
    suspend fun createRoomVisit(
        roomId: String,
        scheduledAt: String,
        message: String?,
        idempotencyKey: String,
    ): Result<VisitCreation> = Result.failure(
        com.thehouse.app.domain.error.VisitException(
            com.thehouse.app.domain.error.DomainError.Unknown,
        ),
    )

    /** Compatibilidad legacy (rentas/visitas históricas). */
    suspend fun createVisit(
        propertyId: String,
        scheduledAt: String,
        message: String?,
        idempotencyKey: String,
    ): Result<VisitCreation>

    suspend fun getVisits(
        status: VisitStatus? = null,
        page: Int = 1,
        pageSize: Int = 20,
    ): Result<PagedResult<Visit>>

    suspend fun getVisit(id: String): Result<Visit>

    suspend fun cancelVisit(id: String, reason: String? = null): Result<Visit>

    // ===== Arrendador: calendario, confirmar, reprogramar, cancelar =====

    suspend fun getLandlordVisits(
        from: String? = null,
        to: String? = null,
        status: LandlordVisitStatusFilter? = null,
        roomId: String? = null,
        page: Int = 1,
        pageSize: Int = 20,
    ): Result<PagedResult<LandlordVisit>> = Result.failure(unsupportedLandlordVisit())

    suspend fun getLandlordVisit(id: String): Result<LandlordVisit> =
        Result.failure(unsupportedLandlordVisit())

    suspend fun confirmLandlordVisit(id: String): Result<LandlordVisit> =
        Result.failure(unsupportedLandlordVisit())

    suspend fun rescheduleLandlordVisit(
        id: String,
        scheduledAt: String,
        note: String? = null,
    ): Result<LandlordVisit> = Result.failure(unsupportedLandlordVisit())

    /**
     * @param reason literal contractual: not_available | schedule_conflict | other.
     * @param note obligatorio en el Backend cuando reason == "other".
     */
    suspend fun cancelLandlordVisit(
        id: String,
        reason: String,
        note: String? = null,
    ): Result<LandlordVisit> = Result.failure(unsupportedLandlordVisit())
}

/** Implementaciones parciales (fakes de tests) reciben un error honesto, nunca datos ficticios. */
private fun unsupportedLandlordVisit() = VisitException(DomainError.Unknown)
