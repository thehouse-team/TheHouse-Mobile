# ENDPOINT_INVENTORY — TheHouse Mobile

**Fecha:** 2026-12-01
**Spec/Task:** D23 + MOBILE-ACADEMIC-FINAL-CLOSURE

## Metodología (Bloque D)

- Fuente: interfaces Retrofit en `app/src/main/.../data/remote/api/*.kt` (`@GET/@POST/@PUT/@PATCH/@DELETE/@HTTP`).
- **Unicidad:** clave = Método HTTP + ruta normalizada; las plantillas `{id}`, `{roomId}`, `{photoId}`, `{installationId}`, `{propertyId}` se conservan tal cual en código.
- **Declarado** = anotación presente. **Utilizado realmente** = consumidor Mobile verificado estáticamente (call-site `.fun(` en otro archivo `app/src/main`; **no** inferencia por runtime). **Sin consumidores** = ninguno detectado (0). No se cuentan llamadas repetidas como endpoints distintos.
- `POST /api/v1/auth/refresh` se emite por Retrofit y por OkHttp directo en `TokenRefresher` sobre la misma ruta (deduplicado).
- **Multimedia:** descarga de imágenes vía Coil + `MediaHttpClient`/OkHttp sobre URLs de Backend (no operación REST declarada); upload multipart sí es Retrofit (`PUT/POST .../photo(s)`, `PUT .../documents/...`). No se inventan rutas.
- **Servicios externos:** Firebase Cloud Messaging (token FCM → `PUT /api/v1/users/me/devices/{installationId}`); API base `BuildConfig.API_BASE_URL`; SmartMatch/GenAI usan `api/v1/smart-match/*` (inferencia en Backend; fallback local D16 no es endpoint; no hay llamada Mobile→ONNX en runtime productivo). Firebase MCP no se usa.
- Autorización inferida del contrato local; la decisión **definitiva** la aplica Backend.

## Total

**ENDPOINTS_TOTAL = 96**. **DECLARED=96** (Retrofit) + `TokenRefresher` OkHttp dedup; **CONSUMED=96** verificado estáticamente: cada `fun` tiene call-site `.fun(` en otro archivo de `app/src/main` (repositorio/VM); **no runtime 100%; no se afirma consumo productivo por cada pantalla; sin consumidores declarados en repo=NO; servicios externos separados.**

### Por dominio

| Método | Ruta | Interfaz | Dominio | Autorización |
|---|---|---|---|---|
| DELETE | /api/v1/landlord/buildings/{id}/photo | LandlordApi.kt | Landlord | Arrendador (rol) |
| DELETE | /api/v1/landlord/buildings/{id} | LandlordApi.kt | Landlord | Arrendador (rol) |
| DELETE | /api/v1/landlord/rooms/{id}/photos/{photoId} | LandlordApi.kt | Landlord | Arrendador (rol) |
| DELETE | /api/v1/landlord/rooms/{id} | LandlordApi.kt | Landlord | Arrendador (rol) |
| DELETE | /api/v1/smart-match/dismissals/{roomId} | SmartMatchApi.kt | SmartMatch | Autenticado |
| DELETE | /api/v1/users/me/devices/{installationId} | DeviceApi.kt | PushDevices | Autenticado |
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
| GET | /api/v1/legal | LegalApi.kt | Legal | Público |
| GET | /api/v1/properties/{id} | CatalogApis.kt | Rooms/Catalog | Autenticado |
| GET | /api/v1/properties | CatalogApis.kt | Rooms/Catalog | Autenticado |
| GET | /api/v1/rooms/{id} | RoomApi.kt | Rooms/Catalog | Autenticado |
| GET | /api/v1/rooms/search | RoomApi.kt | Rooms/Catalog | Autenticado |
| GET | /api/v1/smart-match/explanations/{roomId} | SmartMatchApi.kt | SmartMatch | Autenticado |
| GET | /api/v1/smart-match/recommendations | SmartMatchApi.kt | SmartMatch | Autenticado |
| GET | /api/v1/universities/{id} | CatalogApis.kt | Catalog | Público |
| GET | /api/v1/universities/search | CatalogApis.kt | Catalog | Público |
| GET | /api/v1/universities | CatalogApis.kt | Catalog | Público |
| GET | /api/v1/users/me/deletion | AccountApi.kt | AccountDeletion | Autenticado |
| GET | /api/v1/users/me/devices | DeviceApi.kt | PushDevices | Autenticado |
| GET | /api/v1/users/me/favorites/ids | FavoritesApi.kt | Favorites | Autenticado |
| GET | /api/v1/users/me/favorites | FavoritesApi.kt | Favorites | Autenticado |
| GET | /api/v1/users/me/notifications/unread-count | NotificationsApi.kt | Notifications | Autenticado |
| GET | /api/v1/users/me/notifications | NotificationsApi.kt | Notifications | Autenticado |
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
| POST | /api/v1/auth/login | AuthApi.kt | Auth | Público |
| POST | /api/v1/auth/logout | AuthApi.kt | Auth | Autenticado |
| POST | /api/v1/auth/refresh | AuthApi.kt | Auth | Público |
| POST | /api/v1/auth/register | AuthApi.kt | Auth | Público |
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

### Conteo verificado por dominio (suma = 96)

- Landlord: 26
- Users/Profile/Preferences: 8
- Agreements: 8
- SmartMatch: 7
- Visits (landlord): 5
- Rooms/Catalog: 4
- Notifications: 4
- Visits: 4
- Requests: 4
- Requests (landlord): 4
- Chat: 4
- Favorites: 4
- Auth: 4
- PushDevices: 3
- Catalog: 3
- AccountDeletion: 2
- Moderation/Reports: 1
- Legal: 1

## Cadena y pruebas

Cadena Mobile: `Retrofit API → data repository → domain repository/UseCase → ViewModel → pantalla`. Pruebas por pantalla en `docs/academic/SCREEN_TEST_MATRIX.md`; trazabilidad en `docs/sdd/REQUIREMENTS_TRACEABILITY.md`. Estado por defecto `DECLARADO_Y_UTILIZADO`; no se afirma 100% de cobertura de runtime por cada método.
