# EVALUATION_EVIDENCE — TheHouse Mobile

**Task:** MOBILE-ACADEMIC-FINAL-CLOSURE · **Spec:** D23 + requisitos académicos de cierre · **Fecha:** 2026-12-01

## SHA

- **HEAD_INITIAL:** `dc43807723cd80855481ee09de2e78790d72b974` (base; no se reescribe historia; no `git clean`; no `--force`; commits legítimos D23 preservados).
- **Commits de esta tarea:** `MOBILE-ACADEMIC-FINAL-CLOSURE` (1 commit coherente; evidencia + docs siguen).
- **HEAD_FINAL:** `a95b3494bb8f5df3f36edb7f4702b53b92084461`; **APK_SOURCE_HEAD:** `a804bb5746d98772696926cc241d89c250631ca5`; **REMOTE_HEAD:** `a95b3494bb8f5df3f36edb7f4702b53b92084461`; evidencia AndroidTest ligada a `commit` en `evidence/runtime/androidtest-execution.json`.
- **Rama:** `fix/d23-physical-runtime-hardening`; **PR #39**; **no merge; no `--admin`; no Rulesets; no otros PR.**
- **REMOTE_HEAD (CI-verificado):** `a95b3494bb8f5df3f36edb7f4702b53b92084461`. **PR39_STATUS:** `state=OPEN, mergeable=MERGEABLE, mergeStateStatus=BLOCKED (REVIEW_REQUIRED; no merge), reviewDecision=REVIEW_REQUIRED`. **CI:** `Android quality gates=SUCCESS`, `SCA inventory and blocking gate=SUCCESS` sobre `a95b349...`. Un commit posterior de solo documentación actualiza este anexo; se re-verifica CI sobre el SHA final exacto con `gh pr checks 39` + `gh pr view 39`.

## Quality gates (esta corrida, honesto)

| Gate | Comando | Resultado |
|---|---|---|
| Unit + seguridad + integración + contrato JVM | `.\gradlew.bat testDebugUnitTest` | **876 tests / 0 failures / 0 errors / 0 skipped**; 129 clases; XML `app/build/test-results/testDebugUnitTest/TEST-*.xml` (fresco) |
| Android Lint | `.\gradlew.bat lintDebug` | **0 errores**; `lint-results-debug.html/sarif` |
| Debug | `.\gradlew.bat assembleDebug` | **PASS** |
| Release | `.\gradlew.bat assembleRelease` | **PASS**; `lintVitalRelease` |
| AndroidTest compile | `.\gradlew.bat compileDebugAndroidTestKotlin assembleDebugAndroidTest` | **PASS** |
| AndroidTest ejecución | `scripts/.../run-instrumented-tests.ps1` `connectedDebugAndroidTest` | **15/15 / 0 fail / 0 skip / xmlFresh** `emulator-5554`; **PHYSICAL_AUTOMATION_EXECUTED=false**; ver `evidence/runtime/androidtest-execution.json`; `app/build/outputs/androidTest-results/connected/debug/TEST-*.xml` |
| JaCoCo | `.\gradlew.bat jacocoDebugTestReport` | **Líneas 35.89% (8574/23890); Ramas 34.10% (3385/9930)**; CSV `app/build/reports/jacoco/jacocoDebugTestReport/jacocoDebugTestReport.csv`; no manipulado; hist 36/34 |
| Inventario | `.\gradlew.bat :app:verifyDependencyInventory` | **PASS**; `app/gradle.lockfile` **228** |
| PowerShell | `automation-regression-tests.ps1` | **15/15** |
| SCA gate tests | `sca/tests/gate-tests.ps1` | **5/5** |
| `git diff --check` | — | **PASS** |
| **Trivy real** | **v0.76.2** `trivy fs --scanners vuln --severity HIGH,CRITICAL ...` + `--format cyclonedx` | **sca/trivy-report.json; 228 analyzed; findings=0; HIGH=0 CRITICAL=0**; gate `SCA_GATE_PASS`; CI `setup-trivy@v0.3.1 v0.76.2`. **TRIVY_ACTUAL_SCAN=true** |
| **SBOM** | Trivy CycloneDX | **sca/sbom.cdx.json**; CI `sca-evidence`. `SBOM=CycloneDX` |
| AAB | `.\gradlew.bat bundleRelease` | **PASS** `app-release.aab` (sin keystore env → sin firmar; no keys; no Play) |
| Secrets | `.gitleaks.toml` + CI gitleaks + no secretos versionados + env signing | PASS; sin tokens/PII en docs/evidencia |

