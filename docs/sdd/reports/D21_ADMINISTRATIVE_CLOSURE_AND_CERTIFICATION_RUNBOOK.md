# D21 — Cierre administrativo DevSecOps y runbook de certificación final (2026-11-30)

**Autorización:** humana explícita, MISMO PR #37, rama `feature/platform-security-automation`.
**HEAD inicial:** `9aeb7cbaf16d6bb1955e4279b9adb57cea228fa3`.
**Restricciones:** NO merge, sin rama/PR nuevo, sin Backend/GenAI/ML/ONNX/infra,
sin Docker, sin costos (COST-001 $0), sin mutaciones productivas, sin cambios en Kotlin
salvo defecto concreto autorizado, sin tocar pantallas/tema/recursos.

---

## 1. Verificación administrativa (GitHub API, modo lectura + única mutación autorizada)

| Dato | Valor real | Evidencia |
|---|---|---|
| Identidad autenticada | `IsaiAxel` (User, site_admin=false) | `gh auth status`, `gh api user` |
| Permiso en el repositorio | **admin** (`role_name=admin`) | `GET /collaborators/IsaiAxel/permission` |
| Visibilidad | **public** (privado=false) | `GET /repos/thehouse-team/TheHouse-Mobile` |
| Plan de la organización | **free** (5 seats, 10000 private repos) | `GET /orgs/thehouse-team` → `.plan` |
| Plan / compatibilidad | Rulesets ya activos en el plan free sobre repo público; **no se requiere cambio de plan ni contratación** | `GET /rulesets` → 200 |
| Protección clásica de `main` | 404 "Branch not protected" — **NO configura protección por sí sola** | `GET /branches/main/protection` |
| Repository Rulesets | **1 ruleset activo**: `Main Protection`, id `26677333`, `enforcement=active`, target `branch`, condición `~DEFAULT_BRANCH` | `GET /rulesets`, `GET /rulesets/26677333` |

### Estado ANTES de la operación

El ruleset `Main Protection` ya contenía (reglas heredadas del 2026-11-06, conservadas):

- `deletion` (bloquea eliminación de `main`).
- `non_fast_forward` (bloquea force push).
- `pull_request`: 1 aprobación requerida, `dismiss_stale_reviews_on_push=true`,
  `require_last_push_approval=true`, `required_review_thread_resolution=true`,
  `require_extra_approval_for_unattributed_changes=true`, sin reviewers externos,
  sin code-owner review, merge methods merge/squash/rebase.
- `required_status_checks`: **solo** `Android quality gates`, con
  `strict_required_status_checks_policy=true` (up-to-date).
- `bypass_actors=[]`, `current_user_can_bypass=never` (política preexistente,
  **no se modificó**: no se bloqueó ni se dio bypass nuevo al propietario).

### Operación única realizada

Se actualizó **únicamente** la lista de checks requeridos del ruleset existente,
agregando el check exacto `SCA inventory and blocking gate` junto a
`Android quality gates`. Se conservaron todas las demás reglas, parámetros,
condiciones, `enforcement=active`, `bypass_actors=[]` e `integration_id=15368`.
No se creó protección clásica redundante; no se sobrescribió ninguna política.

### Estado DESPUÉS (verificado por re-lectura de la API)

| Campo | Valor |
|---|---|
| enforcement | `active` |
| required checks | `Android quality gates`, `SCA inventory and blocking gate` |
| strict / up-to-date | `true` |
| force push | bloqueado (`non_fast_forward`) |
| eliminación de `main` | bloqueada (`deletion`) |
| review policy | 1 aprobación, última push aprobada, hilos resueltos; sin reviewers externos |
| bypass | `bypass_actors=[]`, `current_user_can_bypass=never` (sin cambios) |
| condición | `~DEFAULT_BRANCH` (solo `main`) |

**Verificación de checks sobre PR:** `gh pr view 37 --json statusCheckRollup`
muestra ambos checks con `conclusion=SUCCESS` para el HEAD
`9aeb7cbaf16d6bb1955e4279b9adb57cea228fa3`. El workflow declara
`on: pull_request: branches: [main]`. Tras el push de esta adenda se obtuvo
evidencia directa de evento PR: run `46365070584` (`event=pull_request`,
HEAD `cdfd487`, **SUCCESS**) con ambos jobs; el run `46365064445` (`event=push`)
también SUCCESS. No se realizaron pruebas destructivas ni se crearon cambios
vulnerables para comprobar el enforcement.

**PR #37:** OPEN / MERGEABLE, **sin merge**.

## 2. Corrección de métricas (matriz OWASP existente)

