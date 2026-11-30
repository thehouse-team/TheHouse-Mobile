package com.thehouse.app.domain.multimedia

/**
 * D21 cierre funcional: detección del formato REAL por firma de bytes.
 * Photo Picker puede devolver MIME null o genérico, además de metadatos
 * incompletos; la extensión y el MIME declarado NO son pruebas suficientes.
 */
object MediaSignature {
    private val JPEG = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte())
    private val PNG = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)
    private val WEBP = byteArrayOf(0x52, 0x49, 0x46, 0x46) // RIFF; se confirma 'WEBP' en offset 8

    fun detect(prefix: ByteArray): String? = when {
        prefix.size >= JPEG.size && JPEG.indices.all { prefix[it] == JPEG[it] } -> "image/jpeg"
        prefix.size >= PNG.size && PNG.indices.all { prefix[it] == PNG[it] } -> "image/png"
        prefix.size >= 12 &&
            WEBP.indices.all { prefix[it] == WEBP[it] } &&
            prefix[8] == 0x57.toByte() && prefix[9] == 0x45.toByte() &&
            prefix[10] == 0x42.toByte() && prefix[11] == 0x50.toByte() -> "image/webp"
        else -> null
    }

    fun isSupportedImage(prefix: ByteArray, allowed: Set<String>): Boolean =
        detect(prefix)?.let { it in allowed } ?: false
}
