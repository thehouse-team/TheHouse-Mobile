package com.thehouse.app.domain.usecase

import com.thehouse.app.domain.room.Bbox
import com.thehouse.app.domain.room.PlaceSearchResult
import com.thehouse.app.domain.room.RoomCountResult
import com.thehouse.app.domain.room.RoomMapResult
import com.thehouse.app.domain.room.RoomSearchFilters

interface RoomMapRepository {
    suspend fun mapRooms(filters: RoomSearchFilters, bbox: Bbox): Result<RoomMapResult>
    suspend fun countRooms(filters: RoomSearchFilters): Result<RoomCountResult>
    suspend fun searchPlaces(query: String, universityId: String): Result<PlaceSearchResult>
}

class MapRoomsUseCase(private val repository: RoomMapRepository) {
    suspend operator fun invoke(filters: RoomSearchFilters, bbox: Bbox): Result<RoomMapResult> =
        repository.mapRooms(filters, bbox)
}

class CountRoomsUseCase(private val repository: RoomMapRepository) {
    suspend operator fun invoke(filters: RoomSearchFilters): Result<RoomCountResult> =
        repository.countRooms(filters)
}

class SearchPlacesUseCase(private val repository: RoomMapRepository) {
    suspend operator fun invoke(query: String, universityId: String): Result<PlaceSearchResult> =
        repository.searchPlaces(query, universityId)
}