La matriz `D21_OWASP_MASVS_MATRIX.md` contiene **17 controles**:

- **15 PASS**: STORAGE-1/2/3, CRYPTO-1, NETWORK-1/2, AUTH-1/2/3, AUTHZ-1,
  PLATFORM-1/2/3, CODE-2, CODE-3.
- **1 WARN**: MASVS-CODE-1 (API key pública de cliente; verificación externa pendiente).
- **1 NOT_APPLICABLE**: MASVS-RESILIENCE-1 (sin R8, alcance académico sin secretos en cliente).
  **Permanece vigente** — no se ha autorizado ofuscación ni cambió el alcance.

| Métrica | Cálculo | Valor |
|---|---|---|
| OWASP_TOTAL_PASS_RATE | 15 / 17 | **88.24 %** |
| OWASP_APPLICABLE_PASS_RATE | 15 / 16 (excluye solo NOT_APPLICABLE) | **93.75 %** |

Ambos porcentajes se reportan por separado y **no se usan indistintamente**.
No se declara certificación oficial OWASP.

### DevSecOps recalculado (denominador histórico de 10 controles, sin alterarlo)

| # | Control | Evidencia | Estado |
|---|---|---|---|
| 1 | CI | Runs `46363793827` y `46363797663`, SUCCESS | SÍ |
| 2 | SCA | 228/228 componentes, 0 HIGH/0 CRITICAL, log `SCA_GATE_PASS` | SÍ |
| 3 | Inventario | `app/gradle.lockfile` real, 228 coordenadas, tarea de verificación | SÍ |
| 4 | SBOM | `sca/sbom.cdx.json`, artefacto `sca-evidence` | SÍ |
| 5 | Gate bloqueante | `sca/gate.ps1`, sin `continue-on-error`, 5/5 pruebas negativas | SÍ |
| 6 | Protección efectiva de `main` | Ruleset `Main Protection` activo con ambos checks, strict, deletion y non_fast_forward | SÍ |
| 7 | Gitleaks | Paso del workflow, SUCCESS en CI | SÍ |
| 8 | Lint | `lintDebug`, 0 errores SARIF | SÍ |
| 9 | Pruebas | 847/0/0 + HTTP integration + androidTest compile | SÍ |
| 10 | Artefactos | `unit-test-reports`, `lint-reports`, `debug-apk`, `android-test-apk`, `sca-evidence` | SÍ |

**DEVSECOPS_PERCENTAGE = 100 % (10/10)**. No se alteró el denominador histórico;
se documenta que el control 6 cambió de "documentado / no protegido" a "verificado
en API" y el control 2 pasó de informativo a bloqueante con evidencia real.

## 3. Evidencia SCA preservada (sin cambios)

- `app/gradle.lockfile` — 228 componentes reales.
- `sca/trivy-report.json` y `sca/sbom.cdx.json` — generados en CI, publicados en `sca-evidence`.
- `sca/gate.ps1` — gate bloqueante HIGH/CRITICAL.
- `sca/tests/gate-tests.ps1` — 5/5 PASS con fixtures sintéticos.
- Sin actualizaciones de dependencias; versiones de Kotlin/AGP/Gradle/Compose intactas.

## 4. Guía breve de verificación externa de Firebase (MASVS-CODE-1 = WARN)

El administrador de Firebase/Google Cloud debe aportar:

1. Captura o export de **Firebase Console → Project settings → Your apps** para la app
   Android con package **`com.thehouse.app`**, mostrando las restricciones de la
   API key pública (`AIza...`) incluida en `app/google-services.json`.
2. Restricción esperada por **package name** `com.thehouse.app` y por huella
   **SHA-1 / SHA-256 del certificado de firma** usado (debug y, cuando exista, release).
3. Lista de APIs/services permitidos coherente con el uso real: **Firebase Cloud
   Messaging**; sin habilitación innecesaria de otras APIs.
4. Evidencia de que **no existe service account** ni credencial administrativa
   versionada en el repositorio Mobile (verificable con Gitleaks y grep local).

No se rotan claves, no se modifica Firebase ni Google Cloud, no se imprimen valores
de claves y no se aplican restricciones incompatibles (p. ej., por IP, en una app
móvil). El control sigue **WARN** hasta recibir esa evidencia externa.

---

## 5. Runbook operativo de validación humana (NO ejecutado aquí)

Ubicación: este documento, sección 5. Reutiliza `scripts/mobile-validation/*.ps1`.
**No se ejecuta en esta iteración**: no hay dispositivo autorizado disponible y no
se realizan mutaciones productivas. Cada comando es reproducible y no pide secretos
en terminales compartidas.

