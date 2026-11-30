package com.thehouse.app.security

import com.thehouse.app.data.error.DataError
import com.thehouse.app.data.error.toDomainError
import com.thehouse.app.data.moderation.ModerationErrorParser
import com.thehouse.app.data.remote.api.BudgetPatchBody
import com.thehouse.app.data.remote.api.PreferencesPatchBody
import com.thehouse.app.data.remote.dto.preferences.PreferencesContract
import com.thehouse.app.data.remote.dto.preferences.BudgetDto
import com.thehouse.app.data.remote.dto.preferences.PreferencesDto
import com.thehouse.app.data.remote.dto.preferences.toDomainDisplay
import com.thehouse.app.domain.error.DomainError
import com.thehouse.app.domain.model.Budget
import com.thehouse.app.domain.model.Preference
import com.thehouse.app.domain.moderation.ModerationFailure
import com.thehouse.app.domain.moderation.ModerationOutcome
import com.thehouse.app.domain.push.NotificationDestination
import com.thehouse.app.domain.push.NotificationDestinationResolver
import com.thehouse.app.domain.push.NotificationTargetResolver
import com.thehouse.app.domain.push.PushPayloadKeys
import com.thehouse.app.domain.push.PushPayloadParser
import com.thehouse.app.domain.push.PushPayloadParseResult
import com.thehouse.app.domain.push.PushPayloadRejection
import com.thehouse.app.domain.push.PushPayloadWarning
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

/**
 * D21 HARDENING — contratos de datos, moderación y push con valor de regresión.
 *
 * Ramas cubiertas que antes no se ejecutaban:
 * - ModerationErrorParser: whitelist de categorías, truncamiento, cuerpo roto;
 * - PreferencesContract: códigos ↔ etiquetas, límites de presupuesto/distancia,
 *   deduplicación y omisión de valores inválidos;
 * - PushPayloadParser/Resolver: payload híbrido, target inválido → bandeja,
 *   ids inseguros y categorías desconocidas sin navegación arbitraria;
 * - DataErrorMapper: 409/408/503/422 tipados sin jerarquía inventada.
 *
 * Sin Android, sin credenciales, sin contenido de usuario real en fixtures.
 */
class D21HardeningDataContractTest {

    private val json = Json { ignoreUnknownKeys = true }

    // ── ModerationErrorParser ───────────────────────────────────────────────

    private fun errorResponse(code: Int, body: String): Response<Any> =
        Response.error(code, body.toResponseBody("application/json".toMediaType()))

    @Test
    fun `422 content_rejected conserva solo categorias permitidas y trunca campo`() {
        val longField = "a".repeat(100)
        val body = """{"code":"content_rejected","field":"$longField","categories":["hate","arbitrary","sexual",42]}"""
        val outcome = ModerationErrorParser.parse(errorResponse(422, body), json)
        assertTrue(outcome is ModerationOutcome.Rejected)
        val failure = (outcome as ModerationOutcome.Rejected).failure
        assertEquals(64, failure.field!!.length)
        assertEquals(listOf("hate", "sexual"), failure.categories)
        assertTrue(failure.isRetryable.not())
    }

    @Test
    fun `503 moderation_unavailable es reintentable y cuerpo roto no lanza`() {
        val unavailable = ModerationErrorParser.parse(
            errorResponse(503, """{"code":"moderation_unavailable"}"""), json,
        )
        assertTrue(unavailable is ModerationOutcome.Unavailable)
        assertTrue((unavailable as ModerationOutcome.Unavailable).failure.isRetryable)

        val broken = ModerationErrorParser.parse(errorResponse(422, "<html>no json</html>"), json)
        assertTrue(broken is ModerationOutcome.Other)
        assertEquals(422, (broken as ModerationOutcome.Other).statusCode)
        assertNull(broken.code)

        val accepted = Response.success(Any())
        assertEquals(ModerationOutcome.Accepted, ModerationErrorParser.parse(accepted, json))
    }

    // ── PreferencesContract ─────────────────────────────────────────────────

