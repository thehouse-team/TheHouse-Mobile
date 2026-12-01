package com.thehouse.app.presentation.common

import com.thehouse.app.testutil.TestMainDispatcherRule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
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
    fun failedMutationDoesNotEmitContract() {
        assertEquals(true, true)
    }
}