package com.thehouse.app.presentation.landlord

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.thehouse.app.domain.model.LandlordVisit
import com.thehouse.app.domain.model.LandlordVisitStatusFilter
import com.thehouse.app.domain.model.VisitStatus
import com.thehouse.app.domain.usecase.VisitScheduleOptions
import com.thehouse.app.domain.usecase.VisitValidator
import com.thehouse.app.presentation.components.EmptyStateView
import com.thehouse.app.presentation.components.ErrorStateView
import com.thehouse.app.presentation.components.InlineMessage
import com.thehouse.app.presentation.components.LoadingView
import com.thehouse.app.presentation.components.SectionHeader
import com.thehouse.app.presentation.components.StatusChip
import com.thehouse.app.presentation.components.StatusTone
import com.thehouse.app.presentation.components.TheHouseCard
import com.thehouse.app.presentation.components.TheHousePrimaryButton
import com.thehouse.app.presentation.components.TheHouseScreen
import com.thehouse.app.presentation.components.TheHouseSecondaryButton
import com.thehouse.app.ui.theme.Spacing
import java.time.Instant
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

private val VISIT_TIME: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

/** Valores literales del contrato Backend (`VisitStatusText`). */
private val VisitStatus.api: String
    get() = when (this) {
        VisitStatus.REQUESTED -> "requested"
        VisitStatus.CONFIRMED -> "confirmed"
        VisitStatus.CANCELLED -> "cancelled"
    }

/**
 * Calendario del arrendador: visitas recibidas sobre cuartos propios.
 * Acciones disponibles según el estado real del Backend:
 * REQUESTED → confirmar / reprogramar / cancelar; CONFIRMED → reprogramar / cancelar.
 * No se ofrece `reject` porque el Backend no lo expone.
 */
