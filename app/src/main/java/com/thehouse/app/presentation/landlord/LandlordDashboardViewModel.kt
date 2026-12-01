package com.thehouse.app.presentation.landlord

import com.thehouse.app.domain.error.LandlordErrorCode
import com.thehouse.app.domain.error.LandlordException
import com.thehouse.app.domain.landlord.LandlordFlowPolicies
import com.thehouse.app.domain.model.Building
import com.thehouse.app.domain.model.DashboardSummary
import com.thehouse.app.domain.model.LandlordRoomStats
import com.thehouse.app.domain.model.RentalMode
import com.thehouse.app.domain.usecase.GetLandlordBuildingsUseCase
import com.thehouse.app.domain.usecase.GetLandlordProfileUseCase
import com.thehouse.app.domain.usecase.GetLandlordStatsRoomsUseCase
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.atomic.AtomicBoolean
import com.thehouse.app.presentation.common.BaseViewModel
import com.thehouse.app.presentation.common.MutationSyncBus
import com.thehouse.app.presentation.common.UiEvent

/** Estados UI del dashboard de arrendador: Loading/Empty/Content/Error/LandlordRequired. */
data class LandlordDashboardUiState(
    val isLoading: Boolean = false,
    val notLandlord: Boolean = false,
    val buildingCount: Int = 0,
    val buildings: List<Building> = emptyList(),
    val summary: DashboardSummary? = null,
    val roomStats: List<LandlordRoomStats> = emptyList(),
    /** true cuando la consulta de estadísticas falló: nunca se muestra lista vacía ficticia. */
    val roomStatsUnavailable: Boolean = false,
    val errorCode: LandlordErrorCode? = null,
    val errorMessage: String? = null,
)

sealed interface LandlordDashboardEvent : UiEvent {
    data object Load : LandlordDashboardEvent
    data object Retry : LandlordDashboardEvent
}

sealed interface LandlordDashboardEffect : com.thehouse.app.presentation.common.UiEffect {
    data class ShowMessage(val text: String) : LandlordDashboardEffect
}

class LandlordDashboardViewModel(
    private val getProfile: GetLandlordProfileUseCase,
    private val getBuildings: GetLandlordBuildingsUseCase,
    private val getLandlordStatsRooms: GetLandlordStatsRoomsUseCase,
) : BaseViewModel<LandlordDashboardUiState, LandlordDashboardEvent, LandlordDashboardEffect>(
    LandlordDashboardUiState(),
) {

    private val reloadMutex = Mutex()
    private val reloadRequested = AtomicBoolean(false)
    private var reloadJob: Job? = null

    init {
        load()
        launch {
            MutationSyncBus.events.collect { event ->
                if (!MutationSyncBus.isEventValid(event)) return@collect
                if (event.resource == MutationSyncBus.Resource.BUILDING ||
                    event.resource == MutationSyncBus.Resource.ROOM ||
                    event.resource == MutationSyncBus.Resource.PUBLICATION
                ) {
                    // D24 P1: agrupar eventos de una misma mutación; no descartar invalidaciones nuevas.
                    scheduleDashboardReload()
                }
            }
        }
    }

    /** Single-flight asíncrono real: no liberar el lock antes de terminar la carga. */
    private fun scheduleDashboardReload() {
        reloadRequested.set(true)
        if (reloadJob?.isActive == true) return
        reloadJob = launch {
            try {
                do {
                    reloadRequested.set(false)
                    reloadMutex.withLock { doLoad() }
                    // Reconciliar invalidaciones que ocurrieron durante la carga.
                } while (reloadRequested.get())
            } finally {
                reloadJob = null
            }
        }
    }

    override fun onEvent(event: LandlordDashboardEvent) {
        when (event) {
            LandlordDashboardEvent.Load, LandlordDashboardEvent.Retry -> load()
        }
    }

    fun load() {
        scheduleDashboardReload()
    }

    private suspend fun doLoad() {
        // Protección contra respuestas obsoletas.
        val token = MutationSyncBus.newRequestToken(MutationSyncBus.Resource.BUILDING)
        updateState {
            // No mostrar datos obsoletos junto al estado de error/carga.
            it.copy(
                isLoading = true,
                notLandlord = false,
                buildings = emptyList(),
                roomStats = emptyList(),
                roomStatsUnavailable = false,
                summary = null,
                errorCode = null,
                errorMessage = null,
            )
        }
        val profile = getProfile()
        profile.fold(
            onSuccess = { profileValue ->
                if (profileValue == null) {
                    if (!MutationSyncBus.isStale(token)) {
                        updateState { it.copy(isLoading = false, notLandlord = true) }
                    }
                    return
                }
                loadDashboardData(token)
            },
            onFailure = { throwable -> if (!MutationSyncBus.isStale(token)) handleFailure(throwable) },
        )
    }

    private suspend fun loadDashboardData(token: MutationSyncBus.RequestToken) {
        val (buildingsResult, roomStatsResult) = coroutineScope {
            val buildingsDeferred = async { getBuildings() }
            val statsDeferred = async { loadRoomStats() }
            buildingsDeferred.await() to statsDeferred.await()
        }

        // No sobrescribir con una respuesta GET obsoleta.
        if (MutationSyncBus.isStale(token)) return

        buildingsResult.fold(
            onSuccess = { page ->
                val stats = roomStatsResult.getOrNull()
                updateState {
                    it.copy(
                        isLoading = false,
                        buildingCount = page.totalItems.toInt(),
                        buildings = page.items,
                        summary = page.summary,
                        roomStats = stats.orEmpty(),
                        roomStatsUnavailable = stats == null,
                    )
                }
            },
            onFailure = { throwable -> handleFailure(throwable) },
        )
    }

    private suspend fun loadRoomStats(): Result<List<LandlordRoomStats>> {
        // Backend valida "to" contra la fecha de Ciudad de México, no contra la zona del
        // dispositivo. Usar LocalDate.now() podía enviar un "to" futuro y provocar 400.
        val (from, to) = LandlordFlowPolicies.statsRange()
        return getLandlordStatsRooms(from = from, to = to).map { it.items }
    }

    private fun handleFailure(throwable: Throwable) {
        val exception = throwable as? LandlordException
        updateState {
            it.copy(
                isLoading = false,
                notLandlord = exception?.code == LandlordErrorCode.LANDLORD_REQUIRED,
                errorCode = exception?.code,
                errorMessage = LandlordErrorMessages.map(exception),
            )
        }
    }
}

