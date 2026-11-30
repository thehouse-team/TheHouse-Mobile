# D21 — Plan

| Fase | Task | Descripción | Verificación |
|---|---|---|---|
| P0 | D21-T00 | Gobernanza: spec/plan/task, rama desde origin/main, verificación PR #36 | `git status`, `gh pr view 36` |
| P1 | D21-T01 | `InstallationIdStore`: UUID D persistente en DataStore, estable, sin datos de hardware | Tests de persistencia y formato |
| P2 | D21-T02 | Capa devices: `DeviceApi`, DTOs, `DeviceRepository`, domain models/errors, UseCases | MockWebServer: PUT 200/201/409/400/404, DELETE 204/404, GET 200 |
| P3 | D21-T03 | `DeviceSyncCoordinator`: single-flight, eventos (login/restore/onNewToken/red), guest, logout y cambio de cuenta | Tests de dedup, guest, switch, fallos de red |
| P4 | D21-T04 | Integración DI en `AppContainer` + `TheHouseFirebaseMessagingService.onNewToken` + purga local | `compileDebugKotlin`, tests de coordinator |
| P5 | D21-T05 | Moderación centralizada: mapper de 422/503 con `field`/`categories`/`Retry-After`, conservación de texto | Tests de contrato y comportamiento |
| P6 | D21-T06 | Auditoría dirigida OWASP/MASVS, permisos, ML/GenAI, eliminación, sesión; documentar matrices | Matrices en `docs/sdd/reports/` |
| P7 | D21-T07 | Reparación androidTest: imports, dependencias, firmas, tags, sincronización | `compileDebugAndroidTestKotlin`, `assembleDebugAndroidTest` |
| P8 | D21-T08 | Scripts PowerShell + CI preventivo | Scripts ejecutables (sintaxis), workflow actualizado |
| P9 | D21-T09 | Gates completos, trazabilidad, memoria, commit/push/PR | 8 gates, PR OPEN/MERGEABLE, sin merge |

## ADENDA H-02 — Aislamiento integral entre cuentas (misma spec, 2026-11-29)

Autorización humana individual sobre el MISMO PR #37; sin merge, sin rama/PR nuevo.

| Fase | Task | Descripción | Verificación |
|---|---|---|---|
| PH1 | D21-T59 | RED: prueba determinista del recorrido A → logout → B → fallo; ningún observable de B contiene A | Test falla en baseline (4 casos) |
| PH2 | D21-T60 | Guard de identidad en `ProfileRepositoryImpl` y `PreferenceRepositoryImpl` (userId, nunca token); `clearProfileState`/`clearPreferenceState` en el contrato interno | Tests GREEN + regresión tardía/logout |
| PH3 | D21-T61 | Invalidación central en `AppContainer.observePushSession()` y en `LocalUserDataPurgerImpl.purge()` | Tests de transición, suspensión y purga |
| PH4 | D21-T62 | Auditoría dirigida de estados por cuenta y corrección de defectos demostrados de la misma familia | Reporte H-02 + matriz |
| PH5 | D21-T63 | Trivy remoto en modo lectura, evidencia CI, matrices, gates, commit/push (sin merge) | 845 tests, lint, assemble, androidTest, release, CI SUCCESS |

## Reglas de ejecución

- Un solo ciclo de implementación; máximo 2 correcciones si hay inconsistencia (AGENTS §2).
- No tocar Backend/GenAI/ML/ONNX/infra.
- No reducir thresholds de CI.
- Si no hay dispositivo autorizado (`adb` no disponible), marcar RUNTIME_PENDING sin simular execución.

## ADENDA NV-20 v1.3.0 (misma spec)

| Fase | Task | Descripción | Verificación |
|---|---|---|---|
| P10 | D21-T10 | Enums tolerantes: ROOM/NONE en `NotificationTargetKind`, `NotificationDestination.Room`, resolver centralizado con validación de id | Tests de 6 tipos + desconocidos |
| P11 | D21-T11 | MainActivity: ruta `RoomDetailRoute` desde notificación (in-app y push), sin `{roomId}` literal, sin propertyId | Tests de navegación y regresión |
| P12 | D21-T12 | Presentación: iconos coherentes, texto del Backend, fallback genérico sin exponer enums | Tests de bandeja mixta |
| P13 | D21-T13 | Pruebas HTTP locales (MockWebServer) para room 200/404 y regresiones; evidence y reporte adicional | Gates + reporte §8 |

## ADENDA VISUAL (misma rama / PR #37) — ALCANCE ESTRICTO CORREGIDO

| Fase | Task | Descripción | Verificación |
|---|---|---|---|
| P14 | D21-T14 | Home: SOLO mover el botón original "Publicar mi renta" antes del listado; SOLO retirar la tarjeta de Privacidad del final | Diff contra `735a697`: 2 bloques, sin otros cambios |
| P15 | D21-T15 | Favoritos: polish moderado exclusivamente en `FavoriteCard` (título, precio, ubicación, distribución, acción quitar) | Diff contra `735a697`: solo `FavoriteCard` |
| P16 | D21-T16 | Conversación: SOLO burbujas, hora, campo de entrada y botón enviar | Diff contra `735a697`: 4 bloques; header/estructura intactos |
| P17 | D21-T17 | Restaurar cambios no autorizados desde `735a697`, documentar, gates locales + CI remoto del PR #37 | `git diff 735a697`, 645 tests, `gh pr checks 37` |

Reglas: sin rama nueva, sin PR nuevo, sin merge, sin force push ni reescritura de historial;
sin Backend/GenAI/ML/ONNX/infra; sin mover "Nuevo edificio"; sin componentes compartidos ni tema
global; sin mejoras por iniciativa propia; esperar aprobación humana de la validación visual.

