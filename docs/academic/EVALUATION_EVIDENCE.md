# EVALUATION_EVIDENCE — TheHouse Mobile

**Task:** D24-FINAL-SECURITY-AND-PROFESSOR-EVALUATION · **Spec:** D24 · **Fecha:** 2026-12-01

## Identidad

- **HEAD_FINAL (repo local):** `3901ad6a885604761762892c9ff640b24906fc0c`
- **REMOTE_HEAD (origin/fix/d24-final-academic-closure):** `3901ad6a885604761762892c9ff640b24906fc0c` (verificado antes de push de cierre; actualizar si se genera commit documental)
- **Rama:** `fix/d24-final-academic-closure`
- **PR40:** https://github.com/thehouse-team/TheHouse-Mobile/pull/40 (OPEN, sin merge)
- **CI_FINAL (HEAD 3901ad6):** GitHub Actions run `46756245439` — `Android quality gates` SUCCESS, `SCA inventory and blocking gate` SUCCESS. URL: https://github.com/thehouse-team/TheHouse-Mobile/actions/runs/46756245439

## Quality gates / evidencia

| Gate | Resultado | Evidencia |
|---|---|---|
| JVM unit tests | **925 tests, 0 failures, 0 errors, 0 skipped, 137 XML** | `app/build/test-results/testDebugUnitTest/TEST-*.xml` (2026-12-01T22:00:54Z); último commit doc-only, código vigente |
| Android Lint | **0 errores** (baseline reportado por consolidación D24; lintDebug en gate CI) | CI job Android quality gates |
| Assemble debug | **SUCCESS** | CI job Android quality gates |
| Assemble release | **SUCCESS** (baseline D24 anterior; no re-ejecutado en esta corrida por foco en cierre) | D24 evidencia previa; no afirmar nuevo release run si no ejecutado |
| AndroidTest compile/assemble | **SUCCESS** | CI job Android quality gates |
| JaCoCo | **LINE 36.29% (9110/25101), BRANCH 34.07% (3596/10554)** | `app/build/reports/jacoco/jacocoDebugTestReport/jacocoDebugTestReport.csv` |
| Trivy/SCA (CI, SHA 3901ad6) | **components=235, findings=0, HIGH=0, CRITICAL=0** | run 46756245439 artifact `sca-evidence`: `trivy-report.json`, `sbom.cdx.json`, `app/gradle.lockfile` |
| SBOM | **CycloneDX 1.7, 235 components** | `sca-evidence-ci-46756245439/sca/sbom.cdx.json` |
| SCA gate | **PASS** | CI step Blocking SCA policy gate |
| Gitleaks | **SUCCESS** en CI | CI Android quality gates: Secret scan (gitleaks CLI, free) |
| Dependency locking/inventory | **PASS** | CI: Verify real Gradle dependency inventory; `app/gradle.lockfile` |

## AndroidTest físico (Motorola ZY227SWFW4)

- **Autorización usuario:** concedida por `question` en esta sesión.
- **Comando:** `powershell -NoProfile -File .\scripts\mobile-validation\run-instrumented-tests.ps1 -RequirePhysical -Serial ZY227SWFW4`
- **Resultado corrida completa (antes de fix):** 20 tests, 2 failures, 0 skipped, 0 errors, `xmlFresh=true`, duration 84.3s, model `moto_g_8__power`, physical true, commit `3901ad6`. Fallos: `DeleteAccountInstrumentedTest.deleteSection_showsActionWithoutRealDeletion` y `deleteDialog_requiresPasswordAndEliminar_beforeConfirm` (selectores UI frágiles por múltiples nodos con texto "Eliminar cuenta" / placeholder no encontrado). Evidencia: `evidence/runtime/androidtest-execution.json`.
- **Corrección aplicada:** `app/src/androidTest/java/com/thehouse/app/presentation/privacy/DeleteAccountInstrumentedTest.kt` — selectores específicos (`hasText+hasClickAction+hasAnyAncestor(isDialog())`), wiring por label "Confirmación"; sin cambio de comportamiento productivo.
- **Verificación dirigida post-fix:** `.\gradlew.bat :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.thehouse.app.presentation.privacy.DeleteAccountInstrumentedTest` con `ANDROID_SERIAL=ZY227SWFW4` → **BUILD SUCCESSFUL, 2/2 PASS**. No se re-ejecutó suite física completa después del fix.
- **Estado honesto:** **PHYSICAL_TARGETED_AFFECTED_TESTS_PASS=2/2**; **PHYSICAL_FULL_SUITE_POST_FIX=NOT_RERUN**; evidencia física histórica 15/15 en SHA `28c59928` NO atribuida al SHA actual.

## Artefactos

- **APK_DEBUG_PATH:** `C:\THEHOUSE\Mobile\app\build\outputs\apk\debug\app-debug.apk`
- **APK_DEBUG_SIZE:** `68765664` bytes
- **APK_DEBUG_SHA256:** `3CC65FE5E4B62CB92D732CEC993D85E71423401F66B4E10EB1574E1B4897F5BD`
- **APK_DEBUG_TIMESTAMP_UTC:** `2026-12-01T22:00:28.6189271Z`
- **versionCode:** `10101` · **versionName:** `1.1.1`
- **No se generaron llaves. No se incrementó versionCode. No merge. No publicación.**

## MCP (D24-MCP-INTEGRATION, 2026-12-01)

