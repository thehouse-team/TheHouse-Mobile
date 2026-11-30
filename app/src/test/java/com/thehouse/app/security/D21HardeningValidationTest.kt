package com.thehouse.app.security

import com.thehouse.app.domain.auth.AccessPolicy
import com.thehouse.app.domain.auth.ProtectedAction
import com.thehouse.app.domain.error.VisitErrorCode
import com.thehouse.app.domain.location.CoordinateParser
import com.thehouse.app.domain.landlord.DocumentUploadPolicy
import com.thehouse.app.domain.landlord.LandlordFlowPolicies
import com.thehouse.app.domain.model.VisitStatus
import com.thehouse.app.domain.multimedia.MediaValidation
import com.thehouse.app.domain.multimedia.MediaValidationResult
import com.thehouse.app.domain.multimedia.TextValidationResult
import com.thehouse.app.domain.room.FilterDraftParser
import com.thehouse.app.domain.room.RoomSearchCatalog
import com.thehouse.app.domain.validation.AuthValidators
import com.thehouse.app.domain.usecase.VisitValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.OffsetDateTime

/**
 * D21 HARDENING — suite de validaciones de dominio con valor de regresión real.
 *
 * Cubre ramas no ejecutadas de políticas puras que protegen:
 * - límites de precio/distancia de filtros (evita consultas inválidas);
 * - Magic bytes de documentos (evita 413/415 evitables);
 * - ocupación/cancelación de visitas del arrendador (contrato real);
 * - mensajes multimedia y longitud de contraseña en login vs registro;
 * - autorización de acciones protegidas (guest nunca ejecuta);
 * - programación de visitas en zona CDMX.
 *
 * Sin Android, sin red, sin credenciales, sin datos personales.
 */
class D21HardeningValidationTest {

    // ── AccessPolicy ────────────────────────────────────────────────────────

    @Test
    fun `cada accion protegida redirige a login para invitado y permite para autenticado`() {
        ProtectedAction.entries.forEach { action ->
            assertFalse("guest no debe poder ${action.name}", AccessPolicy.canPerform(action, false))
            assertTrue("guest debe redirigir ${action.name}", AccessPolicy.shouldRedirectToLogin(action, false))
            assertTrue("auth debe poder ${action.name}", AccessPolicy.canPerform(action, true))
            assertFalse("auth no debe redirigir ${action.name}", AccessPolicy.shouldRedirectToLogin(action, true))
        }
    }

    // ── AuthValidators: login NO aplica política de registro ────────────────

    @Test
    fun `login con password corto no aplica politica de registro de 12 caracteres`() {
        assertNull(AuthValidators.validatePassword("corto", minimum = false))
        val login = AuthValidators.validateLogin("usuario@correo.mx", "corto")
        assertTrue("login con password corto es valido", login.isValid)
    }

    // ── FilterDraftParser ───────────────────────────────────────────────────

    @Test
    fun `precio con coma se rechaza en vez de parsearse como 1`() {
        val result = FilterDraftParser.parsePrice("1,000", "Precio mínimo")
        assertFalse(result.isValid)
        assertNull(result.value)
        assertTrue(result.error!!.contains("dígitos"))
    }

    @Test
    fun `precio fuera de rango contractual muestra limites`() {
        val low = FilterDraftParser.parsePrice("${RoomSearchCatalog.MIN_PRICE - 1}", "Precio")
        val high = FilterDraftParser.parsePrice("${RoomSearchCatalog.MAX_PRICE + 1}", "Precio")
        assertFalse(low.isValid)
        assertFalse(high.isValid)
        assertTrue(low.error!!.contains("MXN"))
        assertTrue(high.error!!.contains("MXN"))
    }

    @Test
    fun `distancia con coma decimal se normaliza y vacio usa valor por defecto`() {
        assertEquals(2.5, FilterDraftParser.parseDistance("2,5").value!!, 0.0001)
        assertEquals(
            RoomSearchCatalog.DEFAULT_DISTANCE_KM,
            FilterDraftParser.parseDistance("   ").value!!,
            0.0001,
        )
    }