## ADENDA FINAL (misma rama / PR #37)

| Fase | Task | Descripción | Verificación |
|---|---|---|---|
| P18 | D21-T18 | Parser de coordenadas + pruebas (coma, U+2212, U+2013, invisibles, límites, parcial) | 11 tests |
| P19 | D21-T19 | Búsqueda `universities/search` real + DTO + repositorio + usecase + HTTP test | 3 tests MockWebServer |
| P20 | D21-T20 | Ubicación contextual (`LocationManager`) + VM UDF + UI solo en sección Ubicación | 8 tests VM + permisos |
| P21 | D21-T21 | Fotos: decidir UI existente, corregir DTO de respuesta, moderación 422/503 en formularios | 8 tests MockWebServer |
| P22 | D21-T22 | POST_NOTIFICATIONS persistente + solicitud contextual única | 7 tests de política + 1 store |
| P23 | D21-T23 | JaCoCo, matrices, trazabilidad, evidencia, gates y push al PR #37 | 702 tests, `git diff --check`, CI SUCCESS |

## ADENDA DEVSECOPS SCA (misma rama / PR #37)

| Fase | Task | Descripción | Verificación |
|---|---|---|---|
| P24 | D21-T64 | Causa raíz del SCA: `trivy fs .` solo detectó `pom`, Report Summary vacía; `libs.versions.toml` no es artefacto soportado | Docs oficiales Trivy Java coverage + log run 46353919541 |
| P25 | D21-T65 | Dependency locking real: `releaseRuntimeClasspath`/`debugRuntimeClasspath`, `app/gradle.lockfile`, tareas `resolveScaDependencies` y `verifyDependencyInventory` | 228 componentes; verificación Gradle exit 0 |
| P26 | D21-T66 | Gate bloqueante `sca/gate.ps1` + fixtures sintéticos y pruebas controladas (limpio/high/vacío/inexistente/fallo escáner) | 5/5 PASS, sin dependencias vulnerables reales |
| P27 | D21-T67 | CI real: job `sca`, lockfile → Trivy JSON + SBOM CycloneDX, gate sin `continue-on-error`, artefacto `sca-evidence` | CI remoto del HEAD final (pendiente) |
| P28 | D21-T68 | Regresión H-02 misma cuenta/nueva generación de sesión (epoch atómico, no token) | RED→GREEN; 847/0/0 |
| P29 | D21-T69 | Gates completos, matrices DevSecOps/OWASP/trazabilidad, evidencia, memoria, commit/push sin merge | `git diff --check`, reporte D21_DEVSECOPS_SCA_SECURITY_GATE.md |

## CIERRE ADMINISTRATIVO Y RUNBOOK (misma rama / PR #37)

| Fase | Task | Descripción | Verificación |
|---|---|---|---|
| P30 | D21-T70 | Verificar identidad, permiso admin, visibilidad, plan y rulesets existentes | GitHub API en lectura |
| P31 | D21-T71 | Agregar `SCA inventory and blocking gate` al ruleset activo conservando el resto | Re-lectura API: enforcement active, 2 checks, strict, deletion, non_fast_forward |
| P32 | D21-T72 | Corregir métricas OWASP (15/17 y 15/16) y DevSecOps 10/10 con protección efectiva | Matrices actualizadas |
| P33 | D21-T73 | Runbook operativo y matriz de escenarios pendientes; commit/push y CI (sin merge) | Docs + CI remoto del HEAD final |

## HOTFIX AUTOMATIZACIÓN (misma rama / PR #37)

| Fase | Task | Descripción | Verificación |
|---|---|---|---|
| P34 | D21-T74 | Java Properties unescape y cadena de resolución de ADB segura | 6 pruebas + `check-device.ps1` real |
| P35 | D21-T75 | Selección por ANDROID_SERIAL, estados y RequirePhysical | 9 pruebas + RED→GREEN |
| P36 | D21-T76 | Regresión en consumidores, evidencia runtime y documentación | 15/15, 847 unit tests, CI remoto |

## HOTFIX ANDROIDTEST API 37 (misma rama / PR #37)

| Fase | Task | Descripción | Verificación |
|---|---|---|---|
| P37 | D21-T77 | Diagnosticar versión declarada/resuelta de Espresso y fix oficial 3.7.0 | dependencyInsight + release notes |
| P38 | D21-T78 | Actualizar espressoCore a 3.7.0 sin tocar dependencias productivas | Resuelto 3.7.0; lockfile runtime sin cambios (228) |
| P39 | D21-T79 | RED→GREEN de las 2 pruebas y suite completa 10/10 en dos ejecuciones | XML 10 tests / 0 failures / 0 skipped |
| P40 | D21-T80 | Endurecer script: XML fresco, conteo real, encoding ASCII, evidencia | 15/15 PowerShell, 3 ejecuciones 10/10 |

## CORRECCIONES DE CERTIFICACIÓN FUNCIONAL (misma rama / PR #37)

| Fase | Task | Descripción | Verificación |
|---|---|---|---|
| P41 | D21-T81 | Selector de fecha RoomForm + validación real y PATCH null | 4 tests RoomAvailabilityDate |
| P42 | D21-T82 | GPS fuera de rango y generación de lectura; respuestas obsoletas de universidad | 3 tests D21RuntimeFeedbackForm |
| P43 | D21-T83 | Mensajes concretos de fotografías reutilizados por edificio/habitación | 4 tests PhotoPreparationMessages |
| P44 | D21-T84 | Logging Smart Match: entrada una vez, creación en factory | Sin duplicación HTTP por recomposición |
| P45 | D21-T85 | Gates, evidencia productiva conservada, memoria y CI (sin merge) | 858 JVM, 10/10 AndroidTest, CI SUCCESS |
