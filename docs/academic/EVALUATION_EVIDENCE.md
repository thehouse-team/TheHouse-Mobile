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

## AndroidTest fisico (Motorola ZY227SWFW4)

- **Autorizacion usuario:** concedida por `question` antes de la ejecucion final.
- **Comando:** `powershell -NoProfile -File .\scripts\mobile-validation\run-instrumented-tests.ps1 -RequirePhysical -Serial ZY227SWFW4`
- **Resultado corrida completa FINAL:** 20 tests, 20 passed, 0 failures, 0 errors, 0 skipped, `xmlFresh=true`, duration 105.8s, exit=0.
- **Dispositivo:** `moto_g_8__power` | **Serial:** `ZY227SWFW4` | **Android:** 11 | **physical:** true | **selectedVia:** `PARAM_SERIAL`.
- **SHA:** `1a4a4f77ed2b1e95386fb496074ce2f2220b74cd` | **startedUtc:** `2026-12-01T23:58:39.1253129Z` | **collectedAtUtc:** `2026-12-02T00:00:24.9005782Z`.
- **XML fresco:** `app/build/outputs/androidTest-results/connected/debug/TEST-moto g(8) power - 11.xml`
- **JSON:** `evidence/runtime/androidtest-execution.json`
- **Historico previo (3901ad6, misma sesion D24):** 20 tests, 2 failures en `DeleteAccountInstrumentedTest` por selectores UI fragiles; correccion aplicada; verificacion dirigida 2/2 PASS. No se suman corridas; la final 20/20 PASS cierra el apartado 3.
- **ACCOUNT_DELETION_ANDROIDTEST:** PASS (incluido en suite final 20/20).
- **QUICK_QUESTIONS_ANDROIDTEST:** PASS (incluido en suite final 20/20; sin regresion).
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

## Moderación imágenes y texto (D24-MODERATION-EVIDENCE-CLOSURE, 2026-12-01)

- **Spec/Task:** D24 / D24-MODERATION-EVIDENCE-CLOSURE. Rama `fix/d24-final-academic-closure`, PR #40. Solo evidencia y documentación; sin modificar Backend/GenAI/código productivo Mobile/infra.
- **Repos inspeccionados (read-only):** Mobile `C:\THEHOUSE\Mobile` (`fix/d24-final-academic-closure`, HEAD base `c991c8d63751dad95a208a9d82386fa5439a02e5`); Backend `C:\THEHOUSE\TheHouse-backend` (`main`, `8363281`, remoto `https://github.com/thehouse-team/TheHouse-Backend.git`). Sin repos admin frontend separados en local ni en `gh repo list thehouse-team`.

### P17 - Moderación de imágenes (admin humano + controles técnicos/automatizados existentes)

- **Sistema administrativo:** API staff/admin en Backend NV-21 1.1.0 (`TheHouse/Http/AdminEndpoint.cs`, `TheHouse.Application/UseCases/ModerationServices.cs` - `StaffService`, `ReviewService`, `ModerationService`, `ReportService`). No se identificó UI web separada; el control se acredita por endpoints y flujo backend.
- **Tecnología:** .NET 10 / ASP.NET Core Minimal API / MongoDB / JWT Bearer. Colecciones/entidades de moderación: `staff_roles`, `verification_reviews`, `reports`, `user_suspensions`, `audit_events`, `moderation_rejections`.
- **Autenticación/autorización:** Bearer JWT; rol por solicitud (`reviewer` o `admin`, admin incluye reviewer). NV-27 R02 exige sesión con MFA (`amr=mfa`) para staff cuando `MfaOptions.RequireForStaff` está activo. Rol solo por CLI (`--grant-role/--revoke-role`), no por API.
- **Endpoints admin relevantes:** `GET /api/v1/admin/buildings?status=in_review&page&pageSize`, `GET /api/v1/admin/buildings/{id}`, `POST /api/v1/admin/buildings/{id}/approve|request-changes|reject|suspend|unsuspend`, `POST /api/v1/admin/users/{id}/suspend|unsuspend`, reports/audit/rejections. Rate limit admin por usuario.
- **Revisión de fotos/inmueble:** `ReviewService.DetailAsync` devuelve edificio, cuartos con fotos (`snapshot.Room(room.Id)`), foto edificio (`snapshot.Building`), landlord (fullName/rentalMode/rfc, sin teléfono), última decisión y documentos de verificación (`media.DocumentsAsync`). La revisión es a nivel inmueble/edificio.
- **Flujo:** arrendador sube foto (`PUT /landlord/buildings/{id}/photo`, `POST /landlord/rooms/{id}/photos`, max 4 por cuarto, 5 MiB, JPEG/PNG/WebP por firma) → `MediaService.StorePhotoAsync` valida/procesa y ejecuta `IContentModerator.ImageAsync` (Azure Content Safety, moderación automatizada de imagen antes de guardar; documentos INE/comprobante excluidos) → publicación de edificio pasa a `in_review` (NV-12) → staff revisa cola/detalle → aprueba/rechaza/solicita cambios con versión, razón cuando aplica, auditoría y notificación al dueño (`BuildingApproved/ChangesRequested/Rejected/Suspended/Unsuspended`).
- **Estados:** `draft`, `in_review`, `verified`, `rejected`, `suspended`. `EnsureEditable`: Draft/Verified editables; InReview → 409 `building_in_review`; Rejected/Suspended → 409 `building_state`. Rechazado no editable (borrable por dueño). Decisión requiere versión; conflicto 409 `version_conflict`; no puede decidir propio edificio.
- **Evidencia:** NV-21 spec 1.1.0/1.2.0 y evidence (`23/23 PASS` Azure 1.1.0; `10/10 PASS` Azure 1.2.0 con Content Safety; CI 1058/1058). Mobile: `MediaValidation`, `MediaSignature`, `ModerationErrorParser`, `LandlordPhotoHttpIntegrationTest`, `D23MediaHttpClientTest`.
- **Limitaciones:** no se identificó UI admin separada; revisión humana a nivel edificio (no acción individual por foto); `StorePhotoAsync` no fuerza transición a `in_review` al cambiar foto en edificio `verified` (`EnsureEditable` permite Verified) - riesgo de cambio post-aprobación documentado; no prueba manual productiva realizada; documentos NV-13 excluidos de moderación automática.

