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
| **JVM unitarias + integración + seguridad + contrato (total único)** | 876 | 876 | 876 | 0 | 0 | XML `testsuite` sum; 129 clases; `TEST-*.xml`. **JVM_UNIQUE_TESTS_TOTAL=876** |
| AndroidTest (instrumentadas) | 15 | 15 | 15 | 0 | 0 | XML fresco; 11 existentes (NV-04, D21, `ExampleInstrumentedTest`, multimedia) + 4 nuevas `D23AcademicBlockQInstrumentedTest`. **ANDROIDTEST_TOTAL=15** |
| Automatización PowerShell (scripts) | 15 | 15 | 15 | 0 | 0 | `automation-regression-tests.ps1` (`RESULT total=15 passed=15 failed=0`). `red-baseline-tests.ps1` requiere `-OldCommonScript` (prueba de regresión contra versión antigua; no se cuenta). **POWERSHELL_TESTS=15** |
| Gates SCA (Trivy + policy) | 5 | 5 | 5 | 0 | 0 | `sca/tests/gate-tests.ps1` (`SCA_GATE_TEST_RESULT PASS cases=5`). **SCA_GATE_TESTS=5** |

## Clasificación temática (solapada — NO sumar)

Una misma prueba puede contar en varias categorías. No se suman aparte del total único de 876.

| Categoría | Pruebas (JVM) | Evidencia | Solapa |
|---|---|---|---|
| Unitarias puras (sin MockWebServer/Android) | subconjunto de 876 | clases `*Test` sin `Integration`/`Http`/`MockWebServer` | sí |
| Integración JVM (MockWebServer/repositorio real) | 202 en 21 clases `*Integration*` + otras con MockWebServer | `app/src/test/**/data/**` | sí, subconjunto de 876 |
| Seguridad | 70 en 9 clases `security.*` + `D21Hardening*` + `D21H02*` + `SafeHttpLoggingInterceptorTest` + `TokenSecurityTests` + `AuthSecurityTests` + `ManifestSecurityTests` | `app/src/test/java/com/thehouse/app/security/**` | sí |
| Contrato HTTP / serialización | 18 en `*Contract*`/`*Deserialization*` + `RoomSearchHttpIntegrationTest` + `*HttpIntegrationTest` + `D21DeviceHttpIntegrationTest` + `D23MediaHttpClientTest` | `MockWebServer` + DTOs espejo | sí |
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
