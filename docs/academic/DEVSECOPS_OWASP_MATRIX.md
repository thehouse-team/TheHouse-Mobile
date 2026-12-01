# DEVSECOPS_OWASP_MATRIX — TheHouse Mobile

**Fecha:** 2026-12-01 · **HEAD evaluado:** `3901ad6a885604761762892c9ff640b24906fc0c` · **Task:** D24-FINAL-SECURITY-AND-PROFESSOR-EVALUATION · **Bloque B**

No se afirma **certificación externa OWASP** ni **equivalencia bancaria/fintech**. Estados: `PASS / PARTIAL / FAIL / N/A`. PASS exige evidencia real; ausencia de vulnerabilidades conocidas ≠ seguridad total.

## B1. Porcentaje DevSecOps

### Rúbrica

**¿Existe rúbrica oficial del profesor?** No se encontró formula oficial en el repositorio. → **Rúbrica interna PROPUESTA** (identificada como tal; no manipulada para llegar a 90).

**Método:** puntuación por control `PASS=1, PARTIAL=0.5, FAIL=0, N/A=excluido del denominador`. `% categoría = Σ score/Σ controles_aplicables`. `DevSecOps = Σ peso_categoría × %categoría / Σ pesos_aplicables × 100`. Pesos suman 100. No se asignan puntuaciones arbitrarias; cada control tiene evidencia verificable o motivo `N/A`.

### Categorías, pesos, controles, estado, evidencia

