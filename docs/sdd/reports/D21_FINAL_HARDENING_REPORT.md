# D21 — Hardening final de calidad, seguridad y cobertura (2026-11-29)

**Autorización:** humana individual, mismo PR #37, rama `feature/platform-security-automation`.
**HEAD inicial:** `52ce349a1a9cfcf0e0aec90399eae7206d630a8a`.
**Restricciones:** NO merge, sin rama/PR nuevo, sin Backend/GenAI/ML/ONNX/infra, sin
secretos, sin costos, sin mutaciones productivas, sin cambios HTTP ni visuales. COST-001 `$0`.

---

## 1. Auditoría de cobertura (JaCoCo real, sin exclusiones artificiales)

### Antes (baseline verificado en esta ejecución)

| Métrica | Valor |
|---|---|
| Líneas | 8030 / 23045 = **34.84 %** |
| Ramas | 3029 / 9434 = **32.11 %** |
| Tests | 786 / 0 fallos / 0 errores |

### Clasificación por categoría (denominador JaCoCo JAR, JVM instrumentado)

| Categoría | Líneas cubiertas | Líneas no cubiertas | Cobertura |
|---|---:|---:|---:|
| Domain (incl. UseCases/validaciones/políticas) | 1780 | 396 | **81.8 %** |
| Data (repositorios, DTOs, red, caché) | 2897 | 1546 | **65.2 %** |
| Compose UI / Infra Android (pantallas, componentes, tema, DI, MainActivity) | 3302 | 12760 | 20.6 % |

> **Conclusión técnica:** las metas de >50 % líneas y >40 % ramas globales **no son
> alcanzables con pruebas JVM** en la configuración actual: 12 760 líneas (55 % del
> denominador) son Compose UI/Infra que requieren `connectedDebugAndroidTest` en
> dispositivo/emulador (sin dispositivo disponible). No se crearon exclusiones
> artificiales ni pruebas triviales para inflar el porcentaje.

### Areas realmente accesibles a JVM y priorizadas

Se rankearon las clases productivas con más líneas/ramas sin cubrir, excluyendo
código generado (Compose compiler, `BuildConfig`), DI framework y Android-framework-
bound (Keystore, NotificationManager, ContentResolver). Las mayores brechas
JVM-testables eran: `SmartMatchRepository.mapAuthError` (59 ramas),
`AuthRepositoryImpl` (68 ramas), `TokenRefresher` (30 ramas), `PreferencesContract`
(41 ramas), `ModerationErrorParser` (18 ramas), `ProfileRepositoryImpl` (40 líneas).

---

## 2. Defecto confirmado y corregido

| ID | Defecto | Evidencia | Corrección |
|---|---|---|---|
| D21-H-01 | `SmartMatchRepository.checkProfileCompleteness()` devolvía una lista **hardcodeada** de campos (`university`, `budget.max`, `livingWith`, `placeType`), ignorando el `missing` real del Problem Details 422. El propio KDoc afirmaba que lo parseaba. | `D21HardeningSmartMatchHttpTest.checkProfileCompleteness lee missing real...` **falló antes del fix** (esperado `[university, placeType]`, obtenido lista fija de 4) y **pasa después**. | Se parsean `code` y `missing` del cuerpo 422 con el `Json` existente; solo se devuelven los campos reales cuando `code == smart_match_profile_incomplete`; 200 no inventa faltantes. Sin cambios de contrato HTTP. |

### Hallazgo confirmado NO corregido (riesgo residual documentado)

| ID | Hallazgo | Por qué no se corrige aquí |
|---|---|---|
| D21-H-02 | `ProfileRepositoryImpl` conserva en memoria el `UserProfile` de la cuenta A cuando un `loadProfile()` de la cuenta B falla (el caché SÍ está aislado por `userScope`, pero el `StateFlow` no se limpia). | `ProfileRepository` no expone un método de limpieza; agregarlo cambia el contrato de dominio y exige spec autorizada. Se documenta y se deja prueba que registra el comportamiento real (`cambio de cuenta no hereda la cache...`). Riesgo: Medio. |

