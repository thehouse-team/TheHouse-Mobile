package com.thehouse.app.domain.landlord

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

/**
 * D21 corrección funcional: `availableFrom` es una fecha contractual nullable.
 *
 * Backend (ListingRules.Date): `DateOnly.TryParseExact(value, "yyyy-MM-dd",
 * InvariantCulture)` — NO se inventan rangos de fechas adicionales. Este helper
 * valida exactamente ese formato (evitando que `2026-13-99` pase la validación)
 * y formatea la fecha para usuarios mexicanos (es-MX) sin cambiar el valor
 * serializado hacia el Backend.
 */
object RoomAvailabilityDate {
    private val CONTRACT_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE
    private val DISPLAY_FORMAT = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", Locale.forLanguageTag("es-MX"))

    /** null significa "sin fecha" (válido: el contrato declara availableFrom nullable). */
    fun parse(value: String?): LocalDate? {
        if (value.isNullOrBlank()) return null
        return try {
            LocalDate.parse(value.trim(), CONTRACT_FORMAT)
        } catch (_: DateTimeParseException) {
            null
        }
    }

    fun isValid(value: String?): Boolean =
        value.isNullOrBlank() || parse(value) != null

    /** Devuelve el valor contractual exacto o null cuando no hay fecha válida. */
    fun toContract(value: String?): String? = parse(value)?.format(CONTRACT_FORMAT)

    /** Texto comprensible para usuarios mexicanos; null cuando no hay fecha. */
    fun formatForUser(value: String?): String? = parse(value)?.let { DISPLAY_FORMAT.format(it) }

    /** Convierte milisegundos UTC del DatePicker a ISO y viceversa (sin desplazamiento de día en CDMX). */
    fun fromPickerMillis(utcMillis: Long): String =
        java.time.Instant.ofEpochMilli(utcMillis)
            .atZone(java.time.ZoneOffset.UTC)
            .toLocalDate()
            .format(CONTRACT_FORMAT)

    fun toPickerMillis(isoDate: String?): Long? = parse(isoDate)?.atStartOfDay(java.time.ZoneOffset.UTC)?.toInstant()?.toEpochMilli()
}
