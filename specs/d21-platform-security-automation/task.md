# D21 — Tasks

Todas las tasks están autorizadas por instrucción humana explícita (FASE C, 2026-11-27).

- [x] D21-T00 — Gobernanza y rama
- [x] D21-T01 — installationId persistente
- [x] D21-T02 — DeviceApi + DTO + Repository + UseCases
- [x] D21-T03 — DeviceSyncCoordinator (single-flight, eventos, logout, switch)
- [x] D21-T04 — Integración DI, onNewToken, purga local
- [x] D21-T05 — Moderación centralizada 422/503
- [x] D21-T06 — Matrices OWASP / permisos / ML / GenAI / sesión
- [x] D21-T07 — Reparación androidTest
- [x] D21-T08 — Scripts PowerShell + CI
- [x] D21-T09 — Gates, trazabilidad, memoria, PR
- [x] D21-T10 — Compatibilidad NV-20 v1.3.0 (tipos, room/none, fallback)
- [x] D21-T11 — Navegación RoomDetail desde notificación y push
- [x] D21-T12 — Presentación de bandeja con tipos nuevos/desconocidos
- [x] D21-T13 — Pruebas y reporte adicional NV20
- [x] D21-T14 — Home: mover botón original "Publicar mi renta" + retirar tarjeta Privacidad (alcance estricto)
- [x] D21-T15 — Favoritos: polish moderado solo en `FavoriteCard`
- [x] D21-T16 — Conversación: solo burbujas, hora, campo y botón enviar
- [x] D21-T17 — Corrección de exceso de alcance desde `735a697`, documentación, gates y CI del PR #37 (sin merge)
- [x] D21-T18 — Parser de coordenadas (normalización/rangos/entrada parcial)
- [x] D21-T19 — Universidades cercanas: API/DTO/repository/usecase + HTTP test
- [x] D21-T20 — Ubicación contextual y UI exclusiva de la sección Ubicación de Nuevo edificio
- [x] D21-T21 — Fotos: DTO de respuesta real, moderación 422/503 y pruebas de transporte
- [x] D21-T22 — Permiso de notificaciones persistente y solicitud contextual única
- [x] D21-T23 — JaCoCo, matrices, trazabilidad, memoria, gates y cierre sin merge
- [x] D21-T24 — Hotfix de estabilidad: handler de coroutines, safeAuthCall y regresiones offline (sin merge)
- [x] D21-T25 — Auditoría contractual dirigida del flujo arrendador y comunicación (matriz + estados + brechas)
- [x] D21-T26 — Catálogo único de etiquetas de preguntas rápidas y detalle en español
- [x] D21-T27 — Navegación a conversación con conversationId real desde solicitud
- [x] D21-T28 — Errores de moderación 422/503 mapeados con mensaje Spanish y conservación del formulario
- [x] D21-T29 — Recarga del dashboard tras activación y al volver (ON_RESUME); availableFrom opcional
- [x] D21-T30 — Pruebas HTTP/ViewModel, gates y evidencia de la adenda (sin merge)
- [x] D21-T31 — Auditoría del botón deshabilitado y unificación de validaciones del formulario de edificio
- [x] D21-T32 — submitAttempted, pendingFields, resumen compacto, scroll al primer campo y logging DEBUG seguro
- [x] D21-T33 — Preselección/selección de universidad sin borrado indebido
- [x] D21-T34 — 409 de solicitudes: REQUEST_IN_PROGRESS + recuperación de conversationId real
- [x] D21-T35 — Pruebas (12 nuevas), gates y evidencia de la adenda (sin merge)
- [x] D21-T36 — Evidencia productiva BUILDING_CREATION_RUNTIME=PASS (UD3, requestId 248c70…)
- [x] D21-T37 — Experiencia guiada de publicación en `BuildingDetailScreen` desde requisitos reales del endpoint `publication`
- [x] D21-T38 — Explicación de rangos contractuales de coordenadas y advertencia de distancia excesiva UTTT (1957.9 km)
- [x] D21-T39 — Contrato real de documentos: validación previa, formatos/tamaño, 413/415, privacidad, fixtures sintéticos
- [x] D21-T40 — Diagnóstico y corrección de `GET /landlord/stats/rooms` 400 + pruebas MockWebServer
- [x] D21-T41 — Gates completos, documentación D21, memoria, commit/push a PR #37, CI remoto (sin merge)
- [x] D21-T42 — Auditoría funcional integral (pantallas/acciones/endpoints/estados) con matriz de defectos
- [x] D21-T43 — Contrato RoomResponse/DocumentResponse y correcciones de dashboard (ocupación, segundo edificio)
- [x] D21-T44 — Activación arrendador tras login, efectos no-op y cancelación de visitas confirmadas
- [x] D21-T45 — Payload FCM híbrido y estado inicial de conversación cerrada
- [x] D21-T46 — Pruebas de regresión, gates, evidencia/emulador, commit/push y CI del PR #37 (sin merge)
- [x] D21-T47 — Auditoría contractual visitas arrendador (5 endpoints reales, sin reject)
- [x] D21-T48 — Implementar calendario arrendador: API/DTO/dominio/repo/usecases/VM/pantalla/ruta/acceso
- [x] D21-T49 — Códigos de error de visitas y efecto del detalle conectado
- [x] D21-T50 — HTTP MockWebServer + VM tests de visitas arrendador y convenios
- [x] D21-T51 — Gates, documentación, memoria, commit/push y CI del PR #37 (sin merge)