### 5.1 Verificar SHA del repositorio

```powershell
git -C C:\THEHOUSE\Mobile rev-parse HEAD
# Esperado para esta adenda: 9aeb7cbaf16d6bb1955e4279b9adb57cea228fa3 (o el HEAD final documentado)
git -C C:\THEHOUSE\Mobile status --short --branch
```

### 5.2 Verificar dispositivos ADB (sin modificar datos)

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\mobile-validation\check-device.ps1
# Dispositivo físico:
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\mobile-validation\check-device.ps1 -RequirePhysical
```

### 5.3 Compilar APK Debug e instalar preservando datos

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\mobile-validation\build-and-install.ps1
# Usa `adb install -r` (sin -d): NO borra datos.
```

### 5.4 Ejecutar AndroidTest conectado y obtener resultados

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\mobile-validation\run-instrumented-tests.ps1
# Solo compilación, sin dispositivo:
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\mobile-validation\run-instrumented-tests.ps1 -CompileOnly
# Resultados:
Get-ChildItem app\build\reports\androidTests\connected\debug -Recurse -File
# Pruebas deterministas de los scripts (15/15):
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\mobile-validation\tests\automation-regression-tests.ps1
```

**Resultado real actualizado (2026-11-30, emulador `emulator-5554`, Android 17):**
tras actualizar Espresso a 3.7.0 (fix oficial de `getSystemService`),
`connectedDebugAndroidTest` ejecuta **10/10 PASS, 0 failures, 0 skipped** en tres
ejecuciones consecutivas; XML verificado como fresco. El resultado RED 8/10 se
conserva en `evidence/runtime/androidtest-execution-RED-8of10.json`. Detalle en
`D21_ANDROIDTEST_API37_FIX.md`. Sigue pendiente la certificación en dispositivo
físico.

**Verificación de seguridad previa:** se revisaron los 6 archivos de
`app/src/androidTest` y no contienen llamadas Retrofit/OkHttp, repositorios,
`deleteAccount`, `logout`, `submit` ni mutaciones productivas; por tanto la
ejecución conectada no realiza operaciones productivas no autorizadas. Si el
responsable de QA decide lo contrario, usar `-CompileOnly`.

### 5.5 Cobertura instrumentada (limitación real)

```powershell
# Cobertura JVM existente (SÍ disponible):
.\gradlew.bat jacocoDebugTestReport
Get-ChildItem app\build\reports\jacoco\jacocoDebugTestReport
```

**No existe comando válido de cobertura instrumentada**: `app/build.gradle.kts`
no habilita `testCoverageEnabled` para el build type debug, por lo que
`connectedDebugAndroidTest` no genera `.exec` de JaCoCo. No se inventa un task
ni se habilita instrumentación sin autorización (cambiaría `app/build.gradle.kts`).

### 5.6 Capturar logs sanitizados

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\mobile-validation\collect-runtime-evidence.ps1
# Opcional: -LogLines 500 -RequirePhysical
# El script filtra Authorization/Bearer/refreshToken/fcmToken/password/api_key.
```

### 5.7 Compilar Release, verificar firma y preparar runtime Release

```powershell
.\gradlew.bat compileReleaseKotlin assembleRelease
# Sin credenciales: el APK se genera SIN firma oficial (build verificado, no publicable).
# Con credenciales, el operador las inyecta como variables de entorno en su sesión,
# NUNCA pegándolas en la terminal ni en el repositorio:
#   THEHOUSE_KEYSTORE_PATH, THEHOUSE_KEYSTORE_PASSWORD, THEHOUSE_KEY_ALIAS, THEHOUSE_KEY_PASSWORD
# Verificación sin imprimir secretos:
.\gradlew.bat :app:signingReport
```

Regla: no se modifica el keystore oficial, no se firma ni publica automáticamente;
la validación runtime Release queda **RUNTIME_PENDING** hasta que el responsable
proporcione el artefacto firmado y el dispositivo.

## 6. Matriz final de escenarios pendientes (ejecutable por el responsable de QA)

Leyenda: `LOCAL` = fixtures/pruebasJVM; `EMULADOR` = dispositivo virtual;
`FÍSICO` = dispositivo físico; `BACKEND` = dependiente de servicio; `PROD` = operación
productiva autorizada (solo por humano, nunca por el agente).