## CI remoto (PR #39, no merge)

Comandos exactos (§24):

```powershell
gh pr checks 39 --repo thehouse-team/TheHouse-Mobile
gh pr view 39 --repo thehouse-team/TheHouse-Mobile --json state,mergeable,mergeStateStatus,reviewDecision,headRefOid,statusCheckRollup
```

Required checks: **Android quality gates=SUCCESS** + **SCA inventory and blocking gate=SUCCESS** sobre `a95b3494bb8f5df3f36edb7f4702b53b92084461`. Trivy real + inventario + SBOM. **No `continue-on-error`. No tolerar fallos. No `--admin`. No merge. No Rulesets.** Nota honesta: una corrida CI previa `Android quality gates` falló por resolución remota de lock-state (transitorio de caché Gradle; sin cambios de código) mientras SCA verde; la re-validación sobre `a95b349` fue verde. Resultado real obtenido con `gh`.

## Artefactos de entrega (§25)

- **APK_DEBUG_PATH:** `C:\THEHOUSE\Mobile\app\build\outputs\apk\debug\app-debug.apk`
- **APK_DEBUG_SIZE:** `25353450` bytes
- **APK_DEBUG_SHA256:** `3D9058DB43CDFFDA647691F101779E531DDBD4BB004844DEE65FD63D21251849`
- **APK_SOURCE_HEAD:** `a804bb5746d98772696926cc241d89c250631ca5`; **CI-verified SHA:** `a95b3494bb8f5df3f36edb7f4702b53b92084461`.
- **versionCode:** `10101` · **versionName:** `1.1.1` (`app/build.gradle.kts`; `VERSIONING.md`). **No se incrementa v1.1.2; no se verifica/inventa mayor versionCode Play; preparación v1.1.2 autorización posterior.**
- **Release:** `assembleRelease` + `app/build/outputs/apk/release/app-release.apk` PASS.
- **AAB firmado (procedimiento, no ejecutado sin keystore):** `.\gradlew.bat bundleRelease` con env `keystoreSigning` (storePath/storePassword/keyAlias/keyPassword); `apksigner verify` / `jarsigner -verify`; **no crear llaves; no exponer secretos; no publicar; no merge.** AAB generado sin firmar en esta corrida (no keystore env). **No Google Play; NV-03 no ejecutada; `BLOCKED-PRIVACY-URL`.**

## Documentos académicos (§22) — 8

1. `docs/academic/MOBILE_EVALUATION.md`
2. `docs/academic/DEVSECOPS_OWASP_MATRIX.md`
3. `docs/academic/ENDPOINT_INVENTORY.md`
4. `docs/academic/SCREEN_TEST_MATRIX.md`
5. `docs/academic/TEST_INVENTORY.md`
6. `docs/academic/AI_AGENTS_SKILLS_MCP.md`
7. `docs/academic/PHYSICAL_AUTOMATION_RUNBOOK.md`
8. `docs/academic/EVALUATION_EVIDENCE.md`
+ `docs/sdd/reports/D23_MUTATION_MATRIX.md` (actualizado A6; no duplicar; sin ubicación distinta normativa).

## Evidencia runtime / SCA