## Adenda D21 HARDENING FINAL — calidad, seguridad y cobertura (2026-11-29)

Autorización humana individual sobre el MISMO PR #37 (HEAD inicial `52ce349`), sin merge,
sin rama/PR nuevo, sin Backend/GenAI/ML/ONNX/infra, sin cambios visuales.

- [x] D21-T52 — Auditoría de cobertura JaCoCo por categorías (Domain/Data/UI-Infra) y ranking de clases JVM-testables
- [x] D21-T53 — Suite de validaciones de dominio (AccessPolicy, filtros, DocumentUploadPolicy, LandlordFlowPolicies, MediaValidation, CoordinateParser, VisitValidator)
- [x] D21-T54 — Suite de contratos de datos: ModerationErrorParser, PreferencesContract, PushPayload/Resolver, DataErrorMapper
- [x] D21-T55 — Suite HTTP de sesión: TokenRefresher single-flight, 200/rotación, 401, 403 `account_suspended`, 503, sin secretos
- [x] D21-T56 — Suite HTTP de SmartMatch: taxonomía 422/4xx/5xx y fix de `checkProfileCompleteness` (missing real)
- [x] D21-T57 — Suite de ProfileRepository: fallback 503 etiquetado, aislamiento de caché entre cuentas, error de programación no disfrazado
- [x] D21-T58 — Gates completos (833 tests, lint, assemble, androidTest, JaCoCo, release, diff-check), matriz OWASP, trazabilidad y memoria (sin merge)

## Adenda H-02 — Aislamiento integral entre cuentas (2026-11-29)

Autorización humana individual sobre el MISMO PR #37 (HEAD `974371d`), sin merge, sin
Backend/GenAI/ML/ONNX/infra, sin cambios HTTP ni visuales.

- [x] D21-T59 — RED determinista: A → logout → B → fallo; perfil/preferencias/respuesta tardía/logout fallan 4/7 en baseline
- [x] D21-T60 — Guard de identidad (userId, nunca token) en `ProfileRepositoryImpl`/`PreferenceRepositoryImpl`; `clearProfileState`/`clearPreferenceState` en contratos internos
- [x] D21-T61 — Invalidación central en `AppContainer.observePushSession()` y `LocalUserDataPurgerImpl.purge()`; GUEST_PREFERENCES ya no mezcla cuentas
- [x] D21-T62 — Auditoría dirigida de estados por cuenta (11 clases) y corrección de los defectos demostrados de la misma familia
- [x] D21-T63 — Trivy remoto en lectura, matriz OWASP, reporte H-02, gates (845 tests), commit/push (sin merge)

