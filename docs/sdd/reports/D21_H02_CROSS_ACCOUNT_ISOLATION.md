# D21 — H-02: Aislamiento integral entre cuentas (2026-11-29)

**Autorización:** humana individual, MISMO PR #37, rama `feature/platform-security-automation`.
**HEAD inicial:** `974371d4ceaf36f877da0c7abd95a5dd6eb31e7d`.
**Restricciones:** NO merge, sin rama/PR nuevo, sin Backend/GenAI/ML/ONNX/infra,
sin secretos, sin costos (COST-001 $0), sin mutaciones productivas, sin cambios
HTTP ni visuales.

---

## 1. H02_ROOT_CAUSE

`AppContainer.currentUserIdProvider` (`di/AppContainer.kt:130-132`) devuelve el
`userId` de `SessionState.Active` — una **identidad estable**, no un token. Se pasa
a `ProfileRepositoryImpl` y `PreferenceRepositoryImpl`, pero solo se usaba para
calcular la clave de caché persistente (`OfflineCacheStore.Keys.profile(userId)`).

Los estados en memoria (`data/repository/ProfileRepository.kt:27-34`: `_profileState`,
`_universityState`, `_quickSetupState`; y `data/repository/PreferenceRepository.kt:39-40`:
`_preferenceState`) eran `MutableStateFlow` **sin dueño niscoped por identidad**, en
un repositorio `by lazy` de por vida. `InMemorySessionStore.activate()` se ejecuta en
cada hidratación de `/users/me` (restore y login), por lo que un logout→login como B
en el mismo proceso **no recrea** `AppContainer` ni los repositorios.

Recorrido exacto sesión → UI:

```
InMemorySessionStore.state (userId)
   └─ currentUserIdProvider() → solo clave de caché (userScope)  ← AISLADO
   └─ ProfileRepositoryImpl._profileState  ← NO AISLADO (H-02)
        ├─ GetProfileUseCase.firstOrNull() → ProfileViewModel.uiState → ProfileScreen
        ├─ QuickSetupViewModel.uiState → QuickSetupScreen
        └─ universityState → HomeViewModel/ExploreViewModel → búsqueda de cuartos
   └─ PreferenceRepositoryImpl._preferenceState ← NO AISLADO (misma familia)
        ├─ GetPreferencesUseCase → PreferencesViewModel → PreferencesScreen
        └─ SmartMatchViewModel (fallback de preferencias)
```

Además, `writeCache()` escribía toda preferencia autenticada en
`OfflineCacheStore.Keys.GUEST_PREFERENCES` (clave compartida del mismo DataStore),
por lo que Anonymous o la cuenta B podían leer preferencias de A mediante
`restoreLocalOrNull()`.

---

## 2. RED → GREEN

**RED (baseline `974371d`, antes del fix):** `D21H02CrossAccountIsolationTest`
falló **4/7** de forma determinista:

| Prueba | Fallo |
|---|---|
| `H02 RED cuenta A logout cuenta B fallo...` | `profileState` de B devolvía «Ana» |
| `H02 RED preferencias de A no sobreviven...` | `preferenceState` de B conservaba preferencias de A |
| `respuesta tardía de A no sobrescribe...` | la respuesta obsoleta devolvía «Ana» sobre «Beto» |
| `logout durante petición no publica...` | perfil publicado tras logout |

**GREEN (tras el fix):** 12/12 pruebas H-02 pasan; **845/0/0** en la suite completa.

---

## 3. H02_FIX (minimal, sin refactor masivo)

1. **Contrato interno ampliado** (con default no-op para no romper fakes):
   - `ProfileRepository.clearProfileState()`
   - `PreferenceRepository.clearPreferenceState()`
2. **Guard de identidad en los repositorios**:
   - campo `@Volatile private var stateOwner: String?` = `userId` de la sesión;
   - `loadProfile()` / `loadPreferences()` / `savePreferences()` invalidan el estado
     **antes de cualquier HTTP** si `userId != stateOwner`;
   - el resultado (200 o fallback de caché) solo se publica si
     `currentUserId() == userId` en el momento de aplicarlo → descarta respuestas
     tardías, logout y eliminación durante la petición;
   - flujos expuestos filtran por dueño (`stateOwner == currentUserId()`);
   - `CancellationException` se re-lanza intacta.
3. **Invalidación central en cada transición de identidad**:
   - `AppContainer.observePushSession()`: en todo cambio `previousUserId !=
     currentUserId` (logout, login con otra cuenta, suspensión, eliminación,
     Active→Active con distinto usuario) llama a `clearProfileState()`,
     `clearPreferenceState()`, `favoriteStateStore.clear()`, `favoriteIdsStore.clear()`
     y, si había identidad previa, `deviceSyncCoordinator.clearForAccountSwitch()`.
     La **rotación de token de la misma cuenta no cambia `userId`** y no invalida nada.
   - `LocalUserDataPurgerImpl.purge()`: invalida también ambos estados en memoria,
     cubriendo la carrera en que la purga corre antes de que el flow de sesión emita.
4. **GUEST_PREFERENCES**: ya no se escribe con preferencias autenticadas;
   `restoreLocalOrNull()` solo lo usa para Anonymous (`currentUserId()==null`).

---

## 4. Verificación por escenario

