package com.thehouse.app.presentation.chat

import com.thehouse.app.domain.model.Conversation
import com.thehouse.app.domain.model.MessageSent
import com.thehouse.app.domain.model.MessagesFetch
import com.thehouse.app.domain.model.PagedResult
import com.thehouse.app.domain.model.QuickQuestion
import com.thehouse.app.domain.model.RequestRoom
import com.thehouse.app.domain.model.RequestStatus
import com.thehouse.app.domain.model.RoomRequest
import com.thehouse.app.domain.repository.ConversationRepository
import com.thehouse.app.domain.repository.RequestsRepository
import com.thehouse.app.domain.usecase.GetLandlordRequestUseCase
import com.thehouse.app.domain.usecase.GetLandlordRequestsUseCase
import com.thehouse.app.domain.usecase.GetMessagesUseCase
import com.thehouse.app.domain.usecase.GetRequestUseCase
import com.thehouse.app.domain.usecase.GetUserRequestsUseCase
import com.thehouse.app.domain.usecase.MarkConversationReadUseCase
import com.thehouse.app.domain.usecase.SendMessageUseCase
import com.thehouse.app.testutil.TestMainDispatcherRule
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * D24 P0 (recupera el nombre histórico `D23QuickQuestionsHeaderTest`).
 *
 * Prueba el componente REAL [ConversationViewModel] con dependencias de prueba
 * reales (MockWebServer-style fakes), no un [ConversationUiState] prefabricado.
 *
 * Verifica:
 * - Preguntas rápidas + message del contrato NO son mensajes cronológicos.
 * - requestId propagado / resuelto desde conversación existente.
 * - Estudiante vs arrendador.
 * - Conversación vacía vs con mensajes.
 * - Contexto no disponible NO se oculta como "sin preguntas".
 * - NO se emite POST adicional a /messages para representar preguntas rápidas.
 */
class D23QuickQuestionsHeaderTest {

    @get:Rule
    val mainDispatcherRule = TestMainDispatcherRule(StandardTestDispatcher())

    private val seven = QuickQuestion.entries.toList()

    private fun request(
        id: String = "req-1",
        conversationId: String? = "conv-1",
        quickQuestions: List<QuickQuestion> = listOf(QuickQuestion.DEPOSIT, QuickQuestion.PETS_ALLOWED),
        message: String? = "Hola, me interesa la habitación.",
    ) = RoomRequest(
        id = id,
        status = RequestStatus.PENDING,
        room = RequestRoom(id = "room-1", buildingId = "b-1", title = "Cuarto", city = "CDMX"),
        quickQuestions = quickQuestions,
        message = message,
        student = null,
        landlord = null,
        visit = null,
        conversationId = conversationId,
        rejection = null,
        roomAvailable = true,
        createdAt = null,
        updatedAt = null,
    )

    private class FakeConversationRepository(
        var sentCount: Int = 0,
    ) : ConversationRepository {
        override suspend fun getConversations(page: Int, pageSize: Int): Result<List<Conversation>> =
            Result.success(emptyList())

        override suspend fun getMessages(conversationId: String, after: String?, etag: String?): Result<MessagesFetch> =
            Result.success(MessagesFetch.NotModified)

        override suspend fun sendMessage(conversationId: String, text: String, clientMessageId: String): Result<MessageSent> {
            sentCount++
            return Result.failure(IllegalStateException("not used"))
        }

        override suspend fun markRead(conversationId: String, lastMessageId: String): Result<Boolean> = Result.success(true)
    }

    private inner class FakeRequestsRepository(
        var studentResult: Result<RoomRequest>? = null,
        var landlordResult: Result<RoomRequest>? = null,
        var userRequests: Result<PagedResult<RoomRequest>>? = null,
        var landlordRequests: Result<PagedResult<RoomRequest>>? = null,
    ) : RequestsRepository {
        var studentCalls = 0
        var landlordCalls = 0
        override suspend fun createRequest(roomId: String, quickQuestions: List<QuickQuestion>, message: String?): Result<RoomRequest> = Result.failure(IllegalStateException())
        override suspend fun getRequests(status: RequestStatus?, page: Int, pageSize: Int): Result<PagedResult<RoomRequest>> =
            userRequests ?: Result.success(PagedResult(emptyList(), 1, 20, 0L, 0))
        override suspend fun getRequest(id: String): Result<RoomRequest> { studentCalls++; return studentResult ?: Result.failure(IllegalStateException("no")) }
        override suspend fun cancelRequest(id: String): Result<RoomRequest> = Result.failure(IllegalStateException())
        override suspend fun getLandlordRequests(status: RequestStatus?, roomId: String?, page: Int, pageSize: Int): Result<PagedResult<RoomRequest>> =
            landlordRequests ?: Result.success(PagedResult(emptyList(), 1, 20, 0L, 0))
        override suspend fun getLandlordRequest(id: String): Result<RoomRequest> { landlordCalls++; return landlordResult ?: Result.failure(IllegalStateException("no")) }
        override suspend fun acceptRequest(id: String): Result<RoomRequest> = Result.failure(IllegalStateException())
        override suspend fun rejectRequest(id: String, reason: String, note: String?): Result<RoomRequest> = Result.failure(IllegalStateException())
    }

    private fun vm(
        conversationId: String = "conv-1",
        requestId: String? = null,
        requests: FakeRequestsRepository,
        conversationRepository: FakeConversationRepository = FakeConversationRepository(),
    ): ConversationViewModel {
        val conv = conversationRepository
        return ConversationViewModel(
            conversationId = conversationId,
            getMessages = GetMessagesUseCase(conv),
            sendMessage = SendMessageUseCase(conv),
            markRead = MarkConversationReadUseCase(conv),
            requestId = requestId,
            getRequest = GetRequestUseCase(requests),
            getLandlordRequest = GetLandlordRequestUseCase(requests),
            getUserRequests = GetUserRequestsUseCase(requests),
            getLandlordRequests = GetLandlordRequestsUseCase(requests),
        )
    }

