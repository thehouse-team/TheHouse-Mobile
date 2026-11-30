# D21 — Correcciones derivadas de certificación funcional (2026-11-30)

**Autorización:** humana individual, MISMO PR #37, rama `feature/platform-security-automation`.
**HEAD inicial:** `291ab9bb506080ab67440ea81ee452859fe46d7e`.
**Alcance:** defectos confirmados por evidencia de certificación funcional. Sin
auditoría general, sin cambios de estética global, sin Backend/GenAI/ML/ONNX/infra,
sin Rulesets, sin Docker, sin costos (COST-001 $0), sin mutaciones productivas.
NO MERGEAR.

---

## 1. Disponibilidad de habitaciones

**ROOM_DATE_PICKER:** Implementado. `RoomFormScreen` sustituye el campo de texto
libre `YYYY-MM-DD` por un `FilledTonalButton` que abre `DatePickerDialog`
(Material 3), reutilizando el patrón ya usado en `ScheduleVisitScreen` y los
helpers UTC (`RoomAvailabilityDate.fromPickerMillis` / `toPickerMillis`) para
evitar desplazamiento de día en CDMX. Incluye botón **Limpiar** (campo opcional
según Backend) y muestra la fecha en español mexicano
(`DateTimeFormatter` es-MX: «5 de enero de 2027»).

**ROOM_DATE_SERIALIZATION:** El valor interno y enviado sigue siendo el formato
contractual exacto `yyyy-MM-dd`. Nuevo helper puro
`domain/landlord/RoomAvailabilityDate.kt` valida con `LocalDate.parse(ISO_LOCAL_DATE)`,
equivalente a `DateOnly.TryParseExact("yyyy-MM-dd")` del Backend
(`ListingRules.Date` verificado en solo lectura en `C:\THEHOUSE\TheHouse-backend`).
La validación anterior por regex aceptaba fechas imposibles (`2026-13-99`);
ahora se rechazan. No se impusieron rangos de fecha inventados.

**ROOM_FORM_VALIDATION:** `availableFromError` usa el helper; PATCH y POST envían
`availableFrom = RoomAvailabilityDate.toContract(...)`, por lo que un campo vacío
viaja como **`null`** y no como `""` (defecto corregido en edición). Sin cambios
en los rangos reales (pisos 1..30, cuartos por piso 1..30, precio 500..50000,
tamaño 4..200, número 1..9999).

**GENERATE_ROOMS_BEHAVIOR:** El botón sigue `enabled = !isLoading && isValid`.
Los errores de cada campo ya se mostraban; se añadió el texto
«Revisa los campos marcados para continuar.» cuando el formulario es inválido,
para que un botón deshabilitado nunca aparezca sin explicación. No se modificó
el contrato `floors`/`roomsPerFloor`/`numbering` ni la prevención de duplicados
del Backend. Sin evidencia de defecto adicional en Generar cuartos.

## 2. Ubicación GPS fuera de cobertura

**GPS_OUT_OF_RANGE_HANDLING:** `BuildingFormViewModel.readLocation()` ahora valida
la coordenada recibida con `CoordinateParser.latitudeOrNull` / `longitudeOrNull`
(14..33, -118.5..-86) **antes** de escribirla. Si el proveedor devuelve una
ubicación fuera de México (evidencia real del emulador: 37.421998333333,
-122.084), se conservan las coordenadas válidas previas, se muestra un mensaje
específico de cobertura y **no se dispara** `universities/search`. Se agregó
`locationGeneration` para descartar lecturas GPS tardías de solicitudes
anteriores. Permisos contextuales, timeout y cancelación intactos; sin rastreo
permanente ni simulación de GPS. Instrucciones para ubicación de prueba de México
desde Extended Controls se documentan en el runbook.

**UNIVERSITY_DISTANCE_ROOT_CAUSE:** No se demostró error de cálculo. UD3 (1957.9 km)
y UD4 (1459.9 km) son distancias devueltas por el Backend; Mobile no calcula
Haversine. El riesgo real era de **concurrencia**: respuestas de búsquedas
anteriores podían actualizar `universityId` si las coordenadas volvían a las
mismas (A→B→A), y un error tardío podía mostrar un mensaje obsoleto.

**UNIVERSITY_SELECTION_FIX:** Se agregó `nearbyGeneration` (incrementado al
iniciar cada búsqueda y al cambiar manualmente la universidad). Las ramas
`onSuccess`/`onFailure` descartan respuestas cuya generación o coordenadas ya no
son vigentes. La selección manual consciente se conserva aunque la lista nueva no
contenga ese ID; se mantiene la regla de no borrar selección válida con resultados
vacíos. Sin distancia máxima nueva ni distancias ficticias. UD3/UD4 no se tocaron.

## 3. Fotografías

**PHOTO_UPLOAD_ROOT_CAUSE:** Los callbacks de Photo Picker convertían todo
`PreparedMedia` no-Success en `null` y mostraban un único mensaje genérico,
descartando `validationError` y `reason`. El mecanismo de saneado
(`MediaInspector.sanitizeImageForUpload`: validación MIME/tamaño, downsampling a
2048 px, EXIF, JPEG q85, 5 MiB, limpieza de temporales) **ya existía y es compartido**
por edificio y habitación.

**PHOTO_VALIDATION:** Nuevo `domain/multimedia/PhotoPreparationMessages.kt` y
`MediaInspector.prepareForUpload()` traducen la causa concreta: demasiado grande,
formato incompatible, archivo ilegible/vacío, permiso de lectura perdido, fallo
de procesamiento. No se aplica a documentos oficiales (mantienen su validación
de firma de bytes). Multipart `file`, límite 5 MiB y máximo 4 fotos por habitación
intactos. Los temporales se eliminan en éxito, error y cancelación (flujo previo
preservado).