| Escenario | Resultado |
|---|---|
| Cuenta A → logout → cuenta B con fallo de perfil | PASS — ningún observable de B contiene A |
| Perfil/preferencias de A tras cambio a B | PASS — `null` |
| Respuesta tardía de A sobre B | PASS — se conserva B |
| Logout durante petición | PASS — no se publica el resultado |
| Cancelación de corrutina | PASS — `CancellationException` preservada, estado vacío |
| Timeout / 503 con caché propia | PASS — se conserva el perfil propio |
| `UnknownHostException` | Cubierto por la misma rama de disponibilidad (IOException) |
| HTTP 401/403 | PASS — se mapean a `DomainException`, sin fallback de caché |
| Renovación de token misma identidad | PASS — el perfil se conserva |
| Caché persistente por `userScope` | PASS — B no lee snapshot de A |
| Observadores (`GetProfileUseCase`, `GetQuickSetupUseCase`) | PASS — no ven la cuenta anterior |
| Cuenta suspendida / eliminación | PASS — invalidación explícita |
| Recuperación de conectividad | PASS — petición posterior devuelve contenido real |

---

## 5. Auditoría dirigida de estados por cuenta

| Clase (nombre real) | Estado en memoria | Riesgo H-02 | Acción |
|---|---|---|---|
| `ProfileRepositoryImpl` | 3 `MutableStateFlow` sin scope | **CONFIRMADO** | Corregido |
| `PreferenceRepositoryImpl` | `_preferenceState` + `GUEST_PREFERENCES` | **CONFIRMADO (misma familia)** | Corregido |
| `FavoritesRepositoryImpl` | ninguno (keys derivadas por llamada) | Ninguno | Sin cambios |
| `FavoriteIdsStore` / `FavoriteStateStore` | `MutableStateFlow<Set<String>>` | Medio — se limpiaban en logout pero no en eliminación | Se centraliza la limpieza en `observePushSession()` y purga |
| `NotificationsRepositoryImpl` | ninguno (wrapper Retrofit) | Ninguno | Sin cambios |
| `ConversationsRepositoryImpl` | ninguno | Ninguno | Sin cambios |
| `RequestsRepositoryImpl` | ninguno | Ninguno | Sin cambios |
| `VisitsRepositoryImpl` | ninguno | Ninguno | Sin cambios |
| `LandlordRepositoryImpl` | ninguno (stateless) | Ninguno | Sin cambios |
| `AgreementsRepositoryImpl` | ninguno (stateless) | Ninguno | Sin cambios |
| `SmartMatchRepository` | ninguno (stateless) | Ninguno | Sin cambios |
| `DeviceSyncCoordinator` | `inFlight`, `syncedKeys`, `activeAccount`, token | Medio — se limpiaba solo en logout | Se limpia en todo cambio de identidad |

**Datos públicos reutilizables (NO tocados):** caché de universidades y alojamientos
(`UNIVERSITIES_PAGE_1`, `PROPERTIES_PAGE_1`, `propertyDetail`), sin `userScope`.

---

## 6. Trivy remoto (modo lectura)

Evidencia real del run `46353919541` (job `141633468929`, HEAD `974371d`):
- `INPUT_SEVERITY: HIGH,CRITICAL`, `INPUT_SCAN_TYPE: fs`, `INPUT_SCAN_REF: .`,
  `ignore-unfixed=true`, `exit-code=0`; paso `conclusion=success`.
- Log real: `INFO [pom] Detecting vulnerabilities...` → **Report Summary vacía**:
  la tabla no lista targets ni vulnerabilidades; Trivy 0.70.0 solo detectó un target
  `pom` y no escaneó dependencias Gradle del proyecto Android.
- **Conclusión:** `exit-code=0` **NO demuestra ausencia de vulnerabilidades**; el
  alcance real del escáner es insuficiente. Se conserva WARN. Para convertirlo en
  gate bloqueante se necesita: (a) autorización NV-02/NV-18 que permita tocar el
  workflow, (b) configurar el escáner para dependencias Gradle (lockfile/CMake/
  `gradle.lockfile`) con alcance verificable, y (c) revisión de hallazgos y
  excepciones. No se modifica el workflow ni se usa `continue-on-error`.

---

## 7. Firebase y OWASP

- `google-services.json` conservado. Solo API key pública de cliente; sin service
  account ni credencial administrativa. MASVS-CODE-1 **sigue WARN**: se requiere
  verificación externa de restricciones por package name y SHA-1/SHA-256 en
  Firebase Console/Google Cloud, fuera de alcance desde el repositorio Mobile.
- Matriz OWASP interna: 14 PASS / 2 WARN / 1 NOT_APPLICABLE = **87.5 % aplicable**.
  No se reduce ningún requisito ni se declara certificación oficial.

---

## 8. Gates

| Comando | Resultado |
|---|---|
| `clean testDebugUnitTest jacocoDebugTestReport` | SUCCESS — **845 / 0 / 0** |
| `lintDebug` | SUCCESS — 0 errores SARIF |
| `assembleDebug` | SUCCESS |
| `compileDebugAndroidTestKotlin` + `assembleDebugAndroidTest` | SUCCESS |
| `compileReleaseKotlin` + `assembleRelease` | SUCCESS (sin credenciales privadas; NO publicado) |
| `git diff --check` | exit 0 |

Cobertura: líneas **35.47 %** (8189/23086), ramas **33.69 %** (3200/9498).
R8 desactivado (`optimization.enable=false`) → histórico `IllegalAccessError` no
aplica; release runtime **RUNTIME_PENDING** sin dispositivo/firma oficial.
