package com.thehouse.app.data.repository

import com.thehouse.app.data.cache.OfflineCacheStore
import com.thehouse.app.data.cache.ProfileSnapshot
import com.thehouse.app.data.remote.api.PatchProfileRequest
import com.thehouse.app.data.remote.api.ProfileApi
import com.thehouse.app.data.remote.api.PutUniversityRequest
import com.thehouse.app.data.remote.dto.profile.toDomain
import com.thehouse.app.domain.model.University
import com.thehouse.app.domain.model.UserProfile
import com.thehouse.app.domain.repository.ProfileRepository
import java.io.IOException
import java.net.SocketTimeoutException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException

class ProfileRepositoryImpl(
    private val api: ProfileApi,
    private val cache: OfflineCacheStore? = null,
    private val currentUserId: () -> String? = { null },
) : ProfileRepository {

    private val _profileState = MutableStateFlow<UserProfile?>(null)
    // D21 H-02: el valor expuesto se filtra por identidad en cada emisión.
    // Así ningún consumidor (GetProfileUseCase, ViewModels) recibe el perfil
    // de otra cuenta aunque la invalidación del observador aún no haya corrido.
    override val profileState: Flow<UserProfile?> = _profileState.map { profile ->
        if (profile != null && stateOwner == currentUserId()) profile else null
    }

    private val _universityState = MutableStateFlow<University?>(null)
    override val universityState: Flow<University?> = _universityState.map { university ->
        if (university != null && stateOwner == currentUserId()) university else null
    }

    private val _quickSetupState = MutableStateFlow(false)
    override val quickSetupState: StateFlow<Boolean> = _quickSetupState.asStateFlow()

    /**
     * D21 H-02: dueño de los estados en memoria. Es el `userId` de la sesión,
     * NUNCA un token (la rotación de token de la MISMA cuenta no cambia identidad).
     * Toda escritura y toda lectura del caché quedan ligadas a esta identidad.
     */
    @Volatile
    private var stateOwner: String? = null

    override fun clearProfileState() {
        stateOwner = currentUserId()
        _profileState.value = null
        _universityState.value = null
        _quickSetupState.value = false
    }

    override suspend fun loadProfile() {
        val userId = currentUserId()
        val cacheKey = userId?.let { OfflineCacheStore.Keys.profile(it) }
        // Ante un cambio de identidad se invalidan TODOS los observables antes
        // de cualquier HTTP. Así un fallo de la cuenta B nunca expone a la A.
        if (userId != stateOwner) clearProfileState()
        try {
            val dto = api.getProfile()
            val profile = dto.toDomain()
            if (currentUserId() == userId) applyProfile(profile, userId)
            if (cacheKey != null && userId != null && currentUserId() == userId) {
                cache?.put(cacheKey, ProfileSnapshot.from(profile), ProfileSnapshot.serializer(), userScope = userId)
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (e: Exception) {
            val cached = cacheKey?.let { cache?.get(it, ProfileSnapshot.serializer()) }?.payload?.toDomain()
            if (cached != null && isCacheFallbackEligible(e) && currentUserId() == userId) {
                applyProfile(cached, userId)
                return
            }
            throw e
        }
    }

    override suspend fun updateProfile(name: String?) {
        api.patchProfile(PatchProfileRequest(name = name))
        loadProfile()
    }

    override suspend fun selectUniversity(universityId: String?) {
        api.putUniversity(PutUniversityRequest(universityId = universityId))
        loadProfile()
    }

    private fun applyProfile(profile: UserProfile, owner: String?) {
        stateOwner = owner
        _profileState.value = profile
        _quickSetupState.value = profile.quickSetupCompleted
        _universityState.value = profile.university
    }

    private fun isCacheFallbackEligible(e: Exception): Boolean =
        e is IOException || e is SocketTimeoutException || e is HttpException
}