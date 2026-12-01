# PHYSICAL_AUTOMATION_RUNBOOK — AndroidTest en dispositivo físico

**Fecha:** 2026-12-01 · **Task:** MOBILE-ACADEMIC-FINAL-CLOSURE · **Bloque P / Q / §19**

## Requisito

Con un dispositivo físico conectado se ejecuta la suite instrumentada mediante **PowerShell** o terminal IDE. No se considera `BUILD SUCCESSFUL` de compilación como ejecución de pruebas. **No se reutiliza XML histórico**: `run-instrumented-tests.ps1` exige `xmlFresh` (timestamp ≥ inicio de la corrida).

## Dispositivos conocidos

| Dispositivo | Serial | Tipo | Notas |
|---|---|---|---|
| **Motorola Moto G8 Power** (requisito profesor) | `ZY227SWFW4` | Físico | objetivo físico |
| Vivo (anterior) | `10HG78F3JR000B1` | Físico | histórico |
| Emulador | `emulator-5554` | Emulador | **usado en esta corrida** (no hay teléfono físico conectado) |
| `emulator-5554` | — | — | rechazado si `-RequirePhysical` |

ADB real: `$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe`. `Resolve-Adb` busca (1) PATH, (2) `ANDROID_HOME`/`ANDROID_SDK_ROOT`, (3) `local.properties sdk.dir`, (4) `%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe`. **No se leen secretos.**

## Script

`scripts/mobile-validation/run-instrumented-tests.ps1` (Windows PowerShell 5.1 o `pwsh`).

### Parámetros reales (verificados)

- `-RequirePhysical` — exige dispositivo físico; **rechaza emulator** (`El dispositivo seleccionado 'emulator-5554' es un emulador; se requiere dispositivo físico.`).
- `-Serial <serial>` — selección explícita (nuevo; si se omite usa `ANDROID_SERIAL`; con varios dispositivos conectados **obligatorio**, nunca elige al azar; rechaza serial inexistente/offline/unauthorized).
- `-CompileOnly` — compila `compileDebugAndroidTestKotlin` + `assembleDebugAndroidTest` sin ejecutar (`COMPILATION_PASS`, `execution=SKIPPED_COMPILE_ONLY`); **no** cuenta como prueba ejecutada.
- Fija `$env:ANDROID_SERIAL` en ámbito `Process`; verifica coincidencia.

### Qué hace

1. `gradlew compileDebugAndroidTestKotlin assembleDebugAndroidTest`.
2. Resuelve ADB; `Assert-OneDevice`; `-RequirePhysical`.
3. `gradlew connectedDebugAndroidTest` (**instala solo** la app Debug + test APK construidos desde este repo; **nunca** `pm clear`, **nunca** `uninstall`, **nunca** borra datos, **nunca** `git clean`, **nunca** elimina cuentas).
4. Lee XML canónico `app/build/outputs/androidTest-results/connected/debug/TEST-*.xml`; **XML fresco obligatorio**; si no → `TEST_EXECUTION_FAILED` + `STALE_OR_MISSING_INSTRUMENTATION_XML`.
5. Evidencia `evidence/runtime/androidtest-execution.json`: `commit` (SHA), `serial`, `model`, `physical`, `requirePhysical`, `selectedVia`, `result`, `tests`, `failures`, `skipped`, `xmlFresh`, `durationSeconds`, `startedUtc`, `collectedAtUtc`. Copia XML a `evidence/...` si se conserva. **No evidencia secreta.**
6. **Código de salida:** `0` solo si compiló **y** XML fresco **y** 0 failures; `1` en cualquier error (no enmascara fallos; no `continue-on-error`).
7. Resumen impreso `RESUMEN AndroidTest: ...`. Dispositivo + fecha UTC registrados.

## Comandos exactos

### Preparación

```powershell
# 1) Conectar el Moto G8 Power por USB, habilitar "Depuración USB", aceptar el diálogo RSA del dispositivo.
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb devices -l                       # verificar serial ZY227SWFW4  state=device
& $adb kill-server; & $adb start-server # si no aparece
```

### Suite física (recomendada para el profesor)

```powershell
cd C:\THEHOUSE\Mobile
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug            # base previa (opcional)

# Suite instrumentada COMPLETA en el teléfono físico, serial explícito, XML fresco:
powershell -NoProfile -File .\scripts\mobile-validation\run-instrumented-tests.ps1 `
    -RequirePhysical -Serial ZY227SWFW4
