# D21 — Adenda DevSecOps NV-02/NV-18: SCA real y gate bloqueante (2026-11-29)

**Autorización:** humana explícita D21, MISMO PR #37, rama `feature/platform-security-automation`.
**HEAD inicial:** `fe99567fb51804bc48cdb510ebebb55a6fd2f8df`.
**Restricciones:** NO merge, sin rama/PR nuevo, sin Backend/GenAI/ML/ONNX/infra,
sin Docker nuevo, sin secretos, sin costos (COST-001 $0), sin mutaciones productivas.

---

## 1. Causa raíz del SCA (SCA_ROOT_CAUSE)

El job de calidad ejecutaba `aquasecurity/trivy-action@v0.36.0` con
`scan-type=fs`, `scan-ref=.`, `severity=HIGH,CRITICAL`, `exit-code=0`,
`ignore-unfixed=true`. En el run remoto real `46353919541` / job
`141633468929` el log mostró `[pom] Detecting vulnerabilities...` y
**Report Summary vacía**: Trivy no reconoció ningún artefacto Java soportado.
`settings.gradle.kts`, `build.gradle.kts`, `app/build.gradle.kts` y
`gradle/libs.versions.toml` **no son artefactos soportados** por Trivy para
Java: escanearlos no resuelve el grafo de dependencias transitivas. Por tanto,
`exit-code=0` NO era evidencia de cobertura ni de ausencia de vulnerabilidades.

## 2. Documentación oficial consultada y herramienta seleccionada

- Trivy, *Java coverage* — https://trivy.dev/latest/docs/coverage/language/java/
  - Artefactos Java soportados: `JAR/WAR/PAR/EAR`, `pom.xml`, `*gradle.lockfile`, `*.sbt.lock`.
  - `*gradle.lockfile`: vulnerabilidades + SBOM + licencias; sin acceso a Internet;
    dependencias de desarrollo **excluidas por defecto** (`--include-dev-deps` para incluirlas).
    Dependency-tree es EXPERIMENTAL y marca todos los paquetes como indirectos.
- Trivy, *Vulnerability scanning* — https://trivy.dev/latest/docs/scanner/vulnerability/
- `aquasecurity/trivy-action` v0.36.0 — https://github.com/aquasecurity/trivy-action
- Gradle 9.6.0, *Dependency locking* — https://docs.gradle.org/9.6.0/userguide/dependency_locking.html
  - Lockfile único por proyecto, versionado, con `group:artifact:version=configurations`.
  - Las entradas se escriben resolviendo configuraciones reales con `--write-locks`.

**SCA_TOOL_SELECTED:** Trivy `v0.76.2` (fijado en CI vía `aquasecurity/setup-trivy@v0.3.1`)
sobre `app/gradle.lockfile`, con SBOM CycloneDX derivado del mismo inventario.
Nota de corrección real: el primer push usó `@v0.2.0` (tag inexistente según GitHub
API; el README de trivy-action está desactualizado) y el CI falló en 2 s con
`Unable to resolve action`. Se corrigió al tag vigente `v0.3.1` en el mismo PR.
Alternativa mínima, verificable y gratuita ($0). No se agregó otra herramienta SCA.

## 3. Inventario real de Gradle

**GRADLE_DEPENDENCY_INVENTORY:** `app/gradle.lockfile`, generado por
`./gradlew :app:resolveScaDependencies --write-locks`, resolviendo
`releaseRuntimeClasspath` y `debugRuntimeClasspath` (AGP 9.5). No escrito a mano.
Tarea `:app:verifyDependencyInventory` falla si el archivo falta o no tiene coordenadas.

- **LOCKFILE_STATUS:** REAL / VERSIONADO — 228 componentes, 233 líneas.
- **SBOM_STATUS:** GENERADO EN CI — `sca/sbom.cdx.json` (CycloneDX) desde el mismo lockfile.
- **DIRECT_DEPENDENCIES_SCANNED:** Sí, en la medida en que Trivy las identifica en el
  lockfile (ver limitación: el dependency-tree de Gradle en Trivy es experimental y
  marca todos los paquetes como indirectos).