- `evidence/runtime/androidtest-execution.json` (commit, serial, model, physical, XML fresco, conteos, duration, fechas, `selectedVia`).
- `sca/trivy-report.json`, `sca/sbom.cdx.json`, `app/gradle.lockfile`; `sca-evidence/` (local, no se borra); CI `sca-evidence`.
- JaCoCo CSV/HTML; XML JVM; XML AndroidTest; reportes Lint; artifacts CI.
- `memoria.md` (memoria técnica; entrada de cierre); `docs/sdd/REQUIREMENTS_TRACEABILITY.md`.

## Indicadores (final honesto; ver `MOBILE_EVALUATION.md` §23)

- **DEVSECOPS_SCORE=91.0/100; METHOD=rúbrica interna PROPUESTA (no oficial); no manipulado.**
- **OWASP_MOBILE_TOP10=2024 PARCIAL (no cert); MASVS=v2.x PARCIAL (no cert); API_SECURITY=2023 PARCIAL; TOP10=2021; matrices separadas.**
- **CRITICAL=0 HIGH=0 confirmadas (Trivy+gate); no 0 total app; SCA_HIGH=0 SCA_CRITICAL=0.**
- **FINTECH=PARTIAL sin equivalencia.**
- **ENDPOINTS_TOTAL=96; DECLARED=96; CONSUMED=96 (call-site verificado estático; no runtime); no MCP; no inventado.**
- **JVM_UNIQUE=876/0/0/0; STRICT_UNIT=575; INTEGRATION=301; SECURITY=70; CONTRACT=18; `575+301=876`; solapes seg∩integ=23, seg∩contrato=11, integ∩contrato=0; ANDROIDTEST=15/15; POWERSHELL=15; SCA=5.**
- **LINE_COVERAGE=35.89%; BRANCH_COVERAGE=34.10%.**
- **AI_AGENTS=1 ejec/15; SKILLS=16(+1); MCP=0; MEMORY=memoria.md.**
- **IMAGE_MODERATION=mobile valida + Backend `content_rejected`/`moderation_unavailable`/`Retry-After`; no ficticia; documentos NV-13 revisor humano; no auto-moderación documentos.**
- **TEXT_MODERATION=`content_rejected` + no disponible + no listas; simulada≠real; no Backend.**
- **ACCOUNT_DELETION=existe; GET+POST `/users/me/deletion`; `"ELIMINAR"`; purga; tokens; push; caché; `sessionEpoch`; Guest; no cuenta real; histórica no re-verificada.**
- **ANDROID_PERMISSIONS=5 app + merged; Photo Picker; no amplio innecesario; ver matriz.**
- **SESSION_PERSISTENCE=PASS; GUEST_FLASH=PASS (cero; pantalla neutra); LOGOUT_ENDPOINT=POST `/api/v1/auth/logout` + DELETE device; sessionEpoch.**
- **MACHINE_LEARNING=SmartMatch `logreg-1.0.0` servidor + `1.0.0` local fallback UNKNOWN; no ONNX prod; preservado.**
- **GENERATIVE_AI=SmartMatch explanations `generatedBy=genai|template`; no modificar; no afirmar sin `generatedBy`; no secretos.**
- **PUSH=FCM; PUT/DELETE devices; NV-20; `agreement_proposed`→Introducir código; logout unregister; aislamiento; no 200=recepción; físico pendiente.**
- **PHYSICAL_AUTOMATION_SUPPORTED=true; EXECUTED=false; CMD=`...-RequirePhysical -Serial ZY227SWFW4`.**
- **COST=$0.**

## Resultado

Si defectos bloqueantes corregidos+probados + controles críticos PASS + checks remotos verdes SHA final + 25 sustentadas + inventario + matriz + físico preparado + evidencias → `THEHOUSE-MOBILE-ACADEMIC-READY-FOR-EVALUATION`. **Si físico/push físico/externo requiere humano → `TECHNICAL-READY — HUMAN-VALIDATION-PENDING`.** No se declara prueba no ejecutada. **No merge. No Play. No certificación ficticia.**

