# D21 — Hotfix final AndroidTest API 37 / Android 17 (2026-11-30)

**Autorización:** humana individual, MISMO PR #37, rama `feature/platform-security-automation`.
**HEAD inicial:** `3783dd29b639b1b412aba528a19481c490df73fa`.
**Dispositivo:** `emulator-5554` (Medium_Phone(AVD) - 17, Android 17 / API 37).
**Alcance:** solo dependencias de instrumentación, scripts de automatización y documentación.
Sin cambios productivos, pantallas, Kotlin de app, Backend, GenAI, ML, ONNX,
infra, Rulesets ni Docker. COST-001 $0. NO MERGEAR.

---

## 1. Diagnóstico contractual

**ANDROIDTEST_ROOT_CAUSE:** `androidx.test.espresso:espresso-core:3.5.1` usaba
acceso reflectivo a `android.hardware.input.InputManager.getInstance`, método
eliminado en Android 17 (API 37). La excepción
`NoSuchMethodException: android.hardware.input.InputManager.getInstance []`
se producía en `InputManagerEventInjectionStrategy.initialize` durante
`Espresso.onIdle` → `EspressoLink.runUntilIdle` → `AndroidComposeUiTestEnvironment.runTest`,
es decir, **antes de las aserciones funcionales** de las dos pruebas afectadas.

`./gradlew.bat :app:dependencyInsight --dependency espresso-core --configuration
debugAndroidTestRuntimeClasspath` antes del cambio:

- `androidx.test.espresso:espresso-core:3.5.1` (selecto por conflict resolution entre 3.5.1 y 3.5.0).
- `ui-test-android:1.12.1` (Compose BOM 2026.09.00) solicitaba 3.5.0 → 3.5.1.
- Runner resuelto: `androidx.test:runner:1.5.2`.

**ESPRESSO_DECLARED_BEFORE:** 3.5.1 (`gradle/libs.versions.toml`, `espressoCore`).
**ESPRESSO_RESOLVED_BEFORE:** 3.7.0 NO — 3.5.1 efectivo en runtime de androidTest.

**OFFICIAL_FIX_REFERENCE:**
https://developer.android.com/jetpack/androidx/releases/test#espresso-3.7.0
Espresso 3.7.0 (stable, 30 jul 2025) documenta en Bug Fixes:
**"Use getSystemService instead of reflective InputManager.getInstance"**.

## 2. Corrección mínima

**ANDROIDTEST_DEPENDENCY_FIX:** cambiar `espressoCore` de `3.5.1` a `3.7.0` en
`gradle/libs.versions.toml` (única versión declarada modificada). Sin alpha/beta/RC,
sin cambios en Kotlin, AGP, Gradle, Compose BOM, SDK, compileSdk/targetSdk ni
dependencias productivas. No se desactivaron restricciones de APIs privadas,
no se agregó `@Ignore`, no se debilitaron aserciones y no se eliminaron pruebas.

Tras el cambio:

- `ESPRESSO_RESOLVED_AFTER`: `androidx.test.espresso:espresso-core:3.7.0`
  (también la transitiva 3.5.0 → 3.7.0).
- Runner y Rules se elevan transitivamente a `androidx.test:runner:1.7.0`
  por compatibilidad declarada de Espresso 3.7.0; **solo** en
  `debugAndroidTestRuntimeClasspath`. No se declararon versiones nuevas de
  Runner/Rules porque no hubo necesidad demostrada adicional.
- `app/gradle.lockfile` (inventario de producción) **sin cambios**: `git diff` vacío;
  `verifyDependencyInventory` → `SCA_INVENTORY_OK components=228`.

## 3. RED → GREEN real

**RED preservado** (evidencia del usuario en HEAD `3783dd2`, 8/10):
`evidence/runtime/androidtest-execution-RED-8of10.json` y la versión historizada
en Git de `androidtest-execution.json` (10 tests, 2 failures).

| Suite | Antes | Después |
|---|---|---|
| ExampleInstrumentedTest | 1/1 PASS | 1/1 PASS |
| DeviceAuthFlowTest | 2/2 PASS | 2/2 PASS |
| DeviceNavigationTest | 2/2 PASS | 2/2 PASS |
| DeviceSmartMatchTest | 0/1 FAIL | 1/1 PASS |
| DeviceUITestSuite | 3/3 PASS | 3/3 PASS |
| LoginScreenInstrumentedTest | 0/1 FAIL | 1/1 PASS |

**SMARTMATCH_TEST_BEFORE:** FAIL (`NoSuchMethodException` en framework).
**SMARTMATCH_TEST_AFTER:** PASS — `smartMatchScreen_rendersAccessibleTitle`.
**LOGIN_TEST_BEFORE:** FAIL (`NoSuchMethodException` en framework).
**LOGIN_TEST_AFTER:** PASS — `login_muestra_boton_y_navega_a_crear_cuenta`.

