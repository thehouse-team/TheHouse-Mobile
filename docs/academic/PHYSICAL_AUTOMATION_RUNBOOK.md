# PHYSICAL_AUTOMATION_RUNBOOK — AndroidTest en dispositivo físico

**Fecha:** 2026-12-01 · **Task:** MOBILE-ACADEMIC-FINAL-CLOSURE · **Bloque P / Q / §19**

## Requisito

Con un dispositivo físico conectado se ejecuta la suite instrumentada mediante **PowerShell** o terminal IDE. No se considera `BUILD SUCCESSFUL` de compilación como ejecución de pruebas. **No se reutiliza XML histórico**: `run-instrumented-tests.ps1` exige `xmlFresh` (timestamp ≥ inicio de la corrida).

## Dispositivos conocidos

| Dispositivo | Serial | Tipo | Notas |
|---|---|---|---|
| **Motorola Moto G8 Power** (requisito profesor) | `ZY227SWFW4` | Físico | objetivo físico |
| Vivo (anterior) | `10HG78F3JR000B1` | Físico | histórico |
| Emulador | `emulator-5554` | Emulador | **usado en esta corrida** (no hay teléfono físico conectado) |
| `emulator-5554` | — | — | rechazado si `-RequirePhysical` |

ADB real: `$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe`. `Resolve-Adb` busca (1) PATH, (2) `ANDROID_HOME`/`ANDROID_SDK_ROOT`, (3) `local.properties sdk.dir`, (4) `%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe`. **No se leen secretos.**

## Script

`scripts/mobile-validation/run-instrumented-tests.ps1` (Windows PowerShell 5.1 o `pwsh`).

### Parámetros reales (verificados)

- `-RequirePhysical` — exige dispositivo físico; **rechaza emulator** (`El dispositivo seleccionado 'emulator-5554' es un emulador; se requiere dispositivo físico.`).
- `-Serial <serial>` — selección explícita (nuevo; si se omite usa `ANDROID_SERIAL`; con varios dispositivos conectados **obligatorio**, nunca elige al azar; rechaza serial inexistente/offline/unauthorized).
- `-CompileOnly` — compila `compileDebugAndroidTestKotlin` + `assembleDebugAndroidTest` sin ejecutar (`COMPILATION_PASS`, `execution=SKIPPED_COMPILE_ONLY`); **no** cuenta como prueba ejecutada.
- Fija `$env:ANDROID_SERIAL` en ámbito `Process`; verifica coincidencia.

### Qué hace

1. `gradlew compileDebugAndroidTestKotlin assembleDebugAndroidTest`.
2. Resuelve ADB; `Assert-OneDevice`; `-RequirePhysical`.
3. `gradlew connectedDebugAndroidTest` (**instala solo** la app Debug + test APK construidos desde este repo; **nunca** `pm clear`, **nunca** `uninstall`, **nunca** borra datos, **nunca** `git clean`, **nunca** elimina cuentas).
4. Lee XML canónico `app/build/outputs/androidTest-results/connected/debug/TEST-*.xml`; **XML fresco obligatorio**; si no → `TEST_EXECUTION_FAILED` + `STALE_OR_MISSING_INSTRUMENTATION_XML`.
5. Evidencia `evidence/runtime/androidtest-execution.json`: `commit` (SHA), `serial`, `model`, `physical`, `requirePhysical`, `selectedVia`, `result`, `tests`, `failures`, `skipped`, `xmlFresh`, `durationSeconds`, `startedUtc`, `collectedAtUtc`. Copia XML a `evidence/...` si se conserva. **No evidencia secreta.**
6. **Código de salida:** `0` solo si compiló **y** XML fresco **y** 0 failures; `1` en cualquier error (no enmascara fallos; no `continue-on-error`).
7. Resumen impreso `RESUMEN AndroidTest: ...`. Dispositivo + fecha UTC registrados.

## Comandos exactos

### Preparación