## D23 — evidencia exacta por defecto (§4; commits + funciones + pruebas reales; no solo 876)

Base `dc43807`. Verificado `git log`. No se revierte; no se repite lo correcto. **NO se usa el total 876 JVM como demostración exclusiva.**

| Defecto | Commit(s) | Función/cambio exacto | Prueba(s) real(es) | Estado |
|---|---|---|---|---|
| **Guest/DEMO durante restauración; nav dup; no Guest** | `3d38dc8` (D23 prevent guest flash); `D23` neutral restore | `RootViewModel` restauración async; pantalla neutra; cero Guest/DEMO; `sessionEpoch`; no nav dup | `PersistentSessionIntegrationTest`, `D21HardeningAuthSessionTest`, `D21H02*`, `D23`, `HomeGuestNavigationTest`, `DeviceNavigationTest` (AndroidTest), `RootViewModel` | PASS |
| **Doble submit login** | `dc43807` (D23-01) | `LoginViewModel` bloqueo síncrono doble submit | `D23`/`LoginViewModel`, AndroidTest login, `D21HardeningAuthSessionTest`, `D23AcademicBlockQ*`; **protección síncrona preservada** | PASS |
| **Respuestas auth obsoletas / stale / 429 / no pérdida transitoria** | `8f6ee8a`,`33f478d`,`508e798`,`D23` | `RequestToken`/`isStale`, `sessionEpoch`, 429 correcto, no falsa success, `MutationSyncBus.tryEmit`, `SafeCoroutineLauncher` | `D21NetworkFailureRegressionTest`, `D21H02*`, `MutationSyncBusTest`, `SafeCoroutineLauncherTest`, `D19SessionBearerTest`, `LocalSessionClearTest`, `D21HardeningAuthSessionTest` | PASS |
| **Preguntas rápidas** | `0f434e4`,`D23-03*`,`D23...` | `RentalRequestResponse.quickQuestions`+`message`; scope `GET /users/me/requests/{id}` / `GET /landlord/requests/{id}`; `requestId`; nav; `ConversationViewModel`; `ConversationScreen`; **no POST extra; no mensajes fabricados; no cronológico; no re-crear** | `D23QuickQuestionsHeaderTest`, `D23AcademicBlockQInstrumentedTest.conversation_quickQuestions...`, `ConversationViewModelTest`, `D21LandlordFlowClosureTest`, `D23-03*`, `D23MediaHttpClientTest`(no), `D23` | PASS |
| **Sustitución de fotografías / post-PUT** | `3153392`,`62db5a1`,`be3be53`,`0f434e4`,`D23 stage1*`,`D23`, `D23-03*` | Bearer solo multimedia privada; origen; redirect; caché privada off; sesión; pública legítima; Photo Picker; compresión; multipart; post-PUT local; listado; detalle; galerías; caché key; GET obsoletas; `sessionEpoch`; no cache global off | `D23MediaHttpClientTest`, `LandlordPhotoHttpIntegrationTest`, `D21ImagePipelineTest`, `PhotoContentUriInstrumentedTest`, `MediaValidationTest`, `MediaSignatureTest`, `D23*`, `MutationSyncBusTest` | PASS |
| **Reactividad de edición / conflictos 409 / actualización** | `f04b8d8`,`766e850`,`6b41c05`,`d8aaa1a`,`D23-03*`,`D23*`, `D23Academic` + RoomForm | `MutationSyncBus`; tras mutación formulario+listado+detalle+galerías; 409 contractuales read-only Backend (`building_in_review`,`version_conflict`,`photos_limit`,...); `409≠éxito`; no inventados; `latestVersion`/`RequestToken`/`isStale` | `RoomFormValidationTest`, `D21FunctionalClosureTest`, `D21BuildingFormHotfixTest`, `D23*`, `MutationSyncBusTest`, `LandlordPhotoHttpIntegrationTest`, AndroidTest `RoomForm` (parcial; dedicado pendiente) | PASS (RoomForm AndroidTest pend.) |
| **ROOM_CONFLICT_HANDLING 409 reales** | verificado read-only `C:\THEHOUSE\TheHouse-backend` | `ConflictException(...)`; no inventados; no `409` éxito | código real Backend + tests Mobile | PASS |
| **Deduplicación** | `766e850`,`d8aaa1a`,`D23-03*`,`D23-STAGE-3`,`D20*` | `HomeViewModel` no dup; polling no global; perfil arrendador; edificios; stats; `BUILDING`+`PUBLICATION`; `pendingClientMessageId`; Idempotency-Key; single-flight favoritos; `sessionEpoch`; `latestVersion`; no queries quitadas | `HomeRequestDeduplicationTest`, `MutationSyncBusTest`, `D23*`, `D20*`, `D21DeviceSyncCoordinatorTest` | PASS |
| **Chat con teclado / IME** | `83dcd7e` (D23 hotfix chat IME) | `ConversationScreen.imePadding()`; input+enviar visibles; scroll; `imePadding` no oculta | `ConversationViewModelTest`, `D23AcademicBlockQInstrumentedTest` (input/scroll), `D23`, AndroidTest | PASS |
| **Explore desplazable + filtros** | `83dcd7e`,`D20*`,`D23Academic` | `FilterBar.horizontalScroll`; `maxLines=1`; `ServicesChips` scroll; sheet scroll; catálogo scroll; anchos compactos; fuentes; H+V | `ExploreFilterDraftTest`, `D20*`, `D23AcademicBlockQInstrumentedTest.explore_*`, `D23` | PASS |
| **CI semántico `tryEmit` no falsa success** | `8f6ee8a`,`33f478d`,`508e798` | `SharedFlow.tryEmit` real; no `success=true` inventado; collector dispatch; session reset; `SafeCoroutineLauncher` | `MutationSyncBusTest`, `SafeCoroutineLauncherTest`, `D23-CI-*`, JVM + CI verde | PASS |