---

## 3. Pruebas nuevas (47; 786 → 833, 0 fallos / 0 errores)

| Suite | N | Enfoque |
|---|---:|---|
| `D21HardeningValidationTest` | 17 | AccessPolicy, login vs registro, filtros de precio/distancia, magic bytes de documentos, ocupación/cancelación, MediaValidation, coordenadas Unicode, VisitValidator CDMX |
| `D21HardeningDataContractTest` | 10 | ModerationErrorParser (whitelist/truncado/cuerpo roto), PreferencesContract (códigos/límites/dedup), push híbrido y navegación segura, DataErrorMapper |
| `D21HardeningAuthSessionTest` | 9 | TokenRefresher HTTP real: rotación, 401, 403 suspensión, 503, sin refresh, single-flight concurrente, sin access token en body |
| `D21HardeningSmartMatchHttpTest` | 6 | 422 `missing` real, 400/401/403/404/429/503, cuerpo malformado, `checkProfileCompleteness` |
| `D21HardeningProfileRepositoryTest` | 4 | loadProfile 200 + snapshot con scope, fallback 503, aislamiento entre cuentas, error de programación no disfrazado |

**Totales de seguridad:** todas las pruebas usan fixtures sintéticos; ningún token,
credencial, correo real ni dato de producción aparece en el código de prueba.

---

## 4. Quality gates ejecutados (salida real)

| Comando | Resultado |
|---|---|
| `clean testDebugUnitTest jacocoDebugTestReport` | BUILD SUCCESSFUL — **833 / 0 / 0** |
| `lintDebug` | BUILD SUCCESSFUL — SARIF `LINT_ERRORS=0` (33 resultados informativos) |
| `assembleDebug` | BUILD SUCCESSFUL |
| `compileDebugAndroidTestKotlin` + `assembleDebugAndroidTest` | BUILD SUCCESSFUL |
| `compileReleaseKotlin` + `assembleRelease` | BUILD SUCCESSFUL (sin credenciales de firma; artefacto NO publicado) |
| `git diff --check` | exit 0 |

### Cobertura después

| Métrica | Antes | Después | Δ |
|---|---:|---:|---:|
| Líneas | 34.84 % (8030/23045) | **35.35 % (8150/23053)** | +0.51 pp |
| Ramas | 32.11 % (3029/9434) | **33.60 % (3179/9460)** | +1.49 pp |
| Domain | 81.8 % | **82.6 %** | +0.8 pp |
| Data | 65.2 % | **67.4 %** | +2.2 pp |

---

## 5. Seguridad, secretos y DevSecOps

- **Firebase:** `app/google-services.json` contiene únicamente la API key **pública de
  cliente** (pattern `AIza…`). No hay service-account, `private_key` ni credencial
  administrativa versionada (búsqueda exhaustiva: una sola coincidencia conocida).
  La restricción por package/SHA **no es verificable desde Mobile** → WARN conservado.
- **Gitleaks:** allowlist limitada a `app/google-services.json` para `gcp-api-key` y
  `generic-api-key`; sin nuevos secretos ni permisos.
- **Trivy:** no instalado localmente. El workflow remoto ejecuta fs HIGH/CRITICAL con
  `exit-code=0` e `ignore-unfixed=true`. No se encontraron CRITICAL/HIGH confirmados en
  alcance Mobile, pero **no se cambia el gate a bloqueante** sin evidencia del escáner
  actual y autorización NV-02/NV-18: se conserva WARN con riesgo residual documentado.
  No se usó `continue-on-error` ni allowlists nuevas.
- **OWASP MASVS (matriz interna, no certificación oficial):** 14 PASS / 2 WARN /
  1 NOT_APPLICABLE → 14/16 = **87.5 % aplicable**. Sin cambios en la matriz porque no
  hay evidencia nueva que revirtiera las dos advertencias conocidas.
