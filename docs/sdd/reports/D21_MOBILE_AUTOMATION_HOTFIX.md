# D21 — Hotfix de automatización PowerShell (2026-11-30)

**Autorización:** humana individual, MISMO PR #37, rama `feature/platform-security-automation`.
**HEAD inicial:** `357a25b23b4bc7d6d410587f1fac3966e309cfa7`.
**Alcance:** exclusivamente `scripts/mobile-validation/*.ps1`, pruebas PowerShell
deterministas, evidencia runtime y documentación D21/runbook/memoria. Sin código
Kotlin, Backend, infra, estética, dependencias, Rulesets ni Docker. COST-001 $0.
NO MERGEAR PR #37.

---

## 1. Defecto 1 — resolución de ADB

**ADB_ROOT_CAUSE:** `scripts/mobile-validation/common.ps1:22` hacía
`$Matches[1].Replace('\\', '\')`. El valor real de `local.properties` es:

```text
sdk.dir=C\:\\Users\\<usuario>\\AppData\\Local\\Android\\Sdk
```

En formato **Java Properties**, `\:` es el escape de `:` y `\\` es el escape de `\`.
El reemplazo solo convertía las barras dobles, dejando `C\:\\Users...`, que
PowerShell interpreta como la unidad inexistente `C\` → `DriveNotFoundException:
No existe ninguna unidad con el nombre 'C\'`.

**RED real:** `check-device.ps1` falló con EXIT=1 y ese mensaje exacto antes del fix.

