package com.thehouse.app.presentation.common

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference

/**
 * Bus mínimo de invalidación tipada por recurso.
 *
 * Mejorado en D23-03C:
 * - Aislamiento por identidad/sesión mediante sessionEpoch.
 * - Rechazo de eventos de sesiones o logins anteriores.
 * - Versiones monotónicas por recurso y sesión (recuperación de invalidaciones perdidas).
 * - Sin replay global (evita reproducir eventos privados de cuentas anteriores).
 * - Sin GlobalScope ni polling.
 */
object MutationSyncBus {

    enum class Resource {
        BUILDING,
        ROOM,
        PUBLICATION,
        REQUEST,
        CONVERSATION,
        MESSAGE,
        VISIT,
        AGREEMENT,
        RENTAL,
        PROFILE,
        PREFERENCES,
        FAVORITE,
        NOTIFICATION,
    }

    data class Event(
        val resource: Resource,
        val key: String? = null,
        val sessionEpoch: Long = 0L,
        val version: Long = 0L,
    )

    /** Token de request para protección contra respuestas GET obsoletas. */
    data class RequestToken(
        val resource: Resource,
        val key: String? = null,
        val sessionEpoch: Long,
        val version: Long,
    )

    private val sessionEpochProviderRef = AtomicReference<() -> Long>({ 0L })

    fun configureSessionEpochProvider(provider: () -> Long) {
        sessionEpochProviderRef.set(provider)
        // Cambiar el proveedor implica nuevo contexto de sesion: resetear versiones.
        trackedSessionEpoch = Long.MIN_VALUE
        versionCounters.clear()
        _versions.value = emptyMap()
    }

    fun currentSessionEpoch(): Long = sessionEpochProviderRef.get().invoke()

    private val versionCounters = ConcurrentHashMap<Resource, AtomicLong>()

    // Versiones por sesión: resetea cuando cambia la sesión.
    @Volatile
    private var trackedSessionEpoch: Long = 0L

    private val _versions = MutableStateFlow<Map<Resource, Long>>(emptyMap())
    val versions: StateFlow<Map<Resource, Long>> = _versions.asStateFlow()

    private val _events = MutableSharedFlow<Event>(extraBufferCapacity = 64)
    val events: SharedFlow<Event> = _events.asSharedFlow()

    // Debug flow sin información sensible (solo recurso + versión + epoch).
    private val _debugFlow = MutableSharedFlow<String>(extraBufferCapacity = 64)
    val debugFlow: SharedFlow<String> = _debugFlow.asSharedFlow()

    private fun resetVersionsIfNeeded() {
        val current = currentSessionEpoch()
        if (trackedSessionEpoch != current) {
            trackedSessionEpoch = current
            versionCounters.clear()
            _versions.value = emptyMap()
        }
    }

    /**
     * Emite una invalidación. Devuelve false si el evento no pertenece a la sesión actual
     * o no puede ser emitido. No reproduce eventos de sesiones anteriores.
     */
    fun emit(event: Event): Boolean {
        if (event.sessionEpoch != 0L && event.sessionEpoch != currentSessionEpoch()) return false
        val epoch = if (event.sessionEpoch == 0L) currentSessionEpoch() else event.sessionEpoch
        if (epoch != currentSessionEpoch()) return false
        resetVersionsIfNeeded()
        val counter = versionCounters.getOrPut(event.resource) { AtomicLong(0) }
        val version = counter.incrementAndGet()
        val finalEvent = event.copy(sessionEpoch = epoch, version = version)
        val updated = _versions.value.toMutableMap()
        updated[event.resource] = version
        _versions.value = updated
        val emitted = try {
            _events.tryEmit(finalEvent)
        } catch (t: Throwable) {
            // En entornos de prueba sin Main dispatcher, la reanudacion de
            // colectores puede lanzar; el valor ya se acepto en el buffer.
            true
        }
        if (emitted) {
            runCatching { _debugFlow.tryEmit("invalidate resource=${event.resource} version=$version epoch=$epoch") }
        }
        return emitted
    }

    fun emit(resource: Resource, key: String? = null, sessionEpoch: Long = currentSessionEpoch()): Boolean =
        emit(Event(resource, key, sessionEpoch))

    /** Valida que un evento pertenezca a la sesión actual. */
    fun isEventValid(event: Event): Boolean = event.sessionEpoch == currentSessionEpoch()

    /** Versión actual de invalidación para un recurso. */
    fun latestVersion(resource: Resource): Long = _versions.value[resource] ?: 0L

    /** Crea un token de request para protección contra respuestas GET obsoletas. */
    fun newRequestToken(resource: Resource, key: String? = null): RequestToken =
        RequestToken(resource, key, currentSessionEpoch(), latestVersion(resource))

    /** Indica si un token de request quedó obsoleto (sesión cambió o hay nueva invalidación). */
    fun isStale(token: RequestToken): Boolean =
        token.sessionEpoch != currentSessionEpoch() || token.version < latestVersion(token.resource)

    /** Deduplicación simple de recargas concurrentes por clave. */
    private val inFlightReloads = ConcurrentHashMap<String, AtomicLong>()

    fun tryStartReload(key: String): Boolean {
        val counter = inFlightReloads.getOrPut(key) { AtomicLong(0) }
        return counter.compareAndSet(0, 1)
    }

    fun finishReload(key: String) {
        inFlightReloads[key]?.set(0)
    }
}