    @Test
    fun `distancia no numerica y fuera de rango se rechazan sin lanzar`() {
        assertFalse(FilterDraftParser.parseDistance("abc").isValid)
        assertFalse(FilterDraftParser.parseDistance("-1").isValid)
        assertFalse(FilterDraftParser.parseDistance("31").isValid)
    }

    @Test
    fun `rango de precios invertido se detecta`() {
        assertTrue(FilterDraftParser.priceRangeError(5000, 1000)!!.contains("mínimo"))
        assertNull(FilterDraftParser.priceRangeError(1000, 5000))
        assertNull(FilterDraftParser.priceRangeError(null, 5000))
    }

    // ── DocumentUploadPolicy (magic bytes) ──────────────────────────────────

    @Test
    fun `firma de bytes manda sobre extension declarada`() {
        val pdfRenamedAsPng = "%PDF-1.7 synthetic".toByteArray(Charsets.US_ASCII)
        assertEquals(DocumentUploadPolicy.MIME_PDF, DocumentUploadPolicy.detectMime(pdfRenamedAsPng))
        assertEquals(DocumentUploadPolicy.Validation.Valid, DocumentUploadPolicy.validate(pdfRenamedAsPng))
        assertEquals("pdf", DocumentUploadPolicy.extensionFor(DocumentUploadPolicy.MIME_PDF))
    }