Secuencia ejecutada:

1. Verificación de versión resuelta (3.7.0).
2. `compileDebugAndroidTestKotlin` + `assembleDebugAndroidTest` → SUCCESS.
3. Las 2 pruebas fallidas, ejecutadas explícitamente con
   `-Pandroid.testInstrumentationRunnerArguments.class=...` → 2 tests, 0 failures,
   XML `TEST-Medium_Phone(AVD) - 17.xml` con ambos `testcase` sin `<failure>`.
4. Sin `NoSuchMethodException` en la ejecución posterior.
5. Aserciones originales intactas (ningún archivo de test modificado).
6. Suite completa: **10/10 PASS**, 0 failures, 0 skipped.
7. Repetición de la suite completa: **10/10 PASS** (estabilidad).
8. Tercera ejecución con el script endurecido: **10/10 PASS**.

**SECOND_EXECUTION_RESULT:** 10/10 PASS, 0 failures, 0 skipped.
**ORIGINAL_ASSERTIONS_PRESERVED:** SÍ — `git diff` sobre `app/src/androidTest` vacío.

## 4. Automatización PowerShell

Se preservaron las correcciones de `3783dd2` (Resolve-Adb, Java Properties,
ANDROID_SERIAL, selección segura). Cambios adicionales:

- **POWERSHELL_ENCODING_FIX:** `Invoke-Gradle` ahora lanza
  `Gradle failed: ...` (ASCII) en vez de `Gradle falló: ...`, eliminando el
  mojibake `Gradle fallÃ³` al propagarse por stderr nativo en Windows PowerShell 5.1.
- **Captura de resultados:** `run-instrumented-tests.ps1` lee ahora el **XML**
  canónico `app/build/outputs/androidTest-results/connected/debug/TEST-*.xml`
  (tests/failures/skipped) en lugar del HTML, y exige que `timestamp >= inicio
  de ejecución - 2 s`. Un XML antiguo se marca `xmlFresh=false` y la ejecución
  se considera FALLIDA (`STALE_OR_MISSING_INSTRUMENTATION_XML`); no puede
  certificar una corrida nueva.
- **Evidencia:** `result=TEST_EXECUTION_PASS`, `tests=10`, `failures=0`,
  `skipped=0`, `xmlFresh=true`, `error=null`, `selectedVia=ANDROID_SERIAL`.
- **Código de salida:** 0 solo con Gradle exit 0 **y** XML fresco; 1 en caso
  contrario (comportamiento RED verificado en la adenda anterior).
- Compatibilidad: ejecutado en Windows PowerShell 5.1; PowerShell 7 no instalado
  (no se afirma ejecución). Sintaxis sin construcciones PS7 exclusivas.

**AUTOMATION_REGRESSION_TESTS:** 15/15 PASS (`automation-regression-tests.ps1`).

## 5. Validación segura y quality gates

- Dispositivo seleccionado de forma explícita: `emulator-5554`, `selectedVia=ANDROID_SERIAL`.
- Sin mutaciones productivas: tests de instrumentación sin Retrofit/HTTP/deleteAccount;
  no se borraron datos ni se desinstaló la app manualmente; UD3 intacto; sin credenciales reales.
- Los cierres previos de Google Play Services / Google Search / Bluetooth no se
  trataron como defectos de TheHouse ni se modificó código productivo por ellos.

| Gate | Resultado |
|---|---|
| `compileDebugKotlin` | SUCCESS |
| `testDebugUnitTest` | **847 / 0 / 0** |
| `lintDebug` | SUCCESS |
| `assembleDebug` | SUCCESS |
| `compileDebugAndroidTestKotlin` + `assembleDebugAndroidTest` | SUCCESS |
| `connectedDebugAndroidTest` | **10 / 10 PASS** (3 ejecuciones) |
| `jacocoDebugTestReport` | SUCCESS |
| `verifyDependencyInventory` | 228 componentes |
| `automation-regression-tests.ps1` | 15/15 PASS |
| `git diff --check` | exit 0 |

**VISUAL_BASELINE_PRESERVED:** SÍ. **PRODUCTION_FILES_CHANGED:** 0.
**PHYSICAL_RUNTIME_PENDING:** SÍ — emulator-5554 NO es dispositivo físico;
no se declara certificación física.

**RESULTADO OBJETIVO:** D21-ANDROIDTEST-API37-VERIFIED — las 10 pruebas
instrumentadas existentes aprobaron realmente en Android 17 (emulador), con
aserciones originales y XML fresco. **NO MERGEAR PR #37.**