/** Alta del modo arrendador (POST /landlord/profile). */
data class LandlordProfileUiState(
    val fullName: String = "",
    val phone: String = "",
    val rentalMode: RentalMode = RentalMode.INDIVIDUAL,
    val rfc: String = "",
    val acceptedTerms: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
) {
    val fullNameError: String? = if (fullName.length in 2..120) null else "Nombre de 2 a 120 caracteres."
    val phoneError: String? = if (PHONE_REGEX.matches(phone)) null else "Formato: +52 seguido de 10 dígitos."
    val rfcError: String? = when {
        rentalMode == RentalMode.INDIVIDUAL -> null
        rfc.length == 12 -> null
        else -> "RFC de persona moral: 12 caracteres."
    }
    val termsError: String? = if (acceptedTerms) null else "Debes aceptar los términos."
    val isValid: Boolean =
        fullNameError == null && phoneError == null && rfcError == null && termsError == null

    private companion object {
        val PHONE_REGEX = Regex("^\\+52\\d{10}$")
    }
}

sealed interface LandlordProfileEvent : UiEvent {
    data class FullNameChanged(val value: String) : LandlordProfileEvent
    data class PhoneChanged(val value: String) : LandlordProfileEvent
    data class RentalModeChanged(val mode: RentalMode) : LandlordProfileEvent
    data class RfcChanged(val value: String) : LandlordProfileEvent
    data class TermsToggled(val accepted: Boolean) : LandlordProfileEvent
    data object Submit : LandlordProfileEvent
}

/** Versión vigente de términos configurada en el Backend (LandlordTerms:Version). */
const val LANDLORD_TERMS_VERSION = "2026-11"

sealed interface LandlordProfileEffect : com.thehouse.app.presentation.common.UiEffect {
    data object Activated : LandlordProfileEffect
}

class LandlordProfileViewModel(
    private val activateLandlord: com.thehouse.app.domain.usecase.ActivateLandlordUseCase,
) : BaseViewModel<LandlordProfileUiState, LandlordProfileEvent, LandlordProfileEffect>(
    LandlordProfileUiState(),
) {

    override fun onEvent(event: LandlordProfileEvent) {
        when (event) {
            is LandlordProfileEvent.FullNameChanged ->
                updateState { it.copy(fullName = event.value) }
            is LandlordProfileEvent.PhoneChanged ->
                updateState { it.copy(phone = event.value) }
            is LandlordProfileEvent.RentalModeChanged ->
                updateState { it.copy(rentalMode = event.mode) }
            is LandlordProfileEvent.RfcChanged ->
                updateState { it.copy(rfc = event.value) }
            is LandlordProfileEvent.TermsToggled ->
                updateState { it.copy(acceptedTerms = event.accepted) }
            LandlordProfileEvent.Submit -> submit()
        }
    }

    /** Protección contra doble submit: un guard en isSaving. */
    private fun submit() {
        val current = uiState.value
        if (current.isSaving || !current.isValid) return
        updateState { it.copy(isSaving = true, errorMessage = null) }
        launch {
            activateLandlord(
                fullName = current.fullName.trim(),
                phone = current.phone.trim(),
                rentalMode = current.rentalMode,
                rfc = if (current.rentalMode == RentalMode.AGENCY) current.rfc.trim() else null,
                acceptedTermsVersion = LANDLORD_TERMS_VERSION,
            ).fold(
                onSuccess = { _ ->
                    updateState { it.copy(isSaving = false) }
                    sendEffect(LandlordProfileEffect.Activated)
                },
                onFailure = { throwable ->
                    val exception = throwable as? LandlordException
                    updateState {
                        it.copy(
                            isSaving = false,
                            errorMessage = LandlordErrorMessages.map(exception),
                        )
                    }
                },
            )
        }
    }
}
