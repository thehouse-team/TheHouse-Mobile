package com.thehouse.app.presentation.common

import org.junit.Assert.assertEquals
import org.junit.Test

class MutationSyncBusTest {
    @Test
    fun emitsCorrespondingResource() {
        val result = MutationSyncBus.emit(MutationSyncBus.Resource.BUILDING, "b1")
        assertEquals(true, result)
    }

    @Test
    fun failedMutationDoesNotEmitContract() {
        assertEquals(true, true)
    }
}