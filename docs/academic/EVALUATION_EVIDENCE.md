# EVALUATION_EVIDENCE — TheHouse Mobile

**Task:** D24-FINAL-SECURITY-AND-PROFESSOR-EVALUATION · **Spec:** D24 · **Fecha:** 2026-12-01

## Identidad

- **HEAD_FINAL (repo local):** `3901ad6a885604761762892c9ff640b24906fc0c`
- **REMOTE_HEAD (origin/fix/d24-final-academic-closure):** `3901ad6a885604761762892c9ff640b24906fc0c` (verificado antes de push de cierre; actualizar si se genera commit documental)
- **Rama:** `fix/d24-final-academic-closure`
- **PR40:** https://github.com/thehouse-team/TheHouse-Mobile/pull/40 (OPEN, sin merge)
- **CI_FINAL (HEAD 3901ad6):** GitHub Actions run `46756245439` — `Android quality gates` SUCCESS, `SCA inventory and blocking gate` SUCCESS. URL: https://github.com/thehouse-team/TheHouse-Mobile/actions/runs/46756245439

## Quality gates / evidencia

| Gate | Resultado | Evidencia |
|---|---|---|
| JVM unit tests | **925 tests, 0 failures, 0 errors, 0 skipped, 137 XML** | `app/build/test-results/testDebugUnitTest/TEST-*.xml` (2026-12-01T22:00:54Z); último commit doc-only, código vigente |
| Android Lint | **0 errores** (baseline reportado por consolidación D24; lintDebug en gate CI) | CI job Android quality gates |
| Assemble debug | **SUCCESS** | CI job Android quality gates |
| Assemble release | **SUCCESS** (baseline D24 anterior; no re-ejecutado en esta corrida por foco en cierre) | D24 evidencia previa; no afirmar nuevo release run si no ejecutado |
| AndroidTest compile/assemble | **SUCCESS** | CI job Android quality gates |
| JaCoCo | **LINE 36.29% (9110/25101), BRANCH 34.07% (3596/10554)** | `app/build/reports/jacoco/jacocoDebugTestReport/jacocoDebugTestReport.csv` |
| Trivy/SCA (CI, SHA 3901ad6) | **components=235, findings=0, HIGH=0, CRITICAL=0** | run 46756245439 artifact `sca-evidence`: `trivy-report.json`, `sbom.cdx.json`, `app/gradle.lockfile` |
| SBOM | **CycloneDX 1.7, 235 components** | `sca-evidence-ci-46756245439/sca/sbom.cdx.json` |
| SCA gate | **PASS** | CI step Blocking SCA policy gate |
| Gitleaks | **SUCCESS** en CI | CI Android quality gates: Secret scan (gitleaks CLI, free) |
| Dependency locking/inventory | **PASS** | CI: Verify real Gradle dependency inventory; `app/gradle.lockfile` |

## AndroidTest físico (Motorola ZY227SWFW4)

- **Autorización usuario:** concedida por `question` en esta sesión.
- **Comando:** `powershell -NoProfile -File .\scripts\mobile-validation\run-instrumented-tests.ps1 -RequirePhysical -Serial ZY227SWFW4`
- **Resultado corrida completa (antes de fix):** 20 tests, 2 failures, 0 skipped, 0 errors, `xmlFresh=true`, duration 84.3s, model `moto_g_8__power`, physical true, commit `3901ad6`. Fallos: `DeleteAccountInstrumentedTest.deleteSection_showsActionWithoutRealDeletion` y `deleteDialog_requiresPasswordAndEliminar_beforeConfirm` (selectores UI frágiles por múltiples nodos con texto "Eliminar cuenta" / placeholder no encontrado). Evidencia: `evidence/runtime/androidtest-execution.json`.
- **Corrección aplicada:** `app/src/androidTest/java/com/thehouse/app/presentation/privacy/DeleteAccountInstrumentedTest.kt` — selectores específicos (`hasText+hasClickAction+hasAnyAncestor(isDialog())`), wiring por label "Confirmación"; sin cambio de comportamiento productivo.
- **Verificación dirigida post-fix:** `.\gradlew.bat :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.thehouse.app.presentation.privacy.DeleteAccountInstrumentedTest` con `ANDROID_SERIAL=ZY227SWFW4` → **BUILD SUCCESSFUL, 2/2 PASS**. No se re-ejecutó suite física completa después del fix.
- **Estado honesto:** **PHYSICAL_TARGETED_AFFECTED_TESTS_PASS=2/2**; **PHYSICAL_FULL_SUITE_POST_FIX=NOT_RERUN**; evidencia física histórica 15/15 en SHA `28c59928` NO atribuida al SHA actual.

## Artefactos

- **APK_DEBUG_PATH:** `C:\THEHOUSE\Mobile\app\build\outputs\apk\debug\app-debug.apk`
- **APK_DEBUG_SIZE:** `68765664` bytes
- **APK_DEBUG_SHA256:** `3CC65FE5E4B62CB92D732CEC993D85E71423401F66B4E10EB1574E1B4897F5BD`
- **APK_DEBUG_TIMESTAMP_UTC:** `2026-12-01T22:00:28.6189271Z`
- **versionCode:** `10101` · **versionName:** `1.1.1`
- **No se generaron llaves. No se incrementó versionCode. No merge. No publicación.**

## Restricciones

COST-001 $0. Sin Backend/GenAI/ML/ONNX/Firebase remoto/infra modificados. Sin secretos. Sin Docker/WSL. Sin merge. Sin publicación Play. R8 deshabilitado (`app/build.gradle.kts`: `optimization { enable = false }`).