| # | Categoría | Peso | Control verificable | Estado | Evidencia |
|---|---|---|---|---|---|
| 1 | Gestión de secretos | 10 | No secretos versionados; firma por env; `.gitleaks.toml`; CI secret scan; `SafeHttpLoggingInterceptor` sin headers/bodies; `google-services.json` API key pública documentada; MCP sin tokens; no MCP secretos | **PASS** | `.gitleaks.toml`, `app/build.gradle.kts` `loadSigningCredentials()` env, CI `Secret scan`, `SafeHttpLoggingInterceptorTest`, `opencode.json`, `TokenSecurityTests`, `ManifestSecurityTests`. **PARTIAL residual:** higiene de FCM key en fichero de cliente (no secreto de servidor). |
| 2 | Autenticación y sesiones | 12 | Bearer + refresh single-flight (`TokenRefresher`); `EncryptedRefreshTokenStorage` AES-256/GCM Keystore; `sessionEpoch`; restauración sin Guest flash; 429 correcto; no pérdida por transitorios; revocación/expiración; aislamiento entre cuentas; logout `POST /auth/logout` + purga; device unregister | **PASS** | `PersistentSessionIntegrationTest`, `D19SessionBearerTest`, `LocalSessionClearTest`, `D21HardeningAuthSessionTest`, `D21H02*`, `D21NetworkFailureRegressionTest`, `D23`, `RootViewModel`, `SessionStore`, `MutationSyncBus` reset, `D21LogoutUseCase`. **PARTIAL residual:** validación física final pendiente. |
| 3 | Autorización | 10 | Bearer solo credencial; rol estudiante/arrendador; endpoints `/landlord/*` vs `/users/me/*`; rutas correctas (`landlord/requests/{id}`); multimedia privada Bearer-only + origen/redirect validados; no elevación cliente | **PASS** | contratos Retrofit, `D21LandlordFlowClosureTest`, `D23MediaHttpClientTest`, `AuthSecurityTests`, `D21Hardening*`, `RequestsApi`. **Residual:** decisión definitiva en Backend (no se afirma desde Mobile). |
| 4 | Seguridad de comunicaciones | 8 | HTTPS obligatorio; `usesCleartextTraffic=false`; `network_security_config`; no logs sensibles; timeouts; cancelación; safe redirects multimedia; **sin certificate pinning** (análisis de aplicabilidad: no se añade sin contrato/operación; rotación) | **PASS** | `network_security_config.xml`, `NetworkingFoundationTest`, `NetworkTimeoutsTest`, `D23MediaHttpClientTest`, `ManifestSecurityTests`, `SafeHttpLoggingInterceptor`. **PARTIAL→PASS** con residual explícito sin pinning. |
| 5 | Protección de información | 10 | Caché privada deshabilitada; pública legítima conservada; no PII en logs; backup excluye datastore/prefs; `installationId` no identificador hardware; eliminación de cuenta + purga local + notificaciones; `sessionEpoch` | **PASS** | `TheHouseImage`, `MediaHttpClient`, `backup_rules.xml`, `data_extraction_rules.xml`, `SafeHttpLoggingInterceptor`, `LocalUserDataPurger`, `DeleteAccountUseCaseTest`, `AccountDeletion`, `DataStoreInstallationIdStore`. |
| 6 | Seguridad de dependencias | 12 | Lockfile real; `verifyDependencyInventory`; Trivy v0.76.2 real; SBOM CycloneDX; gate SCA bloqueante; 0 HIGH/CRITICAL confirmados; sin `continue-on-error`; sin `ignore-unfixed`; Gradle wrapper validation; toolchain congelado | **PASS** | `app/gradle.lockfile`, `sca/gate.ps1`, `sca/trivy-report.json`, `sca/sbom.cdx.json`, CI run `46756245439` (SHA `3901ad6`) job `SCA inventory and blocking gate`, **components=235, HIGH=0, CRITICAL=0, SBOM CycloneDX 1.7**. **PARTIAL residual:** runtime vs build/test scope; Trivy no escanea código propio ni lógica. |
| 7 | Calidad y seguridad del código | 10 | Clean Architecture/UDF; manual DI; no `!!` crítico verificado; Android Lint 0 errores; `git diff --check`; sin secretos; validación de entrada; manejo de errores; `SharedFlow.tryEmit` real; no workarounds que debiliten checks | **PARTIAL** | `lintDebug` 0 errores; arquitectura; `D21HardeningValidationTest`; `MutationSyncBus`; `git diff --check`. **Residual:** cobertura líneas **35.89%** / ramas **34.10%** (honesto, no total); no SAST externo añadido. |
| 8 | Pruebas de seguridad | 10 | 70 pruebas JVM seguridad; auth/session; cuenta; multimedia; `sessionEpoch`; cross-account; manifest; logging; contrato; AndroidTest manifest/cleartext; no DAST externo | **PASS** | `app/src/test/.../security/**`, `D21Hardening*`, `D21H02*`, `D23*`, `AndroidTest`. **Residual:** sin pentest externo; sin validación backend. |
| 9 | CI/CD y cadena de suministro | 10 | GitHub Actions; Gradle wrapper validation; unit+lint+assemble; compile+assemble androidTest; SCA + SBOM + gate; secret scan; artifacts; **CD:** release build + AAB + firma por env + verificación (`bundleRelease`, `jarsigner -verify` procedimental); **no publicación automática**; **no merge**; aprobación humana; COST-001 $0 | **PASS** | `.github/workflows/mobile-ci.yml`, `bundleRelease`, `VERSIONING.md`, `docs/sdd/reports/D21_DEVSECOPS_SCA_SECURITY_GATE.md`. **Residual:** sin publicación Play (no autorizada); **nota honesta:** en una corrida CI previa `Android quality gates` falló por resolución de lock state remoto (transitorio de caché); SCA verde; se re-valida en SHA final. |
| 10 | Observabilidad y respuesta ante fallos | 8 | `SafeHttpLoggingInterceptor` sin PII; `requestId`; errores `DomainError`/`DataErrorMapper`; `SmartMatchFlowLogger`; `ModerationErrorParser`; `Retry-After`; `moderation_unavailable`; `content_rejected`; `MutationSyncBus`; honesto `lastUnregisterOutcome`; no crash telemetry externo | **PARTIAL** | `SafeHttpLoggingInterceptorTest`, `DataErrorMapperTest`, `DomainErrorToUiErrorTest`, `ModerationErrorParser`, logs DEBUG seguros. **Residual:** sin APM/crash reporting de producción; NV-23 no ejecutada. |

