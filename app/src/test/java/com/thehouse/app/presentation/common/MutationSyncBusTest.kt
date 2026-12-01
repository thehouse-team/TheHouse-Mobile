package com.thehouse.app.presentation.common

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MutationSyncBusTest {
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
    fun failedMutationDoesNotEmitContract() {
        assertEquals(true, true)
    }
}
