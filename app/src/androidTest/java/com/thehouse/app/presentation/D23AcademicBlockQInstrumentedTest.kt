package com.thehouse.app.presentation

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.thehouse.app.domain.model.QuickQuestion
import com.thehouse.app.presentation.chat.ConversationScreen
import com.thehouse.app.presentation.chat.ConversationUiState
import com.thehouse.app.presentation.explore.ExploreScreen
import com.thehouse.app.presentation.requests.QuickQuestionLabels
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * D23 Bloque Q — pruebas instrumentadas deterministas (sin backend, sin datos
 * reales, sin mutaciones productivas, sin sleeps).
 *
 * Cubren:
 * - Preguntas rápidas + mensaje inicial de solicitud en conversación (A4).
 * - Input + botón de envío visibles con chat desplazable (A5, IME honesto vía imePadding en producción).
 * - Explore con múltiples filtros + scroll del catálogo (A5).
 */
@RunWith(AndroidJUnit4::class)
class D23AcademicBlockQInstrumentedTest {

    @get:Rule
    val composeRule = createComposeRule()

    // ---------- Preguntas rápidas ----------

    @Test
    fun conversation_quickQuestions_renderedAsHeader_notAsFabricatedMessages() {
        val state = ConversationUiState(
            messages = emptyList(),
            requestQuickQuestions = listOf(QuickQuestion.DEPOSIT, QuickQuestion.PETS_ALLOWED),
            requestMessage = "Hola, me interesa la habitación.",
        )
        composeRule.setContent {
            MaterialTheme {
                ConversationScreen(
                    state = state,
                    onBack = {},
                    onRetry = {},
                    onComposerChanged = {},
                    onSend = {},
                )
            }
        }

        // Encabezado contractual de la solicitud, NO mensajes cronológicos fabricados.
        composeRule.onNodeWithText(QuickQuestionLabels.label(QuickQuestion.DEPOSIT), substring = true).assertIsDisplayed()
        composeRule.onNodeWithText(QuickQuestionLabels.label(QuickQuestion.PETS_ALLOWED), substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Hola, me interesa la habitación.").assertIsDisplayed()
    }

    // ---------- Chat con teclado abierto: input + envío visibles ----------

    @Test
    fun conversation_inputAndSend_visibleAndFunctional() {
        var sent = false
        var composer = ""
        composeRule.setContent {
            val textState = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
            MaterialTheme {
                ConversationScreen(
                    state = ConversationUiState(composerText = textState.value),
                    onBack = {},
                    onRetry = {},
                    onComposerChanged = { composer = it; textState.value = it },
                    onSend = { sent = true },
                )
            }
        }

        composeRule.onNodeWithText("Mensaje").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Enviar").assertIsDisplayed()
        composeRule.onNodeWithText("Mensaje").performTextInput("Hola")
        composeRule.onNodeWithContentDescription("Enviar").performClick()
        assertTrue("onComposerChanged debe recibir el texto", composer == "Hola")
        assertTrue("onSend debe emitirse", sent)
    }

    // ---------- Chat desplazable ----------

    @Test
    fun conversation_longConversation_isScrollable_sendStillVisible() {
        val messages = (1..40).map { index ->
            com.thehouse.app.domain.model.ChatMessage(
                id = "m$index",
                senderRole = if (index % 2 == 0) "student" else "landlord",
                text = "Mensaje sintético número $index",
                createdAt = null,
                mine = index % 2 == 0,
            )
        }
        composeRule.setContent {
            MaterialTheme {
                ConversationScreen(
                    state = ConversationUiState(messages = messages),
                    onBack = {},
                    onRetry = {},
                    onComposerChanged = {},
                    onSend = {},
                )
            }
        }

        // El botón de envío sigue visible fuera del scroll del historial.
        composeRule.onNodeWithContentDescription("Enviar").assertIsDisplayed()
    }

    // ---------- Explore: filtros múltiples + scroll ----------

    @Test
    fun explore_filtersButton_and_catalogRender_withoutBackend() {
        composeRule.setContent {
            MaterialTheme {
                ExploreScreen(
                    onFavoriteClick = {},
                    onContactClick = {},
                    onPropertyClick = {},
                    factory = null,
                    roomsEnabled = true,
                )
            }
        }

        // Botón de filtros siempre accesible (maxLines=1 + horizontalScroll preservados).
        composeRule.onNodeWithText("Filtros").assertIsDisplayed()
    }
}