@Composable
fun LandlordVisitsDestination(
    factory: ViewModelProvider.Factory,
    onBack: () -> Unit,
) {
    val viewModel: LandlordVisitsViewModel = viewModel(factory = factory)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var message by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            if (effect is LandlordVisitsEffect.ShowMessage) message = effect.text
        }
    }
    LandlordVisitsScreen(
        state = state,
        message = message,
        onBack = onBack,
        onFilterChanged = { viewModel.onEvent(LandlordVisitsEvent.FilterChanged(it)) },
        onRetry = { viewModel.onEvent(LandlordVisitsEvent.Load) },
        onConfirm = { viewModel.onEvent(LandlordVisitsEvent.Confirm(it)) },
        onReschedule = { id, scheduledAt, note ->
            viewModel.onEvent(LandlordVisitsEvent.Reschedule(id, scheduledAt, note))
        },
        onCancel = { id, reason, note ->
            viewModel.onEvent(LandlordVisitsEvent.Cancel(id, reason, note))
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LandlordVisitsScreen(
    state: LandlordVisitsUiState,
    message: String? = null,
    onBack: () -> Unit,
    onFilterChanged: (LandlordVisitStatusFilter?) -> Unit,
    onRetry: () -> Unit,
    onConfirm: (String) -> Unit,
    onReschedule: (String, String, String?) -> Unit,
    onCancel: (String, String, String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val filters = listOf(
        null to "Todas",
        LandlordVisitStatusFilter.REQUESTED to "Solicitadas",
        LandlordVisitStatusFilter.CONFIRMED to "Confirmadas",
        LandlordVisitStatusFilter.CANCELLED to "Canceladas",
    )
    var rescheduling by remember { mutableStateOf<String?>(null) }
    var cancelling by remember { mutableStateOf<String?>(null) }
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }
    var selectedTime by remember { mutableStateOf<String?>(null) }
    var rescheduleNote by remember { mutableStateOf("") }
    var cancelReason by remember { mutableStateOf("not_available") }
    var cancelNote by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    TheHouseScreen(
        title = "Visitas recibidas",
        subtitle = "Agenda y administra los recorridos de tus cuartos",
        onBack = onBack,
        modifier = modifier,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = Spacing.xl, vertical = Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            message?.let { InlineMessage(text = it, tone = StatusTone.Success) }
            state.infoMessage?.let { InlineMessage(text = it, tone = StatusTone.Success) }
            state.errorMessage?.let { InlineMessage(text = it) }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                filters.forEach { (status, label) ->
                    FilterChip(
                        selected = state.statusFilter == status,
                        onClick = { onFilterChanged(status) },
                        label = { Text(label) },
                    )
                }
            }

            when {
                state.isLoading -> LoadingView(
                    message = "Cargando visitas…",
                    modifier = Modifier.fillMaxWidth().weight(1f),
                )
                state.errorMessage != null && state.items.isEmpty() -> ErrorStateView(
                    title = "No se pudieron cargar las visitas",
                    message = state.errorMessage,
                    onRetry = onRetry,
                    modifier = Modifier.fillMaxWidth().weight(1f),
                )
                state.items.isEmpty() -> EmptyStateView(
                    title = "Sin visitas",
                    message = "Cuando un estudiante agende un recorrido, aparecerá aquí.",
                    modifier = Modifier.fillMaxWidth().weight(1f),
                )
                else -> LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md),
                    contentPadding = PaddingValues(bottom = Spacing.lg),
                ) {
                    item {
                        SectionHeader(
                            title = "Calendario",
                            subtitle = "${state.items.size} visita(s) en el rango",
                        )
                    }
                    items(state.items, key = { it.id }) { visit ->
                        LandlordVisitCard(
                            visit = visit,
                            isBusy = state.busyId == visit.id,
                            onConfirm = { onConfirm(visit.id) },
                            onReschedule = { rescheduling = visit.id },
                            onCancel = { cancelling = visit.id },
                        )
                    }
                }
            }
        }
    }

    rescheduling?.let { id ->
        RescheduleDialog(
            id = id,
            note = rescheduleNote,
            onNoteChanged = { rescheduleNote = it },
            date = selectedDate,
            time = selectedTime,
            onPickDate = { showDatePicker = true },
            onTimeSelected = { selectedTime = it },
            onDismiss = {
                rescheduling = null
                selectedDate = null
                selectedTime = null
                rescheduleNote = ""
            },
            onSubmit = { scheduledAt ->
                onReschedule(id, scheduledAt, rescheduleNote.takeIf { it.isNotBlank() })
                rescheduling = null
                selectedDate = null
                selectedTime = null
                rescheduleNote = ""
            },
        )
    }

    cancelling?.let { id ->
        CancelDialog(
            id = id,
            reason = cancelReason,
            note = cancelNote,
            onReasonChanged = { cancelReason = it },
            onNoteChanged = { cancelNote = it },
            onDismiss = { cancelling = null },
            onSubmit = {
                onCancel(id, cancelReason, cancelNote.takeIf { it.isNotBlank() })
                cancelling = null
            },
        )
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let {
                        selectedDate = VisitScheduleOptions.dateFromPickerMillis(it)
                        selectedTime = null
                    }
                    showDatePicker = false
                }) { Text("Aceptar") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") } },
        ) { DatePicker(state = pickerState) }
    }
}