| # | Escenario | Entorno | Estado previo | Acción pendiente |
|---|---|---|---|---|
| 1 | Activación con cuenta nueva | EMULADOR/FÍSICO + BACKEND | Parcial (UD3 creado) | Repetir con cuenta de prueba nueva (sin credenciales en repo) |
| 2 | Creación y edición de habitaciones | FÍSICO + BACKEND | Certificado (UD3, stats) | No repetir salvo regresión |
| 3 | Fotografía de edificio | FÍSICO + BACKEND | Implementado, sin validación visual final | Validar subida y moderación |
| 4 | Fotografías de habitación | FÍSICO + BACKEND | Implementado | Validar galería y borrado |
| 5 | Carga documental autorizada | FÍSICO + BACKEND | Implementado (PDF/JPEG/PNG) | Validar con archivo de prueba autorizado |
| 6 | Moderación de texto | BACKEND | Implementado 422/503 | Verificar mensaje Spanish y conservación de texto |
| 7 | Moderación de imágenes | BACKEND | Implementado | Verificar rechazo y reintento |
| 8 | Envío a revisión | FÍSICO + BACKEND | Implementado | Confirmar transición de estado |
| 9 | Publicación | FÍSICO + BACKEND | Guía implementada | Verificar `canPublish` y pasos |
| 10 | Preguntas rápidas | FÍSICO + BACKEND | Catálogo implementado | Verificar 7 preguntas |
| 11 | Comunicación bilateral | FÍSICO + BACKEND | Implementado | Verificar conversación y límite 1000 |
| 12 | Calendario del arrendador | FÍSICO + BACKEND | Implementado | Verificar rango 2 h–60 días |
| 13 | Confirmar visita | FÍSICO + BACKEND | Implementado | Confirmar endpoint real |
| 14 | Reprogramar visita | FÍSICO + BACKEND | Implementado | Confirmar payload |
| 15 | Cancelar visita | FÍSICO + BACKEND | Implementado (solo confirmadas) | Verificar regla |
| 16 | Convenio | FÍSICO + BACKEND | 9 endpoints funcionales | Verificar flujo completo |
| 17 | Código de aceptación | FÍSICO + BACKEND | Implementado | Verificar cierre |
| 18 | Arrendamiento activo | BACKEND | Implementado | Verificar estado |
| 19 | Finalización | BACKEND | Implementado | Verificar estado final |
| 20 | Recepción FCM real | FÍSICO + BACKEND | **EXTERNAL_BLOCKER** (secreto de servicio) | Requiere despliegue Backend con service account |
| 21 | Navegación desde notificación | EMULADOR | Implementado (tipos NV-20) | Verificar `targetKind=room` / `none` |
| 22 | GPS físico | FÍSICO | PENDING (sin dispositivo) | Verificar «Usar mi ubicación actual». En emulador: Extended Controls → Location → Single point, lat 19.9185 / lng -99.3645 (Pachuca, dentro de 14..33 y -118.5..-86). El valor por defecto del emulador (37.421998333333, -122.084) está fuera de cobertura y debe mostrar el mensaje específico sin reemplazar coordenadas válidas. |
| 23 | Aislamiento visual entre cuentas | EMULADOR/FÍSICO | Código corregido (H-02 + epoch) | Verificar logout→login misma cuenta |
| 24 | GenAI `generatedBy` | BACKEND | `genai` NO certificado | Verificar respuesta real; no afirmar sin evidencia |
| 25 | NV-20 (6 tipos) | BACKEND | Contrato aplicado, despliegue no confirmado | Verificar despliegue productivo |
| 26 | Release firmado | FÍSICO | Sin credenciales de firma | Operador inyecta env; no publicar |

**Evidencia previa conservada y NO repetida:** creación/edición de edificio
(UD3, requestId `248c7019...`), estadísticas, refresh de token, sesión persistente
y eliminación de cuenta (requestId `9d1dc271...`). **No se repite eliminación
productiva de cuentas.** **UD3 no se modifica.**

**Cuentas de prueba:** se identifican por alias internos asignados por el responsable
de QA; **no se incluyen credenciales, correos reales ni contraseñas en este runbook**
ni en el repositorio. Autorizaciones necesarias: acceso a Backend de prueba, permiso
para crear datos de prueba y dispositivo físico autorizado.

---

## 7. Estado final de esta adenda

- **RESULTADO OBJETIVO:** D21-READY-FOR-FINAL-RUNTIME-CERTIFICATION.
- No se declara certificación integral: quedan pendientes ítems de runtime físico,
  FCM real, GenAI `generatedBy`, NV-20 desplegado y Release firmado.
- **NO MERGEAR PR #37.** Sin cambios en Kotlin, pantallas, tema, recursos, Backend,
  GenAI, ML, ONNX ni infra. Costo $0.
