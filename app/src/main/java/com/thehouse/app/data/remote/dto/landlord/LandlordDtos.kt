package com.thehouse.app.data.remote.dto.landlord

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** DTOs del contrato NV-12 y multimedia real desplegado. Campos aditivos permitidos por contrato. */

@Serializable
data class LandlordProfileDto(
    val fullName: String,
    val phone: String,
    val rentalMode: String,
    val rfc: String? = null,
    val acceptedTermsVersion: String,
    val createdAt: String? = null,
)

@Serializable
data class CreateLandlordProfileDto(
    val fullName: String,
    val phone: String,
    val rentalMode: String,
    val rfc: String? = null,
    val acceptedTermsVersion: String,
)

@Serializable
data class BuildingAddressDto(
    val street: String,
    val number: String,
    val neighborhood: String,
    val city: String,
    val state: String,
    val postalCode: String,
)

@Serializable
data class BuildingLocationDto(
    val lat: Double,
    val lng: Double,
)

@Serializable
data class NearestUniversityDto(
    val id: String,
    val code: String,
    val name: String,
)

@Serializable
data class MediaItemDto(
    val id: String,
    val url: String,
    val thumbUrl: String,
    val width: Int? = null,
    val height: Int? = null,
    val bytes: Long? = null,
    val createdAt: String? = null,
)

/**
 * Contrato REAL de respuesta de carga de foto (MediaContracts.cs / MediaEndpoint.cs):
 * PUT /landlord/buildings/{id}/photo → 200, POST /landlord/rooms/{id}/photos → 201.
 * Antes se declaraba BuildingDto/RoomDto, por lo que Retrofit no podía
 * deserializar la respuesta real (aunque el repositorio ignoraba el body).
 */
@Serializable
data class PhotoResponseDto(
    val id: String,
    val url: String,
    val thumbUrl: String,
    val width: Int? = null,
    val height: Int? = null,
    val bytes: Long? = null,
    val createdAt: String? = null,
)

@Serializable
data class BuildingDto(
    val id: String,
    val type: String,
    val name: String,
    val address: BuildingAddressDto,
    val location: BuildingLocationDto,
    val nearestUniversity: NearestUniversityDto,
    val distanceToUniversityKm: Double,
    val walkingMinutes: Int,
    val allowedTenants: String,
    val services: List<String>,
    val rules: String? = null,
    val status: String,
    val roomsTotal: Int = 0,
    val roomsAvailable: Int = 0,
    val version: Int,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val photo: MediaItemDto? = null,
)

@Serializable
data class CreateBuildingDto(
    val type: String,
    val name: String,
    val address: BuildingAddressDto,
    val location: BuildingLocationDto,
    val nearestUniversityId: String,
    val allowedTenants: String,
    val services: List<String>,
    val rules: String? = null,
)

@Serializable
data class DashboardSummaryDto(
    val buildings: Int = 0,
    val rooms: Int = 0,
    val available: Int = 0,
    val occupancyPercent: Double = 0.0,
    val monthlyIncome: Double = 0.0,
)

@Serializable
data class BuildingsListResponseDto(
    val items: List<BuildingDto> = emptyList(),
    val page: Int = 1,
    val pageSize: Int = 20,
    val totalItems: Long = 0,
    val totalPages: Int = 0,
    val summary: DashboardSummaryDto? = null,
)

@Serializable
data class RoomDto(
    val id: String,
    val buildingId: String,
    @Serializable(with = ApiNumberSerializer::class) val number: String,
    val floor: Int = 0,
    val price: Int? = null,
    val currency: String = "MXN",
    /** Backend: decimal? con un decimal; se redondea al entero del dominio Mobile. */
    val sizeM2: Double? = null,
    val type: String? = null,
    val bathroom: String? = null,
    val furniture: List<String> = emptyList(),
    val availableFrom: String? = null,
    val minContract: String? = null,
    val status: String = "setup",
    val version: Int = 1,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val photos: List<MediaItemDto> = emptyList(),
)

/**
 * Espejo EXACTO de `DocumentResponse` del Backend:
 * `{ id, kind, contentType, bytes, uploadedAt }`.
 * El Backend NUNCA envía `type`, `fileName`, `status` ni wrappers `ine`/`propertyProof`.
 */
@Serializable
data class BuildingDocumentDto(
    val id: String? = null,
    val kind: String? = null,
    val contentType: String? = null,
    val bytes: Long? = null,
    val uploadedAt: String? = null,
)

/** `DocumentListResponse` sólo contiene `items`. */
@Serializable
data class BuildingDocumentsResponseDto(
    val items: List<BuildingDocumentDto> = emptyList(),
)

@Serializable
data class GenerateRoomsDto(
    val floors: Int,
    @SerialName("roomsPerFloor") val roomsPerFloor: List<Int>,
    val numbering: String,
    val base: RoomBaseDto,
)

@Serializable
data class RoomBaseDto(
    val price: Int? = null,
    val sizeM2: Double? = null,
    val type: String? = null,
    val bathroom: String? = null,
    val furniture: List<String>? = null,
    val availableFrom: String? = null,
    val minContract: String? = null,
)

@Serializable
data class RoomsListResponseDto(
    val items: List<RoomDto> = emptyList(),
    val page: Int = 1,
    val pageSize: Int = 50,
    val totalItems: Long = 0,
    val totalPages: Int = 0,
)

@Serializable
data class CopyFromRoomDto(
    val sourceRoomId: String,
    val version: Int,
)

@Serializable
data class PublicationStepDto(
    val id: String,
    val done: Boolean,
)

@Serializable
data class PublicationStatusDto(
    val canPublish: Boolean,
    val steps: List<PublicationStepDto> = emptyList(),
)

@Serializable
data class LandlordRoomStatsDto(
    val roomId: String,
    val buildingId: String,
    val buildingName: String,
    @Serializable(with = ApiNumberSerializer::class) val number: String,
    val status: String,
    val price: Int,
    val views: Int,
    val favorites: Int,
    val requests: Int,
    val visits: Int,
    val agreements: Int,
    val conversion: Double,
    val rating: LandlordRatingDto? = null,
)

@Serializable
data class LandlordRatingDto(
    val average: Double,
    val count: Int,
)

@Serializable
data class LandlordStatsRoomsResponseDto(
    val items: List<LandlordRoomStatsDto> = emptyList(),
    val page: Int = 1,
    val pageSize: Int = 50,
    val totalItems: Long = 0,
    val totalPages: Int = 0,
)

@Serializable
data class ProblemDetailsDto(
    val type: String? = null,
    val title: String? = null,
    val status: Int? = null,
    val detail: String? = null,
    val code: String? = null,
)