### P18 - Moderación automatizada de texto

- **Proveedor/mecanismo real:** Azure AI Content Safety REST GA `2023-10-01` (`text:analyze`, `image:analyze`) vía `AzureContentSafetyClient`. Auth por identidad administrada (`ContainerAppsIdentityTokenSource`, `IDENTITY_ENDPOINT/IDENTITY_HEADER/client_id`, recurso `https://cognitiveservices.azure.com`), sin llave local. Config `ContentSafety__Endpoint` (solo `*.cognitiveservices.azure.com`), `ContentSafety__IdentityClientId`, umbrales, blocklist. Si no configurado: `DisabledContentSafetyClient` (solo blocklist/local).
- **Modelo/categorías:** severidades 0/2/4/6. Umbral default 4; `Hate=2`, `Violence=2` (appsettings). Categorías: hate, sexual, violence, self_harm; además `blocklist` local español (normaliza acentos, palabra completa, plural -s/-es, frases).
- **Campos moderados (evidencia código):** `profile.name`, `landlord.fullName`, `building.name`, `request.message`, `request.rejectionNote`, `chat.text`, `visit.message`, `visit.rescheduleNote`, `visit.cancelNote`, `review.comment`, `roommate.about`, `roommate.contact`, `report.details`. Imágenes: `building.photo`, `room.photo`. Documentos verificación excluidos.
- **Contrato:** 422 `content_rejected` con `field` y `categories`; 503 `moderation_unavailable` con `Retry-After: 30`; falla cerrada (nada se guarda). Timeout 3s, 1 reintento en 5xx; 429/4xx/token/timeout -> unavailable. Rechazos registrados sin contenido en `moderation_rejections` (TTL 180 días), consultables por staff.
- **Pruebas:** Backend NV-21 1.2.0 evidencia CI 1058/1058, prueba HTTP real Azure 10/10 con Content Safety, unit/integration/security específicas; Mobile `ModerationErrorParser`, `D21HardeningValidationTest` y tests MockWebServer para 422/503.
- **Limitaciones:** pruebas Mobile simuladas/contractuales; no nueva llamada cloud en esta corrida; no se afirma cobertura de campos no conectados.

- **Resultado académico:** P17 CUMPLE, P18 CUMPLE. **ACADEMIC_EVIDENCE_PERCENTAGE = 86.84%** ((28+0.5*10)/38*100), PASS=28, PARCIAL=10, FAIL=0. Denominador/pesos sin cambio.

## Restricciones

COST-001 $0. Sin Backend/GenAI/ML/ONNX/Firebase remoto/infra modificados. Sin secretos. Sin Docker/WSL. Sin merge. Sin publicación Play. R8 deshabilitado (`app/build.gradle.kts`: `optimization { enable = false }`). MCP solo en entorno de desarrollo OpenCode; no incorporado al APK.

## D24-PUSH-EVIDENCE-CLOSURE (Control O / Pregunta 25)

- **Fecha de cierre documental:** 2026-12-01 (sesión actual). **Fecha/hora prueba push humana:** no disponible (reportado por usuario).
- **Dispositivo prueba push:** no disponible/no atribuido. ZY227SWFW4 fue usado para AndroidTest 20/20, pero **no se atribuye automáticamente** a la prueba push.
- **SHA APK prueba push:** no disponible.
- **Cuenta/rol:** no disponible.
- **Tipo NV-20 exacto:** no disponible.
- **Evidencia humana histórica (usuario):** background=SÍ recibido/visualizado; app cerrada normalmente=SÍ recibido; tap navegación=SÍ realizada. Destino exacto: no disponible. Foreground específico: no disponible. Desregistro/logout Push observado: no disponible. Aislamiento entre sesiones Push observado: no disponible.
- **Evidencia técnica (inspección read-only, no reejecución):** `TheHouseFirebaseMessagingService` (onNewToken/onMessageReceived), `PushTokenCoordinator`, `PushMessageHandler`, `AndroidLocalPushNotifier`, `PushNavigationIntentHandler`, `PendingNotificationNavigation`, `DeviceSyncCoordinator`, `DeviceApi` PUT/GET/DELETE `/api/v1/users/me/devices/{installationId}`, canales `thehouse_requests/visits/system`, `POST_NOTIFICATIONS`, MainActivity `onNewIntent`+consume destino tras sesión. NV-20 6 tipos v1.3.0 confirmados en Backend read-only `TheHouse-backend/TheHouse.Domain.Entities/Notification.cs`.
- **Tests JVM existentes (no reejecutados):** `PushTokenCoordinatorTest`, `D21Nv20CompatibilityTest`, `D21Device*`, `NotificationDestinationTest`, `NotificationPermissionPolicyTest`, `ManifestSecurityTests`.
- **Limitaciones honestas:** no se inventan SHA/fecha/tipo/dispositivo/logs/tokens/recibos FCM. No se infiere recepción por HTTP 200. Sin push productivo indiscriminado.
- **Resultado:** Control O / Pregunta 25 = **CUMPLE (evidencia combinada)**.