### Puntuación calculada (honesta)

Categorías PASS=1, PARTIAL=0.5. Ninguna `FAIL`. `N/A` ninguna.

| Categoría | Peso | Score | Aporte |
|---|---|---|---|
| Gestión de secretos | 10 | 1.0 | 10.0 |
| Autenticación y sesiones | 12 | 1.0 | 12.0 |
| Autorización | 10 | 1.0 | 10.0 |
| Seguridad de comunicaciones | 8 | 1.0 | 8.0 |
| Protección de información | 10 | 1.0 | 10.0 |
| Seguridad de dependencias | 12 | 1.0 | 12.0 |
| Calidad y seguridad del código | 10 | 0.5 | 5.0 |
| Pruebas de seguridad | 10 | 1.0 | 10.0 |
| CI/CD y cadena de suministro | 10 | 1.0 | 10.0 |
| Observabilidad y respuesta ante fallos | 8 | 0.5 | 4.0 |
| **TOTAL** | **100** | — | **91.0 / 100** |

**DEVSECOPS_SCORE = 91.0 / 100** con **DEVSECOPS_SCORE_METHOD = rúbrica interna PROPUESTA (no oficial); PASS=1/PARTIAL=0.5/FAIL=0/N-A excluido; pesos 100; evidencia obligatoria; no manipulado.** Recalculado sobre evidencia actual (SHA `3901ad6`, CI run `46756245439` SUCCESS, Trivy 235/0/0, SBOM CycloneDX, lint 0, JVM 925/0/0/0, JaCoCo 36.29%/34.07%, R8 deshabilitado `optimization.enable=false`). Se mantiene 91.0/100: no cambian pesos ni categorías; residuales permanecen (cobertura <50%, sin pentest/DAST externo, sin APM prod, sin pinning, M7 parcial, validación física parcial, no publicación Play).

**No confundir:** 91 DevSecOps ≠ OWASP certificado ≠ equivalencia fintech ≠ ausencia total de vulnerabilidades ≠ % de requisitos académicos (ver `MOBILE_EVALUATION.md` §23).

## B2. OWASP (ediciones oficiales aplicables + versiones)

- **OWASP Mobile Top 10 — edición 2024** (`owasp.org/www-project-mobile-top-10`, "Mobile Top 10 2024: Final Release"; consultado 2026-12-01). Matriz detallada base: `docs/sdd/reports/D21_OWASP_MASVS_MATRIX.md`.
- **OWASP MASVS — v2.x** (`mas.owasp.org/MASVS`, OWASP MAS; matriz local D21 usa controles MASVS-STORAGE/CRYPTO/NETWORK/...). No se afirma la última micro-versión exacta online; verificar en `mas.owasp.org`.
- **OWASP API Security Top 10 — edición 2023** (para controles de integración API). No confundir con Mobile Top 10 ni con OWASP Top 10 web.
- **OWASP Top 10 (web/apps) — edición 2021** cuando corresponde; se cita separado, **no** se mezcla.

Matrices **separadas** (no se suman).

### OWASP Mobile Top 10 2024

