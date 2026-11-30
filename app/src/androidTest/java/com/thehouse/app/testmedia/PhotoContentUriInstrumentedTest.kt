package com.thehouse.app.testmedia

import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.thehouse.app.data.multimedia.MediaInspector
import com.thehouse.app.domain.multimedia.PhotoPreparation
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * D21 cierre funcional: URI content:// REAL (proveedor de prueba aislado) recorrida
 * por el código de producción MediaInspector. Sin HTTP, sin producción, sin datos del usuario.
 */
@RunWith(AndroidJUnit4::class)
class PhotoContentUriInstrumentedTest {

    @Test
    fun contentUriConMetadatosIncompletosSePreparaComoJpeg() = runBlocking {
        val context = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext
        val uri = Uri.parse("content://com.thehouse.app.testmedia.provider/synthetic.jpg")
        val validation = MediaInspector.validateImageUri(context, uri, 5L * 1024 * 1024)
        assertTrue("validation=$validation", validation is com.thehouse.app.domain.multimedia.MediaValidationResult.Valid)

        val direct = MediaInspector.sanitizeImageForUpload(context, uri, 5L * 1024 * 1024)
        assertTrue("direct=$direct", direct is com.thehouse.app.data.multimedia.PreparedMedia.Success)
        val prepared = MediaInspector.prepareForUpload(
            context = context,
            sourceUri = uri,
            maxBytes = 5L * 1024 * 1024,
            allowedMimeTypes = setOf("image/jpeg", "image/png", "image/webp"),
        )
        assertTrue("prepared=$prepared", prepared is PhotoPreparation.Ready)
        val ready = prepared as PhotoPreparation.Ready
        assertEquals("image/jpeg", ready.mimeType)
        assertTrue(ready.file.exists())
        assertTrue(ready.file.length() > 0L)
        assertTrue(ready.file.length() <= 5L * 1024 * 1024)
        assertTrue(ready.file.delete())
    }
}