    @Test
    fun `requestId propagado recupera preguntas rápidas contractuales sin fabricar mensajes`() = runTest {
        val requests = FakeRequestsRepository(studentResult = Result.success(request()))
        val conv = FakeConversationRepository()
        val viewModel = vm(requestId = "req-1", requests = requests, conversationRepository = conv)

        viewModel.onEvent(ConversationEvent.Load)
        viewModel.onEvent(ConversationEvent.StopPolling)
        runCurrent()

        val state = viewModel.uiState.value
        assertEquals(listOf(QuickQuestion.DEPOSIT, QuickQuestion.PETS_ALLOWED), state.requestQuickQuestions)
        assertEquals("Hola, me interesa la habitación.", state.requestMessage)
        assertEquals(RequestContextStatus.AVAILABLE, state.requestContextStatus)
        // No son mensajes cronológicos.
        assertTrue(state.messages.isEmpty())
        // No POST adicional a /messages para preguntas rápidas.
        assertEquals(0, conv.sentCount)
        assertEquals(1, requests.studentCalls)
    }

    @Test
    fun `arrendador recupera contexto desde landlord request sin seleccionar scope por perfil`() = runTest {
        val requests = FakeRequestsRepository(
            studentResult = Result.failure(IllegalStateException("no autorizado")),
            landlordResult = Result.success(request(quickQuestions = seven.take(5))),
        )
        val viewModel = vm(requestId = "req-1", requests = requests)

        viewModel.onEvent(ConversationEvent.Load)
        viewModel.onEvent(ConversationEvent.StopPolling)
        runCurrent()

        val state = viewModel.uiState.value
        assertEquals(5, state.requestQuickQuestions.size)
        assertEquals(RequestContextStatus.AVAILABLE, state.requestContextStatus)
        assertEquals(1, requests.landlordCalls)
    }

    @Test
    fun `resolucion desde conversacion existente sin requestId`() = runTest {
        val requests = FakeRequestsRepository(
            userRequests = Result.success(PagedResult(listOf(request(id = "req-x", conversationId = "conv-1")), 1, 20, 1L, 1)),
            studentResult = Result.success(request(id = "req-x", conversationId = "conv-1")),
        )
        val viewModel = vm(requestId = null, requests = requests, conversationId = "conv-1")

        viewModel.onEvent(ConversationEvent.Load)
        viewModel.onEvent(ConversationEvent.StopPolling)
        runCurrent()

        assertEquals(RequestContextStatus.AVAILABLE, viewModel.uiState.value.requestContextStatus)
        assertTrue(viewModel.uiState.value.requestQuickQuestions.isNotEmpty())
    }

    @Test
    fun `conversacion vacia sin mensajes mantiene header de contexto`() = runTest {
        val requests = FakeRequestsRepository(studentResult = Result.success(request()))
        val viewModel = vm(requestId = "req-1", requests = requests)

        viewModel.onEvent(ConversationEvent.Load)
        viewModel.onEvent(ConversationEvent.StopPolling)
        runCurrent()

        assertTrue(viewModel.uiState.value.messages.isEmpty())
        assertEquals(RequestContextStatus.AVAILABLE, viewModel.uiState.value.requestContextStatus)
    }

    @Test
    fun `solicitud sin preguntas NONE no error`() = runTest {
        val requests = FakeRequestsRepository(
            studentResult = Result.success(request(quickQuestions = emptyList(), message = null)),
        )
        val viewModel = vm(requestId = "req-1", requests = requests)

        viewModel.onEvent(ConversationEvent.Load)
        viewModel.onEvent(ConversationEvent.StopPolling)
        runCurrent()

        assertEquals(RequestContextStatus.NONE, viewModel.uiState.value.requestContextStatus)
        assertTrue(viewModel.uiState.value.requestQuickQuestions.isEmpty())
    }

    @Test
    fun `contexto no disponible es ERROR no sin preguntas`() = runTest {
        val requests = FakeRequestsRepository(
            studentResult = Result.failure(IllegalStateException("boom")),
            landlordResult = Result.failure(IllegalStateException("boom")),
        )
        val viewModel = vm(requestId = "req-1", requests = requests)

        viewModel.onEvent(ConversationEvent.Load)
        viewModel.onEvent(ConversationEvent.StopPolling)
        runCurrent()

        assertEquals(RequestContextStatus.ERROR, viewModel.uiState.value.requestContextStatus)
        assertNotNull(viewModel.uiState.value.requestContextError)
    }

    @Test
    fun `ausencia de POST adicionales a messages`() = runTest {
        val requests = FakeRequestsRepository(studentResult = Result.success(request()))
        val conv = FakeConversationRepository()
        val viewModel = vm(requestId = "req-1", requests = requests, conversationRepository = conv)

        viewModel.onEvent(ConversationEvent.Load)
        viewModel.onEvent(ConversationEvent.StopPolling)
        runCurrent()

        assertEquals(0, conv.sentCount)
    }

    @Test
    fun `siete opciones contractuales conocidas`() {
        assertEquals(7, seven.size)
        assertTrue(seven.map { it.api }.containsAll(listOf(
            "available_now", "services_included", "deposit", "minimum_contract",
            "visit_possible", "pets_allowed", "roommates",
        )))
    }
}