**PHOTO_OPTIMIZATION:** Ya disponible localmente (redimensionamiento y
recompresión) y ahora el mensaje invita a optimizar cuando el archivo excede el
límite. No se convierten archivos inválidos en imágenes ficticias ni se modifica
el original.

## 4. Smart Match y notificaciones

**SMARTMATCH_VIEWMODEL_LIFECYCLE:** `viewModel(factory)` con DI manual cachea la
instancia; no se crea en cada recomposición. `vm.load()` está en
`LaunchedEffect(Unit)`, por lo que una recomposición ordinaria **no** generaba
nueva consulta HTTP. El defecto demostrado era de logging: `SmartMatchScreenExitLogger.logEnter()`
emitía `enter_screen` **y** `viewmodel_created` desde el cuerpo del Composable,
en cada recomposición. Corregido: `logEnter()` solo emite `enter_screen` dentro
de `LaunchedEffect(Unit)`, y `viewmodel_created()` se emite en `U2ViewModelFactory`
en el punto real de creación.

**SMARTMATCH_DUPLICATE_REQUESTS:** No se demostró duplicación de
`GET /smart-match/recommendations` por recomposición; las nueve consultas
observadas se explican por navegación, retry y recuperación de red
(`observeConnectivity`), todos caminos legítimos. No se desactivaron. Se preservan
invalidación por preferencias/universidad/cuenta y el aislamiento por generación
de sesión (H-02 + epoch). ML y GenAI intactos.

**NOTIFICATION_DUPLICATE_REQUESTS:** No se demostraron observadores duplicados:
Home y Notificaciones usan guards de Job activo, ETag/304 y señales FCM; pares de
`GET unread-count` en intervalos cortos corresponden a ON_START + ON_RESUME +
push. No se deshabilitaron actualizaciones legítimas. El fire-and-forget de
`onConversationRead` no consume el resultado; se documenta como ruido de red,
sin cambio por no ser duplicación confirmada.

## 5. Evidencia productiva conservada (no repetida)

Registrada como evidencia aportada por el usuario (NO ejecutada de nuevo por el agente,
NO se declara comunicación bilateral completa ni aceptación/finalización):

- `GET /landlord/visits` → 200; `GET /landlord/requests` → 200; `GET /landlord/agreements` → 200.
- `GET /smart-match/recommendations` → 200, count=20; `GET /smart-match/explanations` → 200.
- `DELETE /users/me/favorites/{id}` → 204.
- `POST /conversations/{id}/messages` → 201; `POST /conversations/{id}/read` → 204.
- `POST /visits` → 201. VisitId `6b0d58f43f6d5ad952b41882`; requestId `3b05c907a65f4222980a2ff74a76730e`.
- `POST /rooms/6b09b261aa1c1664f8f18e31/requests` → 201; requestId `6ee085902ec042aabf57711b5bc85dff`; solicitud `6b0d5952b58b4b26dc2ba7ad`; conversación `6b0d5952123c25e6ec640794`.
- `GET` de solicitud y conversación → 200.
- Evidencia previa HTTP 409 seguida de recuperación mediante `GET /users/me/requests` conservada.
- Evidencia previa conservada: creación/edición de edificio (UD3), estadísticas, refresh, sesión y eliminación de cuenta. No se repitió eliminación productiva. UD3/UD4 sin modificar.

**No se declara:** carga de fotografías certificada en producción, creación de
habitaciones certificada en producción, aceptación/confirmación/finalización de
visitas o convenios, `generatedBy=genai`.

## 6. Pruebas y quality gates

Nuevas pruebas JVM significativas (11):

| Suite | Pruebas | Tema |
|---|---|---|
| `RoomAvailabilityDateTest` | 4 | opcional, serialización exacta, fechas imposibles, formato es-MX |
| `PhotoPreparationMessagesTest` | 4 | tamaño, formato, lectura, razones internas, prioridad validationError |
| `D21RuntimeFeedbackFormTest` | 3 | GPS fuera de cobertura conserva coordenadas, GPS válido, respuesta obsoleta de universidad |

| Gate | Resultado |
|---|---|
| `compileDebugKotlin` | SUCCESS |
| `testDebugUnitTest` | **858 / 0 / 0** (847 + 11; baseline preservado) |
| `lintDebug` | SUCCESS |
| `assembleDebug` | SUCCESS |
| `compileDebugAndroidTestKotlin` + `assembleDebugAndroidTest` | SUCCESS |
| `connectedDebugAndroidTest` | **10 / 10 PASS**, 0 failures, 0 skipped, `xmlFresh=true` (`emulator-5554`) |
| `jacocoDebugTestReport` | SUCCESS |
| `:app:verifyDependencyInventory` | 228 componentes |
| `automation-regression-tests.ps1` | 15/15 PASS |
| `sca/tests/gate-tests.ps1` | 5/5 PASS |
| `git diff --check` | exit 0 |

**VISUAL_BASELINE_PRESERVED:** Sí — Home, Explore, Smart Match, Favoritos,
RoomDetail, Conversaciones, Perfil, Header, Drawer y tema intactos. Únicos
cambios visuales: selector de fecha, mensajes de validación y texto de estado
del botón, directamente relacionados con el alcance autorizado.

**RESULTADO OBJETIVO:** D21-RUNTIME-FEEDBACK-FIXES-VERIFIED.
**NO MERGEAR PR #37.**