## Adenda D21 DEVSECOPS NV-02/NV-18 + SCA real (2026-11-29)

Autorización humana individual sobre el MISMO PR #37 (HEAD inicial `fe99567`), sin merge,
sin rama/PR nuevo, sin Docker nuevo, sin Backend/GenAI/ML/ONNX/infra, sin secretos.

- [x] D21-T64 - Análisis real de dependencias y causa raíz del escaneo Trivy vacío
- [x] D21-T65 - Lockfile Gradle real + tareas de resolución y verificación de inventario
- [x] D21-T66 - Gate bloqueante `sca/gate.ps1` con 5 pruebas controladas RED/GREEN
- [x] D21-T67 - Workflow `mobile-ci.yml`: job `sca` con Trivy, SBOM, gate y artefactos
- [x] D21-T68 - Regresión H-02 misma cuenta / nueva generación de sesión (RED→GREEN)
- [x] D21-T69 - Gates completos, documentación SDD, memoria, commit/push y CI remoto (sin merge)

## Cierre administrativo DevSecOps y preparación de certificación (2026-11-30)

Autorización humana individual sobre el MISMO PR #37 (HEAD inicial `9aeb7cb`), sin merge,
sin Backend/GenAI/ML/ONNX/infra, sin Docker, sin costos, sin cambios en Kotlin ni visuales.

- [x] D21-T70 - Verificación GitHub CLI: identidad `IsaiAxel`, permiso admin, repo público, plan free, ruleset existente
- [x] D21-T71 - Actualización mínima del ruleset `Main Protection`: segundo check requerido, sin sobrescribir reglas
- [x] D21-T72 - Corrección de métricas: OWASP 15 PASS/1 WARN/1 N/A (88.24 % total, 93.75 % aplicables), DevSecOps 10/10
- [x] D21-T73 - Runbook de validación humana y matriz de escenarios; documentación, commit/push, CI remoto (sin merge)

## Hotfix de automatización PowerShell (2026-11-30)

- [x] D21-T74 - Corregir `Resolve-Adb`: desescapado Java Properties en una pasada, PATH/env/local.properties/LOCALAPPDATA, rutas inválidas sin DriveNotFound
- [x] D21-T75 - Corregir `Assert-OneDevice`: ANDROID_SERIAL, serial inexistente/offline/unauthorized, RequirePhysical sobre la selección, ANDROID_SERIAL en ámbito Process
- [x] D21-T76 - Pruebas 15/15 con RED→GREEN, verificación en emulador real, evidencia runtime, documentación, commit/push (sin merge)

## Hotfix final AndroidTest API 37 (2026-11-30)

- [x] D21-T77 - dependencyInsight: Espresso declarado/resuelto 3.5.1, causa NoSuchMethodException en API 37
- [x] D21-T78 - `espressoCore=3.7.0` en libs.versions.toml; runner transitivo 1.7.0; lockfile productivo intacto
- [x] D21-T79 - 2 pruebas fallidas → PASS; suite completa 10/10 en 3 ejecuciones; aserciones originales intactas
- [x] D21-T80 - Script: XML fresco, conteo real, fix encoding `Gradle fallÃ³`, evidencia; 15/15 PS tests

## Correcciones derivadas de certificación funcional (2026-11-30)

- [x] D21-T81 - DatePicker de `availableFrom`, formato es-MX, ISO contractual, fecha opcional y PATCH null
- [x] D21-T82 - GPS validado antes de aplicar, mensaje de cobertura, conservación de coordenadas, generaciones GPS y nearby
- [x] D21-T83 - Mensajes diferenciados de foto (tamaño/formato/lectura/permiso) compartidos edificio y habitación
- [x] D21-T84 - `enter_screen` en LaunchedEffect(Unit), `viewmodel_created` en factory; sin duplicación HTTP demostrada
- [x] D21-T85 - 11 tests nuevos, 858 JVM, 10/10 AndroidTest, 15/15 PS, 5/5 SCA, 228 componentes, documentación y CI
