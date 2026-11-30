package com.thehouse.app.data.repository

import com.thehouse.app.data.cache.OfflineCacheStore
import com.thehouse.app.data.cache.PreferencesSnapshot
import com.thehouse.app.data.error.DataError
import com.thehouse.app.data.error.toDomainError
import com.thehouse.app.data.remote.api.PreferencesApi
import com.thehouse.app.data.remote.api.PreferencesPatchBody
import com.thehouse.app.data.remote.dto.preferences.PreferencesContract.toRequest
import com.thehouse.app.data.remote.dto.preferences.toDomainDisplay
import com.thehouse.app.domain.error.DomainError
import com.thehouse.app.domain.error.DomainException
import com.thehouse.app.domain.model.Preference
import com.thehouse.app.domain.repository.PreferenceRepository
import com.thehouse.app.preferences.flow.PreferencesFlowLogger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

/**
 * Implementación real de [PreferenceRepository] contra
 * `GET|PUT /api/v1/users/me/preferences`.
 *
 * D14:
 * - Los errores HTTP se convierten a [DomainException] antes de cruzar a Presentation.
 * - La caché NUNCA esconde estados contractuales (401/403/400/404/422/429).
 * - El guardado usa la respuesta 200 del PUT y no depende de un GET posterior.
 */