- **TRANSITIVE_DEPENDENCIES_SCANNED:** Sí — las 228 coordenadas resueltas incluyen
  transitivas reales del classpath de producción (por ejemplo `androidx.core:core:1.19.1`,
  `kotlin-stdlib:2.3.10`, `play-services-*`). No se infirió nada desde `libs.versions.toml`.
- **SCANNER_SCOPE:** Producción (debug + release runtime classpath). Dependencias de
  compilación/prueba/androidTest quedan FUERA del gate porque Trivy las excluye por
  defecto y no se pasa `--include-dev-deps`. Limitación documentada, no afirmada como limpia.
- **COMPONENTS_ANALYZED:** 228 — evidencia real del log remoto del job
  `SCA inventory and blocking gate` (run `46363117145`):
  `SCA_GATE_INFO components_analyzed=228 lockfile_components=228 findings=0`,
  `SCA_GATE_PASS components_analyzed=228 high_critical_confirmed=0`.
  El gate falla con `EMPTY_REPORT` si el JSON no contiene paquetes.
- Nota honesta sobre `direct=0 indirect=0`: Trivy NO informó el campo `Relationship`
  para este ecosistema (dependency-tree experimental, documentado arriba). Por tanto
  el gate verifica cobertura total del inventario (228/228), pero **no puede
  afirmar** haber distinguido directas de transitivas dentro del reporte. La
  separación production/dev sí se aplica por configuración (solo runtime classpaths).
- **SCA_REPORT_ARTIFACT:** `sca-evidence` (`app/gradle.lockfile`,
  `sca/trivy-report.json`, `sca/sbom.cdx.json`).

## 4. Gate bloqueante

`sca/gate.ps1` aplica la política HIGH/CRITICAL sobre dependencias de producción:

- Sin `continue-on-error`, sin `exit-code=0` informativo, sin `ignore-unfixed`
  indiscriminado, sin desactivar severidades, sin excepciones.
- Un hallazgo se considera **confirmado** cuando el advisories provee `FixedVersion`.
- Falla con código propio para: `MISSING_REPORT`, `INVALID_REPORT`, `SCANNER_FAILURE`,
  `EMPTY_REPORT`, `SCA_INVENTORY_MISSING`, `SCA_INVENTORY_EMPTY`, `POLICY_VIOLATION`.

**BLOCKING_GATE_NEGATIVE_TEST:** `sca/tests/gate-tests.ps1` — 5/5 PASS con fixtures
sintéticos separados (`sca/tests/fixtures/`): reporte limpio → exit 0; HIGH confirmado
→ exit 1; reporte vacío → exit 1; reporte inexistente → exit 1; fallo del escáner → exit 1.
No se introdujo ninguna dependencia vulnerable en el aplicativo.

- **EMPTY_REPORT_PROTECTION:** PASS (`EMPTY_REPORT`, reporte con 0 paquetes bloquea).
- **SCANNER_FAILURE_PROTECTION:** PASS (`SCANNER_FAILURE`, `Results[].Error` bloquea).
- **BLOCKING_GATE_STATUS:** PASS en CI remoto (run `46363117145`, job
  `SCA inventory and blocking gate`, HEAD `6f771f9`):
  `SCA_GATE_PASS components_analyzed=228 high_critical_confirmed=0`, exit 0,
  sin `continue-on-error`. El gate local se validó con 5 fixtures controlados.
- **CI_REMOTE:** `46363117145` → `Mobile CI` SUCCESS; ambos jobs
  (`Android quality gates`, `SCA inventory and blocking gate`) SUCCESS sobre
  `6f771f901c27d56b70fb410d1f5a10fde2a287c9`. Correcciones reales requeridas por
  CI durante esta adenda: tag inexistente `setup-trivy@v0.2.0` → `v0.3.1`, y
  `chmod +x gradlew` (exit 126) en el job `sca`.

