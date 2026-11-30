# D21 — Matriz OWASP MASVS (auditoría dirigida)

Metodología: análisis estático dirigido + revisión de contratos + pruebas locales reales. No se afirma cumplimiento completo de MASVS solo por análisis estático.

| Control | Aplicabilidad | Evidencia | Resultado | Hallazgo | Severidad | Corrección D21 | Riesgo residual |
|---|---|---|---|---|---|---|---|
| MASVS-STORAGE-1 (tokens) | Sí | `EncryptedRefreshTokenStorage.kt`: AES-256/GCM, Keystore no exportable, IV 12B, tag 128b, DataStore Base64 | PASS | Ninguno | — | — | Bajo: depende de Keystore del dispositivo |
| MASVS-STORAGE-2 (backup) | Sí | `backup_rules.xml`/`data_extraction_rules.xml` excluyen `datastore/` y `sharedpref` | PASS | Ninguno | — | — | Bajo |
| MASVS-STORAGE-3 (installationId) | Sí | `DataStoreInstallationIdStore`: UUID D en DataStore no sensible; sin IMEI/MAC/AndroidId | PASS | No existía | Medio | Implementado | Bajo; se pierde al reinstalar (documentado) |
| MASVS-CRYPTO-1 (TLS) | Sí | `network_security_config.xml`: cleartext=false global y por dominio; Retrofactory exige `https://` | PASS | Ninguno | — | — | Sin pinning: rotación no requiere release |
| MASVS-NETWORK-1 (HTTPS) | Sí | BuildConfig `API_BASE_URL` HTTPS productivo | PASS | Ninguno | — | — | — |
| MASVS-NETWORK-2 (logging) | Sí | `SafeHttpLoggingInterceptor`: método + path saneado + status + requestId; sin headers/bodies/query | PASS | Ninguno | — | — | — |
| MASVS-AUTH-1 (sesión persistente) | Sí | `TokenRefresher` single-flight (monitor JVM), 401/403 tipados, refresh rotado cifrado | PASS | Ninguno | — | — | Medio: refresh revocado depende del Backend |
| MASVS-AUTH-2 (logout) | Sí | `D21LogoutUseCase`: DELETE devices antes de revocar; `finally` purga y aísla cuenta | PASS | Sin desvinculación remota | Alto | Implementado con outcome real | Si DELETE falla queda dispositivo remoto; **no se afirma eliminado** |
| MASVS-AUTH-3 (separación de cuentas) | Sí | Adenda H-02: guard de identidad (userId, nunca token) en `ProfileRepositoryImpl`/`PreferenceRepositoryImpl` + invalidación central en `AppContainer.observePushSession()` y `LocalUserDataPurgerImpl`; `clearProfileState`/`clearPreferenceState`; 12 pruebas RED→GREEN | PASS | H-02: perfil/preferencias de A sobrevivían al cambio a B | Alto | Corregido (ver `D21_H02_CROSS_ACCOUNT_ISOLATION.md`) | Bajo: estados de ViewModel/ETag se benefician de `popUpTo(0)`; sin dispositivo para verificar runtime |
| MASVS-AUTHZ-1 (BOLA) | Sí | DELETE Backend con scope userId+installationId (verificado); Mobile envía installationId propio | PASS | Ninguno en Mobile | — | — | Backend 404 para ajeno |
| MASVS-PLATFORM-1 (exported) | Sí | Solo MainActivity exported con MAIN/LAUNCHER; FCM service exported=false | PASS | Ninguno | — | — | — |
| MASVS-PLATFORM-2 (deep links) | Sí | Sin ACTION_VIEW/BROWSABLE; allowlist de `NotificationTargetKind` + regex SAFE_ID + rutas tipadas | PASS | Ninguno | — | — | — |
| MASVS-PLATFORM-3 (permisos) | Sí | Matriz `D21_PERMISSIONS_MATRIX.md`; `ACCESS_NETWORK_STATE` añadido por uso real | PASS | Permiso usado sin declarar | Medio | Declarado | — |
| MASVS-CODE-1 (secretos) | Sí | Sin service-account en repo; `google-services.json` contiene API key **pública de cliente**. La restricción por package/SHA **no es verificable desde Mobile**. | WARN | API key versionada | Medio | Documentado; allowlist Gitleaks limitada a ese archivo; no imprimir valor; confirmar restricción con responsable Firebase | Medio: configuración Firebase estándar; depende de control externo no verificable aquí |
| MASVS-CODE-2 (integridad release) | Parcial | Signing desde env `THEHOUSE_*`; `optimization.enable=false` | PASS | Sin Play App Signing (fuera de alcance) | Bajo | — | Medio: release no publicado |
| MASVS-RESILIENCE-1 (ofuscación) | No evaluado | Sin R8 en release (optimization=false) | NOT_APPLICABLE | Alcance académico; sin secretos en cliente | — | — | Medio |
| MASVS-CODE-3 (dependencias) | Sí | Adenda NV-02/NV-18: `app/gradle.lockfile` REAL (228 componentes) generado desde `releaseRuntimeClasspath`/`debugRuntimeClasspath`; CI escanea ese artefacto con Trivy `v0.76.2` (docs oficiales: `*gradle.lockfile` es artefacto Java soportado), genera SBOM CycloneDX y aplica gate bloqueante HIGH/CRITICAL con `sca/gate.ps1` (5/5 pruebas controladas PASS). | **PASS** (run remoto `46363117145`: `components_analyzed=228`, `findings=0`, gate PASS) | Defecto original corregido: `trivy fs` sobre `.` solo detectó `pom`, Report Summary vacía | Medio | Lockfile Gradle + gate bloqueante (sin `continue-on-error`, sin `ignore-unfixed`) | Medio: dependencias de compilación/prueba fuera del gate; Relationship no reportada por Trivy |

