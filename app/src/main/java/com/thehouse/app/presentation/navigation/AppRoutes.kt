package com.thehouse.app.presentation.navigation

/**
 * Destinos tipados (U2 + D4 Home/Guest).
 *
 * - Un único AppRoute por destino; la navegación no contiene lógica de negocio.
 * - D4: shell con bottom nav (inicio/explorar/smart_match/favoritos).
 *   Guest y Auth comparten destinos; el contenido de Favoritos y las
 *   acciones protegidas aplican el guard de acceso.
 */
object AppRoutes {

    val root: AppRoute = object : AppRoute {
        override val route: String = "root"
    }

    val login: AppRoute = object : AppRoute {
        override val route: String = "login"
    }

    val mfaChallenge: AppRoute = object : AppRoute {
        override val route: String = "mfa_challenge"
    }

    val register: AppRoute = object : AppRoute {
        override val route: String = "register"
    }

    val onboarding: AppRoute = object : AppRoute {
        override val route: String = "onboarding"
    }

    val welcome: AppRoute = object : AppRoute {
        override val route: String = "welcome"
    }

    /** Inicio del shell (tab Inicio). */
    val home: AppRoute = object : AppRoute {
        override val route: String = "inicio"
    }

    val explore: AppRoute = object : AppRoute {
        override val route: String = "explorar"
    }

    val smartMatch: AppRoute = object : AppRoute {
        override val route: String = "smart_match"
    }

    val favorites: AppRoute = object : AppRoute {
        override val route: String = "favoritos"
    }

    val visits: AppRoute = object : AppRoute {
        override val route: String = "visitas"
    }

    /** Calendario y administración de visitas recibidas (arrendador). */
    val landlordVisits: AppRoute = object : AppRoute {
        override val route: String = "visitas_arrendador"
    }

    /** D9: solicitudes del estudiante. */
    val requests: AppRoute = object : AppRoute {
        override val route: String = "solicitudes"
    }

    /** D9: solicitudes del arrendador. */
    val landlordRequests: AppRoute = object : AppRoute {
        override val route: String = "solicitudes_arrendador"
    }

    /** D12: dashboard del arrendador (edificios y cuartos). */
    val landlordDashboard: AppRoute = object : AppRoute {
        override val route: String = "arrendador"
    }

    /** D13.1: acuerdos del arrendador. */
    val landlordAgreements: AppRoute = object : AppRoute {
        override val route: String = "acuerdos_arrendador"
    }

    /** D13.1: Mi renta (estudiante). */
    val myRental: AppRoute = object : AppRoute {
        override val route: String = "mi_renta"
    }

    /** D13.1: introducir código de renta (estudiante). */
    val rentalCode: AppRoute = object : AppRoute {
        override val route: String = "codigo_renta"
    }

    /** D9: lista de conversaciones. */
    val conversations: AppRoute = object : AppRoute {
        override val route: String = "conversaciones"
    }

    /** NV-14 Fase A: centro de notificaciones in-app. */
    val notifications: AppRoute = object : AppRoute {
        override val route: String = "notificaciones"
    }

    /** NV-15: privacidad y eliminación de cuenta. */
    val privacy: AppRoute = object : AppRoute {
        override val route: String = "privacidad"
    }

    /** D11: perfil del usuario autenticado. */
    val profile: AppRoute = object : AppRoute {
        override val route: String = "perfil"
    }

    /** D11: preferencias de búsqueda del usuario autenticado. */
    val preferences: AppRoute = object : AppRoute {
        override val route: String = "preferencias"
    }

    /**
     * D19.1: ruta con los campos que el Backend reportó como incompletos en el
     * 422 de Smart Match. Los códigos son contractuales, sin PII.
     */
    const val MISSING_ARGUMENT = "missing"
    const val PREFERENCES_PATTERN = "preferencias?missing={missing}"

    fun preferencesWithMissing(missing: List<String>): String {
        if (missing.isEmpty()) return preferences.route
        return preferences.route + "?$MISSING_ARGUMENT=" + missing.joinToString(",")
    }

    /** D11: configuración inicial (Quick Setup). */
    val quickSetup: AppRoute = object : AppRoute {
        override val route: String = "configuracion_inicial"
    }

    val bottomTabs: List<AppRoute> = listOf(home, explore, smartMatch, favorites)

    fun isBottomTab(route: String?): Boolean = bottomTabs.any { it.route == route }
}
