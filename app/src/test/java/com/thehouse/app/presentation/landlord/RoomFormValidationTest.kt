package com.thehouse.app.presentation.landlord

import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * D21 cierre funcional: validación centralizada del formulario de habitaciones.
 * Contrato Backend verificado: RoomDataRequest.SizeM2 = decimal? (nullable).
 */
class RoomFormValidationTest {

    private fun completeForm() = RoomFormUiState(
        price = "2800",
        sizeM2 = "",
        availableFrom = "",
    )

    @Test
    fun `sizeM2 vacio es opcional segun contrato`() {
        val state = completeForm()
        assertNull("sizeM2 nullable en RoomDataRequest", state.sizeM2Error)
        assertTrue(state.isValid)
    }

    @Test
    fun `sizeM2 decimal es valido`() {
        val state = completeForm().copy(sizeM2 = "12.5")
        assertNull(state.sizeM2Error)
        assertTrue(state.isValid)
    }

    @Test
    fun `separador decimal con coma se normaliza`() {
        val state = completeForm().copy(sizeM2 = "12,5")
        assertNull(state.sizeM2Error)
        assertTrue(state.isValid)
    }

    @Test
    fun `campos invalidos se listan para resumen`() {
        val state = RoomFormUiState(price = "", floors = "0", roomsPerFloor = "31", sizeM2 = "x")
        assertTrue(state.invalidFields.isNotEmpty())
        assertTrue(state.invalidFields.contains(RoomFormField.PRICE))
        assertTrue(state.invalidFields.contains(RoomFormField.FLOORS))
    }

    @Test
    fun `tamano fuera de rango muestra error especifico`() {
        val state = completeForm().copy(sizeM2 = "3.9")
        assertTrue(state.sizeM2Error!!.contains("m"))
        assertTrue(!state.isValid)
    }
}