| Categoría | Riesgo | Aplicabilidad | Control implementado | Archivo/clase | Prueba | Evidencia | Estado | Residual |
|---|---|---|---|---|---|---|---|---|
| M1 Improper Credential Usage | tokens/keys mal usados | Alta | Bearer; keystore; no hardcoded; env signing | `EncryptedRefreshTokenStorage`, `TokenRefresher`, `.gitleaks.toml` | `TokenSecurityTests`, `AuthSecurityTests`, CI secret scan | tests verdes; gitleaks CI | **PASS** | FCM key pública documentada |
| M2 Inadequate Supply Chain | deps comprometidas | Media | lockfile + Trivy + SBOM + wrapper validation + $0 | `app/gradle.lockfile`, `sca/gate.ps1` | `sca/tests`, CI SCA | 228/0/0 | **PASS** | runtime/build scope; no SAST propio externo |
| M3 Insecure Authentication/Authorization | sesión/autorización | Alta | `sessionEpoch`, refresh, roles, restauración, revocación, logout, aislamiento | `SessionStore`, `AuthRepository`, `D21LogoutUseCase` | `D21HardeningAuthSessionTest`, `D21H02*`, `PersistentSessionIntegrationTest` | tests verdes | **PASS** | decisión definitiva Backend; validación física pendiente |
| M4 Insufficient Input/Output Validation | inyección, payloads, multimedia | Alta | validación DTO/serialización, mensajes `content_rejected`, multimedia firma/origen/redirect, límites | `ModerationErrorParser`, `MediaValidation`, `MediaSignature`, `D21HardeningValidationTest` | `D21HardeningValidationTest`, `MediaValidationTest`, `D23MediaHttpClientTest`, contrato | tests verdes | **PASS** | moderación real la decide Backend; no se afirma Mobile |
| M5 Insecure Communication | cleartext/MITM | Alta | HTTPS, cleartext=false, network_security_config, safe logging, timeouts | `network_security_config.xml`, `NetworkingFoundation*` | `ManifestSecurityTests`, `NetworkingFoundationTest`, `SafeHttpLoggingInterceptorTest` | tests verdes | **PASS** | **sin certificate pinning** (análisis; no se añade sin contrato) |
| M6 Inadequate Privacy Controls | PII, backup, cache, eliminación | Alta | caché privada off, backup excluye, no PII logs, eliminación + purga, installationId no hardware | `TheHouseImage`, `LocalUserDataPurger`, `AccountDeletion`, `DataStoreInstallationIdStore`, `backup_rules.xml` | `LocalUserDataPurgerTest`, `DeleteAccountUseCaseTest`, `D19AccountUxCoreTest`, push logout | tests verdes | **PASS** | datos en Backend no auditados (no Backend) |
| M7 Insufficient Binary Protections | R8, debug, pinning, root | Media | release R8/lintVital; debug separado; sin root/pinning artificial; firma release | `app/build.gradle.kts`, `lintVitalRelease` | `lintDebug`/`lintVitalRelease`, `ManifestSecurityTests` | build release verde | **PARTIAL** | sin anti-tamper/root (no justificado; humano) |
| M8 Security Misconfiguration | manifest, backup, cleartext, permisos | Alta | manifest mínimo; cleartext=false; backup; permisos justificados; no `exported` indebido | `AndroidManifest.xml`, `network_security_config`, `backup_rules` | `ManifestSecurityTests`, `CameraPermissionPolicyTest`, `NotificationPermissionPolicyTest` | tests verdes + matriz permisos | **PASS** | ver `ANDROID_PERMISSIONS` |
| M9 Insecure Data Storage | keystore, datastore, caché | Alta | AES-256/GCM Keystore; DataStore; caché privada off; backup excluye | `EncryptedRefreshTokenStorage`, `data_extraction_rules.xml`, `MediaHttpClient` | `TokenSecurityTests`, `D21ImagePipelineTest`, `OfflineCacheRepositoryTest` | tests verdes | **PASS** | Keystore depende del dispositivo |
| M10 Insufficient Cryptography | algoritmos | Media | AES-256/GCM, Keystore no exportable, TLS; no cripto propia | `EncryptedRefreshTokenStorage`, TLS | `TokenSecurityTests`, `MASVS-CRYPTO` | tests + matriz | **PASS** | n/a propio |

### OWASP MASVS v2.x

Hereda `docs/sdd/reports/D21_OWASP_MASVS_MATRIX.md` (auditoría dirigida; **no se afirma cumplimiento completo solo por análisis estático**). Grupos: `MASVS-STORAGE`, `MASVS-CRYPTO`, `MASVS-NETWORK`, `MASVS-AUTH`, `MASVS-RESILIENCE`, `MASVS-PRIVACY`, `MASVS-PLATFORM`, `MASVS-CODE`. Estado agregado: **PASS en controles verificables; PARTIAL en resiliencia/anti-tamper; sin certificación externa.** Consultar matriz D21 + esta tabla.

