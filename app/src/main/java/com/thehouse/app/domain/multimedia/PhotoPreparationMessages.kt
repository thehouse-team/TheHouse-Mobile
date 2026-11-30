package com.thehouse.app.domain.multimedia

import java.io.File

/** Resultado de preparar una foto para upload (sin Android en la firma). */
sealed interface PhotoPreparation {
    data class Ready(val file: File, val mimeType: String) : PhotoPreparation
    data class Rejected(val message: String) : PhotoPreparation
    data object Cancelled : PhotoPreparation
}

/**
 * D21 corrección funcional: el mensaje genérico ("JPEG, PNG o WebP de hasta 5 MB")
 * no distinguía la causa real del rechazo. Este mapa es puro (sin Android), por lo
 * que puede probarse en JVM y se usa igual para fotos de edificio y de habitación.
 */
object PhotoPreparationMessages {
    fun forValidation(error: MediaValidationError?): String? = when (error) {
        is MediaValidationError.FileTooLarge ->
            "La imagen es demasiado grande (máximo 5 MB). Puedes optimizarla antes de subirla."
        is MediaValidationError.UnsupportedMimeType ->
            "Formato incompatible. Usa una imagen JPEG, PNG o WebP."
        MediaValidationError.MissingMimeType ->
            "No se pudo identificar el formato de la imagen. Usa JPEG, PNG o WebP."
        MediaValidationError.UnknownSize, MediaValidationError.EmptyFile ->
            "El archivo está vacío o no se pudo leer. Selecciona otra imagen."
        MediaValidationError.Unreadable ->
            "No se pudo leer la imagen. Revisa el permiso de acceso al archivo e inténtalo de nuevo."
        null -> null
    }

    /**
     * `MediaInspector.Failure.reason` es texto libre de debug; se clasifica por
     * substrings estables para no filtrar detalles técnicos al usuario.
     */
    fun forReason(reason: String): String? {
        val lower = reason.lowercase()
        return when {
            "too_large" in lower || "too large" in lower || "excede" in lower || "large" in lower ->
                "La imagen es demasiado grande (máximo 5 MB). Puedes optimizarla antes de subirla."
            "mime" in lower || "format" in lower || "decode" in lower || "decod" in lower || "bitmap" in lower ->
                "Formato incompatible o imagen ilegible. Usa JPEG, PNG o WebP válidos."
            "empty" in lower || "length" in lower || "read" in lower || "permission" in lower ->
                "No se pudo leer el archivo. Revisa el permiso de acceso y selecciona otra imagen."
            else -> "No se pudo preparar la imagen. Selecciona otra imagen o inténtalo de nuevo."
        }
    }

    fun forFailure(validationError: MediaValidationError?, reason: String): String =
        forValidation(validationError) ?: forReason(reason) ?: "No se pudo preparar la imagen."
}