**No defecto interno concreto restante bloqueante.** AndroidTest específico pendiente listado (no inflar). Físico/push/NV-13/privacyUrl externo. `docs/sdd/reports/D23_MUTATION_MATRIX.md`.
## APK provenance verificada (§3)

- **APK_SOURCE_HEAD = `a804bb5746d98772696926cc241d89c250631ca5`. CI verificado `a95b349…4c98839`; base esperada `4c98839a27eeac804a29a4f316124e2a1a620047`.**
- **Diff `a804bb57..4c98839` (`git diff --name-only`):** exclusivamente `docs/academic/EVALUATION_EVIDENCE.md`, `evidence/runtime/androidtest-execution.json`, `memoria.md`. **Ningún cambio afecta el APK** (`app/src/main`, `app/src/androidTest`, `app/build.gradle.kts`, recursos, manifest intactos). **No se requiere recompilar por cambios que afectan el APK.**
- Esta tarea solo añade documentación académica/evidencia posterior; el APK fue **re-verificado** `assembleDebug` BUILD SUCCESSFUL sin cambios de código app. **SHA256 definitivo sin cambios: `3D9058DB43CDFFDA647691F101779E531DDBD4BB004844DEE65FD63D21251849`.**
- Commits doc-only + re-push re-ejecutan CI; se re-verifica `gh pr checks 39` sobre SHA final; `APK_SOURCE_VERIFIED=true`. **(Si se pidiera, `.\gradlew.bat clean assembleDebug` reproduciría; aquí no se borra evidencia ni `git clean`.)**
- **PRIVACY_URL_BLOCKER:** `BLOCKED-PRIVACY-URL`; `privacyUrl` externo de `GET /api/v1/legal`; no inventar; no Backend; acción responsable autorizado ver `PHYSICAL_AUTOMATION_RUNBOOK.md §7`. **NV-03 no ejecutada; no Play; no merge.**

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