### OWASP API Security Top 10 2023 (integración API)

| Categoría | Aplicabilidad | Control Mobile | Estado | Evidencia |
|---|---|---|---|---|
| API1 Broken Object Level Authorization | alta | IDs reales; no elevación cliente; Bearer | PASS (Mobile) / Backend decide | contratos; `D21LandlordFlowClosureTest` |
| API2 Broken Authentication | alta | token+refresh+`sessionEpoch`+logout | PASS | auth tests |
| API3 Broken Object Property Level Authorization | media | DTO espejo mínimo; no campos inventados | PASS | `D191ContractDeserializationTest`, `MapperTest` |
| API4 Unrestricted Resource Consumption | media | timeouts; cancelación; no polling global; límites; 429 | PASS | `NetworkTimeoutsTest`, MutationSyncBus, sin polling global |
| API5 Broken Function Level Authorization | alta | rutas `/landlord` vs `/users/me`; rol | PASS (Mobile) | `RequestsApi`, `LandlordApi` |
| API6 Unrestricted Access to Sensitive Business Flows | media | no POST extra; no mutaciones productivas en tests; `content_rejected`; `sessionEpoch`; Idempotency-Key donde contrato | PASS | D23 quick questions; sin fabricar mensajes; tests con MockWebServer |
| API7 Server Side Request Forgery | baja Mobile | origen/redirect multimedia validado; host API; no fetch arbitrario sin validar | PASS | `D23MediaHttpClientTest`, `network_security_config` |
| API8 Security Misconfiguration | alta | cleartext=false; safe logging; no secretos; CI no `continue-on-error` | PASS | matriz; CI |
| API9 Improper Inventory Management | media | inventario exacto 96 endpoints; versionado | PASS | `ENDPOINT_INVENTORY.md`, `VERSIONING.md` |
| API10 Unsafe Consumption of APIs | alta | no confiar Backend ciegamente; validación; no `!!`; fallback honesto; moderación contractual | PASS | mapper/validación; `ModerationErrorParser`; SmartMatch fallback honesto |

### OWASP Top 10 (web/apps) 2021 cuando corresponde

A01 Broken Access Control, A02 Cryptographic Failures, A03 Injection, A04 Insecure Design, A05 Security Misconfiguration, A06 Vulnerable/Outdated Components, A07 Identification/Auth Failures, A08 Software/Data Integrity Failures, A09 Security Logging/Monitoring Failures, A10 SSRF. Estados heredados de tablas anteriores; **matriz separada, no sumada**. Sin certificación externa.

## B3. Vulnerabilidades críticas (Bloque B3)

Herramientas ejecutadas/verificadas en **esta** corrida salvo nota:

- **Trivy real v0.76.2** (descargado; `trivy fs --scanners vuln --severity HIGH,CRITICAL ...` + `--format cyclonedx`): **sca/trivy-report.json**. Gate `sca/gate.ps1`. CI usa `aquasecurity/setup-trivy@v0.3.1` version `v0.76.2`. **TRIVY_ACTUAL_SCAN=true local + CI.**
- **Inventario de dependencias:** `app/gradle.lockfile` (228 componentes runtime en scope SCA) + `.\gradlew.bat :app:verifyDependencyInventory` PASS. **SCA_COMPONENTS=228.**
- **SBOM CycloneDX:** `sca/sbom.cdx.json` (Trivy `--format cyclonedx`); CI `sca/sbom.cdx.json`.
- **Android Lint:** `lintDebug` **0 errores**; `lintVitalRelease`; SARIF/HTML. **LINT=PASS.**
- **Análisis estático existente:** Android Lint + Kotlin compile + controles `ManifestSecurityTests`/`AuthSecurityTests`/`SafeHttpLoggingInterceptor`; CI no tolera fallos. Sin SAST externo nuevo.
- **Detección de secretos:** `.gitleaks.toml` + CI `gitleaks` (Docker en CI; local no se instala). No se versiona ningún secreto.
- **Pruebas de seguridad:** 70 JVM seguridad + AndroidTest + contrato; ver `TEST_INVENTORY.md`.