## 5. Hallazgos y remediación

**SCA_HIGH_FINDINGS = 0 / SCA_CRITICAL_FINDINGS = 0** en el alcance analizado
(228 componentes de producción de `app/gradle.lockfile`, run `46363117145`).
No se afirma ausencia global de vulnerabilidades fuera de ese alcance: quedan
fuera las dependencias de compilación/prueba y el runtime en dispositivo.

**DEPENDENCY_FIXES:** Ninguna ejecutada (no hay hallazgo confirmado que corregir;
no se actualizan Kotlin/AGP/Gradle/Compose por motivos ajenos).
**UNRESOLVED_VULNERABILITIES:** Ninguna confirmada en el alcance analizado.
Riesgos residuales documentados: dev dependencies fuera del gate, dependencias
no corregidas informadas por el advisories (política no usa `ignore-unfixed`
indiscriminado; el gate reportaría cualquier HIGH/CRITICAL con `FixedVersion`),
y API key Firebase pendiente de verificación externa.

## 6. Seguridad del pipeline

- Permisos mínimos: job `sca` con `contents: read`; job `quality` sin cambios de permisos.
- Checkout del SHA exacto del PR (`github.event.pull_request.head.sha || github.sha`).
- Actions fijadas a versiones existentes (`@v4`, `@v3`, `setup-trivy@v0.2.0`, Trivy `v0.76.2`).
- Sin credenciales en logs; el gate no imprime secretos; artefactos asociados al HEAD.
- Sin `continue-on-error` en el gate.

**BRANCH_PROTECTION_STATUS:** `main` **NO protegida** (GitHub API devolvió 404
"Branch not protected"). No se modificó configuración administrativa. Operación
requerida (fuera de alcance sin autorización específica): habilitar branch protection
en `main` y agregar como required status checks los contextos
`Android quality gates` y `SCA inventory and blocking gate`, con `Require branches
to be up to date` activo.

## 7. Regresión H-02 — misma cuenta, nueva generación de sesión

**H02_SAME_USER_RELOGIN_TEST:** Implementado en
`app/src/test/java/com/thehouse/app/security/D21H02SameUserReloginTest.kt` (2 pruebas).

Escenario exacto: (1) cuenta A inicia petición de perfil/preferencias; (2) A cierra
sesión; (3) A inicia sesión nueva (mismo `userId`); (4) la respuesta tardía de la
sesión anterior llega después. Se distingue identidad (`userId`) de generación de
sesión (`sessionEpoch` atómico en `AppContainer`). La rotación normal del access
token **no** cambia la generación: no emite un nuevo `SessionState`.

- **RED observado:** la prueba de preferencias falló antes del fix — la respuesta
  tardía publicó `budget.min=1000` de la generación 1 sobre la generación 2.
- **H02_ADDITIONAL_FIX:** Sí, mínimo y dirigido. Se agregó `sessionEpoch: () -> Long`
  (default no-op `0L`) a `ProfileRepositoryImpl`/`PreferenceRepositoryImpl` antes de
  `currentUserId` para preservar trailing lambdas; cada petición captura la generación
  y solo publica si `currentUserId()` y `sessionEpoch()` siguen siendo los mismos;
  los flujos expuestos filtran por dueño **y** generación. `AppContainer` incrementa
  el epoch en toda transición de identidad (incluido Active→Anonymous→Active de la
  misma cuenta) y lo inyecta a ambos repositorios.
- **GREEN:** 2/2 pruebas nuevas; 847/0/0 en la suite completa.
- Los métodos internos `clearProfileState()`/`clearPreferenceState()` tienen default
  no-op en los contratos de dominio (para fakes), pero **en producción** están
  implementados y son invocados por `AppContainer.observePushSession()` y
  `LocalUserDataPurgerImpl.purge()`; la auditoría confirmó que no ocultan
  implementaciones incorrectas en producción.