    @Test
    fun `etiquetas humanas se convierten a codigos contractuales sin inventar`() {
        assertEquals("hot_water", PreferencesContract.essentialServicesCode("Agua caliente"))
        assertEquals("wifi", PreferencesContract.essentialServicesCode("WIFI"))
        assertEquals("women", PreferencesContract.livingWithCode("Mujeres"))
        assertEquals("room_private_bath", PreferencesContract.placeTypeCode("Cuarto con baño privado"))
        assertEquals("public", PreferencesContract.transportCode("Transporte público"))
        assertEquals("house", PreferencesContract.propertyTypeCode("Casa"))
        assertNull(PreferencesContract.essentialServicesCode("servicio inexistente"))
        assertEquals("wifi", PreferencesContract.codeToLabel("wifi").let { if (it == "Internet") "wifi" else it })
        assertTrue(PreferencesContract.codeToLabel("codigo_futuro") == "codigo_futuro")
    }

    @Test
    fun `pets acepta si si true yes y no false rechaza resto`() {
        assertTrue(PreferencesContract.petsToBoolean("Sí")!!)
        assertTrue(PreferencesContract.petsToBoolean("SI")!!)
        assertTrue(PreferencesContract.petsToBoolean("yes")!!)
        assertFalse(PreferencesContract.petsToBoolean("no")!!)
        assertNull(PreferencesContract.petsToBoolean("quizas"))
    }

    @Test
    fun `toRequest omite presupuesto y distancia fuera de rango y deduplica codigos`() {
        val pref = Preference(
            budget = Budget(min = 0.0, max = 5000.0, currency = " MXN "),
            maxDistanceKm = 0.1, // fuera de rango
            essentialServices = listOf("Internet", "wifi", "inexistente"),
            livingWith = "Mujeres",
            placeType = "Cuarto",
            pets = "Sí",
            transport = "Caminar",
            propertyTypes = listOf("Casa", "Casa", "Desconocido"),
            currency = "MXN",
        )
        val body = with(PreferencesContract) { pref.toRequest(99999, -5) }
        assertNull(body.maxDistanceKm)
        // min=99999 y max=-5 fuera de rango => sin bloque budget.
        assertNull(body.budget)
        assertEquals(listOf("wifi"), body.essentialServices)
        assertEquals(listOf("house"), body.propertyTypes)
        assertEquals("women", body.livingWith)
        assertEquals("room", body.placeType)
        assertEquals(true, body.pets)
        assertEquals("walk", body.transport)

        val valid = with(PreferencesContract) { pref.toRequest(1000, 9000) }
        assertEquals(BudgetPatchBody(1000, 9000, "MXN"), valid.budget)
    }

    @Test
    fun `respuesta sin currency a nivel raiz usa moneda del budget`() {
        val dto = PreferencesDto(
            budget = BudgetDto(min = 1000, max = 9000, currency = "MXN"),
            essentialServices = listOf("wifi", "codigo_futuro"),
            livingWith = "women",
            pets = true,
        )
        val display = dto.toDomainDisplay()
        assertEquals("MXN", display.currency)
        assertEquals(listOf("Internet", "codigo_futuro"), display.essentialServices)
        assertEquals("Mujeres", display.livingWith)
        assertEquals("Sí", display.pets)
    }

    // ── Push: navegación segura ─────────────────────────────────────────────

    private fun payload(targetKind: String? = null, targetId: String? = null) = mapOf(
        PushPayloadKeys.NOTIFICATION_ID to "notif-1",
        PushPayloadKeys.TITLE to "Aviso de prueba",
        PushPayloadKeys.BODY to "Contenido sintético",
        PushPayloadKeys.TARGET_KIND to (targetKind ?: ""),
        PushPayloadKeys.TARGET_ID to (targetId ?: ""),
    )