class PreferenceRepositoryImpl(
    private val api: PreferencesApi,
    private val cache: OfflineCacheStore? = null,
    /** D21 adenda H-02: generación de sesión; default no-op para fakes. Antes de `currentUserId` por el trailing lambda. */
    private val sessionEpoch: () -> Long = { 0L },
    private val currentUserId: () -> String? = { null },
) : PreferenceRepository {

    private val _preferenceState = MutableStateFlow<Preference?>(null)
    override val preferenceState: Flow<Preference?> = _preferenceState.map { preference ->
        if (preference != null && stateOwner == currentUserId() && stateEpoch == sessionEpoch()) preference else null
    }

    /** D21 H-02: dueño del estado en memoria (userId de la sesión, nunca un token). */
    @Volatile
    private var stateOwner: String? = null

    /** D21 adenda: generación de sesión del estado publicado (distinta de userId). */
    @Volatile
    private var stateEpoch: Long = -1L

    override fun clearPreferenceState() {
        stateOwner = currentUserId()
        stateEpoch = sessionEpoch()
        _preferenceState.value = null
    }

    override suspend fun loadPreferences() {
        val userId = currentUserId()
        val epoch = sessionEpoch()
        val cacheKey = userId?.let { OfflineCacheStore.Keys.preferences(it) }
        if (userId != stateOwner) clearPreferenceState()
        PreferencesFlowLogger.loadStart()
        try {
            PreferencesFlowLogger.requestStart()
            val dto = api.getPreferences()
            val pref = dto.toDomainDisplay()
            if (currentUserId() == userId && sessionEpoch() == epoch) {
                stateEpoch = epoch
                _preferenceState.value = pref
            }
            if (currentUserId() == userId && sessionEpoch() == epoch) writeCache(cacheKey, pref, userId)
            PreferencesFlowLogger.requestSuccess()
            PreferencesFlowLogger.state(if (isEmpty(pref)) "Empty" else "Content")
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (throwable: Throwable) {
            reportException(throwable, "load")
            if (isAvailabilityFailure(throwable)) {
                val cached = cacheKey?.let { cache?.get(it, PreferencesSnapshot.serializer()) }?.payload?.toDomain()
                if (cached != null && currentUserId() == userId && sessionEpoch() == epoch) {
                    stateEpoch = epoch
                    _preferenceState.value = cached
                    PreferencesFlowLogger.state(if (isEmpty(cached)) "Empty" else "Content")
                    return
                }
            }
            throw toDomainException(throwable)
        }
    }

    /**
     * D16 guest: lee el snapshot local (DataStore existente) sin invocar
     * `GET /users/me/preferences`. Si hay estado en memoria lo reutiliza;
     * si no, restaura el snapshot guest del DataStore. 0 HTTP.
     */
    override suspend fun restoreLocalOrNull(): Preference? {
        // D21 H-02: el estado en memoria solo se reutiliza si pertenece a la
        // identidad actual. Tras logout (`currentUserId()==null`) NO se devuelve.
        val existing = _preferenceState.value
        if (existing != null && stateOwner == currentUserId()) return existing
        val userId = currentUserId()
        if (userId != null) {
            // El snapshot guest es local y no está ligado a una cuenta: usarlo
            // aquí devolvería preferencias de A a la cuenta B.
            return null
        }
        val cached = cache?.get(OfflineCacheStore.Keys.GUEST_PREFERENCES, PreferencesSnapshot.serializer())
            ?.payload?.toDomain()
        if (cached != null) {
            stateOwner = null
            stateEpoch = sessionEpoch()
            _preferenceState.value = cached
            PreferencesFlowLogger.state(if (isEmpty(cached)) "Empty" else "Content")
        }
        return cached
    }

    override suspend fun savePreferences(preference: Preference) {
        val userId = currentUserId()
        val epoch = sessionEpoch()
        val cacheKey = userId?.let { OfflineCacheStore.Keys.preferences(it) }
        if (userId != stateOwner) clearPreferenceState()
        PreferencesFlowLogger.requestStart()
        try {
            val body: PreferencesPatchBody = with(com.thehouse.app.data.remote.dto.preferences.PreferencesContract) {
                preference.toRequest(
                    min = preference.budget?.min?.toInt(),
                    max = preference.budget?.max?.toInt(),
                )
            }
            val response = api.putPreferences(body)
            val saved = response.toDomainDisplay()
            if (currentUserId() == userId && sessionEpoch() == epoch) {
                stateEpoch = epoch
                _preferenceState.value = saved
            }
            if (currentUserId() == userId && sessionEpoch() == epoch) writeCache(cacheKey, saved, userId)
            PreferencesFlowLogger.requestSuccess()
            PreferencesFlowLogger.state(if (isEmpty(saved)) "Empty" else "Content")
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (throwable: Throwable) {
            reportException(throwable, "save")
            throw toDomainException(throwable)
        }
    }

    private suspend fun writeCache(cacheKey: String?, pref: Preference, userId: String?) {
        val store = cache ?: return
        // D21 H-02: la clave GUEST_PREFERENCES es compartida por todo el
        // proceso; escribir preferencias autenticadas allí filtraba datos de A
        // a Anonymous/B. Solo se escribe la clave con scope del usuario activo.
        if (cacheKey != null && userId != null) {
            store.put(cacheKey, PreferencesSnapshot.from(pref), PreferencesSnapshot.serializer(), userScope = userId)
        }
    }

    private fun isEmpty(preference: Preference): Boolean =
        preference.budget?.max == null &&
            preference.livingWith == null &&
            preference.placeType == null &&
            preference.essentialServices.isNullOrEmpty() &&
            preference.propertyTypes.isNullOrEmpty()

    /** Solo fallos de disponibilidad: nunca 4xx. */
    private fun isAvailabilityFailure(throwable: Throwable): Boolean =
        throwable is IOException || throwable is SocketTimeoutException

    private fun toDomainException(throwable: Throwable): Throwable {
        if (throwable is DomainException) return throwable
        val dataError = when (throwable) {
            is SocketTimeoutException -> DataError.Timeout
            is IOException -> DataError.Network
            is HttpException -> {
                val status = throwable.code()
                // 400/422 son estados contractuales conocidos: se tipan como Conflict
                // (dominio) para evitar caer en Unknown. La UI de Preferences traduce
                // Conflict a un mensaje específico de validación de preferencias.
                if (status == 400 || status == 422) {
                    return DomainException(DomainError.Conflict)
                }
                DataError.Http(status)
            }
            else -> DataError.Serialization
        }
        return DomainException(dataError.toDomainError())
    }

    private fun reportException(throwable: Throwable, operation: String) {
        PreferencesFlowLogger.exception(throwable, operation)
        when (toDomainException(throwable)) {
            is DomainException -> {
                val error = (toDomainException(throwable) as DomainException).error
                when (error) {
                    DomainError.Unauthorized -> PreferencesFlowLogger.requestUnauthorized()
                    DomainError.NotFound -> PreferencesFlowLogger.requestNotFound()
                    DomainError.Network, DomainError.Timeout, DomainError.Server,
                    DomainError.RateLimited, DomainError.Unknown,
                    DomainError.AccountSuspended, DomainError.Conflict, DomainError.Gone,
                    DomainError.ServiceUnavailable, DomainError.ValidationError,
                    -> PreferencesFlowLogger.requestError()
                }
                PreferencesFlowLogger.state("Error")
            }
            else -> Unit
        }
    }
}