```powershell
# 1) Conectar el Moto G8 Power por USB, habilitar "Depuración USB", aceptar el diálogo RSA del dispositivo.
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb devices -l                       # verificar serial ZY227SWFW4  state=device
& $adb kill-server; & $adb start-server # si no aparece
```

### Suite física (recomendada para el profesor)

```powershell
cd C:\THEHOUSE\Mobile
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug            # base previa (opcional)

# Suite instrumentada COMPLETA en el teléfono físico, serial explícito, XML fresco:
powershell -NoProfile -File .\scripts\mobile-validation\run-instrumented-tests.ps1 `
    -RequirePhysical -Serial ZY227SWFW4
# equivalente con env:
$env:ANDROID_SERIAL = 'ZY227SWFW4'
powershell -NoProfile -File .\scripts\mobile-validation\run-instrumented-tests.ps1 -RequirePhysical

# Comprobar código de salida y evidencia:
"exit=$LASTEXITCODE"
Get-Content .\evidence\runtime\androidtest-execution.json
Get-ChildItem .\app\build\outputs\androidTest-results\connected\debug\*.xml
```

### Solo compilar instrumentación

```powershell
powershell -NoProfile -File .\scripts\mobile-validation\run-instrumented-tests.ps1 -CompileOnly
# o directo: .\gradlew.bat compileDebugAndroidTestKotlin assembleDebugAndroidTest
```

### Pruebas PowerShell del propio script (sin dispositivo)

```powershell
powershell -NoProfile -File .\scripts\mobile-validation\tests\automation-regression-tests.ps1   # 15/15
```

## Vivo dispositivo anterior

```powershell
$env:ANDROID_SERIAL = '10HG78F3JR000B1'
powershell -NoProfile -File .\scripts\mobile-validation\run-instrumented-tests.ps1 -RequirePhysical -Serial 10HG78F3JR000B1
```

## Aislamiento y seguridad (sin mutaciones productivas)

- **Suite determinista:** las 15 pruebas incluyen 11 existentes + `D23AcademicBlockQInstrumentedTest` (4) que renderizan composables con **datos sintéticos**, `MockWebServer`-free, sin sleeps, sin reintentos ocultos, sin `@Ignore`.
- **No se eliminan cuentas reales**, no se modifican edificios reales, no se suben documentos reales, no se crean solicitudes productivas, no se envían mensajes productivos, no se borra información privada. Las pruebas que necesitan backend usan `MockWebServer`/fixtures; las de dispositivo solo **arrancan** `MainActivity` sin logout ni purga.
- **Datos locales/sesión del teléfono:** el script no ejecuta `pm clear`, no desinstala y no toca `EncryptedSharedPreferences`/DataStore de la app. Sin embargo, instalar la app Debug y ejecutar `MainActivity` puede **leer** sesión local existente y emitir tráfico de red si la app lo hace al arrancar, y las pruebas Compose de dispositivo pueden escribir estado transitorio en memoria. **Riesgo real detectado.**
- **Requisito de autorización (§19):** antes de ejecutar en **dispositivo físico**, el agente **debe** pedir confirmación con `question` confirmando: dispositivo/serial autorizado, sin datos sensibles en el teléfono, sin cuentas reales, entorno de red de prueba. **En esta corrida no hay teléfono físico conectado**; por eso se ejecutó primero en `emulator-5554`.
- **Mecanismo aislado recomendado para físico:** usar un teléfono dedicado de pruebas, sin cuenta TheHouse real; `APPLICATION_ID` debug `com.thehouse.app`; backend de pruebas (`API_BASE_URL` de test, no productivo); no iniciar sesión con credenciales reales; `-RequirePhysical`. (No se añade `pm clear`; el script **no** borra datos por diseño.)

## Resultados en esta corrida (honesto)

- **Autorizacion fisica:** concedida por el usuario via `question` para ZY227SWFW4 antes de la ejecucion final.
- **Ejecucion fisica completa FINAL (moto_g_8__power, Android 11, ZY227SWFW4):** `powershell -NoProfile -File .\scripts\mobile-validation\run-instrumented-tests.ps1 -RequirePhysical -Serial ZY227SWFW4`
  - **SHA:** `1a4a4f77ed2b1e95386fb496074ce2f2220b74cd`
  - **Fecha inicio UTC:** `2026-12-01T23:58:39.1253129Z`
  - **Fecha fin UTC:** `2026-12-02T00:00:24.9005782Z`
  - **Resultado:** `TEST_EXECUTION_PASS`
  - **Tests:** 20 total, 20 passed, 0 failures, 0 errors, 0 skipped
  - **xmlFresh:** true
  - **Duracion:** 105.8s
  - **Exit code:** 0
  - **Modelo:** `moto_g_8__power` | **Serial:** `ZY227SWFW4` | **Android:** 11 | **physical:** true
  - **XML:** `app/build/outputs/androidTest-results/connected/debug/TEST-moto g(8) power - 11.xml` (fresco)
  - **JSON:** `evidence/runtime/androidtest-execution.json`
- **Historico previo (mismo dispositivo, SHA anterior 3901ad6):** corrida completa 20 tests, 2 failures, 0 errors, 0 skipped, 84.3s. Fallos en `DeleteAccountInstrumentedTest` por selectores UI fragiles; correccion aplicada y verificacion dirigida 2/2 PASS. Esa corrida NO se suma con la final; la corrida final 20/20 PASS es la evidencia de cierre.
- **Estado:** `PHYSICAL_AUTOMATION_SUPPORTED=true`; `PHYSICAL_AUTOMATION_EXECUTED=true`; `PHYSICAL_FULL_SUITE_POST_FIX=PASS` (20/20).
- **PHYSICAL_AUTOMATION_COMMAND:** `powershell -NoProfile -File .\scripts\mobile-validation\run-instrumented-tests.ps1 -RequirePhysical -Serial ZY227SWFW4`
## Pruebas Push física coordinada (Bloque O)

Preparar (no ejecutar sin otra cuenta autorizada + autorización explícita; **no enviar notificaciones productivas indiscriminadamente**): teléfono A + cuenta de prueba A; segunda cuenta autorizada B; disparar flujo de negocio real que genere notificación; verificar token FCM registrado `PUT /users/me/devices/{installationId}`, foreground, background, apertura→navegación, `agreement_proposed`→Introducir código, logout→desvinculación `DELETE`, aislamiento entre cuentas. Registrar evidencia real; **no inferir recepción por HTTP 200**.

---

## 6. Demostraciones académicas breves para el profesor (A–H)

**No acción destructiva; no mutación productiva; sin `question` no se toca físico.** Cada demo: Pantalla · Acción · Resultado esperado · Evidencia Logcat · Endpoint · Dependencia externa. **Simulación ≠ validación real del servicio externo.** Entorno aislado/cuenta desechable autorizada; `MockWebServer`/fixtures sintéticos; no IDs reales; no mensajes/eliminaciones productivas automáticos.

### A. Persistencia de sesión al cerrar y reabrir
- **Pantalla:** cualquier; inicio tras login.
- **Acción:** iniciar sesión (cuenta autorizada); cerrar app (no logout); reabrir.
- **Resultado esperado:** **pantalla neutra durante restauración; cero Guest/DEMO;** sesión restaurada; `sessionEpoch`; refresh `POST /auth/refresh` si procede; no nav dup; no exponer sesión previa en errores.
- **Evidencia Logcat:** `TheHouseHttp` request `GET /api/v1/users/me` + refresh; sin token logs; sin PII. `Restauración` tests.
- **Endpoint:** `GET /api/v1/users/me`, `POST /api/v1/auth/refresh`.
- **Dependencia externa:** Backend disponible; keystore; red. **No prod.**
- **Prueba:** `PersistentSessionIntegrationTest`, `D21HardeningAuthSessionTest`, `D23`, `sessionEpoch`. AndroidTest arranque.

### B. Logout mediante endpoint
- **Pantalla:** Perfil/Drawer.
- **Acción:** `Cerrar sesión`.
- **Resultado esperado:** `POST /api/v1/auth/logout` consumido; `DELETE /users/me/devices/{installationId}` antes de revocar; purga local; tokens; caché privada; notificaciones; `sessionEpoch`; `clearForAccountSwitch`; Guest; error de red no expone sesión previa; **no se afirma remoto si falla.**
- **Evidencia Logcat:** `POST .../auth/logout`, `DELETE .../devices/...`, sin tokens. 
- **Endpoint:** `POST /api/v1/auth/logout` + `DELETE /api/v1/users/me/devices/{installationId}`.
- **Dependencia externa:** Backend; FCM. **No prod.**
- **Prueba:** `D21LogoutUseCase`, `LocalSessionClearTest`, `D21H02*`, `D21DeviceSyncCoordinatorTest`, `PushTokenCoordinatorTest`.

### C. Moderación de texto (aceptación + rechazo, casos autorizados)
- **Pantalla:** mensaje/solicitud/descripción/reseña/perfil.
- **Acción:** enviar texto normal (fixture) vs fixture que Backend marca `content_rejected`.
- **Resultado esperado:** normal aceptado; `content_rejected` 422 honesto + campos afectados/categorías; `moderation_unavailable` 503 retryable + `Retry-After`; no éxito si rechaza; no listas de palabras Mobile; no Backend modificado; `D23` no fabricar.
- **Evidencia Logcat:** `422 content_rejected`, `503 moderation_unavailable`, sin contenido sensible logs.
- **Endpoint:** `POST /conversations/{id}/messages`, `POST /rooms/{roomId}/requests`, `POST /users/me/deletion`, `POST /reports`, `PATCH/PUT`, etc.
- **Dependencia externa:** servicio de moderación **Backend**; **simulado ≠ validación real**. **Prueba simulada (MockWebServer).**

### D. Moderación de imágenes (aceptación + rechazo, fixtures seguros)
- **Pantalla:** foto edificio/habitación/avatar/otras.
- **Acción:** seleccionar fixture seguro vs fixture `content_rejected`.
- **Resultado esperado:** tamaño/MIME/firma/formato + Backend `content_rejected`/`moderation_unavailable`+`Retry-After`; no éxito si rechaza; no ficticia; Photo Picker; compresión; multipart; **documentos NV-13 revisor humano NO auto-moderación.** No contenido inapropiado real.
- **Evidencia Logcat:** `PUT/POST .../photo`, `422/503`, sin URLs privadas en logs.
- **Endpoint:** `PUT /landlord/buildings/{id}/photo`, `POST /landlord/rooms/{id}/photos`, DELETE photo, documents.
- **Dependencia externa:** Backend moderación; **fixtures sintéticos.**

### E. SmartMatch (recomendaciones, matchScore, modelo)
- **Pantalla:** SmartMatch.
- **Acción:** abrir SmartMatch; consultar; ver breakdown; fallback.
- **Resultado esperado:** `matchScore` 0..100; breakdown `points/maxPoints` clamp; `roomId` real→`cuarto/{roomId}`; `SERVER_MODEL=logreg-1.0.0`; `LOCAL_MODEL=1.0.0`; `EQUIVALENCE=UNKNOWN`; **no heurístico=entrenado; no remota=local;** estimación local etiquetada; `missing` 422 honesto; fallback; `generatedBy` GenAI separado.
- **Evidencia Logcat:** `POST /api/v1/smart-match/recommendations/query`, `GET/POST explanations`, sin PII.
- **Endpoint:** `GET/POST /api/v1/smart-match/*`.
- **Dependencia externa:** Backend ML; **no modificar ML/ONNX; no certificación equivalencia.**

### F. GenAI (explicación `generatedBy=genai` cuando contrato lo permita)
- **Pantalla:** SmartMatch explanation.
- **Acción:** solicitar explicación.
- **Resultado esperado:** texto; **`generatedBy=genai` evidencia contractual; si `template` fallback; no afirmar GenAI por latencia/apariencia; si Backend no expone evidencia suficiente documentar + validación coordinada; no GenAI modificado; no secretos/prompts privados.**
- **Evidencia Logcat:** `GET/POST /api/v1/smart-match/explanations*`, `generatedBy`, sin credenciales.
- **Endpoint:** `GET /api/v1/smart-match/explanations/{roomId}`, `POST .../explanations/query`.
- **Dependencia externa:** **GenAI Backend**; no validación real sin contrato.

### G. Push (recepción en segundo plano + navegación al destino)
- **Pantalla:** notificación.
- **Acción:** (coordinado, **otra cuenta autorizada**, entorno prueba) disparar evento; app en background; tap.
- **Resultado esperado:** token; registro; fg/bg; tap→nav; NV-20; `agreement_proposed`→Introducir código; **no inferir recepción por HTTP 200; no prod indiscriminado.**
- **Evidencia Logcat:** `PUT /users/me/devices/...`, `onMessageReceived`, `NotificationDestination`, sin PII/token.
- **Endpoint:** `PUT/DELETE/GET /users/me/devices/{installationId}`.
- **Dependencia externa:** **FCM**; segunda cuenta autorizada; `google-services`. **Físico pendiente; no afirmar sin ejecutar.**

### H. Eliminación de cuenta (prueba aislada / cuenta desechable autorizada)
- **Pantalla:** Eliminar cuenta.
- **Acción:** (cuenta de prueba aislada; **nunca cuenta real; no automático**) `GET` preview; `POST` `"ELIMINAR"`+password.
- **Resultado esperado:** confirmación; 204; errores 403/409/429/503; cancelación; purga local; tokens; push; caché privada; `sessionEpoch`; Guest; back stack limpio.
- **Evidencia Logcat:** `GET/POST /api/v1/users/me/deletion`, `DELETE .../devices`, sin password/token logs.
- **Endpoint:** `GET`/`POST /api/v1/users/me/deletion`.
- **Dependencia externa:** Backend; **evidencia histórica no re-verificada; no cuenta real.**

---

## 7. Bloqueo `privacyUrl` (NV-03 / BLOCKED-PRIVACY-URL)

- **Origen:** `GET /api/v1/legal` (`LegalApi`) `LegalInfo.privacyUrl`. Mobile `PrivacyViewModel` + `PrivacyPolicyUrl.normalize`; si `privacyUrl=null/blank` → **mensaje honesto "no publicado"**, **no URL inventada**, no contenido fabricado; no mantiene URL local obsoleta (D19.1).
- **Estado actual:** `privacyUrl` **externo/no publicado**; `BLOCKED-PRIVACY-URL`; **NV-03 no ejecutada**; no Play; no merge.
- **Qué requiere el contrato:** que `GET /api/v1/legal` devuelva `privacyUrl` válida.
- **Qué configuración falta:** publicar **aviso de privacidad externo** (landing/legal) y que Backend **`GET /api/v1/legal`** la exponga; confirmar `privacyStatus`; aprobación humana NV-03.
- **No inventar URL. No modificar Backend ni infraestructura.**
- **Acción exacta que debe realizar el responsable autorizado:** (1) publicar aviso de privacidad en URL estable; (2) (Backend responsable, **no se toca desde Mobile**) configurar `privacyUrl` en `GET /api/v1/legal`; (3) verificar `PUT /users/me/legal` no rompe 409; (4) re-ejecutar `PrivacyViewModelTest`, `PrivacyPolicyUrlTest`, `D191*`, CI; (5) autorizar NV-03 separadamente. Mientras tanto Mobile muestra estado honesto. **EXTERNAL_BLOCKER.**

---

## D24 — Correcciones de acreditación (no borran histórico)

- **D23QuickQuestionsHeaderTest**: anteriormente referenciada sin existir; ahora **creada realmente** `app/src/test/.../D23QuickQuestionsHeaderTest.kt` con componente REAL + fakes, no `ConversationUiState` prefabricado. `D23AcademicBlockQInstrumentedTest` construía estado prefabricado (solo renderizado); no se repite.
- **Wiring preguntas rápidas**: `U2ViewModelFactory.conversation()` ahora inyecta `requestId`, `getRequest`, `getLandlordRequest`, `getUserRequests`, `getLandlordRequests`. `ConversationRoute` propaga `requestId`. `requestContextStatus` (LOADING/AVAILABLE/NONE/ERROR). No POST extra a `/messages`. No scope exclusivo por perfil de arrendador. Siete `QuickQuestion` contractuales. Pendiente confirmación Backend (Víctor) de persistencia `quickQuestions`/`message`, relación `requestId`/`conversationId`, respuestas GET estudiante/arrendador.
- **GUEST_FLASH**: corregido. `HomeSessionPhase` (RESTORING/GUEST/AUTHENTICATED/SUSPENDED/TEMPORARY_ERROR) + `HomeUniversityPhase` (LOADING/AVAILABLE/NONE/ERROR). No Guest/DEMO transitorio; no falta-de-universidad antes de perfil. No marcar Empty inicial. `sessionRestoring` + `profileLoading`. Regresión `D24HomeSessionPhaseTest`.
- **Reactividad**: `RoomFormViewModel` emite `MutationSyncBus` tras éxito HTTP confirmado en `updateRoom`, `generateRooms`, `deleteRoom`, `uploadRoomPhoto`, `removePhoto`. No emite en fallo ni HTTP 409. Granularidad por recurso+id. Consumidores conectados: LandlordDashboard + BuildingDetail + (existentes) Requests/Conversations/LandlordRequests/Notifications. **RequestToken/isStale ahora se usan** en producción (LandlordDashboard). Aislamiento por `sessionEpoch`. Conteos anteriores "Deduplicación PASS" corregidos: era incorrecto; ahora single-flight async real.
- **Deduplicación**: `LandlordDashboardViewModel` single-flight async con `Mutex`, `reloadRequested`, reconciliación de invalidaciones durante carga; sin liberar lock antes de completar; sin delays; sin polling. Una mutación lógica → como máximo una recarga equivalente. **DASHBOARD_REQUEST_COUNT**: ver pruebas; no se declara PASS histórico sin test. Pendiente regresión suspendida (documentado).
- **Generación habitaciones / 409**: HTTP 201 + `rooms_limit`, `room_number_taken`, `building_in_review`, `building_state`, `version_conflict` (contrato Backend NV-12/NV-13 verificado read-only). HTTP 409 NO es éxito; no emitir invalidación de éxito; no repetir POST automáticamente; `isSaving` guard; `versionConflict`; recuperar versión actual tras `version_conflict` sin sobrescribir; no bloquear generación legítima. Acciones prohibidas deshabilitadas si `building_in_review`. Pendiente confirmación Víctor de códigos históricos 409.
- **Clasificación pruebas**: corregir "202 vs 301 integración" → **301 integración** + **18 contrato solapado**. No sumar. **JVM único nuevo**: 889 (876 + 8 + 5 nuevas D24; failures=0 errors=0 skipped=0). AndroidTest compilado; emulador `emulator-5554`; **físico Moto G8 Power ZY227SWFW4 15/15 @ SHA 28c59928 histórico preservado**; **no se atribuye a nuevo SHA**; **PHYSICAL-RETEST-PENDING** sin autorización. No se declara físico nuevo.
- **R8**: deshabilitado; **no afirmar R8 habilitado**; mejora separada. **M7 OWASP parcial**. **DevSecOps** no inflado. **PR #39 MERGED**. **COST-001 $0**.

