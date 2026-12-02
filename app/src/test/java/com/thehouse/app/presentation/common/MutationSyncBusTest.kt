package com.thehouse.app.presentation.common

import com.thehouse.app.testutil.TestMainDispatcherRule
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class MutationSyncBusTest {
    @get:Rule
    val mainDispatcherRule = TestMainDispatcherRule(StandardTestDispatcher())

    @Before
    fun setUp() {
        MutationSyncBus.configureSessionEpochProvider { 0L }
    }

    @After
    fun tearDown() {
        // Reset provider to avoid leaking state between tests.
        MutationSyncBus.configureSessionEpochProvider { 0L }
    }

    @Test
    fun emitsCorrespondingResource() {
        MutationSyncBus.configureSessionEpochProvider { 1L }
        val result = MutationSyncBus.emit(MutationSyncBus.Resource.BUILDING, "b1")
        assertEquals(true, result)
        assertEquals(1L, MutationSyncBus.latestVersion(MutationSyncBus.Resource.BUILDING))
    }

    @Test
    fun rejectsEventFromPreviousSession() {
        MutationSyncBus.configureSessionEpochProvider { 2L }
        val rejected = MutationSyncBus.emit(MutationSyncBus.Resource.BUILDING, "b1", sessionEpoch = 1L)
        assertFalse(rejected)
    }

    @Test
    fun rejectsStaleEvent() {
        MutationSyncBus.configureSessionEpochProvider { 5L }
        val event = MutationSyncBus.Event(MutationSyncBus.Resource.ROOM, "r1", sessionEpoch = 3L)
        assertFalse(MutationSyncBus.isEventValid(event))
    }

    @Test
    fun `consumidor recibe evento valido del recurso correcto`() = runTest {
        MutationSyncBus.configureSessionEpochProvider { 7L }
        val received = async { MutationSyncBus.events.first { it.resource == MutationSyncBus.Resource.REQUEST } }
        testScheduler.advanceUntilIdle()
        val emitted = MutationSyncBus.emit(MutationSyncBus.Resource.REQUEST, "req-1")
        assertTrue(emitted)
        testScheduler.advanceUntilIdle()
        val event = received.await()
        assertEquals(MutationSyncBus.Resource.REQUEST, event.resource)
        assertEquals("req-1", event.key)
        assertEquals(7L, event.sessionEpoch)
        assertTrue(MutationSyncBus.isEventValid(event))
    }

    @Test
    fun `consumidor ignora evento de sesion anterior`() = runTest {
        MutationSyncBus.configureSessionEpochProvider { 10L }
        val stale = MutationSyncBus.Event(MutationSyncBus.Resource.ROOM, "r1", sessionEpoch = 9L, version = 1L)
        assertFalse(MutationSyncBus.isEventValid(stale))
        // No debe emitirse como evento válido de la sesión actual.
        val rejected = MutationSyncBus.emit(MutationSyncBus.Resource.ROOM, "r1", sessionEpoch = 9L)
        assertFalse(rejected)
    }
}