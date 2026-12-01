package com.thehouse.app.presentation.common

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Bus mínimo de invalidación tipada por recurso.
 *
 * No es un bus global indiscriminado: cada evento declara un [Resource] afectado y una clave
 * opcional. Los ViewModels se suscriben y recargan únicamente cuando el recurso les corresponde.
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
    )

    private val _events = MutableSharedFlow<Event>(extraBufferCapacity = 64)
    val events: SharedFlow<Event> = _events.asSharedFlow()

    fun emit(event: Event): Boolean = _events.tryEmit(event)

    fun emit(resource: Resource, key: String? = null, sessionEpoch: Long = 0L): Boolean =
        emit(Event(resource, key, sessionEpoch))
}