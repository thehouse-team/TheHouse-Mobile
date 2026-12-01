# TEST_INVENTORY — TheHouse Mobile

**Fecha:** 2026-12-01 · **HEAD evaluado:** ver `EVALUATION_EVIDENCE.md` (SHA final) · **Task:** MOBILE-ACADEMIC-FINAL-CLOSURE

## Fuente de verdad (Bloque F)

Conteos extraídos de **XML fresco** generado en esta ejecución:

- JVM: `app/build/test-results/testDebugUnitTest/TEST-*.xml` tras `.\gradlew.bat testDebugUnitTest`.
- AndroidTest: `app/build/outputs/androidTest-results/connected/debug/TEST-*.xml` tras `connectedDebugAndroidTest` (emulador `emulator-5554`, XML fresco exigido por `run-instrumented-tests.ps1`, `xmlFresh=true`).
- JaCoCo: `app/build/reports/jacoco/jacocoDebugTestReport/jacocoDebugTestReport.csv` tras `.\gradlew.bat jacocoDebugTestReport`.

## Conteos verificados

| Categoría | Declaradas | Ejecutadas | Passed | Failed | Skipped | Método |
|---|---|---|---|---|---|---|
| **JVM total único** | 876 | 876 | 876 | 0 | 0 | XML `testsuite` sum; 129 clases; `TEST-*.xml`. **JVM_UNIQUE_TESTS_TOTAL=876** (NO se identifica automáticamente como 876 unitarias puras) |
| **Estrictamente unitarias (clase no integración)** | 575 | 575 | 575 | 0 | 0 | clase sin `MockWebServer` y nombre sin `Integration\|Http`; subconjunto de 876; **sin split por método no se garantiza pureza 100% dentro de clase**. **UNIT_TESTS_EXACT=575 (por clase)** |
| AndroidTest (instrumentadas) | 15 | 15 | 15 | 0 | 0 | XML fresco; 11 existentes (NV-04, D21, `ExampleInstrumentedTest`, multimedia) + 4 nuevas `D23AcademicBlockQInstrumentedTest`. **ANDROIDTEST_TOTAL=15** |
| Automatización PowerShell (scripts) | 15 | 15 | 15 | 0 | 0 | `automation-regression-tests.ps1` (`RESULT total=15 passed=15 failed=0`). `red-baseline-tests.ps1` requiere `-OldCommonScript` (prueba de regresión contra versión antigua; no se cuenta). **POWERSHELL_TESTS=15** |
| Gates SCA (Trivy + policy) | 5 | 5 | 5 | 0 | 0 | `sca/tests/gate-tests.ps1` (`SCA_GATE_TEST_RESULT PASS cases=5`). **SCA_GATE_TESTS=5** |

## Clasificación temática (solapada — NO sumar)

Una misma prueba puede contar en varias categorías. No se suman aparte del total único de 876.

| Categoría | Pruebas (JVM) | Evidencia | Solapa |
|---|---|---|---|
| Unitarias puras (sin MockWebServer/Android) | subconjunto de 876 | clases `*Test` sin `Integration`/`Http`/`MockWebServer` | sí |
| Integración JVM (MockWebServer/repositorio real) | **301**; 39 clases `MockWebServer` ∪ 21 `*Integration*` (nombre) ∪ `*Http*`; por clase. Antes: 202 solo-`*Integration*`-nombre. | `app/src/test/**/data/**` | sí, subconjunto de 876; `UNIT(575)+INTEGRATION(301)=876`. **INTEGRATION_TESTS=301.** |
| Seguridad | **70**; paquete `com.thehouse.app.security.*` ∪ nombre `*Security*`; (ampliado con `D21Hardening/H02` = 103 si se incluye nombre) | `app/src/test/java/com/thehouse/app/security/**` | sí; `SECURITY_TESTS=70`. **Solapes:** seg∩integ=23, seg∩contrato=11, integ∩contrato=0. |
| Contrato HTTP / serialización | **18** nombre `*Contract*`/`*Deserialization*`; +`*Http*Integration*`/`MockWebServer` en INTEGRATION. | `MockWebServer` + DTOs espejo | sí; `CONTRACT_TESTS=18`. **Solapes:** contrato∩integ=0, contrato∩seg=11. |
| UI Compose JVM | p.ej. `RoomFormValidationTest`, `ExploreFilterDraftTest`, `SmartMatchImmediateEmissionTest`, `D191*Visual*` | Robolectric/JVM donde aplica | sí |
| Regresión | `D19CrashRegressionTest`, `D20*Hotfix*`, `D21*Regression*`, `D21H02*`, `D23*`, `MutationSyncBusTest`, `red-baseline-tests.ps1`, fixtures SCA | nombres `*Regression*`/`*Hotfix*`/`*D23*` | sí |
| AndroidTest UI (Compose) | 11 existentes + 4 `D23AcademicBlockQ*` | `app/src/androidTest/**` | separado de 876 |
| Rendimiento | `PerfTest`, `PerfCatalogSpansTest` (+ baseline histórica; sin suite de rendimiento física en esta corrida) | `app/src/test/.../perf` | sí |
| Eliminación de cuenta | `DeleteAccountUseCaseTest`, `LocalUserDataPurgerTest`, `D19AccountUxCoreTest`, `D21LogoutUseCase` tests, regresiones push/logout | ver `ACCOUNT_DELETION` | sí |

## Cobertura JaCoCo (real, no modificada)

Medido en esta ejecución sobre las 876 pruebas:

- **Líneas:** **35.89%** (covered=8574, missed=15316).
- **Ramas:** **34.10%** (covered=3385, missed=6543).

Referencia histórica previa: líneas 36% / ramas 34%. No se manipulan denominadores ni exclusiones. No se impone un % arbitrario. La cobertura **no** equivale a ausencia de vulnerabilidades lógicas. Las brechas prioritarias están en `docs/academic/SCREEN_TEST_MATRIX.md` y `docs/academic/DEVSECOPS_OWASP_MATRIX.md`.

## Conteos no aplicables / no medidos en esta corrida

- **PRUEBAS DECLARADAS vs EJECUTADAS:** iguales (no hay `@Ignore`, no hay `skipped`; `assumeTrue` no aparece en androidTest ejecutado).
- **Suite externa OWASP / penetración / DAST:** no ejecutada (no se afirma).
- **Pruebas en dispositivo físico:** NO ejecutadas en esta corrida (no hay teléfono conectado); automatización preparada y verificada en `emulator-5554`. Ver `PHYSICAL_AUTOMATION_RUNBOOK.md`.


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