# equivalente con env:
$env:ANDROID_SERIAL = 'ZY227SWFW4'
powershell -NoProfile -File .\scripts\mobile-validation\run-instrumented-tests.ps1 -RequirePhysical

# Comprobar código de salida y evidencia:
"exit=$LASTEXITCODE"
Get-Content .\evidence\runtime\androidtest-execution.json
Get-ChildItem .\app\build\outputs\androidTest-results\connected\debug\*.xml
```

### Solo compilar instrumentación

```powershell
powershell -NoProfile -File .\scripts\mobile-validation\run-instrumented-tests.ps1 -CompileOnly
# o directo: .\gradlew.bat compileDebugAndroidTestKotlin assembleDebugAndroidTest
```

### Pruebas PowerShell del propio script (sin dispositivo)

```powershell
powershell -NoProfile -File .\scripts\mobile-validation\tests\automation-regression-tests.ps1   # 15/15
```

## Vivo dispositivo anterior

```powershell
$env:ANDROID_SERIAL = '10HG78F3JR000B1'
powershell -NoProfile -File .\scripts\mobile-validation\run-instrumented-tests.ps1 -RequirePhysical -Serial 10HG78F3JR000B1
```

## Aislamiento y seguridad (sin mutaciones productivas)

- **Suite determinista:** las 15 pruebas incluyen 11 existentes + `D23AcademicBlockQInstrumentedTest` (4) que renderizan composables con **datos sintéticos**, `MockWebServer`-free, sin sleeps, sin reintentos ocultos, sin `@Ignore`.
- **No se eliminan cuentas reales**, no se modifican edificios reales, no se suben documentos reales, no se crean solicitudes productivas, no se envían mensajes productivos, no se borra información privada. Las pruebas que necesitan backend usan `MockWebServer`/fixtures; las de dispositivo solo **arrancan** `MainActivity` sin logout ni purga.
- **Datos locales/sesión del teléfono:** el script no ejecuta `pm clear`, no desinstala y no toca `EncryptedSharedPreferences`/DataStore de la app. Sin embargo, instalar la app Debug y ejecutar `MainActivity` puede **leer** sesión local existente y emitir tráfico de red si la app lo hace al arrancar, y las pruebas Compose de dispositivo pueden escribir estado transitorio en memoria. **Riesgo real detectado.**
- **Requisito de autorización (§19):** antes de ejecutar en **dispositivo físico**, el agente **debe** pedir confirmación con `question` confirmando: dispositivo/serial autorizado, sin datos sensibles en el teléfono, sin cuentas reales, entorno de red de prueba. **En esta corrida no hay teléfono físico conectado**; por eso se ejecutó primero en `emulator-5554`.
- **Mecanismo aislado recomendado para físico:** usar un teléfono dedicado de pruebas, sin cuenta TheHouse real; `APPLICATION_ID` debug `com.thehouse.app`; backend de pruebas (`API_BASE_URL` de test, no productivo); no iniciar sesión con credenciales reales; `-RequirePhysical`. (No se añade `pm clear`; el script **no** borra datos por diseño.)

## Resultados en esta corrida (honesto)

- **Ejecutado:** `emulator-5554` (Medium_Phone API 37), **15/15**, XML fresco, `TEST_EXECUTION_PASS`, `physical=false`. Ver `evidence/runtime/androidtest-execution.json`.
- **NO ejecutado:** dispositivo físico (`ZY227SWFW4`/Vivo). **Automatización física preparada** (`PHYSICAL_AUTOMATION_SUPPORTED=true`) y validada contra emulador + pruebas PowerShell 15/15 + regresión `REQUIRE_PHYSICAL_WITH_EMULATOR/PHYSICAL`. **PHYSICAL_AUTOMATION_EXECUTED=false** (sin hardware conectado + requiere `question` antes de tocar teléfono físico).
- **PHYSICAL_AUTOMATION_COMMAND:** `powershell -NoProfile -File .\scripts\mobile-validation\run-instrumented-tests.ps1 -RequirePhysical -Serial ZY227SWFW4`

## Pruebas Push física coordinada (Bloque O)

Preparar (no ejecutar sin otra cuenta autorizada + autorización explícita; **no enviar notificaciones productivas indiscriminadamente**): teléfono A + cuenta de prueba A; segunda cuenta autorizada B; disparar flujo de negocio real que genere notificación; verificar token FCM registrado `PUT /users/me/devices/{installationId}`, foreground, background, apertura→navegación, `agreement_proposed`→Introducir código, logout→desvinculación `DELETE`, aislamiento entre cuentas. Registrar evidencia real; **no inferir recepción por HTTP 200**.