## Resumen de métricas corregido (2026-11-30)

| Métrica | Cálculo | Valor |
|---|---|---|
| Controles evaluados | 17 | — |
| PASS | 15 | — |
| WARN | 1 (MASVS-CODE-1) | — |
| NOT_APPLICABLE | 1 (MASVS-RESILIENCE-1, vigente) | — |
| OWASP_TOTAL_PASS_RATE | 15/17 | 88.24 % |
| OWASP_APPLICABLE_PASS_RATE | 15/16 | 93.75 % |

Ambos porcentajes se reportan por separado y no se usan indistintamente.
No se declara certificación oficial OWASP.

## Detalle de la advertencia abierta (WARN)

| Control | Causa | Riesgo | Corrección viable en Mobile | Prueba | Riesgo residual |
|---|---|---|---|---|---|
| MASVS-CODE-1 — API key pública versionada en `app/google-services.json` | El plugin `google-services` requiere el archivo; es una clave de cliente, no service-account ni credencial Backend. La restricción por package/SHA no se puede comprobar desde el repositorio Mobile. | Medio: posible abuso de cuota del proyecto Firebase si la restricción externa no existe. | Mantener allowlist de Gitleaks **solo** para ese archivo, no imprimir el valor, no añadir service account, y reportar como pendiente de confirmación externa. No eliminar el archivo sin autorización (deshabilitaría FCM). | `gitleaks detect --config .gitleaks.toml` sin hallazgos fuera de allowlist; grep `AIza|private_key|service_account` → solo la entrada conocida. | Medio, aceptado y documentado. No es un secreto Backend. |
| MASVS-CODE-3 — CERRADO (era Trivy `exit-code=0` y alcance insuficiente) | Log real del job `141633468929`: `[pom] Detecting vulnerabilities...` y Report Summary sin targets; dependencias Gradle NO escaneadas. | Medio: `exit-code=0` NO demostraba ausencia de vulnerabilidades. | Adenda NV-02/NV-18 ejecutada: lockfile real (228 componentes), escaneo Trivy del lockfile, SBOM CycloneDX y gate bloqueante. | `sca/tests/gate-tests.ps1` 5/5 PASS; CI `46363117145`/`46363793827` con `SCA_GATE_PASS`; check requerido en `main`. | Medio: dev dependencies fuera del gate; Relationship no reportada por Trivy. |

## Hallazgos abiertos

- **CRITICAL_OPEN: 0** (evidencia estática + scanners disponibles).
- **HIGH_OPEN: 0 confirmados en Mobile**.
- **MEDIUM_OPEN: 2** — (1) API key pública de cliente versionada (CODE-1 WARN), (2) sin ofuscación/Play signing (riesgo residual de CODE-2 / RESILIENCE-1).
- **LOW_OPEN: 0**.
- **SCANNER_COVERAGE**: Gitleaks (repo), Trivy sobre `app/gradle.lockfile` (HIGH/CRITICAL, gate bloqueante, 228 componentes), SBOM CycloneDX, Android Lint, 847 unit tests, compile androidTest.
- **PROTECCIÓN DE MAIN**: ruleset activo con ambos checks requeridos, strict, deletion y non_fast_forward (ver `D21_ADMINISTRATIVE_CLOSURE_AND_CERTIFICATION_RUNBOOK.md`).
- **UNSCANNED_AREAS**: runtime en dispositivo físico (sin adb), Backend/infra (fuera de alcance), firma release real (sin keystore).
