package com.thehouse.app.data.visits.mapper

import com.thehouse.app.data.remote.dto.visits.LandlordVisitDto
import com.thehouse.app.data.remote.dto.visits.VisitDto
import com.thehouse.app.domain.model.LandlordVisit
import com.thehouse.app.domain.model.Visit
import com.thehouse.app.domain.model.VisitProperty
import com.thehouse.app.domain.model.VisitStatus
import java.time.Instant
import java.time.OffsetDateTime

fun VisitDto.toDomain(): Visit = Visit(
    id = id,
    roomId = effectiveRoomId,
    property = VisitProperty(
        id = effectiveRoomId,
        title = effectiveTitle,
        city = effectiveCity,
    ),
    scheduledAt = parseInstant(scheduledAt) ?: Instant.EPOCH,
    timeZone = timeZone,
    status = VisitStatus.fromApi(status),
    message = message,
    createdAt = createdAt?.let(::parseInstant),
    updatedAt = updatedAt?.let(::parseInstant),
    cancelledAt = cancelledAt?.let(::parseInstant),
    hasAddress = address != null || location != null,
)

/** Mapa del DTO real del arrendador; expone únicamente datos permitidos del estudiante. */
fun LandlordVisitDto.toDomain(): LandlordVisit = LandlordVisit(
    id = id,
    roomId = room.id,
    roomTitle = room.title,
    buildingId = room.buildingId.orEmpty(),
    scheduledAt = parseInstant(scheduledAt) ?: Instant.EPOCH,
    previousScheduledAt = previousScheduledAt?.let(::parseInstant),
    timeZone = timeZone,
    status = VisitStatus.fromApi(status),
    message = message,
    studentName = student?.name,
    studentUniversity = student?.university,
    cancelledBy = cancellation?.by,
    cancelReason = cancellation?.reason,
    confirmedAt = confirmedAt?.let(::parseInstant),
    cancelledAt = cancelledAt?.let(::parseInstant),
)

private fun parseInstant(value: String): Instant? = runCatching {
    OffsetDateTime.parse(value).toInstant()
}.recoverCatching {
    Instant.parse(value)
}.getOrNull()
