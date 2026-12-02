package com.thehouse.app.data.remote.dto.room

import kotlinx.serialization.Serializable

/** DTO espejo de SearchContracts: RoomMapResponse / RoomMarker. */
@Serializable
data class RoomMapResponseDto(
    val items: List<RoomMarkerDto> = emptyList(),
)

@Serializable
data class RoomMarkerDto(
    val id: String,
    val price: Int,
    val approxLocation: ApproxLocationDto,
    val distanceKm: Double,
)

/** DTO espejo de SearchContracts: RoomCountResponse. */
@Serializable
data class RoomCountResponseDto(
    val count: Int,
)

/** DTO espejo de SearchContracts: PlaceSearchResponse / PlaceItem. */
@Serializable
data class PlaceSearchResponseDto(
    val items: List<PlaceItemDto> = emptyList(),
)

@Serializable
data class PlaceItemDto(
    val id: String,
    val name: String,
    val type: String,
    val approxLocation: ApproxLocationDto,
    val distanceKm: Double,
)
