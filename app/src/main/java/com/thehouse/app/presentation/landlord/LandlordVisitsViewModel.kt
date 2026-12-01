package com.thehouse.app.presentation.landlord

import com.thehouse.app.domain.error.VisitException
import com.thehouse.app.domain.model.LandlordVisit
import com.thehouse.app.domain.model.LandlordVisitStatusFilter
import com.thehouse.app.domain.usecase.CancelLandlordVisitUseCase
import com.thehouse.app.domain.usecase.ConfirmLandlordVisitUseCase
import com.thehouse.app.domain.usecase.GetLandlordVisitsUseCase
import com.thehouse.app.domain.usecase.RescheduleLandlordVisitUseCase
import com.thehouse.app.presentation.common.BaseViewModel
import com.thehouse.app.presentation.common.MutationSyncBus
import com.thehouse.app.presentation.common.UiEffect
import com.thehouse.app.presentation.common.UiEvent
import com.thehouse.app.presentation.visits.VisitErrorMessages

data class LandlordVisitsUiState(
    val isLoading: Boolean = false,
    val items: List<LandlordVisit> = emptyList(),
    val statusFilter: LandlordVisitStatusFilter? = null,
    val busyId: String? = null,
    val infoMessage: String? = null,
    val errorCode: com.thehouse.app.domain.error.VisitErrorCode? = null,
    val errorMessage: String? = null,
)

sealed interface LandlordVisitsEvent : UiEvent {
    data object Load : LandlordVisitsEvent
    data class FilterChanged(val status: LandlordVisitStatusFilter?) : LandlordVisitsEvent
    data class Confirm(val id: String) : LandlordVisitsEvent
    data class Reschedule(val id: String, val scheduledAt: String, val note: String?) :
        LandlordVisitsEvent
    data class Cancel(val id: String, val reason: String, val note: String?) : LandlordVisitsEvent
}

sealed interface LandlordVisitsEffect : UiEffect {
    data class ShowMessage(val text: String) : LandlordVisitsEffect
}

/**
 * Calendario del arrendador. Todas las acciones son las del contrato real
 * (`GET /landlord/visits`, confirm/reschedule/cancel). No se inventa `reject`.
 */
class LandlordVisitsViewModel(
    private val getLandlordVisits: GetLandlordVisitsUseCase,
    private val confirmVisit: ConfirmLandlordVisitUseCase,
    private val rescheduleVisit: RescheduleLandlordVisitUseCase,
    private val cancelVisit: CancelLandlordVisitUseCase,
) : BaseViewModel<LandlordVisitsUiState, LandlordVisitsEvent, LandlordVisitsEffect>(
    LandlordVisitsUiState(),
) {

    init {
        load()
    }

    override fun onEvent(event: LandlordVisitsEvent) {
        when (event) {
            LandlordVisitsEvent.Load -> load()
            is LandlordVisitsEvent.FilterChanged -> {
                updateState { it.copy(statusFilter = event.status) }
                load()
            }
            is LandlordVisitsEvent.Confirm -> confirm(event.id)
            is LandlordVisitsEvent.Reschedule ->
                reschedule(event.id, event.scheduledAt, event.note)
            is LandlordVisitsEvent.Cancel -> cancel(event.id, event.reason, event.note)
        }
    }

    fun load(clearInfo: Boolean = true) {
        updateState { current ->
            current.copy(
                isLoading = true,
                errorCode = null,
                errorMessage = null,
                infoMessage = if (clearInfo) null else current.infoMessage,
            )
        }
        launch {
            getLandlordVisits(status = uiState.value.statusFilter).fold(
                onSuccess = { page -> updateState { it.copy(isLoading = false, items = page.items) } },
                onFailure = { throwable -> handleFailure(throwable) },
            )
        }
    }

    private fun confirm(id: String) {
        if (uiState.value.busyId != null) return
        updateState { it.copy(busyId = id, errorCode = null, errorMessage = null, infoMessage = null) }
        launch {
            confirmVisit(id).fold(
                onSuccess = { updated -> applyUpdated(id, updated, "Visita confirmada.") },
                onFailure = { throwable -> handleFailure(throwable) },
            )
        }
    }

    private fun reschedule(id: String, scheduledAt: String, note: String?) {
        if (uiState.value.busyId != null) return
        updateState { it.copy(busyId = id, errorCode = null, errorMessage = null, infoMessage = null) }
        launch {
            rescheduleVisit(id, scheduledAt, note).fold(
                onSuccess = { updated -> applyUpdated(id, updated, "Visita reprogramada.") },
                onFailure = { throwable -> handleFailure(throwable) },
            )
        }
    }

    private fun cancel(id: String, reason: String, note: String?) {
        if (uiState.value.busyId != null) return
        updateState { it.copy(busyId = id, errorCode = null, errorMessage = null, infoMessage = null) }
        launch {
            cancelVisit(id, reason, note).fold(
                onSuccess = { updated -> applyUpdated(id, updated, "Visita cancelada.") },
                onFailure = { throwable -> handleFailure(throwable) },
            )
        }
    }

    /** Actualiza la tarjeta con la respuesta REAL del Backend y recarga el calendario. */
    private fun applyUpdated(id: String, updated: LandlordVisit, message: String) {
        updateState { current ->
            current.copy(
                busyId = null,
                items = current.items.map { if (it.id == id) updated else it },
                infoMessage = message,
            )
        }
        sendEffect(LandlordVisitsEffect.ShowMessage(message))
        MutationSyncBus.emit(MutationSyncBus.Resource.VISIT, id)
        load(clearInfo = false)
    }

    private fun handleFailure(throwable: Throwable) {
        val exception = throwable as? VisitException
        val message = VisitErrorMessages.map(exception?.code, exception?.domainError)
        updateState {
            it.copy(
                isLoading = false,
                busyId = null,
                errorCode = exception?.code,
                errorMessage = message,
            )
        }
        sendEffect(LandlordVisitsEffect.ShowMessage(message))
    }
}