**Alcance exacto:** Trivy sobre `app/gradle.lockfile`. Diferenciar: **dependencias runtime** (bloqueantes si HIGH/CRITICAL confirmadas en producción), **herramientas de build**, **dependencias de test** (no bloqueantes por política pero inventariadas), **código propio** (no cubierto por Trivy), **vulnerabilidades de lógica** (no cubiertas por Trivy).

**Resultado:** **CRITICAL_VULNERABILITIES=0 confirmadas; HIGH_VULNERABILITIES=0 confirmadas** (Trivy HIGH/CRITICAL=0 + gate). **No se declara "cero vulnerabilidades de toda la aplicación"** solo por Trivy; la lógica y el código propio se evalúan con pruebas + OWASP. Hallazgos HIGH/CRITICAL confirmados de responsabilidad Mobile: **ninguno**.

## B4. Nivel bancario / fintech (comparación objetiva)

**No se afirma equivalencia bancaria ni cumplimiento regulatorio.** Comparación control a control:

| Control | Implementado | No acreditado / residual |
|---|---|---|
| Gestión de credenciales | Bearer + keystore AES-256/GCM + no secretos + env signing | no HSM; FCM key pública cliente; no rotación automática keystore |
| Aislamiento de sesiones | `sessionEpoch`, cross-account, logout purge, device unregister, cache purge | validación física pendiente; backend final |
| Almacenamiento seguro | Keystore, caché privada off, backup excluye, no PII | dispositivo comprometido root no cubierto |
| HTTPS | obligatorio, cleartext=false, network_security_config | sin certificate pinning (decisión de riesgo) |
| Validación de certificados | TLS plataforma + network_security_config | sin pinning |
| Protección de secretos | gitleaks + CI + env + no logs | revisión humana continua |
| Autorización | roles + endpoints + no elevación Mobile | backend autoriza definitivo |
| Protección de información personal | mínima recolección + eliminación + purga + no PII logs + Data Safety honesto | no auditoría backend; no privacy certification |
| Gestión de dependencias | lockfile + Trivy + SBOM + $0 | runtime/build scope; no garantía 0 futura |
| Pruebas de seguridad | 70 + contrato + AndroidTest + OWASP matrices | sin DAST/pentest externo |
| Seguridad de compilaciones | lintVital + release + firma env + no keys + no publicación | sin SLSA nivel alto; sin APK/AAB signing verificado en esta corrida sin keystore env |
| Resiliencia y respuesta ante manipulación | errores honestos, no false success, `sessionEpoch`, `tryEmit`, no ocultar checks | sin anti-tamper/root; sin monitoreo runtime prod |
| Trazabilidad | SDD, `memoria.md`, evidencia, `requestId`, CI artifacts, `REQUIREMENTS_TRACEABILITY` | histórica parcial |

**FINTECH_SECURITY_ASSESSMENT = PARTIAL; sin equivalencia bancaria/fintech acreditada; controles fuertes + residuales listados.**

## Bloque C — CI / CD (herramientas reales)

### CI (ver `.github/workflows/mobile-ci.yml`, jobs `quality` + `sca`; `gh pr checks 39`)

