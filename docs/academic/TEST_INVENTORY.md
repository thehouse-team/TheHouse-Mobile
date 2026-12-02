# TEST_INVENTORY — TheHouse Mobile

**Fecha:** 2026-12-01 · **HEAD evaluado:** `3901ad6a885604761762892c9ff640b24906fc0c` (PR #40, `fix/d24-final-academic-closure`) · **Task:** D24-FINAL-SECURITY-AND-PROFESSOR-EVALUATION

## Fuente de verdad (Bloque F)

Conteos extraídos de **XML existentes** en `app/build/test-results/testDebugUnitTest/TEST-*.xml` (137 archivos), generados 2026-12-01T22:00:54Z durante la consolidación D24; verificados contra código vigente (último commit `3901ad6` solo tocó docs `TEST_INVENTORY.md` y `memoria.md`, sin cambios de código). No se repitió la suite completa porque los resultados son válidos y el código no cambió.

Comandos de referencia (no re-ejecutados en esta corrida por equivalencia de código):
- `.\gradlew.bat testDebugUnitTest lintDebug assembleDebug compileDebugAndroidTestKotlin assembleDebugAndroidTest`

## Conteos verificados

| Categoría | Declaradas | Ejecutadas | Passed | Failed | Skipped | Método |
|---|---:|---:|---:|---:|---:|---|
| **JVM total único** | 925 | 925 | 925 | 0 | 0 | Suma `testsuite` en 137 `TEST-*.xml`. **JVM_UNIQUE_TESTS_TOTAL=925**. No se identifica automáticamente como 925 unitarias puras. |
| **Estrictamente unitarias (clase sin integración)** | 695 | 695 | 695 | 0 | 0 | Clase sin `MockWebServer` en XML y nombre sin `Integration|Http`. Subconjunto de 925. Por clase, no split por método. |
| **Integración JVM (MockWebServer/repositorio real/Http por nombre)** | 230 | 230 | 230 | 0 | 0 | Clase con `MockWebServer` en XML o nombre `Integration|Http`. Subconjunto de 925. `UNIT_STRICT(695)+INTEG(230)=925`. |
| **Contrato/Deserialización** | 18 | 18 | 18 | 0 | 0 | Nombre `Contract|Deserialization`. Subconjunto solapado; no sumar aparte del total. |
| **Seguridad (paquete/nombre Security)** | 70 | 70 | 70 | 0 | 0 | `com.thehouse.app.security.*` o nombre `*Security*`. Subconjunto solapado. |
| **Seguridad ampliada (+Hardening/H02)** | 80 | 80 | 80 | 0 | 0 | Security + `Hardening|H02`. Subconjunto solapado. |
| AndroidTest (instrumentadas) | 20 | 20 | 20 | 0 | 0 | Ejecucion fisica completa FINAL en ZY227SWFW4 (moto_g_8__power, Android 11, physical=true) @ SHA 1a4a4f77ed2b1e95386fb496074ce2f2220b74cd, 2026-12-01T23:58:39Z: 20/20 PASS, 0 failures, 0 errors, 0 skipped, xmlFresh=true, 105.8s, exit=0. XML: `app/build/outputs/androidTest-results/connected/debug/TEST-moto g(8) power - 11.xml`. JSON: `evidence/runtime/androidtest-execution.json`. |
| Automatización PowerShell | 15 | 15 | 15 | 0 | 0 | `scripts/mobile-validation/tests/automation-regression-tests.ps1` (`RESULT total=15 passed=15 failed=0`) — baseline histórico verificado; no re-ejecutado en esta corrida. |
| Gates SCA (policy) | 5 | 5 | 5 | 0 | 0 | `sca/tests/gate-tests.ps1` — baseline histórico verificado; gate CI real PASS en SHA 3901ad6. |

## Clasificación temática (solapada — NO sumar)

| Categoría | Pruebas (JVM) | Evidencia | Solapa |
|---|---:|---|---|
| Unitarias estrictas (sin integración por clase) | 695 | 137 XML, clase sin `MockWebServer` y sin `Integration|Http` | subconjunto de 925 |
| Integración JVM (MockWebServer/repositorio real/Http) | 230 | `MockWebServer` en XML o nombre `Integration|Http` | subconjunto de 925; `695+230=925` |
| Contrato/Deserialización | 18 | nombre `Contract|Deserialization` | sí; `integ∩contrato=0` por clase |
| Seguridad (Security) | 70 | paquete/nombre Security | sí; `sec∩contrato=11`, `sec∩integ=0` por clase |
| Seguridad ampliada (Hardening/H02) | 80 | Security + `Hardening|H02` | sí |
| AndroidTest UI/instrumentadas | 15 | `app/src/androidTest/**` | separado de 925 |
| Regresión D24/D23/D21 | incluido | `*Regression*/*Hotfix*/*D23*/*D24*` | sí |

**Solapes reportados (metodología por clase):** `sec∩integ=0`, `sec∩contrato=11`, `integ∩contrato=0`. No sumar categorías solapadas para inflar el total.

## Cobertura JaCoCo (real, no modificada)

Medido sobre artefacto JaCoCo presente en disco (`app/build/reports/jacoco/jacocoDebugTestReport/jacocoDebugTestReport.csv`):

- **Líneas:** **36.29%** (covered=9110, missed=15991, total=25101).
- **Ramas:** **34.07%** (covered=3596, missed=6958, total=10554).

Nota: el baseline D24 previo reportó 36.32%/34.07% (9023/24843 líneas, 3596/10554 ramas). La diferencia de líneas refleja cambios de código posteriores a ese reporte; no se manipulan denominadores ni exclusiones. La cobertura no equivale a ausencia de vulnerabilidades.

## Notas

- No hay `@Ignore` ni skips en la suite JVM (0 skipped).
- No se suman AndroidTest/PowerShell/SCA al total JVM.
- Ejecucion fisica AndroidTest: ver `PHYSICAL_AUTOMATION_RUNBOOK.md` y `EVALUATION_EVIDENCE.md`. Resultado FINAL 20/20 PASS en ZY227SWFW4 @ SHA 1a4a4f77 (2026-12-01T23:58:39Z), xmlFresh=true. Historico previo 15/15 @ 28c59928 preservado como registro, no sumado.
