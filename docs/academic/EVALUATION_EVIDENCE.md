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
- **ENDPOINTS_TOTAL=96.**
- **JVM_UNIQUE=876/0/0/0; ANDROIDTEST=15/15; POWERSHELL=15; SCA=5; SECURITY=70; INTEGRATION=202; CONTRACT=18.**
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
