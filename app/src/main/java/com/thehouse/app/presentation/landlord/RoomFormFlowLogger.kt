package com.thehouse.app.presentation.landlord

import com.thehouse.app.BuildConfig

/**
 * D21 cierre funcional: diagnóstico DEBUG del formulario de cuartos.
 * Solo nombres de campos, categorías de error, tipo de operación y resultado.
 * NUNCA valores capturados (precio, dirección, nombres, fechas personales).
 */
object RoomFormFlowLogger {
    private const val TAG = "RoomFormFlow"

    /** Inyectable desde pruebas JVM para no depender de android.util.Log. */
    var sink: ((String) -> Unit)? = null

    private fun emit(message: String) {
        val target = sink
        if (target != null) {
            target(message)
        } else if (BuildConfig.DEBUG) {
            android.util.Log.d(TAG, message)
        }
    }

    fun validationFailed(fields: String) = emit("validation_failed fields=$fields")
    fun submitStarted(operation: String) = emit("submit_started operation=$operation")
    fun submitSuccess(operation: String) = emit("submit_success operation=$operation")
    fun submitFailed(reason: String) = emit("submit_failed reason=$reason")
}
