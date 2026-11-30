package com.thehouse.app.domain.multimedia

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** D21 corrección funcional: mensajes concretos de rechazo de fotografías. */
class PhotoPreparationMessagesTest {

    @Test
    fun `archivo demasiado grande tiene mensaje especifico`() {
        val message = PhotoPreparationMessages.forValidation(
            MediaValidationError.FileTooLarge(6L * 1024 * 1024, 5L * 1024 * 1024)
        )!!
        assertTrue(message.contains("grande"))
        assertTrue(message.contains("5 MB"))
    }

    @Test
    fun `formato y lectura se distinguen`() {
        assertTrue(PhotoPreparationMessages.forValidation(MediaValidationError.UnsupportedMimeType("image/gif"))!!.contains("Formato"))
        assertTrue(PhotoPreparationMessages.forValidation(MediaValidationError.Unreadable)!!.contains("leer"))
        assertTrue(PhotoPreparationMessages.forValidation(MediaValidationError.MissingMimeType)!!.contains("formato"))
    }

    @Test
    fun `razones internas se clasifican sin filtrar tecnicismos`() {
        val large = PhotoPreparationMessages.forReason("La imagen procesada excede el tamaño permitido")
        assertTrue(large!!.contains("5 MB"))
        val decode = PhotoPreparationMessages.forReason("No se pudo decodificar la imagen")
        assertTrue(decode!!.contains("Formato") || decode.contains("ilegible"))
    }

    @Test
    fun `failure usa validationError antes que reason generico`() {
        assertEquals(
            PhotoPreparationMessages.forValidation(MediaValidationError.EmptyFile),
            PhotoPreparationMessages.forFailure(MediaValidationError.EmptyFile, "otro motivo"),
        )
    }
}