**SDK_PATH_NORMALIZATION:** se implementó `ConvertFrom-JavaPropertyValue`, un
desescapado **en una sola pasada** (`\\`→`\`, `\:`→`:`, `\=`→`=`, `\ `→` `,
`\t\n\r\f`), evitando el doble desescapado. Se agregó `Join-SdkPath` (try/catch)
y `Test-AdbExecutable` para que variables de entorno inválidas o SDK inexistente
se descarten sin excepción de unidad. La regex acepta `sdk.dir=` y `sdk.dir:`.
Orden de resolución: ADB en PATH → `ANDROID_HOME` → `ANDROID_SDK_ROOT` →
`local.properties` desescapado → `LOCALAPPDATA\Android\Sdk`. Sin rutas de usuario
hardcodeadas; se usan `-LiteralPath`.

## 2. Defecto 2 — selección de dispositivo

**ANDROID_SERIAL_FIX:** `Assert-OneDevice` ahora consulta `$env:ANDROID_SERIAL`:

- Con selección válida, la respeta (aunque haya varios dispositivos).
- Sin selección y múltiples dispositivos, falla indicando la variable (antes solo
  lo decía en el mensaje y luego elegía el primero).
- Rechaza serial inexistente, `offline` y `unauthorized`.
- Fija `$env:ANDROID_SERIAL` en ámbito **Process**, de modo que Gradle
  (`connectedDebugAndroidTest`) y todas las llamadas `adb` usen el mismo
  dispositivo autorizado. `Get-AdbSerialArgs` centraliza `-s <serial>`.
- `RequirePhysical` se aplica al dispositivo **seleccionado**, no al primero.

`getDeviceInfo` conserva el estado real (`device`/`offline`/`unauthorized`) en
vez de descartar silenciosamente los no utilizables.

## 3. Pruebas deterministas y RED→GREEN

Archivos:

- `scripts/mobile-validation/tests/automation-regression-tests.ps1` — 15 pruebas
  con fixtures locales (`fake-adb.ps1`, `sdk-root`, `local.properties.test`).
- `scripts/mobile-validation/tests/red-baseline-tests.ps1` — reproduce ambos
  defectos contra `common.ps1` obtenido de `git show HEAD:...`.

**ADB_RESOLUTION_TESTS:** PASS — drive escape, espacio, slash, `=` escape,
resolución desde `local.properties` fixture, env inválido, SDK inexistente,
PATH, ANDROID_HOME/ANDROID_SDK_ROOT y LOCALAPPDATA (por diseño/código).

**DEVICE_SELECTION_TESTS:** PASS — emulador único, físico único, múltiples sin
selección, múltiples con selección válida, serial inexistente, offline,
unauthorized, `RequirePhysical` con emulador y con físico, argumentos `-s`.

**RED→GREEN:** `red-baseline-tests.ps1` contra la versión anterior mostró
`RED1 PASS (DriveNotFoundException C\)` y
`RED2 PASS (ANDROID_SERIAL ignorado)`. Tras el fix:
`RESULT total=15 passed=15 failed=0`.

**POWERSHELL_51_COMPATIBILITY:** PASS — Windows PowerShell 5.1.26100.9818
ejecutó todos los scripts y pruebas sin características PS7 exclusivas.
**POWERSHELL_7_COMPATIBILITY:** NO VERIFICADA por ejecución — `pwsh` no está
instalado en el entorno. El código usa solo construcciones compatibles (sin
`??`, sin ternary, sin `-AsHashtable`) y la sintaxis fue validada por el parser,
pero no se afirma ejecución en PS7.

**Regresión directa en consumidores:** se parsearon los 6 scripts y se ejecutaron
`check-device.ps1`, `build-and-install.ps1` (`adb install -r`, sin borrado),
`run-unit-tests.ps1` y `collect-runtime-evidence.ps1` — todos EXIT=0.
`run-instrumented-tests.ps1` se ejecutó (ver §4).

## 4. Validación real y evidencia

**EMULATOR_DETECTED:** SÍ — `emulator-5554`, modelo `sdk_gphone64_x86_64`,
estado `device`, resuelto por ADB real desde `local.properties` desescapado.
Evidencia: `evidence/runtime/device-check.json`.

**ANDROIDTEST_SAFETY_VERIFICATION:** PASS — se revisaron los 6 archivos de
`app/src/androidTest`: no contienen Retrofit/OkHttp, repositorios, llamadas HTTP,
`deleteAccount`, `logout`, `submit` ni mutaciones productivas. No se desinstaló
la app, no se borraron datos, no se tocó UD3 ni cuentas productivas.

**ANDROIDTEST_EXECUTED:** SÍ — `connectedDebugAndroidTest` llegó a ejecutarse en
`emulator-5554` (no solo compiló). Resultado real: **10 tests, 2 failures, 8 PASS**.
**ANDROIDTEST_PASSED:** 8. **ANDROIDTEST_FAILED:** 2
(`DeviceSmartMatchTest.smartMatchScreen_rendersAccessibleTitle`,
`LoginScreenInstrumentedTest.login_muestra_boton_y_navega_a_crear_cuenta`).

Causa real de los 2 fallos (idéntica): `java.lang.NoSuchMethodException:
android.hardware.input.InputManager.getInstance []` desde
`androidx.test.espresso.base.InputManagerEventInjectionStrategy`, con Espresso
3.5.1 sobre la API 37 del emulador. **No es un defecto de los scripts ni del
aplicativo** y su corrección exigiría cambiar dependencias de test, lo cual está
**fuera de la autorización** de este hotfix. Se reporta honestamente; no se
declara ejecución instrumentada exitosa. Evidencia:
`evidence/runtime/androidtest-execution.json`,
`app/build/reports/androidTests/connected/debug/index.html`.

**RUNTIME_EVIDENCE_PATH:** `evidence/runtime/` — `device-check.json`,
`install.json`, `unit-tests.json`, `androidtest-execution.json`,
`runtime-evidence.json` (logs filtrados, sin credenciales).

**UNIT_TESTS:** 847 aprobadas, 0 failures, 0 errors (baseline preservado).

## 5. Cierre

- Archivos modificados: 5 scripts + 2 scripts de prueba + fixtures + evidencia +
  documentación D21/runbook/memoria.
- Sin cambios en Kotlin, dependencias, Rulesets, Backend, GenAI, ML, ONNX,
  infraestructura ni estética.
- **RESULTADO OBJETIVO:** D21-MOBILE-AUTOMATION-FIX-VERIFIED (los dos defectos
  de automatización están corregidos y verificados; la ejecución instrumentada
  queda registrada como PARCIAL por incompatibilidad de Espresso/API 37).
- **NO MERGEAR PR #37.**