- **Release/R8:** `optimization.enable=false` → el `IllegalAccessError` histórico de
  WorkManager con clases Kotlin ofuscadas **no puede reproducirse** en la configuración
  actual. El build release compila y ensambla sin credenciales privadas adicionales;
  la firma depende de `THEHOUSE_*` en CI. **No se afirma compatibilidad runtime** sin
  instalación en dispositivo.

---

## 6. Congelación visual y alcance

- Cero cambios en `MainActivity`, `ui/theme`, `AndroidManifest`, pantallas, recursos,
  componentes compartidos, DTOs de contrato (salvo el parser interno de SmartMatch),
  ViewModels, navegación, Drawer, formaciones del arrendador ni estética aprobada.
- Único archivo de producción modificado:
  `app/src/main/java/com/thehouse/app/data/smartmatch/SmartMatchRepository.kt`
  (fix D21-H-01, 13 líneas añadidas / 4 eliminadas).
- Sin mutaciones productivas, sin publicación, sin merge.

---

## 7. Trazabilidad de requisitos del profesor (estado actual)

| Requisito | Estado | Numerador / denominador o evidencia |
|---|---|---|
| Build debug / compile Kotlin | IMPLEMENTED / LOCAL_TEST_PASS | `compileDebugKotlin`, `assembleDebug` SUCCESS |
| Unit tests | IMPLEMENTED / LOCAL_TEST_PASS | 833 / 833 (0 fallos, 0 errores) |
| HTTP integration tests (MockWebServer + Retrofit real) | LOCAL_TEST_PASS | 5 suites duras (autenticación, SmartMatch, perfil, fotos, visitas) + anteriores |
| Lint | LOCAL_TEST_PASS | 0 errores SARIF |
| Gitleaks | LOCAL_TEST_PASS | allowlist solo `google-services.json`; sin secretos nuevos |
| Trivy | WARN | 0 CRITICAL/HIGH confirmados en Mobile; `exit-code=0` conservado sin NV-02, riesgo residual documentado |
| Artefactos debug / androidTest | LOCAL_TEST_PASS | `assembleDebug`, `assembleDebugAndroidTest` SUCCESS |
| Protección de rama / PR #37 | IMPLEMENTED | PR OPEN / MERGEABLE, CI remoto verificado antes del push final |
| Dependencias | IMPLEMENTED | Sin dependencias nuevas; COST-001 $0 |
| AndroidTest compile | LOCAL_TEST_PASS | `compileDebugAndroidTestKotlin` + `assembleDebugAndroidTest` SUCCESS |
| AndroidTest execution | RUNTIME_PENDING | Sin dispositivo/adb en esta iteración |
| Release build | LOCAL_TEST_PASS | `compileReleaseKotlin` + `assembleRelease` SUCCESS sin credenciales privadas |
| Release runtime | RUNTIME_PENDING | Sin instalación firmada; no se afirma compatibilidad runtime |
| OWASP MASVS (matriz interna) | WARN | 14 PASS / 2 WARN / 1 N/A = 87.5 % aplicable; no es certificación oficial |
| Entrega real FCM | RUNTIME_PENDING / EXTERNAL_BLOCKER | Config confirmada por responsable; sin dispositivo ni despliegue verificado |
| Detalle de convenio pendiente (estudiante) | EXTERNAL_BLOCKER | Falta `GET /api/v1/agreements/{id}` en Backend; no se inventa endpoint |
| NV-20 v1.3.0 despliegue 6 tipos | EXTERNAL_BLOCKER | PR Backend #106 pendiente de merge/despliegue |
| `generatedBy=genai` | EXTERNAL_BLOCKER | Sin confirmación Backend; no se certifica |
| COST-001 | IMPLEMENTED | $0; sin servicios nuevos |

> `BLOCKED` nunca equivale a `DONE`: los bloqueos externos se reportan como tal y no
> se cierran con evidencia inventada.
