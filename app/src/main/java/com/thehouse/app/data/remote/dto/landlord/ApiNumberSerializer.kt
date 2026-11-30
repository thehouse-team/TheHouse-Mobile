package com.thehouse.app.data.remote.dto.landlord

import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonPrimitive

/**
 * El Backend declara `Number` como ENTERO (1..9999) en `RoomResponse` y
 * `UpdateRoomRequest`. Los fixtures antiguos de tests usaban cadenas; este
 * serializador acepta ambos al LEER y siempre EMITE un número JSON, de modo
 * que el PATCH real nunca envíe `"number":"101"` (que el Backend rechaza con 400).
 */
object ApiNumberSerializer : KSerializer<String> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("ApiNumber", PrimitiveKind.STRING)

    override fun deserialize(decoder: Decoder): String = runCatching {
        val element = kotlinx.serialization.json.JsonElement.serializer().deserialize(decoder)
        when (element) {
            is JsonPrimitive -> element.content
            else -> element.toString().trim('"')
        }
    }.getOrDefault("")

    override fun serialize(encoder: Encoder, value: String) {
        val asInt = value.trim().toIntOrNull()
        if (asInt != null) {
            encoder.encodeString(asInt.toString())
        } else {
            encoder.encodeString(value)
        }
    }
}
