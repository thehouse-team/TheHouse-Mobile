package com.thehouse.app.presentation.landlord

import com.thehouse.app.domain.landlord.RoomAvailabilityDate
import java.util.Locale

/**
 * D21 cierre funcional: ÚNICA fuente de validación del formulario de cuartos.
 * Contrato Backend verificado en solo lectura (LandlordContracts.RoomDataRequest /
 * UpdateRoomRequest, ListingRules):
 * - Floors 1..30, RoomsPerFloor 1..30 (GenerateRoomsRequest).
 * - Price int? 500..50000.
 * - SizeM2 decimal? 4..200 CUANDO SE PROPORCIONA (nullable).
 * - AvailableFrom string? ISO yyyy-MM-dd (nullable).
 * - Number int? 1..9999 y Floor entero SOLO en edición.
 * No se imponen campos obligatorios que el Backend permite omitir.
 */
enum class RoomFormField(val label: String) {
    FLOORS("Pisos"),
    ROOMS_PER_FLOOR("Cuartos por piso"),
    PRICE("Precio"),
    SIZE("Tamaño"),
    AVAILABLE_FROM("Disponible desde"),
    NUMBER("Número"),
    FLOOR("Piso"),
}

/** Normaliza coma decimal y espacios sin alterar el texto mostrado al usuario. */
internal fun roomDecimalOrNull(value: String): Double? =
    value.trim().replace(',', '.').takeIf { it.isNotEmpty() }?.toDoubleOrNull()

internal fun roomIntOrNull(value: String): Int? = value.trim().toIntOrNull()

object RoomFormValidation {

    fun errors(
        floors: String,
        roomsPerFloor: String,
        price: String,
        sizeM2: String,
        availableFrom: String,
        number: String,
        floor: String,
        isEdit: Boolean,
    ): Map<RoomFormField, String> {
        val result = linkedMapOf<RoomFormField, String>()

        val floorsValue = roomIntOrNull(floors)
        if (floorsValue == null || floorsValue !in 1..30) {
            result[RoomFormField.FLOORS] = "Pisos entre 1 y 30."
        }
        val perFloor = roomIntOrNull(roomsPerFloor)
        if (perFloor == null || perFloor !in 1..30) {
            result[RoomFormField.ROOMS_PER_FLOOR] = "1 a 30 cuartos por piso."
        }
        val priceValue = roomIntOrNull(price)
        if (priceValue == null || priceValue !in 500..50_000) {
            result[RoomFormField.PRICE] = "Entre 500 y 50 000 MXN."
        }
        // SizeM2 es nullable: vacío es válido y se envía null.
        if (sizeM2.isNotBlank()) {
            val size = roomDecimalOrNull(sizeM2)
            if (size == null || size < 4.0 || size > 200.0) {
                result[RoomFormField.SIZE] = "Entre 4 y 200 m²."
            }
        }
        if (!RoomAvailabilityDate.isValid(availableFrom)) {
            result[RoomFormField.AVAILABLE_FROM] = "Selecciona una fecha válida (ej. 5 de enero de 2027)."
        }
        if (isEdit) {
            val numberValue = roomIntOrNull(number)
            if (numberValue == null || numberValue !in 1..9999) {
                result[RoomFormField.NUMBER] = "Número entero entre 1 y 9999."
            }
            if (roomIntOrNull(floor) == null) {
                result[RoomFormField.FLOOR] = "Escribe el piso."
            }
        }
        return result
    }

    fun summary(fields: Collection<RoomFormField>): String =
        "Revisa: " + fields.joinToString(", ") { it.label.lowercase(Locale("es", "MX")) } + "."

    fun logFields(fields: Collection<RoomFormField>): String =
        fields.joinToString(",") { it.name }
}
