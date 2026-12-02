package com.thehouse.app.presentation.navigation

import java.net.URLEncoder

/** D9: composer de solicitud de cuarto. */
data class CreateRequestRoute(val roomId: String) : AppRoute {
    override val route: String = "solicitud/crear/" +
        URLEncoder.encode(roomId, "UTF-8").replace("+", "%20")

    companion object {
        const val ID_ARGUMENT = "roomId"
        const val PATTERN = "solicitud/crear/{$ID_ARGUMENT}"
    }
}

/** D9: detalle de solicitud (estudiante). */
data class RequestDetailRoute(val requestId: String) : AppRoute {
    override val route: String = "solicitud/" +
        URLEncoder.encode(requestId, "UTF-8").replace("+", "%20")

    companion object {
        const val ID_ARGUMENT = "requestId"
        const val PATTERN = "solicitud/{$ID_ARGUMENT}"
    }
}

/** D9: detalle de solicitud (arrendador). */
data class LandlordRequestDetailRoute(val requestId: String) : AppRoute {
    override val route: String = "solicitud_arrendador/" +
        URLEncoder.encode(requestId, "UTF-8").replace("+", "%20")

    companion object {
        const val ID_ARGUMENT = "requestId"
        const val PATTERN = "solicitud_arrendador/{$ID_ARGUMENT}"
    }
}

/** D9: conversación de chat (estado cerrado inicial vía query param). */
data class ConversationRoute(
    val conversationId: String,
    val closed: Boolean = false,
    /** D24 P0: propagar requestId cuando está disponible para preguntas rápidas. */
    val requestId: String? = null,
) : AppRoute {
    override val route: String = buildString {
        append("conversacion/")
        append(URLEncoder.encode(conversationId, "UTF-8").replace("+", "%20"))
        val params = buildList {
            if (closed) add("closed=true")
            if (!requestId.isNullOrBlank()) add("requestId=" + URLEncoder.encode(requestId, "UTF-8").replace("+", "%20"))
        }
        if (params.isNotEmpty()) append("?").append(params.joinToString("&"))
    }

    companion object {
        const val ID_ARGUMENT = "conversationId"
        const val REQUEST_ID_ARGUMENT = "requestId"
        const val PATTERN = "conversacion/{$ID_ARGUMENT}?closed={closed}&requestId={$REQUEST_ID_ARGUMENT}"
    }
}