- **OPENCODE_CONFIG_VALID:** sí (`opencode.json`, v2 `mcp.servers`, JSON válido).
- **OpenCode:** `v2.0.21`.
- **MCP_CONFIGURED_TOTAL:** 4 · **MCP_ENABLED_TOTAL:** 2 · **MCP_CONNECTED_TOTAL:** 2 · **MCP_EXECUTED_TOTAL:** 2.
- **`opencode mcp list` (2026-12-01):** `context7 connected`, `microsoft-learn connected`, `firebase disabled`, `github disabled`.

| Servidor | Proveedor | URL oficial | Transporte | Auth | Permisos | Costo | Conexión | Herramienta(s) | Consulta | Resultado (sanitizado) | Utilidad TheHouse |
|---|---|---|---|---|---|---|---|---|---|---|---|
| context7 | Upstash/Context7 | https://mcp.context7.com/mcp | Remote HTTP | No requerida (API key opcional no usada) | Lectura docs/ejemplos | $0 | CONNECTED | `resolve-library-id`, `query-docs` | Retrofit DELETE con body / `@HTTP(method=DELETE, hasBody=true)` | Resolve retornó `/lysine-dev/retrofit` (High, 65.8, 632 snippets); query-docs retornó docs de declaraciones Retrofit (`@Body`, métodos HTTP; fuente lysine-dev/retrofit declarations.md). Ejecución real; snippet exacto `hasBody` no apareció en top results. | Verifica ruta de consulta documental para fix real M-MOB-089 en `MfaApi.kt` (DELETE con body). |
| microsoft-learn | Microsoft | https://learn.microsoft.com/api/mcp | Remote HTTP | No requerida | Lectura docs oficiales MS/Azure | $0 | CONNECTED | `microsoft_docs_search`, `microsoft_docs_fetch` | "ASP.NET Core Web API authentication bearer token security best practices mobile app" | Search devolvió docs oficiales (JWT bearer ASP.NET Core, Identity/Blazor token auth, auth .NET MAUI); fetch obtuvo contenido markdown con advertencias de seguridad token/cookie. | Referencia oficial para seguridad/auth Bearer en APIs .NET consumidas por TheHouse Mobile. |
| firebase | Google/Firebase | local npx firebase-tools mcp | Local stdio | CLI Firebase (no configurada) | Deshabilitado por gobernanza | $0 | DISABLED | — | — | No ejecutado (AGENTS §18, spec FCM futura). | N/A |
| github | GitHub | https://api.githubcopilot.com/mcp/ | Remote HTTP | `${GITHUB_MCP_TOKEN}` env (ausente) | Read-only si habilitado | $0 | DISABLED | — | — | No ejecutado; sin token/autorización. | N/A |

- **SECRETS_EXPOSED:** no.
- **QUESTION_16_STATUS:** CUMPLE (evidencia real de MCP configurado, conectado y ejecutado).
- **Evidencia:** `opencode.json` normalizado v2; `opencode mcp list`; ejecuciones `execute` con tools `context7.*` y `microsoft-learn.*` (2026-12-01).

## GenAI (D24-GENAI-EVIDENCE-CLOSURE, 2026-12-01)

- **Spec/Task:** D24 / D24-GENAI-EVIDENCE-CLOSURE. Solo evidencia y documentación; sin modificar Backend/GenAI/ML/código productivo Mobile.
- **Repos inspeccionados (read-only):** Mobile `C:\THEHOUSE\Mobile` (branch `fix/d24-final-academic-closure`, HEAD `426c5014efa1d42effc7a268884c1e06a8c938ad`); Backend `C:\THEHOUSE\TheHouse-backend` (main, `83632814e9b189dc0917de62d4a76ec8decbbeba`); GenAI `C:\THEHOUSE\TheHouse-GenAI` (fix/nv24-provider-timeout, `b8c6ed2da1dd9aa1a206ff35cca231bad7f3abdd`, clean).
- **GenAI real:** FastAPI/Python 3.12, provider Gemini vía REST httpx (`x-goog-api-key` header), `GENAI_MODEL` configurable (smoke histórico `gemini-3.5-flash-lite`), endpoints `POST /api/v1/generative/explain-match` y `/parse-search`, auth `X-Service-Key`, rate limit, budget, moderación, guardrails, logs/redacción sin secretos/PII.
- **Integración E2E por código:** Mobile `SmartMatchApi/Repository/ViewModel/RecommendationCard` consume `/api/v1/smart-match/explanations*` y muestra `generatedBy=genai|template`; Backend `SmartMatchExplanationService` + `GenAiExplanationClient` + `GenAiOptions` llama a GenAI con HTTPS+service key, timeout/circuit/cache/fallback/validación; GenAI responde `generated/promptVersion` o fallback.
- **Evidencia real de inferencia (histórica GenAI):** spec 011 smoke 2026-11-16 (6 llamadas Gemini, STOP, generated true, sintético/free tier); spec 003 pruebas reales v1-v3 2026-11-17 (inyección ignorada, 401 sin clave). **No se capturó artefacto runtime live Mobile con `generatedBy=genai` en esta corrida.**
- **Despliegue:** GenAI 009 evidence registra deploy real Azure Container Apps `ca-thehouse-genai-u2` (OIDC, digest, attestation, rollback probado). Spec 010 doc en GenAI está PLANNED, pero integración de código existe.
- **Control 23:** pasa de PARCIAL a CUMPLE con limitación honesta; score académico 84.21% ((26+0.5×12)/38×100), FAIL=0.

## Restricciones

COST-001 $0. Sin Backend/GenAI/ML/ONNX/Firebase remoto/infra modificados. Sin secretos. Sin Docker/WSL. Sin merge. Sin publicación Play. R8 deshabilitado (`app/build.gradle.kts`: `optimization { enable = false }`). MCP solo en entorno de desarrollo OpenCode; no incorporado al APK.
