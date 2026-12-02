# ENDPOINT_INVENTORY â€” TheHouse Mobile

**Fecha:** 2026-12-01 · **HEAD evaluado:** `3901ad6a885604761762892c9ff640b24906fc0c` (PR #40)
**Spec/Task:** D23 + MOBILE-ACADEMIC-FINAL-CLOSURE

## MetodologÃ­a (Bloque D)

- Fuente: interfaces Retrofit en `app/src/main/.../data/remote/api/*.kt` (`@GET/@POST/@PUT/@PATCH/@DELETE/@HTTP`).
- **Unicidad:** clave = MÃ©todo HTTP + ruta normalizada; las plantillas `{id}`, `{roomId}`, `{photoId}`, `{installationId}`, `{propertyId}` se conservan tal cual en cÃ³digo.
- **Declarado** = anotaciÃ³n presente. **Utilizado realmente** = consumidor Mobile verificado estÃ¡ticamente (call-site `.fun(` en otro archivo `app/src/main`; **no** inferencia por runtime). **Sin consumidores** = ninguno detectado (0). No se cuentan llamadas repetidas como endpoints distintos.
- `POST /api/v1/auth/refresh` se emite por Retrofit y por OkHttp directo en `TokenRefresher` sobre la misma ruta (deduplicado).
- **Multimedia:** descarga de imÃ¡genes vÃ­a Coil + `MediaHttpClient`/OkHttp sobre URLs de Backend (no operaciÃ³n REST declarada); upload multipart sÃ­ es Retrofit (`PUT/POST .../photo(s)`, `PUT .../documents/...`). No se inventan rutas.
- **Servicios externos:** Firebase Cloud Messaging (token FCM â†’ `PUT /api/v1/users/me/devices/{installationId}`); API base `BuildConfig.API_BASE_URL`; SmartMatch/GenAI usan `api/v1/smart-match/*` (inferencia en Backend; fallback local D16 no es endpoint; no hay llamada Mobileâ†’ONNX en runtime productivo). Firebase MCP no se usa.
- AutorizaciÃ³n inferida del contrato local; la decisiÃ³n **definitiva** la aplica Backend.

## Total

**ENDPOINTS_TOTAL = 104**. **DECLARED=104** (Retrofit) + `TokenRefresher` OkHttp dedup; **CONSUMED=104** verificado estÃ¡ticamente en cÃ³digo actual (incluye `rooms/map`, `rooms/count`, `places/search`, `auth/mfa/verify`, `users/me/mfa*`); **no runtime 100%; no se afirma consumo productivo por cada pantalla; sin consumidores declarados en repo=NO; servicios externos separados.**

### Por dominio

| MÃ©todo | Ruta | Interfaz | Dominio | AutorizaciÃ³n |
|---|---|---|---|---|
| DELETE | /api/v1/landlord/buildings/{id}/photo | LandlordApi.kt | Landlord | Arrendador (rol) |
| DELETE | /api/v1/landlord/buildings/{id} | LandlordApi.kt | Landlord | Arrendador (rol) |
| DELETE | /api/v1/landlord/rooms/{id}/photos/{photoId} | LandlordApi.kt | Landlord | Arrendador (rol) |
| DELETE | /api/v1/landlord/rooms/{id} | LandlordApi.kt | Landlord | Arrendador (rol) |
| DELETE | /api/v1/smart-match/dismissals/{roomId} | SmartMatchApi.kt | SmartMatch | Autenticado |
| DELETE | /api/v1/users/me/devices/{installationId} | DeviceApi.kt | PushDevices | Autenticado |
| DELETE | /api/v1/users/me/mfa | MfaApi.kt | Users/Profile/Preferences | Autenticado |
| DELETE | /api/v1/users/me/favorites/{propertyId} | FavoritesApi.kt | Favorites | Autenticado |
| GET | /api/v1/conversations/{id}/messages | ChatApi.kt | Chat | Autenticado |
| GET | /api/v1/conversations | ChatApi.kt | Chat | Autenticado |
| GET | /api/v1/landlord/agreements/{id} | AgreementsApi.kt | Agreements | Arrendador (rol) |
| GET | /api/v1/landlord/agreements | AgreementsApi.kt | Agreements | Arrendador (rol) |
| GET | /api/v1/landlord/buildings/{id}/documents | LandlordApi.kt | Landlord | Arrendador (rol) |
| GET | /api/v1/landlord/buildings/{id}/publication | LandlordApi.kt | Landlord | Arrendador (rol) |
| GET | /api/v1/landlord/buildings/{id}/rooms | LandlordApi.kt | Landlord | Arrendador (rol) |
| GET | /api/v1/landlord/buildings/{id}/verification | ReportsApi.kt | Landlord | Arrendador (rol) |
| GET | /api/v1/landlord/buildings/{id} | LandlordApi.kt | Landlord | Arrendador (rol) |
| GET | /api/v1/landlord/buildings | LandlordApi.kt | Landlord | Arrendador (rol) |
| GET | /api/v1/landlord/profile | LandlordApi.kt | Landlord | Arrendador (rol) |
| GET | /api/v1/landlord/requests/{id} | RequestsApi.kt | Requests(Landlord) | Arrendador (rol) |
| GET | /api/v1/landlord/requests | RequestsApi.kt | Requests(Landlord) | Arrendador (rol) |
| GET | /api/v1/landlord/stats/rooms | LandlordApi.kt | Landlord | Arrendador (rol) |
| GET | /api/v1/landlord/visits/{id} | VisitsApi.kt | Visits(Landlord) | Arrendador (rol) |
| GET | /api/v1/landlord/visits | VisitsApi.kt | Visits(Landlord) | Arrendador (rol) |
| GET | /api/v1/legal | LegalApi.kt | Legal | PÃºblico |
| GET | /api/v1/properties/{id} | CatalogApis.kt | Rooms/Catalog | Autenticado |
| GET | /api/v1/properties | CatalogApis.kt | Rooms/Catalog | Autenticado |
| GET | /api/v1/rooms/{id} | RoomApi.kt | Rooms/Catalog | Autenticado |
| GET | /api/v1/rooms/search | RoomApi.kt | Rooms/Catalog | Autenticado |
| GET | /api/v1/rooms/map | RoomApi.kt | Rooms/Catalog | Autenticado |
| GET | /api/v1/rooms/count | RoomApi.kt | Rooms/Catalog | Autenticado |
| GET | /api/v1/places/search | RoomApi.kt | Rooms/Catalog | Autenticado |
| GET | /api/v1/smart-match/explanations/{roomId} | SmartMatchApi.kt | SmartMatch | Autenticado |
| GET | /api/v1/smart-match/recommendations | SmartMatchApi.kt | SmartMatch | Autenticado |
| GET | /api/v1/universities/{id} | CatalogApis.kt | Catalog | PÃºblico |
| GET | /api/v1/universities/search | CatalogApis.kt | Catalog | PÃºblico |
| GET | /api/v1/universities | CatalogApis.kt | Catalog | PÃºblico |
| GET | /api/v1/users/me/deletion | AccountApi.kt | AccountDeletion | Autenticado |
| GET | /api/v1/users/me/devices | DeviceApi.kt | PushDevices | Autenticado |
| GET | /api/v1/users/me/favorites/ids | FavoritesApi.kt | Favorites | Autenticado |
| GET | /api/v1/users/me/favorites | FavoritesApi.kt | Favorites | Autenticado |
| GET | /api/v1/users/me/notifications/unread-count | NotificationsApi.kt | Notifications | Autenticado |
| GET | /api/v1/users/me/notifications | NotificationsApi.kt | Notifications | Autenticado |
| GET | /api/v1/users/me/mfa | MfaApi.kt | Users/Profile/Preferences | Autenticado |
| GET | /api/v1/users/me/preferences | PreferencesApi.kt | Users/Profile/Preferences | Autenticado |
| GET | /api/v1/users/me/profile | ProfileApi.kt | Users/Profile/Preferences | Autenticado |
| GET | /api/v1/users/me/rental | AgreementsApi.kt | Users/Profile/Preferences | Autenticado |
| GET | /api/v1/users/me/requests/{id} | RequestsApi.kt | Requests | Autenticado |
| GET | /api/v1/users/me/requests | RequestsApi.kt | Requests | Autenticado |
| GET | /api/v1/users/me/visits | VisitsApi.kt | Visits | Autenticado |
| GET | /api/v1/users/me | AuthApi.kt | Users/Profile/Preferences | Autenticado |
| GET | /api/v1/visits/{id} | VisitsApi.kt | Visits | Autenticado |
| PATCH | /api/v1/landlord/buildings/{id} | LandlordApi.kt | Landlord | Arrendador (rol) |
| PATCH | /api/v1/landlord/rooms/{id} | LandlordApi.kt | Landlord | Arrendador (rol) |
| PATCH | /api/v1/users/me/profile | ProfileApi.kt | Users/Profile/Preferences | Autenticado |
| POST | /api/v1/agreements/accept | AgreementsApi.kt | Agreements | Autenticado |
| POST | /api/v1/agreements/preview | AgreementsApi.kt | Agreements | Autenticado |
| POST | /api/v1/auth/login | AuthApi.kt | Auth | PÃºblico |
| POST | /api/v1/auth/logout | AuthApi.kt | Auth | Autenticado |
| POST | /api/v1/auth/mfa/verify | MfaApi.kt | Auth | Autenticado (flujo MFA) |
| POST | /api/v1/auth/refresh | AuthApi.kt | Auth | PÃºblico |
| POST | /api/v1/auth/register | AuthApi.kt | Auth | PÃºblico |
| POST | /api/v1/conversations/{id}/messages | ChatApi.kt | Chat | Autenticado |
| POST | /api/v1/conversations/{id}/read | ChatApi.kt | Chat | Autenticado |
| POST | /api/v1/landlord/agreements/{id}/cancel | AgreementsApi.kt | Agreements | Arrendador (rol) |
| POST | /api/v1/landlord/agreements/{id}/code | AgreementsApi.kt | Agreements | Arrendador (rol) |
| POST | /api/v1/landlord/agreements/{id}/end | AgreementsApi.kt | Agreements | Arrendador (rol) |
| POST | /api/v1/landlord/agreements | AgreementsApi.kt | Agreements | Arrendador (rol) |
| POST | /api/v1/landlord/buildings/{id}/publish | LandlordApi.kt | Landlord | Arrendador (rol) |
| POST | /api/v1/landlord/buildings/{id}/rooms/generate | LandlordApi.kt | Landlord | Arrendador (rol) |
| POST | /api/v1/landlord/buildings | LandlordApi.kt | Landlord | Arrendador (rol) |
| POST | /api/v1/landlord/profile | LandlordApi.kt | Landlord | Arrendador (rol) |
| POST | /api/v1/landlord/requests/{id}/accept | RequestsApi.kt | Requests(Landlord) | Arrendador (rol) |
| POST | /api/v1/landlord/requests/{id}/reject | RequestsApi.kt | Requests(Landlord) | Arrendador (rol) |
| POST | /api/v1/landlord/rooms/{id}/copy-from | LandlordApi.kt | Landlord | Arrendador (rol) |
| POST | /api/v1/landlord/rooms/{id}/duplicate | LandlordApi.kt | Landlord | Arrendador (rol) |
| POST | /api/v1/landlord/rooms/{id}/pause | LandlordApi.kt | Landlord | Arrendador (rol) |
| POST | /api/v1/landlord/rooms/{id}/photos | LandlordApi.kt | Landlord | Arrendador (rol) |
| POST | /api/v1/landlord/rooms/{id}/resume | LandlordApi.kt | Landlord | Arrendador (rol) |
| POST | /api/v1/landlord/visits/{id}/cancel | VisitsApi.kt | Visits(Landlord) | Arrendador (rol) |
| POST | /api/v1/landlord/visits/{id}/confirm | VisitsApi.kt | Visits(Landlord) | Arrendador (rol) |
| POST | /api/v1/landlord/visits/{id}/reschedule | VisitsApi.kt | Visits(Landlord) | Arrendador (rol) |
| POST | /api/v1/reports | ReportsApi.kt | Moderation/Reports | Autenticado |
| POST | /api/v1/rooms/{roomId}/requests | RequestsApi.kt | Requests | Autenticado |
| POST | /api/v1/smart-match/dismissals | SmartMatchApi.kt | SmartMatch | Autenticado |
| POST | /api/v1/smart-match/explanations/query | SmartMatchApi.kt | SmartMatch | Autenticado |
| POST | /api/v1/smart-match/recommendations/query | SmartMatchApi.kt | SmartMatch | Autenticado |
| POST | /api/v1/smart-match/scores | SmartMatchApi.kt | SmartMatch | Autenticado |
| POST | /api/v1/users/me/deletion | AccountApi.kt | AccountDeletion | Autenticado |
| POST | /api/v1/users/me/mfa/setup | MfaApi.kt | Users/Profile/Preferences | Autenticado |
| POST | /api/v1/users/me/mfa/confirm | MfaApi.kt | Users/Profile/Preferences | Autenticado |
| POST | /api/v1/users/me/notifications/{id}/read | NotificationsApi.kt | Notifications | Autenticado |
| POST | /api/v1/users/me/notifications/read-all | NotificationsApi.kt | Notifications | Autenticado |
| POST | /api/v1/users/me/requests/{id}/cancel | RequestsApi.kt | Requests | Autenticado |
| POST | /api/v1/visits/{id}/cancel | VisitsApi.kt | Visits | Autenticado |
| POST | /api/v1/visits | VisitsApi.kt | Visits | Autenticado |
| PUT | /api/v1/landlord/buildings/{id}/documents/ine | LandlordApi.kt | Landlord | Arrendador (rol) |
| PUT | /api/v1/landlord/buildings/{id}/documents/property_proof | LandlordApi.kt | Landlord | Arrendador (rol) |
| PUT | /api/v1/landlord/buildings/{id}/photo | LandlordApi.kt | Landlord | Arrendador (rol) |
| PUT | /api/v1/users/me/devices/{installationId} | DeviceApi.kt | PushDevices | Autenticado |
| PUT | /api/v1/users/me/favorites/{propertyId} | FavoritesApi.kt | Favorites | Autenticado |
| PUT | /api/v1/users/me/legal | LegalApi.kt | Users/Profile/Preferences | Autenticado |
| PUT | /api/v1/users/me/preferences | PreferencesApi.kt | Users/Profile/Preferences | Autenticado |
| PUT | /api/v1/users/me/university | ProfileApi.kt | Users/Profile/Preferences | Autenticado |

### Conteo verificado por dominio (suma = 104)

- Landlord: 26
- Users/Profile/Preferences: 12
- Agreements: 8
- SmartMatch: 7
- Visits (landlord): 5
- Rooms/Catalog: 7
- Notifications: 4
- Visits: 4
- Requests: 4
- Requests (landlord): 4
- Chat: 4
- Favorites: 4
- Auth: 5
- PushDevices: 3
- Catalog: 3
- AccountDeletion: 2
- Moderation/Reports: 1
- Legal: 1

## Cadena y pruebas

Cadena Mobile: `Retrofit API â†’ data repository â†’ domain repository/UseCase â†’ ViewModel â†’ pantalla`. Pruebas por pantalla en `docs/academic/SCREEN_TEST_MATRIX.md`; trazabilidad en `docs/sdd/REQUIREMENTS_TRACEABILITY.md`. Estado por defecto `DECLARADO_Y_UTILIZADO`; no se afirma 100% de cobertura de runtime por cada mÃ©todo.


---

## D24 â€” Correcciones de acreditaciÃ³n (no borran histÃ³rico)

- **D23QuickQuestionsHeaderTest**: anteriormente referenciada sin existir; ahora **creada realmente** `app/src/test/.../D23QuickQuestionsHeaderTest.kt` con componente REAL + fakes, no `ConversationUiState` prefabricado. `D23AcademicBlockQInstrumentedTest` construÃ­a estado prefabricado (solo renderizado); no se repite.
- **Wiring preguntas rÃ¡pidas**: `U2ViewModelFactory.conversation()` ahora inyecta `requestId`, `getRequest`, `getLandlordRequest`, `getUserRequests`, `getLandlordRequests`. `ConversationRoute` propaga `requestId`. `requestContextStatus` (LOADING/AVAILABLE/NONE/ERROR). No POST extra a `/messages`. No scope exclusivo por perfil de arrendador. Siete `QuickQuestion` contractuales. Pendiente confirmaciÃ³n Backend (VÃ­ctor) de persistencia `quickQuestions`/`message`, relaciÃ³n `requestId`/`conversationId`, respuestas GET estudiante/arrendador.
- **GUEST_FLASH**: corregido. `HomeSessionPhase` (RESTORING/GUEST/AUTHENTICATED/SUSPENDED/TEMPORARY_ERROR) + `HomeUniversityPhase` (LOADING/AVAILABLE/NONE/ERROR). No Guest/DEMO transitorio; no falta-de-universidad antes de perfil. No marcar Empty inicial. `sessionRestoring` + `profileLoading`. RegresiÃ³n `D24HomeSessionPhaseTest`.
- **Reactividad**: `RoomFormViewModel` emite `MutationSyncBus` tras Ã©xito HTTP confirmado en `updateRoom`, `generateRooms`, `deleteRoom`, `uploadRoomPhoto`, `removePhoto`. No emite en fallo ni HTTP 409. Granularidad por recurso+id. Consumidores conectados: LandlordDashboard + BuildingDetail + (existentes) Requests/Conversations/LandlordRequests/Notifications. **RequestToken/isStale ahora se usan** en producciÃ³n (LandlordDashboard). Aislamiento por `sessionEpoch`. Conteos anteriores "DeduplicaciÃ³n PASS" corregidos: era incorrecto; ahora single-flight async real.
- **DeduplicaciÃ³n**: `LandlordDashboardViewModel` single-flight async con `Mutex`, `reloadRequested`, reconciliaciÃ³n de invalidaciones durante carga; sin liberar lock antes de completar; sin delays; sin polling. Una mutaciÃ³n lÃ³gica â†’ como mÃ¡ximo una recarga equivalente. **DASHBOARD_REQUEST_COUNT**: ver pruebas; no se declara PASS histÃ³rico sin test. Pendiente regresiÃ³n suspendida (documentado).
- **GeneraciÃ³n habitaciones / 409**: HTTP 201 + `rooms_limit`, `room_number_taken`, `building_in_review`, `building_state`, `version_conflict` (contrato Backend NV-12/NV-13 verificado read-only). HTTP 409 NO es Ã©xito; no emitir invalidaciÃ³n de Ã©xito; no repetir POST automÃ¡ticamente; `isSaving` guard; `versionConflict`; recuperar versiÃ³n actual tras `version_conflict` sin sobrescribir; no bloquear generaciÃ³n legÃ­tima. Acciones prohibidas deshabilitadas si `building_in_review`. Pendiente confirmaciÃ³n VÃ­ctor de cÃ³digos histÃ³ricos 409.
- **ClasificaciÃ³n pruebas**: corregir "202 vs 301 integraciÃ³n" â†’ **301 integraciÃ³n** + **18 contrato solapado**. No sumar. **JVM Ãºnico nuevo**: 889 (876 + 8 + 5 nuevas D24; failures=0 errors=0 skipped=0). AndroidTest compilado; emulador `emulator-5554`; **fÃ­sico Moto G8 Power ZY227SWFW4 15/15 @ SHA 28c59928 histÃ³rico preservado**; **no se atribuye a nuevo SHA**; **PHYSICAL-RETEST-PENDING** sin autorizaciÃ³n. No se declara fÃ­sico nuevo.
- **R8**: deshabilitado; **no afirmar R8 habilitado**; mejora separada. **M7 OWASP parcial**. **DevSecOps** no inflado. **PR #39 MERGED**. **COST-001 $0**.