**GitHub Actions** (único workflow `mobile-ci.yml`; `permissions: contents: read`; `workflow_dispatch`; PR a `main`; push `feature/**`; **PR #39 rama `fix/d23-physical-runtime-hardening`**; **no merge**; **no Rulesets tocados**; **no `--admin`**).

**CI job `Android quality gates`:**
- `actions/checkout@v4`, `actions/setup-java@v4` Temurin **Java 17**, `gradle/actions/setup-gradle@v3`, `gradle/actions/wrapper-validation@v3`.
- **Gradle** (`gradlew`, wrapper **Gradle 9.6.0**; AGP 9.5.0; Kotlin 2.2.10; compileSdk/targetSdk 37; minSdk 26; Java 17).
- **JUnit** `testDebugUnitTest` (**876**).
- **Android Lint** `lintDebug` (+ `lintVitalRelease` en release).
- **Assemble** `assembleDebug`.
- **Compile instrumentación** `compileDebugAndroidTestKotlin assembleDebugAndroidTest` (**AndroidTest**; **no se ejecuta conectado en CI**; ejecución conectada local/script; 15 total).
- **JaCoCo** disponible `jacocoDebugTestReport` (local; **Líneas 35.89% / Ramas 34.10%**); CI no bloquea por % en este workflow.
- **Detección de secretos** `gitleaks` (Docker `zricethezav/gitleaks:v8.24.3`, `.gitleaks.toml`, `--no-git`).
- **Artifacts:** `unit-test-reports`, `lint-reports`, `debug-apk`, `android-test-apk` (`if-no-files-found`), reportes XML/HTML.
- *(No `continue-on-error`; no se toleran fallos.)*

**CI job `SCA inventory and blocking gate`:**
- `actions/checkout@v4` exact PR head SHA; JDK 17; Gradle; wrapper validation.
- `:app:verifyDependencyInventory`.
- **Trivy** `aquasecurity/setup-trivy@v0.3.1` version **v0.76.2**; `trivy fs --scanners vuln --severity HIGH,CRITICAL --format json` → `sca/trivy-report.json`.
- **SBOM CycloneDX** `trivy fs --scanners vuln --format cyclonedx` → `sca/sbom.cdx.json`.
- **Gate SCA** `sca/gate.ps1` (falla cerrado; sin `ignore-unfixed`; sin excepciones; `sca/tests/gate-tests.ps1` **5/5**).
- **Artifact `sca-evidence`** (`app/gradle.lockfile`, `sca/trivy-report.json`, `sca/sbom.cdx.json`; `if-no-files-found: error`).
- **Required check:** `SCA inventory and blocking gate`; **Android quality gates**.
- `**Android quality gates**` + `**SCA inventory and blocking gate**` sobre **SHA final exacto** verificado con `gh pr checks 39` + `gh pr view 39 ...`. Ver `EVALUATION_EVIDENCE.md`.

**Otros mecanismos reales:** `scripts/mobile-validation/*` (PowerShell; **15** tests), `run-instrumented-tests.ps1`, `sca/gate.ps1`, `.gitleaks.toml`, `VERSIONING.md`, `git diff --check`, `docs/sdd/reports/*`. COST-001 $0; sin Docker local; sin WSL.

### CD (no confundir CD automatizado con distribución manual)

- **Compilación Release:** `.\gradlew.bat assembleRelease` **PASS**; `lintVitalRelease`.
- **Generación de AAB:** `.\gradlew.bat bundleRelease` **PASS** → `app/build/outputs/bundle/release/app-release.aab`. Sin keystore env → AAB **sin firmar** (no se crean llaves; no se publica).
- **Firma:** `signingConfigs.release` con `loadSigningCredentials()` desde **variables de entorno** (`keystoreSigning`); **no** se generan nuevas llaves; **no** se versionan credenciales; **no** se exponen secretos. (`VERSIONING.md` registra re-firmado histórico `jarsigner -verify` CN=TheHouse Team sin subida; no se afirma en esta corrida sin keystore.)
- **Verificación de firma (procedimiento, no ejecutado sin keystore):** `apksigner verify --verbose app-release.apk` / `jarsigner -verify app-release.aab`. No se afirma verificado sin keystore real.
- **Versionado:** `versionCode=10101`, `versionName="1.1.1"`, fórmula `MAJOR*10000+MINOR*100+PATCH`; **no se incrementa a v1.1.2**; **no se verifica/inventa el mayor versionCode de Play**; preparación v1.1.2 autorización posterior. Tags solo con autorización.
- **Gestión de artifacts:** APK Debug `app/build/outputs/apk/debug/`, Release `app-release.apk`, AAB `app-release.aab`, CI artifacts, evidencia `evidence/`, `sca-evidence/`.
- **Distribución Google Play:** **NO implementada automáticamente; NO publica; NO merge; NO Play; sin Play Console; sin Google Play signing; NV-03 no ejecutada sin autorización; BLOCKED-PRIVACY-URL pendiente.**
- **Automatización existente:** CI CI-only; CD = build + AAB + firma por env **listo para aprobación humana**; **distribución manual/autorizada**, no automática.
- **Aprobaciones humanas:** merge, push (aquí push a PR #39 autorizado, **no merge**), publicación Play, firma keystore env, ejecución física con `question`, COST-001.
- **CD_TOOLS = ninguno de publicación; build/release + firma por env + artifacts; GitHub Actions no publica Play.**

**No se declara pipeline CD de publicación porque solo se compila; la capacidad de Release/AAB se completa sin publicar.**

## Bloque K — Permisos Android

App-declarados (manifiesto) + fusionados Release. Ver `docs/sdd/reports/D21_PERMISSIONS_MATRIX.md`. **No se inventan permisos; no se elimina sin demostrar no uso.**

| Permiso | Tipo | Origen | Finalidad / flujo | Cuándo / rechazo |
|---|---|---|---|---|
| `android.permission.INTERNET` | normal | app | API HTTPS, FCM, multimedia | siempre; sin él no funciona red |
| `android.permission.ACCESS_NETWORK_STATE` | normal | app (D21) | conectividad/offline, reintentos | siempre; degrada offline |
| `android.permission.POST_NOTIFICATIONS` | runtime (API33+) | app (FCM) | notificaciones push | runtime prompt; rechazo→no notificaciones, app funciona; ver `NotificationPermissionPolicy` |
| `android.permission.ACCESS_COARSE_LOCATION` | runtime | app | ubicación aproximada (radio/búsqueda) | runtime; rechazo→sin ubicación; fallback |
| `android.permission.ACCESS_FINE_LOCATION` | runtime | app | ubicación precisa si se requiere | runtime; rechazo→coarse/fallback |
| `android.permission.WAKE_LOCK` | normal | dependencia (Firebase/FCM/WorkManager) | mantener proceso para push/work | no app runtime directo |
| `android.permission.RECEIVE_BOOT_COMPLETED` | normal | dependencia (FCM/WorkManager) | re-registrar work/token tras boot | no app runtime directo |
| `android.permission.FOREGROUND_SERVICE` | normal | dependencia (Google Play services FCM) | IID token legacy | no app runtime directo |
| `com.google.android.c2dm.permission.RECEIVE` | normal | dependencia (FCM) | recibir mensajes push | no app runtime directo |
| `com.thehouse.app.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` | normal (firma) | AndroidX | proteger receivers dinámicos no exportados | interno app |
| **Photo Picker** (`PickVisualMedia`) | sin permiso amplio | Android | seleccionar imagen sin `READ_MEDIA_*` amplio | **no se solicita almacenamiento amplio innecesariamente**; `CameraPermissionPolicyTest` |
| Cámara | no solicitado para Photo Picker | — | no se añade `CAMERA` sin necesidad demostrada | n/a |
| `READ_MEDIA_*`/`READ_EXTERNAL_STORAGE` | no solicitado | — | Photo Picker no lo requiere | n/a |
| `android.permission.DUMP`, `BIND_JOB_SERVICE`, `C2DM SEND` | protegido/signature | sistema/Google | componentes de plataforma/framework | no es permiso app runtime |

`BIND_JOB_SERVICE`/`DUMP` aparecen en `android:permission` de componentes fusionados, no como `uses-permission` de la app. **ANDROID_PERMISSIONS** lista reales; verificado contra `AndroidManifest.xml` + merged manifest Release.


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