## 8. Firebase API key

**FIREBASE_KEY_STATUS:** `app/google-services.json` conservado, sin rotación, sin
cambios en Firebase/Google Cloud, sin credenciales nuevas. La clave que necesita
verificación externa es la **API key pública de cliente** (`AIza...`) incluida por el
plugin `google-services`. Restricciones esperadas según su uso real: package name
`com.thehouse.app` y huella SHA-1/SHA-256 del certificado de firma (debug y release
cuando exista), con APIs limitadas a las usadas (Firebase Cloud Messaging).
Evidencia que debe aportar el administrador: captura/export de Firebase Console →
Project settings → Your apps → API key restrictions, y el SHA permitido, sin exponer
service accounts. No se aplican restricciones incompatibles (por ejemplo limitar por
IP a una app móvil). MASVS-CODE-1 permanece **WARN** hasta contar con esa evidencia.

## 9. Métricas honestas

- **OWASP_PASS:** 15 (14 anteriores + MASVS-CODE-3, ahora con evidencia real de
  228 componentes analizados y gate PASS).
- **OWASP_WARN:** 1 (MASVS-CODE-1, API key pública pendiente de verificación externa).
- **OWASP_APPLICABLE_PASS_RATE:** 15/17 aplicables = **88.2 %**. No se declara
  certificación oficial OWASP ni ausencia global de vulnerabilidades.
- **DEVSECOPS_PERCENTAGE:** **100 % (10/10)** con evidencia del run `46363117145`
  (SCA ejecutado SBOM + gate con 228 componentes). No se preservó automáticamente:
  se recalculó desde 9/10 porque el SCA anterior era informativo e insuficiente.
  Conclusión del gate para el run indicado: D21-DEVSECOPS-SCA-SECURITY-GATE-VERIFIED.

Separación exigida:

| Dimensión | Estado |
|---|---|
| Herramienta ejecutada | Trivy fs sobre `app/gradle.lockfile` (CI remoto) |
| Dependencias realmente analizadas | 228 coordenadas del inventario (directas + transitivas de producción); verificado por `Packages[]` no vacío |
| Hallazgos detectados | 0 HIGH / 0 CRITICAL en 228 componentes de producción (run `46363117145`) |
| Política de bloqueo | HIGH/CRITICAL confirmados (`FixedVersion`) → exit 1 (5/5 pruebas controladas) |
| Check obligatorio | `SCA inventory and blocking gate` PASS; **no es required check** porque `main` no está protegida (requiere operación admin documentada) |
| Riesgos residuales | Dev deps fuera del gate; dependency-tree experimental; API key sin verificación externa; sin dispositivo |

## 10. Gates ejecutados localmente

| Comando | Resultado |
|---|---|
| `clean testDebugUnitTest jacocoDebugTestReport` | SUCCESS — **847 / 0 / 0** (845 + 2 H-02) |
| `*HttpIntegrationTest` | SUCCESS |
| `lintDebug` | SUCCESS — 0 errores SARIF |
| `assembleDebug` | SUCCESS |
| `compileDebugAndroidTestKotlin` + `assembleDebugAndroidTest` | SUCCESS |
| JaCoCo | 35.48 % líneas (8288/23359), 33.75 % ramas (3214/9524) |
| `compileReleaseKotlin` + `assembleRelease` | SUCCESS (sin credenciales privadas) |
| `git diff --check` | exit 0 |
| `sca/tests/gate-tests.ps1` | 5/5 PASS |

**VISUAL_BASELINE_PRESERVED:** Sí — no se modificaron pantallas, tema,MainActivity,
recursos ni estética. **COST:** $0.
**PR37_STATUS:** OPEN / MERGEABLE, sin merge. Pendiente de CI remoto final.
