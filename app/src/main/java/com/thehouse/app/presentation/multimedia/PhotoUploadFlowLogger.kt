package com.thehouse.app.presentation.multimedia

import com.thehouse.app.BuildConfig

/**
 * D21 cierre funcional: diagnóstico DEBUG de fotos. Sin URI completa, rutas,
 * nombres de archivo, tokens ni contenido de la imagen.
 */
object PhotoUploadFlowLogger {
    private const val TAG = "PhotoUploadFlow"
    var sink: ((String) -> Unit)? = null

    private fun emit(message: String) {
        val target = sink
        if (target != null) target(message)
        else if (BuildConfig.DEBUG) android.util.Log.d(TAG, message)
    }

    fun selectionReceived() = emit("selection_received")
    fun streamOpened() = emit("stream_opened")
    fun formatDetected(mime: String) = emit("format_detected mime=$mime")
    fun preparationStarted() = emit("preparation_started")
    fun preparationSuccess(bytes: Long) = emit("preparation_success bytes=$bytes")
    fun preparationFailed(reason: String) = emit("preparation_failed reason=$reason")
    fun uploadStarted() = emit("upload_started")
    fun uploadSuccess(code: Int) = emit("upload_success http=$code")
    fun uploadFailed(reason: String) = emit("upload_failed reason=$reason")
    fun temporaryCleanup() = emit("temporary_cleanup")
}
