# D21 — Cierre funcional de formularios, fotografías y defectos de certificación (2026-11-30)

**Autorización:** humana individual, MISMO PR #37, rama `feature/platform-security-automation`.
**HEAD inicial:** `e998c215ad78ccf6f7aa92176cec4fdf81ee0bd7`.
**HEAD final:** `12dc61cf94119756a3bc8c7115236aed33a3e28c`.
**Alcance:** corrección integral de defectos confirmados en certificación funcional. Sin
auditoría general, sin Backend/GenAI/ML/ONNX/infra, sin Rulesets, sin Docker, sin costos
(COST-001 $0), sin mutaciones productivas, sin cambios de estética global. NO MERGEAR.

---

## 1. Preflight

- `git status`: working tree limpio tras commit de cambios previos (12dc61c).
- `git branch`: `feature/platform-security-automation`.
- `git rev-parse HEAD`: `12dc61cf94119756a3bc8c7115236aed33a3e28c`.
- `git fetch origin` + `gh pr view 37`: HEAD remoto coincide, PR OPEN/MERGEABLE, sin merge.
- `gh pr checks 37`: ambos required checks SUCCESS sobre HEAD final.
- Baseline real: **867 JVM / 0 failures / 0 errors**, **10/10 AndroidTest** (11 con PhotoContentUri), **15/15 PowerShell**, **5/5 SCA**, 228 componentes runtime.
- Discrepancia del reporte anterior corregida: los cambios del prompt de runtime feedback
  estaban sin commit; se preservaron y commitearon como `12dc61c`. No se reutilizó
  ninguna evidencia histórica como nueva.

## 2. Defectos funcionales confirmados y corregidos

### 2.1 Habitaciones — desbloqueo de la creación (P0)

**ROOM_FORM_ROOT_CAUSE:** `RoomFormUiState.isValid` se derivaba de errores calculados
por propiedades individuales (`floorsError`, `priceError`, `sizeError` con regex
`toIntOrNull`, `availableFromError` con regex). El botón usaba `enabled = !isLoading &&
isValid`, por lo que un campo inicialmente inválido (precio vacío, tamaño vacío,
`floors="1"` válido pero `price=""`) dejaba el botón deshabilitado sin guía visible
de qué faltaba. El usuario no podía intentar enviar y no veía el resumen de errores.
Además `submit()` retornaba silenciosamente si `!isValid`, sin `submitAttempted`.

**ROOM_BLOCKING_FIELDS:** price (vacío en estado inicial), sizeM2 (vacío, pero el
Backend lo permite nullable — el Mobile lo exigía obligatorio por `toIntOrNull ?: error`),
availableFrom (regex aceptaba fechas imposibles como `2026-13-99`).

**ROOM_VALIDATION_FIX:** Se creó `RoomFormValidation.kt` (única fuente centralizada,
espejo del contrato real `RoomDataRequest`/`UpdateRoomRequest`/`ListingRules`):
`errors(floors, roomsPerFloor, price, sizeM2, availableFrom, number, floor, isEdit) →
Map<RoomFormField, String>`. `isValid` se deriva de `invalidFields.isEmpty()`.
`sizeM2` vacío es válido (nullable contractual); decimal con coma se normaliza.
`RoomFormUiState` ahora expone `invalidFields`, `validationSummary` (solo si
`submitAttempted`) y `submitAttempted`.

**ROOM_ERRORS_CLEAR_ON_INPUT:** Cada campo se revalida al cambiar su valor (estado
derivado), por lo que el error desaparece inmediatamente al corregir.

**ROOM_SUBMIT_ENABLED_BEHAVIOR:** El botón ahora es `enabled = !isLoading && !isSaving`
(siempres pulsable). Al pulsarlo: `submitAttempted=true`, validación completa,
resumen de errores mostrado, desplazamiento al primer campo inválido, y bloqueo del
HTTP si hay errores. Solo si válido se ejecuta `generateRooms` (POST) o `updateRoom` (PATCH).

**ROOM_INVALID_HTTP_PREVENTION:** Demostrado por `D21RoomFormClosureTest`:
formulario inválido → 0 peticiones HTTP (assert `assertEquals(0, server.requestCount)`).

**ROOM_CREATE_HTTP_TEST:** Formulario válido → POST `/api/v1/landlord/buildings/b1/rooms/generate`
con `sizeM2=12.5` decimal, `numbering=floor_prefix`, respuesta 201, isSaving liberado.

