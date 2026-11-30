package com.thehouse.app.data.visits.repository

import com.thehouse.app.data.remote.api.VisitsApi
import com.thehouse.app.data.remote.dto.visits.CancelVisitRequestDto
import com.thehouse.app.data.remote.dto.visits.CreateVisitRequestDto
import com.thehouse.app.data.remote.dto.visits.LandlordCancelVisitRequestDto
import com.thehouse.app.data.remote.dto.visits.ProblemDetailsDto
import com.thehouse.app.data.remote.dto.visits.RescheduleVisitRequestDto
import com.thehouse.app.data.visits.mapper.toDomain
import com.thehouse.app.domain.error.DomainError
import com.thehouse.app.domain.error.VisitErrorCode
import com.thehouse.app.domain.error.VisitException
import com.thehouse.app.domain.model.LandlordVisit
import com.thehouse.app.domain.model.LandlordVisitStatusFilter
import com.thehouse.app.domain.model.PagedResult
import com.thehouse.app.domain.model.Visit
import com.thehouse.app.domain.model.VisitCreation
import com.thehouse.app.domain.model.VisitStatus
import com.thehouse.app.domain.repository.VisitsRepository
import java.io.IOException
import java.net.SocketTimeoutException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import retrofit2.Response

class VisitsRepositoryImpl(
    private val api: VisitsApi,
    private val json: Json,
) : VisitsRepository {

    override suspend fun createRoomVisit(
        roomId: String,
        scheduledAt: String,
        message: String?,
        idempotencyKey: String,
    ): Result<VisitCreation> = safeCall {
        val response = api.createVisit(
            idempotencyKey = idempotencyKey,
            body = CreateVisitRequestDto(
                roomId = roomId,
                propertyId = null, // XOR contractual: nunca ambos
                scheduledAt = scheduledAt,
                message = message,
            ),
        )
        visitCreationFrom(response)
    }

    override suspend fun createVisit(
        propertyId: String,
        scheduledAt: String,
        message: String?,
        idempotencyKey: String,
    ): Result<VisitCreation> = safeCall {
        val response = api.createVisit(
            idempotencyKey = idempotencyKey,
            body = CreateVisitRequestDto(
                roomId = null,
                propertyId = propertyId,
                scheduledAt = scheduledAt,
                message = message,
            ),
        )
        visitCreationFrom(response)
    }

    private fun visitCreationFrom(response: Response<com.thehouse.app.data.remote.dto.visits.VisitDto>): Result<VisitCreation> {
        val body = response.body()
        return if (response.isSuccessful && body != null) {
            Result.success(
                VisitCreation(
                    visit = body.toDomain(),
                    replayed = response.headers()["Idempotent-Replayed"]
                        ?.equals("true", ignoreCase = true) == true,
                ),
            )
        } else {
            Result.failure(errorFor(response))
        }
    }

    override suspend fun getVisits(
        status: VisitStatus?,
        page: Int,
        pageSize: Int,
    ): Result<PagedResult<Visit>> = safeCall {
        val response = api.getVisits(
            status = status?.name?.lowercase(),
            page = page,
            pageSize = pageSize,
        )
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Result.success(
                PagedResult(
                    items = body.items.map { it.toDomain() },
                    page = body.page,
                    pageSize = body.pageSize,
                    totalItems = body.totalItems,
                    totalPages = body.totalPages,
                ),
            )
        } else {
            Result.failure(errorFor(response))
        }
    }

    override suspend fun getVisit(id: String): Result<Visit> = safeCall {
        val response = api.getVisit(id)
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Result.success(body.toDomain())
        } else {
            Result.failure(errorFor(response))
        }
    }

    override suspend fun cancelVisit(id: String, reason: String?): Result<Visit> = safeCall {
        val response = api.cancelVisit(
            id = id,
            body = CancelVisitRequestDto(reason = reason?.takeIf { it.isNotBlank() }),
        )
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Result.success(body.toDomain())
        } else {
            Result.failure(errorFor(response))
        }
    }

    override suspend fun getLandlordVisits(
        from: String?,
        to: String?,
        status: LandlordVisitStatusFilter?,
        roomId: String?,
        page: Int,
        pageSize: Int,
    ): Result<PagedResult<LandlordVisit>> = safeCall {
        val response = api.getLandlordVisits(
            from = from,
            to = to,
            status = status?.api,
            roomId = roomId,
            page = page,
            pageSize = pageSize,
        )
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Result.success(
                PagedResult(
                    items = body.items.map { it.toDomain() },
                    page = body.page,
                    pageSize = body.pageSize,
                    totalItems = body.totalItems,
                    totalPages = body.totalPages,
                ),
            )
        } else {
            Result.failure(errorFor(response))
        }
    }

    override suspend fun getLandlordVisit(id: String): Result<LandlordVisit> = safeCall {
        val response = api.getLandlordVisit(id)
        val body = response.body()
        if (response.isSuccessful && body != null) Result.success(body.toDomain())
        else Result.failure(errorFor(response))
    }

    override suspend fun confirmLandlordVisit(id: String): Result<LandlordVisit> = safeCall {
        val response = api.confirmLandlordVisit(id)
        val body = response.body()
        if (response.isSuccessful && body != null) Result.success(body.toDomain())
        else Result.failure(errorFor(response))
    }

    override suspend fun rescheduleLandlordVisit(
        id: String,
        scheduledAt: String,
        note: String?,
    ): Result<LandlordVisit> = safeCall {
        val response = api.rescheduleLandlordVisit(
            id = id,
            body = RescheduleVisitRequestDto(scheduledAt = scheduledAt, note = note),
        )
        val body = response.body()
        if (response.isSuccessful && body != null) Result.success(body.toDomain())
        else Result.failure(errorFor(response))
    }

    override suspend fun cancelLandlordVisit(
        id: String,
        reason: String,
        note: String?,
    ): Result<LandlordVisit> = safeCall {
        val response = api.cancelLandlordVisit(
            id = id,
            body = LandlordCancelVisitRequestDto(reason = reason, note = note),
        )
        val body = response.body()
        if (response.isSuccessful && body != null) Result.success(body.toDomain())
        else Result.failure(errorFor(response))
    }

    private fun errorFor(response: Response<*>): VisitException {
        val code = parseCode(response)
        val domainError = when (response.code()) {
            400, 422 -> DomainError.ValidationError
            401, 403 -> DomainError.Unauthorized
            404 -> DomainError.NotFound
            409 -> DomainError.Conflict
            408 -> DomainError.Timeout
            429 -> DomainError.RateLimited
            in 500..599 -> DomainError.Server
            else -> DomainError.Unknown
        }
        val retryAfter = response.headers()["Retry-After"]?.toLongOrNull()
        return VisitException(domainError, code, retryAfter)
    }

    private fun parseCode(response: Response<*>): VisitErrorCode {
        val raw = runCatching { response.errorBody()?.string() }.getOrNull() ?: return VisitErrorCode.UNKNOWN
        val problem = runCatching { json.decodeFromString<ProblemDetailsDto>(raw) }.getOrNull()
        return VisitErrorCode.fromApi(problem?.code)
    }

    private suspend fun <T> safeCall(block: suspend () -> Result<T>): Result<T> = try {
        block()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (timeout: SocketTimeoutException) {
        Result.failure(VisitException(DomainError.Timeout))
    } catch (network: IOException) {
        Result.failure(VisitException(DomainError.Network))
    } catch (unexpected: Exception) {
        Result.failure(VisitException(DomainError.Unknown))
    }
}