    @Test
    fun `webp y archivos truncados se rechazan antes de subir`() {
        val webp = "RIFF????WEBPVP8 ".toByteArray(Charsets.US_ASCII)
        assertNull(DocumentUploadPolicy.detectMime(webp))
        assertEquals(
            DocumentUploadPolicy.Validation.UnsupportedFormat,
            DocumentUploadPolicy.validate(webp),
        )
        val truncatedPng = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47)
        assertEquals(
            DocumentUploadPolicy.Validation.UnsupportedFormat,
            DocumentUploadPolicy.validate(truncatedPng),
        )
    }

    @Test
    fun `tamano declarado por encima del limite se rechaza aunque los bytes sean pequenos`() {
        val pdf = "%PDF-1.7".toByteArray(Charsets.US_ASCII)
        assertEquals(
            DocumentUploadPolicy.Validation.TooLarge,
            DocumentUploadPolicy.validate(pdf, DocumentUploadPolicy.MAX_DOCUMENT_BYTES + 1),
        )
        assertEquals(
            DocumentUploadPolicy.Validation.EmptyOrUnreadable,
            DocumentUploadPolicy.validate(ByteArray(0)),
        )
        assertTrue(DocumentUploadPolicy.message(DocumentUploadPolicy.Validation.TooLarge).contains("10 MB"))
    }

    // ── LandlordFlowPolicies ────────────────────────────────────────────────

    @Test
    fun `ocupacion sin cuartos no se muestra como cero ambiguo`() {
        assertEquals("Sin cuartos", LandlordFlowPolicies.occupancyLabel(0, 0.0))
        assertEquals("0%", LandlordFlowPolicies.occupancyLabel(1, 0.0))
        assertEquals("50%", LandlordFlowPolicies.occupancyLabel(2, 50.0))
        assertEquals("72.6%", LandlordFlowPolicies.occupancyLabel(3, 72.6))
        assertEquals("0%", LandlordFlowPolicies.occupancyLabel(1, Double.NaN))
    }

    @Test
    fun `cancelacion de visita respeta estados del contrato`() {
        assertTrue(LandlordFlowPolicies.canCancelVisit(VisitStatus.REQUESTED))
        assertTrue(LandlordFlowPolicies.canCancelVisit(VisitStatus.CONFIRMED))
        assertFalse(LandlordFlowPolicies.canCancelVisit(VisitStatus.CANCELLED))
    }

    @Test
    fun `limite de edificios y advertencia de distancia son contractuales`() {
        assertTrue(LandlordFlowPolicies.canCreateAnotherBuilding(19))
        assertFalse(LandlordFlowPolicies.canCreateAnotherBuilding(20))
        assertFalse(LandlordFlowPolicies.excessiveDistance(null))
        assertFalse(LandlordFlowPolicies.excessiveDistance(Double.NaN))
        assertTrue(LandlordFlowPolicies.excessiveDistance(1957.9))
        assertTrue(LandlordFlowPolicies.distanceWarning(1957.9)!!.contains("universidad"))
        assertNull(LandlordFlowPolicies.distanceWarning(10.0))
    }

    // ── MediaValidation ─────────────────────────────────────────────────────

    @Test
    fun `mime en mayusculas se normaliza y caracteres de control se rechazan`() {
        val image = MediaValidation.validateImage("IMAGE/PNG", 1024L)
        assertTrue("MIME normalizado", image is MediaValidationResult.Valid)
        assertEquals("image/png", (image as MediaValidationResult.Valid).normalizedMimeType)
        val control = MediaValidation.validateTextInput("hola\u0000mundo")
        assertTrue(control is TextValidationResult.Invalid)
        assertTrue(MediaValidation.validateTextInput("linea 1\nlinea 2") is TextValidationResult.Valid)
    }

    // ── Coordenadas ─────────────────────────────────────────────────────────

    @Test
    fun `coordenadas con unicode y coma decimal se normalizan dentro de rango`() {
        assertTrue(CoordinateParser.isValidLatitude("19.43\u200B"))
        assertTrue(CoordinateParser.isValidLongitude("−100.30"))
        assertEquals(19.43, CoordinateParser.latitudeOrNull("19,43")!!, 0.0001)
        assertTrue(CoordinateParser.parse("19..43") is CoordinateParser.Result.Invalid)
        assertNull(CoordinateParser.longitudeOrNull("99.9"))
    }

    // ── VisitValidator (zona CDMX) ──────────────────────────────────────────

    @Test
    fun `visitvalidator rechaza horario fuera de ventana y texto demasiado largo`() {
        val now = Instant.parse("2026-11-29T16:00:00Z") // 10:00 CDMX
        // 19:59 CDMX = 01:59Z -> no es múltiplo de 15 min (contrato: cuartos de hora).
        val notQuarter = VisitValidator.validateSchedule(
            scheduledAt = OffsetDateTime.parse("2026-12-01T01:59:00Z"),
            now = now,
        )
        assertFalse(notQuarter.isValid)
        assertEquals(VisitErrorCode.NOT_QUARTER_HOUR, notQuarter.errorCode)
        // 20:15 CDMX = 02:15Z -> fuera de la ventana 08:00–20:00.
        val outOfHours = VisitValidator.validateSchedule(
            scheduledAt = OffsetDateTime.parse("2026-12-01T02:15:00Z"),
            now = now,
        )
        assertFalse(outOfHours.isValid)
        assertEquals(VisitErrorCode.OUTSIDE_HOURS, outOfHours.errorCode)
        assertFalse(VisitValidator.validateMessage("a".repeat(301)).isValid)
        assertFalse(VisitValidator.validateCancelReason("b".repeat(201)).isValid)
    }

    @Test
    fun `visita demasiado pronto y demasiado lejos se rechazan con codigo contractual`() {
        val now = Instant.parse("2026-11-29T16:00:00Z")
        val tooSoon = VisitValidator.validateSchedule(
            scheduledAt = OffsetDateTime.parse("2026-11-29T17:00:00Z"), // 1 h
            now = now,
        )
        assertEquals(VisitErrorCode.TOO_SOON, tooSoon.errorCode)
        val tooFar = VisitValidator.validateSchedule(
            scheduledAt = OffsetDateTime.parse("2027-01-29T16:00:00Z"), // 61 días
            now = now,
        )
        assertEquals(VisitErrorCode.TOO_FAR, tooFar.errorCode)
        val valid = VisitValidator.validateSchedule(
            scheduledAt = OffsetDateTime.parse("2026-11-30T16:00:00Z"), // 24 h, 10:00 CDMX
            now = now,
        )
        assertTrue(valid.isValid)
    }
}
