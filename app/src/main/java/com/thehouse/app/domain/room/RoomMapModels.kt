package com.thehouse.app.domain.room

/** Marcador de mapa (contrato SearchContracts.RoomMarker). */
data class RoomMapMarker(
    val id: String,
    val price: Int,
    val approxLocation: ApproxLocation,
    val distanceKm: Double,
)

data class RoomMapResult(
    val items: List<RoomMapMarker>,
)

data class RoomCountResult(
    val count: Int,
)

/** Place (colonias/pueblos) - contrato SearchContracts.PlaceItem. */
data class PlaceItem(
    val id: String,
    val name: String,
    val type: String,
    val approxLocation: ApproxLocation,
    val distanceKm: Double,
)

data class PlaceSearchResult(
    val items: List<PlaceItem>,
)

/**
 * BBox contractual: minLng,minLat,maxLng,maxLat.
 * Lado máximo 0.3 grados.
 */
data class Bbox(
    val minLng: Double,
    val minLat: Double,
    val maxLng: Double,
    val maxLat: Double,
) {
    fun toQueryValue(): String = "$minLng,$minLat,$maxLng,$maxLat"

    fun isValid(): Boolean =
        minLng.isFinite() && minLat.isFinite() && maxLng.isFinite() && maxLat.isFinite() &&
            minLng >= -180.0 && maxLng <= 180.0 && minLat >= -90.0 && maxLat <= 90.0 &&
            minLng < maxLng && minLat < maxLat &&
            (maxLng - minLng) <= MAX_SIDE_DEGREES && (maxLat - minLat) <= MAX_SIDE_DEGREES

    companion object {
        const val MAX_SIDE_DEGREES = 0.3

        fun fromQueryValue(value: String): Bbox? {
            val parts = value.split(",")
            if (parts.size != 4) return null
            val nums = parts.map { it.toDoubleOrNull() ?: return null }
            return Bbox(nums[0], nums[1], nums[2], nums[3])
        }
    }
}
