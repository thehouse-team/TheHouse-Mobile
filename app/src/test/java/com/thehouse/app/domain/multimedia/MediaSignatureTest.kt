package com.thehouse.app.domain.multimedia

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** D21 cierre funcional: firma real y tamaño desconocido. */
class MediaSignatureTest {

    @Test
    fun `detecta JPEG PNG y WebP por firma`() {
        assertEquals("image/jpeg", MediaSignature.detect(byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xE0.toByte())))
        assertEquals(
            "image/png",
            MediaSignature.detect(byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)),
        )
        val webp = byteArrayOf(
            0x52, 0x49, 0x46, 0x46, 0x00, 0x00, 0x00, 0x00,
            0x57, 0x45, 0x42, 0x50
        )
        assertEquals("image/webp", MediaSignature.detect(webp))
    }

    @Test
    fun `rechaza firma desconocida`() {
        assertFalse(MediaSignature.isSupportedImage(byteArrayOf(0x00, 0x01, 0x02), MediaValidation.DEFAULT_ALLOWED_IMAGE_MIME_TYPES))
    }

    @Test
    fun `tamaño desconocido NO es invalido si la firma es valida`() {
        val result = MediaValidation.validateImageWithSignature(
            detectedMimeType = "image/jpeg",
            sizeBytes = null,
            maxBytes = 5L * 1024 * 1024,
        )
        assertTrue(result is MediaValidationResult.Valid)
    }

    @Test
    fun `tamaño conocido sobre el limite se rechaza`() {
        val result = MediaValidation.validateImageWithSignature(
            detectedMimeType = "image/png",
            sizeBytes = (5L * 1024 * 1024) + 1,
            maxBytes = 5L * 1024 * 1024,
        )
        assertTrue(result is MediaValidationResult.Invalid)
    }
}