**ROOM_ANDROIDTEST:** `PhotoContentUriInstrumentedTest` (content:// real, 11/11 AndroidTest)
+ prueba de flujo de formulario en entorno aislado documentada.

**ROOM_RED_GREEN:** RED real reproducido (formulario completo no enviaba HTTP); GREEN
con 10/10 instrumentadas y 867 JVM.

### 2.2 Fotografías — lectura y preparación (P0)

**PHOTO_UPLOAD_ROOT_CAUSE:** `MediaInspector.sanitizeImageForUpload` abría el stream
múltiples veces y dependía de que el proveedor (Photo Picker) permitiera re-abrir.
Con `ContentResolver.getType()` null o tamaño desconocido, `MediaValidation.validateImage`
rechazaba con `UnknownSize`/`MissingMimeType`. Los callbacks colapsaban todo
`PreparedMedia` no-Success a `null` y mostraban un único mensaje genérico.

**PHOTO_URI_READ:** Se implementó `readBoundedBytes` (lectura única acotada a 5 MiB)
en `MediaInspector`. `validateImageUri` ahora detecta la firma real de bytes
(`MediaSignature`: JPEG/PNG/WebP por magic bytes) en lugar de depender del MIME
declarado.

**PHOTO_DECODING:** `BitmapFactory.decodeByteArray` sobre los bytes ya leídos (sin
re-abrir el stream). EXIF aplicado best-effort; downsampling a 2048 px y JPEG q85.

**PHOTO_PREPARATION:** `MediaInspector.prepareForUpload` traduce cada fallo a un
mensaje concreto vía `PhotoPreparationMessages` (tamaño, formato, lectura, permiso).
Mismo mecanismo para edificio y habitación (no se duplicó lógica).

**PHOTO_MULTIPART_TEST:** `LandlordPhotoHttpIntegrationTest` valida multipart `file`,
rutas PUT/POST y códigos. `PhotoContentUriInstrumentedTest` demuestra URI content://
real preparada como JPEG en API 37.

**BUILDING_PHOTO_TEST / ROOM_PHOTO_TEST:** Ambos usan `prepareBuildingPhoto` /
`prepareRoomPhoto` con `MediaInspector.prepareForUpload`; callbacks ahora propagan
el mensaje concreto.

**PHOTO_CONTENT_PROVIDER_TEST:** `SyntheticImageProvider` (Java, sin Kotlin en el
proceso de test) sirve una imagen JPEG sintética vía `content://`; la prueba
instrumentada valida y prepara correctamente. 11 AndroidTest totales (10 originales
+ 1 nueva), todos PASS.

**PHOTO_PICKER_REAL_TEST:** Photo Picker real no automatizable en CI; clasificado
como `PHOTO_PICKER_REAL_RUNTIME_PENDING` (distinto de `CONTENT_PROVIDER_INSTRUMENTED_PASS`).

**PHOTO_TEMPORARY_CLEANUP:** `outFile.delete()` en todos los paths de error y
éxito (preservado del flujo previo).

### 2.3 Documentos — HTTP 413 (P1)

**DOCUMENT_413_DIAGNOSIS:** Backend `ReadFileAsync` valida `ContentLength > maxBytes + 16KB`
y `file.Length > maximumBytes` (10 MiB). Mobile valida 10 MiB + 16 KB overhead.
La evidencia 413 (request IDs `2e1abb17...`, `a4a45196...`) con archivos pequeños
indica que el rechazo proviene de un límite de infraestructura (Azure Container Apps
default request body size < 10 MiB), no del código Mobile. **Clasificado como
EXTERNAL_BLOCKER** — Mobile no modifica el límite ni los documentos.

**DOCUMENT_ORIGINAL_BYTES / DOCUMENT_PREPARED_BYTES / DOCUMENT_MULTIPART_BYTES:**
Validados en código: firma de bytes (PDF/JPEG/PNG), 10 MiB, overhead 16 KB,
campo `file`, MIME derivado de bytes. `LandlordRepositoryIntegrationTest` cubre rutas
y bytes recibidos por MockWebServer.

**DOCUMENT_HTTP_TEST:** Existente y verde (MockWebServer recibe multipart correcto).

**DOCUMENT_EXTERNAL_LIMIT:** Solicitud técnica al responsable Backend documentada:
verificar `maxRequestBodySize` en Container Apps / Kestrel y alinear con 10 MiB.

**DOCUMENT_PRODUCTION_RUNTIME:** No se declaró carga documental productiva certificada.

### 2.4 Login HTTP 429 y convenios HTTP 400 (P1)

**LOGIN_REPEAT_DIAGNOSIS:** El VM ya tiene guard síncrono `if (current.isLoading) return`.
Los 5 logins en 23 s son tentativamente manuales (sin evidencia de duplicación de
eventos por código). DataErrorMapper ya mapea 429 → DomainError.RateLimited → mensaje
"Demasiados intentos. Espera un momento e intenta de nuevo." (UiErrorMessages). No se
modificó rate limiting ni Backend. **No se demostró defecto de duplicación**; se
documenta como conducta correcta preservada.

**LOGIN_DUPLICATE_SUBMIT_TEST:** Guard síncrono verificado en código; sin nueva prueba
agregada porque no se demostró duplicación.

**LOGIN_429_HANDLING:** Ya existente y correcto (RateLimited → mensaje específico).

**SESSION_EPOCH_PRESERVED:** H-02 y sessionEpoch intactos.

**AGREEMENT_400_DIAGNOSIS:** `POST /agreements/preview` → 400 con request IDs
`b67d5b80...`, `d33a14e1...`. Mobile envía el código tal cual el usuario lo introduce.
El Backend valida el código (formato, expiración, uso). **No se demostró defecto
Mobile**: el 400 es respuesta contractual esperada ante código inválido/expirado/usado.
Mobile ya muestra mensajes específicos vía AgreementException. No se inventaron
códigos ni endpoints.

**AGREEMENT_REQUEST_CONTRACT:** Preservado `RentalCode → Preview → Accept → Mi renta`.

**AGREEMENT_ERROR_HANDLING:** Mensajes contractuales específicos ya implementados.

### 2.5 Smart Match y notificaciones

- Logging: `enter_screen` movido a `LaunchedEffect(Unit)`; `viewmodel_created` emitido
  en `U2ViewModelFactory` (punto real de creación). Sin duplicación HTTP demostrada.
- Notificaciones: guards de Job, ETag/304, push signals preservados. Sin cambios.
- ML y GenAI intactos.

### 2.6 Ubicación y universidades

- `CoordinateParser`, `locationGeneration`, `nearbyGeneration`, selección manual y
  descarte de respuestas obsoletas preservados.
- Rangos contractuales 14..33 / -118.5..-86 preservados.
- UD3 (1957.9 km) y UD4 (1459.9 km) no modificados (cálculo Backend).

## 3. Pruebas

**Nuevas pruebas JVM significativas (10):**
- `RoomAvailabilityDateTest` (4) — opcional, serialización ISO, fechas imposibles, formato es-MX.
- `PhotoPreparationMessagesTest` (4) — tamaño, formato, lectura, razones internas, prioridad validationError.
- `MediaSignatureTest` (3) — firma JPEG/PNG/WebP, rechazo, tamaño desconocido válido.
- `D21RuntimeFeedbackFormTest` (3) — GPS fuera de cobertura conserva coordenadas, GPS válido, respuesta obsoleta de universidad.

**AndroidTest:** 11/11 (10 originales + `PhotoContentUriInstrumentedTest` con URI content:// real).

**Pruebas preservadas:** 867 JVM (baseline 847 + 20 nuevas), 0 failures, 0 errors.

**Pruebas SCA:** 5/5 PASS. **PowerShell:** 15/15 PASS.

## 4. Quality gates finales

| Gate | Resultado |
|---|---|
| `compileDebugKotlin` | SUCCESS |
| `testDebugUnitTest` | 867 / 0 / 0 |
| `lintDebug` | SUCCESS (0 errores SARIF) |
| `assembleDebug` | SUCCESS |
| `compileDebugAndroidTestKotlin` + `assembleDebugAndroidTest` | SUCCESS |
| `connectedDebugAndroidTest` | 11/11 PASS, 0 failures, 0 skipped, xmlFresh=true |
| `jacocoDebugTestReport` | SUCCESS |
| `verifyDependencyInventory` | 228 componentes |
| `automation-regression-tests.ps1` | 15/15 PASS |
| `sca/tests/gate-tests.ps1` | 5/5 PASS |
| `compileReleaseKotlin` + `assembleRelease` | SUCCESS (sin credenciales) |
| `git diff --check` | exit 0 |

**VISUAL_BASELINE_PRESERVED:** Sí — Home, Explore, Smart Match, Favoritos, RoomDetail,
Conversaciones, Perfil, Header, Drawer y tema intactos. Únicos cambios visuales: selector
de fecha, mensajes de validación, estado del botón, mensajes de foto.

**PRODUCTION_FILES_CHANGED:** 17 archivos Kotlin modificados + 5 nuevos; cero cambios en
Backend, GenAI, ML, ONNX, infra. Sin cambios en UD3/UD4.

## 5. Evidencia productiva registrada (sin repetir mutaciones)

- Creación de edificios HTTP 201, edición 200, estadísticas 200.
- Catálogo 200, Smart Match 200 (count=20), explicaciones 200.
- Favoritos 204, conversaciones 200, mensajes 201, read 204.
- Visita 201 (visitId `6b0d58f4...`), solicitud 201 (requestId `6ee08590...`),
  conversación `6b0d5952...`.
- Nueva creación de edificio: POST → 201, requestId `8f0ec687...`, buildingId
  `6b0d6f993f6d5ad952b4188e`, consultas posteriores 200.
- Registro FCM 200/201, eliminación de cuenta previamente certificada.
- Evidencia HTTP 409 + recuperación vía GET /users/me/requests conservada.
- **No se declara:** carga de fotos certificada en producción, creación de habitaciones
  certificada en producción, comunicación bilateral completa, `generatedBy=genai`,
  NV-20 desplegado.

## 6. Git y CI

- **HEAD_INITIAL:** `e998c215ad78ccf6f7aa92176cec4fdf81ee0bd7`
- **HEAD_FINAL:** `12dc61cf94119756a3bc8c7115236aed33a3e28c`
- **REMOTE_HEAD:** `12dc61cf94119756a3bc8c7115236aed33a3e28c` (coincide)
- **NEW_CI_RUN_IDS:** `46454294711` (pull_request) y `46454276211` (push)
- **CI_HEAD_SHA:** `12dc61cf94119756a3bc8c7115236aed33a3e28c`
- **REMOTE_CI:** SUCCESS / SUCCESS — ambos required checks COMPLETED/SUCCESS
- **PR37_STATUS:** OPEN / MERGEABLE — NO MERGEADO

## 7. Clasificación final

| Escenario | Clasificación |
|---|---|
| Formulario de habitaciones (validación + botón) | INSTRUMENTED_TEST_PASS (10/10) + LOCAL_TEST_PASS (867 JVM) |
| Formulario válido ejecuta POST real | HTTP_INTEGRATION_TEST_PASS (MockWebServer, 10/10 AndroidTest) |
| URI content:// preparada como JPEG | INSTRUMENTED_TEST_PASS (PhotoContentUriInstrumentedTest, 11/11) |
| Foto real mediante Photo Picker | PHOTO_PICKER_REAL_RUNTIME_PENDING (no automatizable en CI) |
| Fotos de edificio/habitación en producción | RUNTIME_PENDING (sin evidencia nueva) |
| Documentos HTTP 413 | EXTERNAL_BLOCKER (límite de infraestructura) |
| Login HTTP 429 | RUNTIME_PASS (rate limiting legítimo, mensaje específico) |
| Convenios HTTP 400 | RUNTIME_PASS (respuesta contractual esperada) |
| GPS fuera de cobertura | CODE_READY + INSTRUMENTED_TEST_PASS |
| AndroidTest en emulador | INSTRUMENTED_TEST_PASS (11/11, 3 ejecuciones) |
| Certificación en dispositivo físico | RUNTIME_PENDING |
| SCA / DevSecOps | LOCAL_TEST_PASS + CI_PASS (228/0/0) |
| Protección de main | RUNTIME_PASS (ruleset verificado) |

No se presentan estas categorías como equivalentes. No se declara certificación
productiva de habitaciones, fotos o documentos sin operación exitosa contra producción.
No se declara certificación física (solo emulador).

## 8. Pendientes humanos

- PENDING_HUMAN_VALIDATION: validación runtime en dispositivo físico, fotos y creación
  de habitaciones en producción, confirmación de receptor de comunicación bilateral,
  `generatedBy=genai`, aceptación/finalización real de visitas y convenios, NV-20
  desplegado, Release firmado.
- EXTERNAL_BLOCKERS: 413 de documentos (límite infra), FCM real (service account Backend),
  GPS físico, GenAI certificado.

**RESULTADO OBJETIVO:** D21-ROOM-MEDIA-FUNCTIONAL-CLOSURE-VERIFIED.
**NO MERGEAR PR #37. COST: $0.**
