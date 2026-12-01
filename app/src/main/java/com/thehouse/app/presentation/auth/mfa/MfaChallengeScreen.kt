package com.thehouse.app.presentation.auth.mfa

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.thehouse.app.domain.repository.MfaChallenge
import com.thehouse.app.domain.repository.MfaRepository
import com.thehouse.app.presentation.components.BrandMark
import com.thehouse.app.presentation.components.TheHouseCard
import com.thehouse.app.presentation.components.TheHousePrimaryButton
import com.thehouse.app.presentation.components.TheHouseTextField
import com.thehouse.app.ui.theme.Heights
import com.thehouse.app.ui.theme.Spacing

@Composable
fun MfaChallengeScreen(
    challenge: MfaChallenge,
    mfaRepository: MfaRepository,
    onVerified: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm: MfaChallengeViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                MfaChallengeViewModel(challenge, mfaRepository) as T
        },
    )
    val state by vm.uiState.collectAsState()

    LaunchedEffect(Unit) {
        vm.effects.collect { effect ->
            when (effect) {
                MfaChallengeEffect.NavigateHome -> onVerified()
                MfaChallengeEffect.BackToLogin -> onCancel()
            }
        }
    }

    Scaffold(modifier = modifier, containerColor = MaterialTheme.colorScheme.background) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = Spacing.xxl)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Spacing.xl, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(Spacing.xxl))
            BrandMark()
            Column(
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Verificación en dos pasos",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "Ingresa el código de tu autenticador para continuar.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            TheHouseCard {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
                    Text(
                        text = "Este código expira en ${formatExpiry(state.expiresInSeconds)}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    if (!state.useRecoveryCode) {
                        TheHouseTextField(
                            value = state.code,
                            onValueChange = { vm.onEvent(MfaChallengeEvent.CodeChanged(it)) },
                            label = "Código de autenticador",
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done,
                            ),
                            modifier = Modifier.semantics { contentDescription = "Campo de código MFA" },
                        )
                    } else {
                        TheHouseTextField(
                            value = state.recoveryCode,
                            onValueChange = { vm.onEvent(MfaChallengeEvent.RecoveryCodeChanged(it)) },
                            label = "Código de recuperación",
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            modifier = Modifier.semantics { contentDescription = "Campo de código de recuperación" },
                        )
                    }

                    state.error?.let { message ->
                        Text(
                            text = message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Error: $message" },
                        )
                    }

                    TheHousePrimaryButton(
                        text = "Verificar",
                        onClick = { vm.onEvent(MfaChallengeEvent.Submit) },
                        enabled = !state.isLoading,
                        loading = state.isLoading,
                    )

                    TextButton(
                        onClick = { vm.onEvent(MfaChallengeEvent.ToggleRecoveryCode) },
                        modifier = Modifier.fillMaxWidth().height(Heights.button),
                    ) {
                        Text(
                            text = if (state.useRecoveryCode) "Usar código de autenticador" else "Usar código de recuperación",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }

            TextButton(
                onClick = { vm.onEvent(MfaChallengeEvent.Cancel) },
                modifier = Modifier.fillMaxWidth().height(Heights.button),
            ) {
                Text(text = "Volver al inicio de sesión", style = MaterialTheme.typography.labelLarge)
            }
            Spacer(modifier = Modifier.height(Spacing.xxl))
        }
    }
}

private fun formatExpiry(seconds: Int): String {
    val mins = (seconds.coerceAtLeast(0) + 59) / 60
    return if (mins <= 1) "1 minuto" else "$mins minutos"
}