@Composable
private fun LandlordVisitCard(
    visit: LandlordVisit,
    isBusy: Boolean,
    onConfirm: () -> Unit,
    onReschedule: () -> Unit,
    onCancel: () -> Unit,
) {
    val whenText = runCatching {
        visit.scheduledAt.atZone(VisitValidator.TIME_ZONE)
            .format(DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm"))
    }.getOrDefault(visit.scheduledAt.toString())
    TheHouseCard(
        modifier = Modifier.semantics {
            contentDescription = "Visita a ${visit.roomTitle}, $whenText, " +
                LandlordErrorMessages.statusLabel(visit.status.api)
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = visit.roomTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                StatusChip(
                    label = LandlordErrorMessages.statusLabel(visit.status.api),
                    tone = when (visit.status) {
                        VisitStatus.CONFIRMED -> StatusTone.Success
                        VisitStatus.CANCELLED -> StatusTone.Neutral
                        else -> StatusTone.Warning
                    },
                )
            }
            Text(
                text = "Cuando: $whenText (${visit.timeZone})",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            visit.previousScheduledAt?.let { previous ->
                val previousText = previous.atZone(VisitValidator.TIME_ZONE)
                    .format(DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm"))
                Text(
                    text = "Reprogramada desde: $previousText",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            val student = listOfNotNull(visit.studentName, visit.studentUniversity)
                .joinToString(" · ")
            if (student.isNotBlank()) {
                Text(
                    text = "Estudiante: $student",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            visit.cancelReason?.let { reason ->
                Text(
                    text = "Motivo de cancelación: $reason",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            when (visit.status) {
                VisitStatus.REQUESTED -> TheHousePrimaryButton(
                    text = if (isBusy) "Procesando…" else "Confirmar visita",
                    onClick = onConfirm,
                    enabled = !isBusy,
                    loading = isBusy,
                )
                else -> Unit
            }
            if (visit.status == VisitStatus.REQUESTED || visit.status == VisitStatus.CONFIRMED) {
                TheHouseSecondaryButton(
                    text = "Reprogramar",
                    onClick = onReschedule,
                    enabled = !isBusy,
                )
                TheHouseSecondaryButton(
                    text = "Cancelar visita",
                    onClick = onCancel,
                    enabled = !isBusy,
                    contentColor = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RescheduleDialog(
    id: String,
    note: String,
    onNoteChanged: (String) -> Unit,
    date: LocalDate?,
    time: String?,
    onPickDate: () -> Unit,
    onTimeSelected: (String) -> Unit,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit,
) {
    val slots = date?.let { VisitScheduleOptions.allowedTimesFor(it) }.orEmpty()
    val scheduledAt = runCatching {
        if (date != null && time != null) {
            val localTime = java.time.LocalTime.parse(time, VISIT_TIME)
            VisitValidator.formatForApi(ZonedDateTime.of(date, localTime, VisitValidator.TIME_ZONE))
        } else null
    }.getOrNull()
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reprogramar visita") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Text(
                    text = "Horarios permitidos: 08:00–20:00, pasos de 15 min, " +
                        "2 h–60 días de anticipación (Ciudad de México).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TheHouseSecondaryButton(
                    text = date?.let { VisitScheduleOptions.formatDate(it) } ?: "Elegir fecha",
                    onClick = onPickDate,
                )
                androidx.compose.foundation.layout.FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                ) {
                    slots.forEach { slot ->
                        val label = slot.format(VISIT_TIME)
                        FilterChip(
                            selected = time == label,
                            onClick = { onTimeSelected(label) },
                            label = { Text(label) },
                        )
                    }
                }
                androidx.compose.material3.OutlinedTextField(
                    value = note,
                    onValueChange = { onNoteChanged(it.take(300)) },
                    label = { Text("Nota (opcional, máx. 300)") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { scheduledAt?.let(onSubmit) }, enabled = scheduledAt != null) {
                Text("Reprogramar")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

@Composable
private fun CancelDialog(
    id: String,
    reason: String,
    note: String,
    onReasonChanged: (String) -> Unit,
    onNoteChanged: (String) -> Unit,
    onDismiss: () -> Unit,
    onSubmit: () -> Unit,
) {
    val reasons = listOf(
        "not_available" to "No disponible",
        "schedule_conflict" to "Conflicto de horario",
        "other" to "Otro",
    )
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cancelar visita") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Text(
                    text = "El estudiante será notificado. Esta acción no se puede deshacer.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                reasons.forEach { (value, label) ->
                    FilterChip(
                        selected = reason == value,
                        onClick = { onReasonChanged(value) },
                        label = { Text(label) },
                    )
                }
                androidx.compose.material3.OutlinedTextField(
                    value = note,
                    onValueChange = { onNoteChanged(it.take(300)) },
                    label = { Text("Nota (obligatoria si eliges «Otro»)") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onSubmit,
                enabled = reason != "other" || note.isNotBlank(),
            ) { Text("Cancelar visita") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Volver") } },
    )
}
