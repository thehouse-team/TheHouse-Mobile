package com.thehouse.app.domain.landlord

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** D21 corrección funcional: fecha de disponibilidad del cuarto. */
class RoomAvailabilityDateTest {

    @Test
    fun `fecha vacia es opcional y valida`() {
        assertTrue(RoomAvailabilityDate.isValid(null))
        assertTrue(RoomAvailabilityDate.isValid(""))
        assertTrue(RoomAvailabilityDate.isValid("   "))
        assertNull(RoomAvailabilityDate.toContract(""))
    }

    @Test
    fun `serializa exactamente yyyy-MM-dd exigido por Backend`() {
        assertEquals("2027-01-05", RoomAvailabilityDate.toContract("2027-01-05"))
        assertEquals("2027-01-05", RoomAvailabilityDate.fromPickerMillis(RoomAvailabilityDate.toPickerMillis("2027-01-05")!!))
    }

    @Test
    fun `rechaza fechas imposibles que la regex anterior aceptaba`() {
        assertFalse(RoomAvailabilityDate.isValid("2026-13-99"))
        assertFalse(RoomAvailabilityDate.isValid("2027-02-30"))
        assertFalse(RoomAvailabilityDate.isValid("2027/01/05"))
        assertFalse(RoomAvailabilityDate.isValid("05-01-2027"))
        assertNull(RoomAvailabilityDate.toContract("2026-13-99"))
    }

    @Test
    fun `muestra fecha en espanol sin alterar el valor contractual`() {
        assertEquals("5 de enero de 2027", RoomAvailabilityDate.formatForUser("2027-01-05"))
        assertEquals("2027-01-05", RoomAvailabilityDate.toContract("2027-01-05"))
    }
}