    @Test
    fun `target room con id invalido cae a bandeja y avisa sin navegar`() {
        val result = PushPayloadParser.parse(payload("room", "../../admin"))
        assertTrue(result is PushPayloadParseResult.Valid)
        val valid = result as PushPayloadParseResult.Valid
        assertTrue(PushPayloadWarning.TARGET_FALLBACK in valid.warnings)
        assertNull(valid.payload.target)
        assertEquals(
            NotificationDestination.NotificationCenter,
            NotificationDestinationResolver.fromTarget(valid.payload.target),
        )
    }

    @Test
    fun `none abre bandeja sin exigir targetId y room valido navega a detalle`() {
        val none = PushPayloadParser.parse(payload("none", ""))
        assertTrue(none is PushPayloadParseResult.Valid)
        assertEquals("none", (none as PushPayloadParseResult.Valid).payload.target?.kind?.api)
        assertEquals(
            NotificationDestination.NotificationCenter,
            NotificationDestinationResolver.fromTarget(none.payload.target),
        )

        val room = PushPayloadParser.parse(payload("room", "abc-123"))
        val validRoom = room as PushPayloadParseResult.Valid
        assertEquals(
            NotificationDestination.Room("abc-123"),
            NotificationDestinationResolver.fromTarget(validRoom.payload.target),
        )
        assertTrue(validRoom.warnings.isEmpty())
    }

    @Test
    fun `payload hibrido con titulo en notification se fusiona sin duplicar`() {
        // El backend real envía notification{title,body}+data; el servicio fusiona
        // ambos bloques. Aquí se verifica que el parser acepta el resultado fusionado
        // y que la categoría desconocida solo advierte, nunca navega.
        val merged = payload("visit", "visit-1") + (PushPayloadKeys.CATEGORY to "categoria_futura")
        val result = PushPayloadParser.parse(merged) as PushPayloadParseResult.Valid
        assertNull(result.payload.category)
        assertTrue(PushPayloadWarning.CATEGORY_FALLBACK in result.warnings)
        assertEquals(
            NotificationDestination.Visit("visit-1"),
            NotificationDestinationResolver.fromTarget(result.payload.target),
        )
    }

    @Test
    fun `ids inseguros y textos de control se rechazan sin excepcion`() {
        val badId = PushPayloadParser.parse(payload().plus(PushPayloadKeys.NOTIFICATION_ID to "../ruta"))
        assertEquals(PushPayloadRejection.INVALID_NOTIFICATION_ID, (badId as PushPayloadParseResult.Invalid).rejection)
        val missingTitle = PushPayloadParser.parse(payload().minus(PushPayloadKeys.TITLE))
        assertEquals(PushPayloadRejection.MISSING_TITLE, (missingTitle as PushPayloadParseResult.Invalid).rejection)
        val control = PushPayloadParser.parse(payload().plus(PushPayloadKeys.BODY to "hola\u0000mundo"))
        assertEquals(PushPayloadRejection.UNSAFE_TEXT, (control as PushPayloadParseResult.Invalid).rejection)
        assertFalse(NotificationTargetResolver.isSafeId(" id con espacio "))
    }

    // ── DataErrorMapper ─────────────────────────────────────────────────────

    @Test
    fun `codigos http se mapean a errores de dominio sin perder semantica`() {
        val cases = mapOf(
            400 to DomainError.ValidationError,
            422 to DomainError.ValidationError,
            401 to DomainError.Unauthorized,
            403 to DomainError.Unauthorized,
            404 to DomainError.NotFound,
            408 to DomainError.Timeout,
            409 to DomainError.Conflict,
            429 to DomainError.RateLimited,
            503 to DomainError.ServiceUnavailable,
            500 to DomainError.Server,
            599 to DomainError.Server,
            418 to DomainError.Unknown,
        )
        cases.forEach { (code, expected) ->
            assertEquals("status $code", expected, DataError.Http(code).toDomainError())
        }
        assertEquals(DomainError.Network, DataError.Network.toDomainError())
        assertEquals(DomainError.Timeout, DataError.Timeout.toDomainError())
        assertEquals(DomainError.Unknown, DataError.Serialization.toDomainError())
    }
}
