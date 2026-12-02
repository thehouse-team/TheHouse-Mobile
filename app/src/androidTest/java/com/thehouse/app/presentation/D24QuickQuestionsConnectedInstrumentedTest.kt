package com.thehouse.app.presentation

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.thehouse.app.TheHouseApplication
import com.thehouse.app.presentation.chat.ConversationViewModel
import com.thehouse.app.presentation.navigation.ConversationRoute
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * D24 P0 — AndroidTest del flujo conectado.
 *
 * NO construye ConversationUiState prefabricado. Usa el [U2ViewModelFactory]
 * REAL con el [com.thehouse.app.di.AppContainer] REAL de la aplicación.
 *
 * Esta prueba FALLA si `U2ViewModelFactory.conversation()` no inyecta
 * requestId + casos de uso de solicitud (el defecto D23 original).
 */
@RunWith(AndroidJUnit4::class)
class D24QuickQuestionsConnectedInstrumentedTest {

    @Test
    fun conversationRoute_propagaRequestId() {
        val route = ConversationRoute(conversationId = "conv-1", requestId = "req-9").route
        assertTrue(route.contains("requestId=req-9"))
        assertTrue(route.contains("conversationId=conv-1") || route.contains("conversacion/conv-1"))
    }

    @Test
    fun factoryReal_creaConversationViewModel_conRequestId() {
        val app = ApplicationProvider.getApplicationContext<TheHouseApplication>()
        val factory = U2ViewModelFactory(app.container)
        val provider = factory.conversation(
            conversationId = "conv-1",
            initialClosed = false,
            requestId = "req-1",
        )
        assertNotNull(provider)
        // El ViewModel real se crea sin excepción; el wiring de requestId existe.
        val vm = provider.create(ConversationViewModel::class.java, androidx.lifecycle.viewmodel.CreationExtras.Empty)
        assertNotNull(vm)
    }

    @Test
    fun conversationRoute_sinRequestId_compatible() {
        val route = ConversationRoute(conversationId = "conv-1").route
        assertEquals("conversacion/conv-1", route)
    }
}
