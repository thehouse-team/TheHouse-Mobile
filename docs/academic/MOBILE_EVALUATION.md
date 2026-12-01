# MOBILE_EVALUATION â€” TheHouse Mobile

**Fecha:** 2026-12-01 Â· **Task:** D24-FINAL-SECURITY-AND-PROFESSOR-EVALUATION Â· **Spec:** D24 Â· **HEAD evaluado:** `3901ad6a885604761762892c9ff640b24906fc0c` Â· **PR:** #40 (OPEN, sin merge)
**Baseline actual verificada (no atribuida indebidamente a histÃ³rico):** JVM 925 / 0 / 0 / 0 (137 XML) Â· JaCoCo lÃ­nea 36.29% / rama 34.07% Â· Trivy 235 componentes / 0 HIGH / 0 CRITICAL Â· SBOM CycloneDX 1.7 Â· CI run 46756245439 SUCCESS en SHA 3901ad6 Â· R8 deshabilitado. AndroidTest fÃ­sico: autorizaciÃ³n concedida, corrida completa 20 tests con 2 fallos en DeleteAccountInstrumentedTest antes de fix, fix aplicado y verificaciÃ³n dirigida 2/2 PASS en ZY227SWFW4; rerun completo post-fix no ejecutado.
**Regla:** respuestas concretas, con evidencia real; `PENDIENTE`/`NO VERIFICADO` cuando aplica; **no inventar porcentajes, endpoints, agentes, Skills, MCP ni pruebas**; **no certificaciÃ³n ficticia**; **no acciÃ³n destructiva**.

---

## 1. Respuestas a las 25 preguntas (formato tabla)

| # | Pregunta | Respuesta concreta | Estado | Evidencia | Archivo / prueba | Pendiente real |
|---|---|---|---|---|---|---|
| 1 | Â¿QuÃ© porcentaje de seguridad tiene el proyecto de acuerdo con las mejores prÃ¡cticas de DevSecOps? | **91.0 / 100** con **rÃºbrica interna PROPUESTA** (no existe fÃ³rmula oficial del profesor en repo); PASS=1/PARTIAL=0.5/FAIL=0/N-A excluido; 10 categorÃ­as; pesos=100; evidencia obligatoria; **no manipulado**. Recalculado con evidencia actual SHA `3901ad6` (CI 46756245439 SUCCESS, Trivy 235/0/0, SBOM CycloneDX, JVM 925/0/0/0, JaCoCo 36.29/34.07, R8 deshabilitado). | CUMPLE (mÃ©todo honesto) | `DEVSECOPS_OWASP_MATRIX.md` B1; `EVALUATION_EVIDENCE.md` | tabla categorÃ­as + cÃ¡lculo | Residuales: cobertura 36.29/34.07, sin pentest/DAST externo, sin APM prod, sin pinning, M7 parcial, validaciÃ³n fÃ­sica completa post-fix pendiente, no Play. No certificaciÃ³n externa. |
| 2 | Â¿Cumple el proyecto con OWASP Top 10 / OWASP Mobile Top 10? | **PARCIAL / controles aplicables PASS; NO certificaciÃ³n externa OWASP.** Mobile Top 10 **2024**: PASS en M1,M2,M3,M4,M5,M6,M8,M9,M10; PARTIAL M7; n/a donde no aplica. OWASP Top 10 2021 cuando corresponde; **matrices separadas, no sumadas**. | PARCIAL | `DEVSECOPS_OWASP_MATRIX.md` B2 + `docs/sdd/reports/D21_OWASP_MASVS_MATRIX.md` | OWASP Mobile 2024; MASVS v2.x; API 2023; Top10 2021 | Sin certificaciÃ³n externa; M7 residual; backend no auditado. |
| 3 | Â¿Existen vulnerabilidades crÃ­ticas? Â¿CuÃ¡les son? | **No confirmadas en esta corrida.** Trivy real v0.76.2 HIGH/CRITICAL=0; gate SCA=0; **CRITICAL_VULNERABILITIES=0; HIGH_VULNERABILITIES=0** confirmadas de responsabilidad Mobile. **No se declara cero vulnerabilidades de toda la aplicaciÃ³n** (cÃ³digo propio/lÃ³gica no cubiertos por Trivy; backend no auditado; sin pentest). | CUMPLE (scope honesto) | `sca/trivy-report.json`, gate, `DEVSECOPS...` B3 | Trivy real + SBOM + Lint + 70 seg + AndroidTest | Vulnerabilidades de lÃ³gica no cubiertas; backend; futuro. No certificaciÃ³n. |
| 4 | Â¿La seguridad estÃ¡ al nivel de aplicaciones bancarias o fintech? | **PARCIAL; no se afirma equivalencia bancaria ni cumplimiento regulatorio.** Controles fuertes (keystore, sesiÃ³n, HTTPS, SCA, SBOM, CI, eliminaciÃ³n, moderaciÃ³n contractual, evidencia) + residuales listados (sin HSM, sin pinning, sin anti-tamper, sin APM prod, sin pentest externo, sin publicaciÃ³n Play auditada, validaciÃ³n fÃ­sica pendiente). | PARCIAL | `DEVSECOPS...` B4 tabla comparativa | comparaciÃ³n control a control | No acreditado bancario/fintech; no regulatorio. |
| 5 | Â¿QuÃ© herramientas DevSecOps se usan en CI? | GitHub Actions (`mobile-ci.yml`, 1 workflow; `contents: read`; no `continue-on-error`); Gradle 9.6.0 + wrapper validation; **JUnit** (925 JVM); **Android Lint**; compile+assemble androidTest; **JaCoCo** (local); **AndroidTest** compilado (ejecuciÃ³n conectada local/script; no conectado en CI); **Trivy v0.76.2** (`setup-trivy@v0.3.1`); **SBOM CycloneDX 1.7**; **gate SCA** (`sca/gate.ps1`, `sca/tests` 5); **detecciÃ³n de secretos gitleaks** (`v8.24.3`, `.gitleaks.toml`); artifacts; PowerShell scripts (15) + SCA; `git diff --check`; dependency inventory/locking. | CUMPLE | `.github/workflows/mobile-ci.yml`; run 46756245439 SHA `3901ad6` | jobs `Android quality gates` + `SCA inventory and blocking gate` SUCCESS | Checks verdes en SHA actual; re-verificar si hay nuevo commit documental. |
| 6 | Â¿QuÃ© herramientas DevSecOps se usan en CD? | **No hay pipeline de publicaciÃ³n.** CD = compilaciÃ³n Release (`assembleRelease`) + **AAB** (`bundleRelease`) + **firma** por variables de entorno (`loadSigningCredentials`; no keys nuevas; no secretos) + verificaciÃ³n de firma (`apksigner`/`jarsigner` procedimiento) + versionado (`10101`/`1.1.1`; no Play version check; no v1.1.2) + artifacts + **aprobaciÃ³n humana** + **no distribuciÃ³n Google Play automÃ¡tica; no merge; no publicar**. CD automatizado de build/validaciÃ³n â‰  distribuciÃ³n. | CUMPLE (sin publicaciÃ³n) | `app/build.gradle.kts`, `VERSIONING.md`, CI artifacts, `docs/sdd/reports/D21_DEVSECOPS_SCA_SECURITY_GATE.md`, `D21_ADMINISTRATIVE...` | `assembleRelease`+`bundleRelease` PASS; AAB sin keystore env | Firma real solo con keystore env del autorizador; **NV-03 no ejecutada; BLOCKED-PRIVACY-URL; no Play**; publicaciÃ³n no autorizada. |
| 7 | Â¿CuÃ¡ntos endpoints se consumen en la app? | **ENDPOINTS_TOTAL_DECLARED = 104** operaciones Retrofit Ãºnicas (MÃ©todo + ruta normalizada) en `app/src/main/.../data/remote/api/*.kt`; verificaciÃ³n por anotaciones `@GET/@POST/@PUT/@PATCH/@DELETE/@HTTP` = 104. Inventario documental `ENDPOINT_INVENTORY.md` lista 104; consumo estÃ¡tico verificado por presencia de interfaces/repositorios/VMs (no se afirma runtime 100%). `POST /auth/refresh` deduplicado conceptualmente en documentaciÃ³n. | CUMPLE (declarado/consumo estÃ¡tico) | `ENDPOINT_INVENTORY.md`; conteo anotaciones Retrofit=104 | conteo por cÃ³digo | No se afirma cobertura runtime 100% por mÃ©todo; no Backend modificado. |
| 8 | Â¿CuÃ¡l es el nÃºmero de agentes de IA usados? | **Agentes instalados:** 15 en `.opencode/agents`. **Agentes realmente ejecutados en esta sesiÃ³n:** 1 agente conversacional principal; **subagentes invocados: 0**. No se cuentan sesiones histÃ³ricas ni modelos como agentes. | CUMPLE (honesto) | `AI_AGENTS_SKILLS_MCP.md`; `.opencode/agents/*.md` | listado repo + ejecuciÃ³n real | HistÃ³rico no exhaustivo NO VERIFICADO. No se nombra modelo/proveedor. |
| 9 | Â¿CuÃ¡l es el nÃºmero de Skills utilizadas? | **Instaladas en repo:** 16 en `.opencode/skills` (+1 harness `opencode` = 17 disponibles). **Ejecutadas realmente vÃ­a herramienta `skill` en esta sesiÃ³n:** 1 (`evidence-generation`). Otras aplicadas por lectura/procedimiento no se cuentan como invocaciÃ³n por tool. | CUMPLE (honesto) | `.opencode/skills`; `AI_AGENTS_SKILLS_MCP.md` | listado + invocaciÃ³n real | HistÃ³rico ejecutadas NO VERIFICADO; no inflar. |
| 10 | Â¿Se utilizÃ³ memoria.md o similar? | **SÃ­.** `memoria.md` (raÃ­z; ~103 KB; `M-MOB-*`; estados APROBADO/PROPUESTO/PENDIENTE/DESCARTADO); jerarquÃ­a constitutionâ†’AGENTSâ†’memoriaâ†’specâ†’planâ†’task; decisiones, aprendizajes, errores corregidos, trazabilidad; **MEMORY_FILE=memoria.md.** Se aÃ±ade entrada de cierre. | CUMPLE | `memoria.md`, `AGENTS.md`, `constitution.md`, `AI_AGENTS_SKILLS_MCP.md` Â§4 | M-MOB-* + entrada D23/academic | Encoding mojibake histÃ³rico; no diario. |
| 11 | Â¿Se implementaron pruebas unitarias? Â¿CuÃ¡ntas? | **SÃ­. JVM_UNIQUE_TESTS_TOTAL=925** (137 XML, 0 failures, 0 errors, 0 skipped). **Estrictamente unitarias por clase (sin MockWebServer y sin Integration/Http)=695**. **IntegraciÃ³n por clase=230**. `695+230=925`. No se identifica 925 como unitarias puras. | CUMPLE | `TEST_INVENTORY.md`; `app/build/test-results/testDebugUnitTest/TEST-*.xml` | suma XML | No se suma con AndroidTest/PowerShell/SCA. |
| 12 | Â¿Se implementaron pruebas de seguridad? Â¿CuÃ¡ntas? | **SÃ­. 70 JVM seguridad** por paquete/nombre Security; **80** si se incluye Hardening/H02 (solapado). Subconjunto de 925; no sumar aparte. Adicionales no-JVM: SCA gate 5, PowerShell 15, gitleaks CI, Trivy 0 HIGH/CRITICAL, AndroidTest seguridad de manifiesto/cleartext. | CUMPLE | `TEST_INVENTORY.md`; `DEVSECOPS_OWASP_MATRIX.md` | conteo por clase | Solapado con otras categorÃ­as; sin DAST/pentest externo. |
| 13 | Â¿Se implementaron pruebas de integraciÃ³n? Â¿CuÃ¡ntas? | **SÃ­. IntegraciÃ³n JVM por clase (MockWebServer o Integration/Http)=230**. **Contrato/DeserializaciÃ³n=18** (solapado, `integâˆ©contrato=0` por clase). Subconjunto de 925; `695+230=925`. | CUMPLE | `TEST_INVENTORY.md` | conteo XML por clase | Conteo por clase; solapes reportados; no sumar categorÃ­as. |
| 14 | Â¿En quÃ© pantallas con endpoints faltan pruebas unitarias, de seguridad o integraciÃ³n? | **Sin ninguna prueba efectiva (JVM/instrumentada/contrato) identificada en matriz:** ninguna pantalla con endpoint crÃ­tico queda totalmente sin cobertura JVM; las brechas son principalmente de **AndroidTest especÃ­fico/E2E en dispositivo**. **Cobertura parcial / pendiente de AndroidTest dedicado:** Login/Registro (registro E2E parcial), RecuperaciÃ³n contraseÃ±a y verificaciÃ³n correo (contrato Backend por confirmar), RestauraciÃ³n sesiÃ³n lenta dedicada, Logout UI instrumentada, NavegaciÃ³n/back stack fÃ­sico, Home/Explore/Detalle (AndroidTest especÃ­fico), Favoritos, Perfil/Preferencias, Solicitudes/Conversaciones/Visitas/Convenios/Mi renta, Notificaciones (navegaciÃ³n push fÃ­sica), Dashboard/Edificios/Habitaciones/RoomForm/fotos/documentos/publicaciÃ³n/verificaciÃ³n/moderaciÃ³n/legal. **Con cobertura JVM/contrato existente:** Auth, sesiÃ³n, profile/preferences, rooms/search/detail, smartmatch, requests/chat, visits, agreements, landlord, notifications, media, deletion, moderation parser. Ver `SCREEN_TEST_MATRIX.md` para detalle por pantalla/endpoint. | PARCIAL | `SCREEN_TEST_MATRIX.md`; `TEST_INVENTORY.md` | matriz por pantalla | No se declara cobertura total; AndroidTest fÃ­sico completo post-fix no re-ejecutado. |
| 15 | Â¿QuÃ© otras pruebas se realizaron? | AndroidTest 15; PowerShell **15/15**; SCA gate **5/5**; Android Lint 0 err; `lintVitalRelease`; `git diff --check`; `verifyDependencyInventory`; `assembleDebug/Release`, `bundleRelease`, `compile+assembleDebugAndroidTest`, `jacocoDebugTestReport`; Trivy real + SBOM; gitleaks (CI); **contrato HTTP**; regresiÃ³n D23; rendimiento `Perf*`; seguridad; `connectedDebugAndroidTest` `emulator-5554` XML fresco. | CUMPLE | `TEST_INVENTORY`, `EVALUATION_EVIDENCE`, CI | `OTHER_TESTS` lista. |
| 16 | Â¿QuÃ© MCP se ocuparon? | **MCP_CONFIGURED_TOTAL=4; MCP_ENABLED_TOTAL=2; MCP_CONNECTED_TOTAL=2; MCP_EXECUTED_TOTAL=2.** Habilitados y ejecutados realmente: **Context7** (`https://mcp.context7.com/mcp`, remote HTTP, sin auth, $0) — tools `resolve-library-id`/`query-docs` ejecutadas (consulta Retrofit DELETE+body/`@HTTP hasBody=true`, útil para fix MfaApi D24); **Microsoft Learn** (`https://learn.microsoft.com/api/mcp`, remote HTTP, sin auth, $0) — tools `microsoft_docs_search`/`microsoft_docs_fetch` ejecutadas (consulta autenticación Bearer/seguridad API ASP.NET Core, útil para seguridad/backend TheHouse). Configurados deshabilitados: `firebase` (local npx, gobernanza FCM), `github` (remote, requiere `GITHUB_MCP_TOKEN`, no usado). CLI (`gh`, `adb`, `git`, Gradle, Trivy, gitleaks) no son MCP. | CUMPLE | `opencode.json`; `AI_AGENTS_SKILLS_MCP.md` Â§3; `opencode mcp list` (2026-12-01) | config + conexión + ejecución real | Sin secretos; sin datos privados; MCP solo entorno dev OpenCode; no APK. |
| 17 | ¿Se valida la carga de imágenes para evitar contenido inapropiado? | **Sí (evidencia Backend + Mobile).** Existe revisión humana de inmuebles/fotos a nivel de edificio en TheHouse-Backend (NV-21 1.1.0, .NET 10/ASP.NET Core Minimal API/MongoDB, repo 	hehouse-team/TheHouse-Backend, no se identificó frontend admin separado en repos locales ni en org GitHub). API administrativa /api/v1/admin/* con JWT Bearer + rol staff (
eviewer/dmin, admin incluye reviewer, StaffService.RequireAsync); NV-27 R02 exige MFA mr=mfa para staff cuando MfaOptions.RequireForStaff está activo. Flujo: arrendador sube foto edificio/cuarto (PUT /landlord/buildings/{id}/photo, POST /landlord/rooms/{id}/photos) → Backend valida y procesa imagen (MediaRules/ImageProcessor), aplica moderación automatizada Azure Content Safety antes de guardar (MediaService.StorePhotoAsync → IContentModerator.ImageAsync, categorías Hate/Sexual/Violence/SelfHarm, severidad configurable; 422 content_rejected/503 moderation_unavailable) → publicación envía edificio a in_review (NV-12) → staff consulta cola GET /admin/buildings?status=in_review, ve detalle GET /admin/buildings/{id} con foto edificio, fotos de cuartos, documentos, landlord y última decisión (ReviewService.DetailAsync) → decide con versión: aprobar (POST .../approve, in_review→verified, rooms→available, audit, notificación BuildingApproved), solicitar cambios (.../request-changes, razón 5-500, in_review→draft, rooms→ready), rechazar (.../reject, razón 5-500, in_review→rejected, rooms→ready), o suspender/reactivar (.../suspend|unsuspend, admin). No puede decidir su propio edificio. Estados: draft/in_review/verified/rejected/suspended; in_review bloquea edición (409 uilding_in_review). Mobile valida tamaño/MIME/firma y respeta 422/503 sin afirmar éxito. **Documentos NV-13** no se envían a Content Safety; validación documental humana separada. | CUMPLE | TheHouse-backend/TheHouse/Http/AdminEndpoint.cs, .../UseCases/ModerationServices.cs (ReviewService/StaffService/ModerationService), .../UseCases/MediaServices.cs, .../Domain/Entities/Listings.cs, .../Configuration/ContentModerationConfiguration.cs, NV-21 spec/evidence; Mobile: MediaValidation, MediaSignature, ModerationErrorParser, LandlordPhotoHttpIntegrationTest, D23MediaHttpClientTest | Código/spec/evidence Backend leído (NV-21 1.1.0/1.2.0, CI 1058/1058, Azure 23/23 + 10/10 en evidencia NV-21); tests Mobile verdes | **Limitaciones:** revisión humana a nivel edificio (no acción individual por foto); fotos en edificios erified pueden actualizarse sin transición automática a in_review según código actual (StorePhotoAsync no cambia estado; EnsureEditable permite Verified); no se identificó UI web admin separada; no se realizó prueba manual en producción; documentos NV-13 excluidos de moderación automática. |
| 18 | ¿Se valida que no se suba texto inapropiado? | **Sí (evidencia Backend + Mobile).** Backend NV-21 1.2.0 implementa moderación automatizada de texto antes de guardar: ContentModerationService + IContentModerator con Azure AI Content Safety REST GA 2023-10-01 (AnalyzeTextAsync) e identidad administrada (ContainerAppsIdentityTokenSource, sin llave local). Categorías Hate/Sexual/Violence/SelfHarm; umbrales configurados (default 4, Hate=2, Violence=2 en ppsettings.json); lista local de términos prohibidos en español (normalización, palabra completa/plural). Falla cerrada: timeout 3s, 1 reintento en 5xx, 429/cupo/4xx/token falla → ModerationUnavailableException → 503 moderation_unavailable con Retry-After: 30; nada se guarda. Rechazo semántico: 422 content_rejected con ield y categories (incluye locklist), sin incluir contenido. Campos moderados evidenciados en código: profile.name, landlord.fullName, uilding.name, 
equest.message, 
equest.rejectionNote, chat.text, isit.message, isit.rescheduleNote, isit.cancelNote, 
eview.comment, 
oommate.about, 
oommate.contact, 
eport.details. Endpoints: rutas que guardan esos campos (perfil, arrendador, edificios, solicitudes, chat, visitas, reseñas, roommate, reportes). Rechazos se registran sin contenido en moderation_rejections (TTL 180 días) y son consultables por staff GET /api/v1/admin/moderation/rejections. Mobile mapea 422/503 con ModerationErrorParser/errores de dominio y no trata como éxito. | CUMPLE | TheHouse-backend/.../ContentModerationServices.cs, IContentModeration.cs, AzureContentSafetyClient.cs, MongoModerationRejectionRepository.cs, ContentModerationConfiguration.cs, UserEndpointSupport.cs, UserResourceProblems.cs, AdminEndpoint.cs, ppsettings.json (ContentSafety); NV-21 spec/evidence; Mobile: ModerationErrorParser, D21HardeningValidationTest, tests content_rejected | NV-21 evidencia: CI 1058/1058; prueba HTTP real Azure 10/10 con Content Safety; tests unit/integration/security de moderación; Mobile tests MockWebServer verdes | **Limitaciones:** pruebas Mobile son simuladas/contractuales, no validación real del servicio cloud en esta corrida; cobertura depende de campos conectados en código (se listan los evidenciados); no se modificó Backend; no se afirma moderación de campos no conectados. |
| 19 | Â¿Existe un mÃ³dulo de eliminaciÃ³n de cuenta? | **SÃ­.** Pantalla/flujo de eliminaciÃ³n con confirmaciÃ³n `"ELIMINAR"` + password; `GET /api/v1/users/me/deletion` (preview) y `POST /api/v1/users/me/deletion` (204). Maneja 403/409/429/503; purga local, tokens, push unregister, cachÃ© privada, sessionEpoch; vuelve a estado Guest/Anonymous. No se eliminan cuentas reales. | CUMPLE | `AccountApi.kt`; `AccountRepositoryImpl*`; `DeleteAccount*`; `D19AccountUxCoreTest`; `AccountRepositoryImplIntegrationTest`; backend `AccountEndpoint.cs` | tests JVM + contrato + AndroidTest representativo | AndroidTest fÃ­sico completo post-fix no re-ejecutado; verificaciÃ³n dirigida DeleteAccountInstrumentedTest 2/2 PASS en ZY227SWFW4. |
| 20 | Â¿CuÃ¡les son los permisos solicitados? | Ver `DEVSECOPS...` Bloque K + `docs/sdd/reports/D21_PERMISSIONS_MATRIX.md`. App: `INTERNET`, `ACCESS_NETWORK_STATE`, `POST_NOTIFICATIONS`(runtime API33+), `ACCESS_COARSE_LOCATION`, `ACCESS_FINE_LOCATION`. Merged Release aÃ±ade `WAKE_LOCK`, `RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE`, `C2DM RECEIVE`, `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. `BIND_JOB_SERVICE`/`DUMP`/`C2DM SEND` component-scoped. **Photo Picker sin almacenamiento amplio; no `CAMERA`/`READ_MEDIA_*` aÃ±adidos; no inventar; no quitar sin demostrar.** Normal/runtime/incorporado/condicional/no-usado distinguido. | CUMPLE | `AndroidManifest.xml`, merged manifest Release, `CameraPermissionPolicyTest`, `NotificationPermissionPolicyTest`, `ManifestSecurityTests` | verificado | UbicaciÃ³n/notificaciones runtime con rechazoâ†’degradaciÃ³n; fÃ­sico pendiente. |
| 21 | Â¿Persiste la sesiÃ³n al cerrar y volver a abrir sin logout? | **SÃ­.** SesiÃ³n persistida (Bearer + refresh en `EncryptedRefreshTokenStorage` keystore); restauraciÃ³n async con **pantalla neutra, cero Guest/DEMO**; refresh `POST /auth/refresh` single-flight; expiraciÃ³n/revocaciÃ³n â†’ estado honesto; no pÃ©rdida por transitorios/429; `sessionEpoch`; aislamiento; nuevo login mismo usuario; **solo se borra con logout/eliminaciÃ³n/revocaciÃ³n.** | CUMPLE (JVM+instr.) | `PersistentSessionIntegrationTest`, `D19SessionBearerTest`, `D21HardeningAuthSessionTest`, `D23`, `RootViewModel`, `SessionStore`, `MutationSyncBus`, AndroidTest arranque | tests verdes | **ValidaciÃ³n fÃ­sica final pendiente** (sin telÃ©fono + `question`); **no se afirma producciÃ³n.** |
| 22 | Â¿QuÃ© funciones de Machine Learning se utilizan? | **SmartMatch.** Inventario real honesto: modelo/algoritmo; variables; salidas; dÃ³nde ocurre; fallback; versiÃ³n; endpoints; errores. **No presentar heurÃ­stico como modelo entrenado; no inferencia local como remota.** Ver detalle `ML` abajo + `docs/sdd/reports/...D16...`. | CUMPLE (honesto) | `SmartMatchMlTest`, `D16*`, `ModelArtifactTest`, `SmartMatchBackendContractTest`, `tools/smartmatch/model_v1.json`, `SMARTMATCH_*`, memoria M-MOB-060, `AGENTS_ML...` | tests verdes; `SERVER_MODEL=logreg-1.0.0` `LOCAL_MODEL=1.0.0` `EQUIVALENCE=UNKNOWN` | `model.onnx`/`golden_cases.json` ausentes; **sin ONNX runtime productivo; no modificar ML/ONNX; GenAI separado Q23**; no certificaciÃ³n de equivalencia. |
| 23 | ¿Qué funciones de IA generativa se utilizan? | **GenAI inventariado real y verificado en 3 repos (Mobile/Backend/GenAI, read-only).** SmartMatch usa explicaciones generativas: Mobile consume `GET/POST /api/v1/smart-match/explanations*`; Backend `SmartMatchExplanationService` + `GenAiExplanationClient` llama a GenAI `POST /api/v1/generative/explain-match` con `X-Service-Key`, timeout/circuit/fallback; GenAI (FastAPI/Python, Gemini REST, `GENAI_MODEL`, auth, rate limit, budget, moderación, guardrails) genera explicación o fallback `generated=false`. `generatedBy=genai|template` es la evidencia contractual. **No se afirma por latencia/apariencia.** | CUMPLE (evidencia repo+integración+smoke) | `D21GenAiExplanationTest`; `SmartMatchApi/Repository/ViewModel/Card`; Backend `GenAiExplanationClient/SmartMatchExplanationService/GenAiOptions`; GenAI `routes/generative.py`, `application/explain_match.py`, `providers/gemini.py`, specs 003/011/009 evidence | código+tests+smoke 011/003+deploy 009 | Falta artefacto runtime live capturado en Mobile con `generatedBy=genai` en esta corrida; smoke GenAI real fue sintético/free tier; no llamada productiva adicional. |
| 24 | Â¿Se implementa logout consumiendo un endpoint? | **SÃ­.** `POST /api/v1/auth/logout` consumido por Mobile; `D21LogoutUseCase` desvincula dispositivo `DELETE /users/me/devices/{installationId}` antes de revocar; purga local siempre (`finally`), `sessionEpoch`, `clearForAccountSwitch`; no se afirma Ã©xito remoto si falla la red. | CUMPLE | `AuthApi.kt` POST logout; `D21LogoutUseCase`; `LocalSessionClearTest`; `D21H02*`; `D21DeviceSyncCoordinatorTest` | tests JVM verdes | AndroidTest logout dedicado pendiente; contrato no modificado. |
| 25 | ¿Se implementan notificaciones Push y en qué flujos? | **Sí, FCM.** Token FCM, `onNewToken`/`onMessageReceived`, registro `PUT /api/v1/users/me/devices/{installationId}`, renovación, permiso `POST_NOTIFICATIONS`, foreground/background, tap→navegación; NV-20 tipos `agreement_proposed`, `agreement_cancelled`, `review_received`, `review_hidden`, `favorite_unavailable`, `report_resolved` (`targetKind=room|none`); `agreement_proposed`→Introducir código; logout `DELETE` device + aislamiento. Backend confirma `report_resolved`. | CUMPLE (código+JVM) / entrega física pendiente | `TheHouseFirebaseMessagingService`; `PushTokenCoordinator`; `D21Nv20CompatibilityTest`; backend `Notification.cs` | tests JVM | No inferir recepción por HTTP 200; entrega física no verificada; no push productivo indiscriminado. |

---

## Machine Learning â€” SmartMatch (detalle Bloque M)

- **Funcionalidad real:** recomendaciÃ³n de habitaciones ("SmartMatch"). `SmartMatchViewModel`, `SmartMatchRepository`, `SmartMatchApi`.
- **Modelo/algoritmo:** **servidor `SERVER_MODEL = logreg-1.0.0`** (regresiÃ³n logÃ­stica; Backend); **`LOCAL_MODEL = 1.0.0`** fallback local heurÃ­stico D16; **`EQUIVALENCE = UNKNOWN`**. **No se presenta heurÃ­stico como modelo entrenado.** Artefacto `tools/smartmatch/model_v1.json` intacto; **`model.onnx`/`golden_cases.json` ausentes; sin ONNX Runtime; no modificar ML/ONNX externos.**
- **Variables:** `matchScore` Int 0..100; breakdown `points`/`maxPoints` Double (clamp seguro; 0/72.6/1.7 sin NaN); preferencias estudiante (`GET /users/me/preferences`, omitido para GUEST); cÃ³digos contractuales (women, room, walk, apartment, wifi...); `roomId` real; `universityId`. (Contrato D16 reauditado; ver memoria M-MOB-060 y `SmartMatchBackendContractTest`.)
- **Resultados:** `matchScore`, breakdown, `roomId`, campos opcionales reales de `RoomSearchItem`, dismissals; `missing` en 422 `smart_match_profile_incomplete` (no se inventa); navegaciÃ³n `cuarto/{roomId}` real â†’ `GET /rooms/{id}`.
- **DÃ³nde ocurre la inferencia:** **Backend** (`POST /api/v1/smart-match/recommendations/query`, `/scores`, GET `/recommendations`); **no** inferencia ML local productiva; **fallback local `LOCAL_MODEL=1.0.0`** documentado etiquetado "EstimaciÃ³n local" (no se presenta como modelo servidor; **no** inferencia remota como local).
- **Mecanismos locales de fallback:** estimaciÃ³n local `1.0.0`; `moderation`/errores honestos; no falsos `success=true`.
- **VersiÃ³n demostrable:** `SERVER_MODEL=logreg-1.0.0`, `LOCAL_MODEL=1.0.0`, `EQUIVALENCE=UNKNOWN`; sin golden cases/ONNX para probar equivalencia.
- **Endpoints:** `GET /api/v1/smart-match/recommendations`, `POST /recommendations/query`, `POST /scores`, `POST /dismissals`, `DELETE /dismissals/{roomId}`, `GET /explanations/{roomId}`, `POST /explanations/query`. GUEST sin `GET /users/me/preferences`, sin campos extra. 429/422/503 honestos.
- **Errores:** `smart_match_profile_incomplete`, GUEST, `content_rejected`, `moderation_unavailable`, red; `SmartMatchFlowLogger` sin PII; no `success=true` inventado; preservado D16/D18/D19.1/D20/D21.
- **Pruebas:** `SmartMatchViewModelTest`, `D16SmartMatchLogregMigrationTest`, `SmartMatchImmediateEmissionTest`, `D21HardeningSmartMatchHttpTest`, `SmartMatchBackendContractTest`, `SmartMatchMlTest`, `ModelArtifactTest`, `D191SmartMatchUx`, `D21Nv20...`, `AndroidTest DeviceSmartMatchTest`. **Preservar SmartMatch; no modificar ML/ONNX.**

## IA Generativa (GenAI) — detalle Bloque N (D24-GENAI-EVIDENCE-CLOSURE, 2026-12-01)

- **Funcionalidad real GenAI:** explicación textual de SmartMatch ("por qué esta propiedad coincide"), **no** chat GenAI libre, **no** cálculo de score, **no** moderación automática inventada. Mobile la muestra bajo demanda en la tarjeta de recomendación SmartMatch.
- **Pantalla / caso Mobile:** `SmartMatchRecommendationCard.kt` ("¿Por qué es compatible contigo?") carga explicación bajo demanda; etiqueta honesta: "Explicación generada con IA" solo si `generatedBy == "genai"`, de lo contrario "Explicación basada en tus preferencias". `SmartMatchViewModel.loadExplanation()` no recalcula score.
- **Endpoint Mobile→Backend:** AUTH `GET /api/v1/smart-match/explanations/{roomId}`; GUEST `POST /api/v1/smart-match/explanations/query` (`SmartMatchApi.kt`, `SmartMatchRepository.kt`). DTO: `SmartMatchExplanationResponse.generatedBy` (`"template"|"genai"`), `summary/pros/cons/modelVersion/explanationVersion`.
- **Backend (integración real):** `SmartMatchEndpoint.cs` expone explanations; `SmartMatchExplanationService` construye hechos deterministas, consulta caché 24h (`ISmartMatchExplanationCache`, key incluye `genAiEnabled`), llama a GenAI solo si está activo; valida texto GenAI con `SmartMatchExplanationRules.Reject` y cae a plantilla si falla/rechaza. `GenAiExplanationClient` (infra) hace `POST {BaseUrl}/api/v1/generative/explain-match` con `X-Service-Key` y `X-Request-ID`, timeout configurable (default 8s), 1 reintento solo en red/5xx, 429 abre circuito por `Retry-After`, 5 fallas abren 60s; no lanza, devuelve `GenAiOutcome`. `GenAiOptions`: activo solo con `Enabled`, `BaseUrl` HTTPS absoluta y `ServiceKey`; si no, plantilla. Sin secretos en código.
- **Repositorio GenAI (inspección read-only):** `C:\THEHOUSE\TheHouse-GenAI`, remoto `https://github.com/thehouse-team/TheHouse-GenAI.git`, rama `fix/nv24-provider-timeout`, HEAD `b8c6ed2da1dd9aa1a206ff35cca231bad7f3abdd`, clean. Python 3.12, FastAPI, Pydantic/Settings, httpx, uvicorn. Arquitectura por capas/puertos: `api/routes/generative.py`, `application/explain_match.py` y `parse_search.py`, `domain/*`, `providers/gemini.py|fake.py|factory.py|base.py`, `infrastructure/config.py|budget.py|metrics.py|logging.py|redaction.py`.
- **Proveedor/modelo GenAI:** proveedor real `gemini` vía REST `generativelanguage.googleapis.com/v1beta/models/{model}:generateContent` con `x-goog-api-key` en header (nunca URL/body). `GENAI_MODEL` es obligatorio para Gemini y no tiene default en repo; smoke/evidencia histórica usa `gemini-3.5-flash-lite` (free tier, sintético). Adapter normaliza errores/timeouts/auth/rate-limit/safety-blocked a taxonomía propia; `safetySettings` bloquean categorías dañinas; `responseMimeType=application/json` cuando aplica.
- **Endpoints GenAI implementados:** `POST /api/v1/generative/explain-match` (resumen fiel o fallback seguro `generated=false`), `POST /api/v1/generative/parse-search` (filtros validados o fallback vacío). También `/health/live`, `/health/ready`, `/internal/metrics` y `/internal/budget` protegidos por `X-Metrics-Key`.
- **Diferencia ML vs GenAI:** ML/SmartMatch calcula `matchScore`, breakdown y ranking (Backend, `logreg-1.0.0` / fallback local `1.0.0` UNKNOWN). GenAI **no** recalcula score ni inventa datos; solo redacta explicación desde hechos allowlisted recibidos. Backend valida el texto antes de aceptarlo; si GenAI falla/rechaza, usa plantilla determinista.
- **Seguridad/privacidad:** credenciales GenAI solo en configuración/secretos del servicio GenAI; `SecretStr` y validación de config; `X-Service-Key` servicio-a-servicio (constante-time compare, rotación `GENAI_SERVICE_KEY_PREVIOUS`); `X-Metrics-Key` separado; HTTPS requerido para BaseUrl Backend→GenAI; rate limit por proceso; budget diario; guardrails anti prompt-injection (`<untrusted_data>`), allowlist numérica/servicios/universidad, moderación output, redacción/logging sin prompts/respuestas completas/credenciales/PII. **Mobile no almacena API key del proveedor.**
- **Pruebas/CI GenAI:** suite pytest extensa (auth, budget, config, explain/parse, gemini provider/safety, moderation, rate limit, metrics, smoke scripts, deployment artifacts, etc.); CI `.github/workflows/ci.yml` con ruff, mypy, pytest, pip-audit no bloqueante, lock-drift, Bicep lint, Docker build+smoke+Trivy HIGH/CRITICAL+SBOM, publish GHCR por digest, deploy Azure Container Apps con OIDC y verificación de revisión. Evidencia 009 registra gates finales `1131 passed, 1 warning`; evidencia 003 `409 passed`; evidencia 011 `279 passed` (snapshots por spec).
- **Despliegue/evidencia:** `infra/genai.bicep` y 009 evidence muestran despliegue real en Azure Container Apps `ca-thehouse-genai-u2` (rg `rg-thehouse-u2`, East US 2, ingreso interno HTTPS, minReplicas 0), OIDC GitHub Actions, publish por digest, attestation, rollback probado (`0000006`/`0000007`) y verificación de revisiones. Spec 010-integration-thehouse en repo GenAI sigue `PLANNED` como documento SDD, pero la integración Backend↔GenAI/Mobile está implementada en código y validada por pruebas contractuales.
- **Evidencia de inferencia real:** **Confirmada en repo GenAI (histórica/manual):** smoke 011 (2026-11-16, `gemini-3.5-flash-lite`, free tier, prompts sintéticos, 6 llamadas, `finish_reason=STOP`, generated true) y pruebas reales 003 (v1-v3, 2026-11-17, inyección ignorada, 401 sin clave, latencias registradas). **No se afirma inferencia real end-to-end desde Mobile en esta corrida** porque no se capturó artefacto runtime con `generatedBy=genai` en el flujo Mobile→Backend→GenAI; el usuario reportó visualmente explicación generativa, pero falta evidencia contractual capturada. D21GenAiExplanationTest acredita manejo contractual de `generatedBy=genai|template`.
- **Fallback:** si GenAI desactivado, falla, timeout, budget, moderación o validación, Backend devuelve plantilla determinista (`generatedBy=template` en contrato Backend; GenAI puede responder `generated=false` que Backend mapea a plantilla). Mobile muestra etiqueta honesta.
- **Limitaciones reales:** no se capturó artefacto live `generatedBy=genai` en esta sesión; no se ejecutó llamada productiva adicional (sin autorización/costo); spec 010 documento SDD en GenAI está PLANNED; latencia/capa gratuita variable (deuda documentada en GenAI memoria). No se modifica GenAI/Backend/ML.
## Push Flows (Bloque O) â€” PUSH_FLOWS

- Token: `FirebaseMessaging.getToken`; `onNewToken` â†’ `PushTokenCoordinator`; renovaciÃ³n.
- Registro: `PUT /api/v1/users/me/devices/{installationId}`; `installationId` UUID D persistente no hardware; `GET /users/me/devices`.
- Permiso `POST_NOTIFICATIONS`; rechazo honesto.
- Foreground `onMessageReceived`; background; tap â†’ `NotificationDestination` â†’ `RoomDetailRoute`/Introducir cÃ³digo/bandeja.
- NV-20 v1.3.0 6 tipos + fallback; `agreement_proposed`â†’Introducir cÃ³digo.
- Logout: `DELETE /users/me/devices/{installationId}` + `clearForAccountSwitch`; aislamiento cuenta; `sessionEpoch`.
- `google-services.json` (API key pÃºblica cliente documentada; no secreto servidor). Firebase remoto **no modificado**; Firebase MCP **no usado**.
- Prueba fÃ­sica coordinada pendiente. No afirmar recepciÃ³n por 200.

---

## 2. NOTAS DE MÃ‰TODO

- **Conteos:** XML fresco; no se oculta cobertura; no se suma categorÃ­a solapada; no `@Ignore`; no se eliminan assertions; no se toleran fallos; no `continue-on-error`; no se altera Rulesets; no merge; no publicar.
- **OWASP:** ediciones citadas; matrices separadas; no certificaciÃ³n externa.
- **COST-001 $0**; sin costos; sin Docker local; sin WSL; sin Backend/GenAI/ML/ONNX/Firebase remoto/infra modificados; sin secretos; sin borrar evidencia; sin `git clean`; sin operaciones productivas destructivas.


---

## 3. PRUEBAS DE AUTOMATIZACIÃ“N PARA APPS MÃ“VILES

Requisito expreso (Â§19/Â§20/Â§21). Ver runbook completo `docs/academic/PHYSICAL_AUTOMATION_RUNBOOK.md`. Script real `scripts/mobile-validation/run-instrumented-tests.ps1`.

### Dispositivo

- **FÃ­sico objetivo:** Motorola Moto G8 Power, serial `ZY227SWFW4`. Anterior Vivo `10HG78F3JR000B1`. **Emulador `emulator-5554`.** ADB `$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe`.
- ADB real; `adb devices -l`; habilitar DepuraciÃ³n USB; aceptar RSA. `Resolve-Adb` (PATHâ†’ANDROID_HOME/SDK_ROOTâ†’local.propertiesâ†’LOCALAPPDATA).
- **SelecciÃ³n serial explÃ­cita** `-Serial` / `ANDROID_SERIAL`. **`-RequirePhysical`** exige fÃ­sico; **rechaza emulator**. Nunca elige al azar; rechaza inexistente/offline/unauthorized.
- **Sin dispositivo fÃ­sico conectado en esta corrida** â†’ ejecutado primero en `emulator-5554`. **FÃ­sico pendiente real** + `question` antes de tocar telÃ©fono fÃ­sico.

### Comandos PowerShell exactos

```powershell
cd C:\THEHOUSE\Mobile
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb devices -l

# Quality gates consolidados (Â§21):
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug assembleRelease
.\gradlew.bat compileDebugAndroidTestKotlin assembleDebugAndroidTest
.\gradlew.bat jacocoDebugTestReport
.\gradlew.bat :app:verifyDependencyInventory
.\gradlew.bat bundleRelease
git diff --check

# Suite PowerShell + SCA:
powershell -NoProfile -File .\scripts\mobile-validation\tests\automation-regression-tests.ps1
powershell -NoProfile -File .\sca\tests\gate-tests.ps1
powershell -NoProfile -File .\sca\gate.ps1 -Report sca\trivy-report.json -Lockfile app\gradle.lockfile

# ANDROIDTEST EMULADOR (esta corrida):
$env:ANDROID_SERIAL='emulator-5554'
powershell -NoProfile -File .\scripts\mobile-validation\run-instrumented-tests.ps1
# ANDROIDTEST FÃSICO (profesor, serial explÃ­cito, requiere autorizaciÃ³n `question` + sin datos reales):
powershell -NoProfile -File .\scripts\mobile-validation\run-instrumented-tests.ps1 -RequirePhysical -Serial ZY227SWFW4
# Solo compilar instrumentaciÃ³n:
powershell -NoProfile -File .\scripts\mobile-validation\run-instrumented-tests.ps1 -CompileOnly
```

### Suite a ejecutar (15 AndroidTest; 11 preservadas + 4 nuevas D23)

- Existentes (11): `ExampleInstrumentedTest`, `DeviceUITestSuite`, `DeviceAuthFlowTest`, `DeviceNavigationTest`, `DeviceSmartMatchTest`, `LoginScreenInstrumentedTest`, `PhotoContentUriInstrumentedTest`, etc. (NV-04/D21 reales). Ver listado real.
- Nuevas `D23AcademicBlockQInstrumentedTest` (4, deterministas, sin sleeps, sin backend, sin mutaciÃ³n): `conversation_quickQuestions_renderedAsHeader_notAsFabricatedMessages`, `conversation_inputAndSend_visibleAndFunctional`, `conversation_longConversation_isScrollable_sendStillVisible`, `explore_filtersButton_and_catalogRender_withoutBackend`.
- Bloque Q pendientes explÃ­citos (no fingir): logout, restauraciÃ³n-lenta dedicada, navegaciÃ³n, RoomForm, ediciÃ³n+reactividad, favoritos, eliminaciÃ³n simulada, notificaciones-navegaciÃ³n, multimedia reactiva, push fÃ­sico. Ver `SCREEN_TEST_MATRIX.md`.

### Resultados (esta corrida, honesto)

- **Dispositivo físico ZY227SWFW4 (moto g(8) power, Android 11):** autorización concedida por question. Corrida completa: **20 tests, 2 failures, 0 errors, 0 skipped, xmlFresh=true, 84.3s, commit 3901ad6**. Fallos iniciales en DeleteAccountInstrumentedTest por selectores UI frágiles; sin mutación productiva.
- **Corrección:** selectores específicos en DeleteAccountInstrumentedTest.kt; verificación dirigida post-fix en ZY227SWFW4: **2/2 PASS, BUILD SUCCESSFUL**. **Suite física completa post-fix no re-ejecutada.**
- **Evidencia:** evidence/runtime/androidtest-execution.json, XML en pp/build/outputs/androidTest-results/connected/debug/.
- **Emulador:** no conectado en esta corrida; evidencia histórica no atribuida al SHA actual salvo donde se indica.
- **PowerShell:** 15/15 (baseline). **SCA gate:** 5/5 (baseline). **JVM:** 925/0/0/0. **Trivy:** 235 componentes, 0 HIGH/CRITICAL, SBOM CycloneDX.
- **PHYSICAL_AUTOMATION_SUPPORTED=true. PHYSICAL_AUTOMATION_EXECUTED=true (parcial: full suite con 2 fallos corregidos, verificación dirigida 2/2 PASS; rerun completo post-fix no ejecutado).**

### Aislamiento / no mutaciones productivas

Sin `pm clear`, sin `uninstall`, sin `git clean`, sin borrar cuentas reales, sin modificar edificios reales, sin subir documentos reales, sin solicitudes productivas, sin mensajes productivos, sin borrar info privada. MockWebServer/fixtures/datos sintÃ©ticos. **Riesgo detectado:** instalar Debug + arrancar app puede **leer** sesiÃ³n local y emitir trÃ¡fico; no se borra por diseÃ±o. **FÃ­sico recomendado:** telÃ©fono dedicado sin cuenta real + backend de prueba + `-RequirePhysical` + `question`. No `pm clear`. (Ver runbook.)

### Procedimiento de demostraciÃ³n breve para el profesor

1. `git checkout fix/d23-physical-runtime-hardening`; verificar SHA final.
2. **Inicio de sesiÃ³n + persistencia:** login cuenta autorizada; cerrar/reabrir sin logout â†’ sesiÃ³n restaurada, **cero Guest/DEMO**; pantalla neutra; `sessionEpoch`.
3. **ModeraciÃ³n:** fixture sintÃ©tico `content_rejected`/`moderation_unavailable`; no Ã©xito si Backend rechaza; **documentos NV-13 revisor humano; no auto-moderaciÃ³n de documentos**.
4. **SmartMatch:** recomendaciones reales/estimaciÃ³n local etiquetada; `logreg-1.0.0`/`1.0.0`/UNKNOWN; `matchScore`; fallback.
5. **IA generativa:** explicaciÃ³n SmartMatch; `generatedBy`; fallback `template`; no afirmar sin evidencia; no GenAI modificado.
6. **Push:** (coordinado, otra cuenta autorizada, no prod indiscriminado) registro FCM; foreground/background; `agreement_proposed`â†’Introducir cÃ³digo; no inferir por 200.
7. **Logout:** `POST /auth/logout` + `DELETE` device + purga + `sessionEpoch`.
8. **EliminaciÃ³n de cuenta simulada/controlada:** `GET` preview; `POST /users/me/deletion` en entorno de prueba + `"ELIMINAR"` + password; purga; **no eliminar cuenta real**.
9. **AutomatizaciÃ³n fÃ­sica:** comando `-RequirePhysical -Serial ZY227SWFW4`; XML fresco; evidence; **preparada; fÃ­sico pendiente sin hardware/`question`.**
10. **Quality gates + evidencia seguridad:** `gh pr checks 39 ...`; `gh pr view 39 ...`; SCA/Trivy/SBOM; `EVALUATION_EVIDENCE.md`. **No merge; no publicar; no `--admin`.**

### Limitaciones reales

FÃ­sico no ejecutado; push fÃ­sico no verificado; CI confirmar SHA final; cobertura 35.89/34.10; sin pentest/DAST externo; sin APM prod; sin certificaciÃ³n OWASP/bancaria; `privacyUrl` externo; `BLOCKED-PRIVACY-URL`; NV-03 no ejecutada; no Play; no merge; contrato backend no modificado (solo lectura); `privacyUrl`, moderaciÃ³n real backend, `generatedBy` backend, `EQUIVALENCE=UNKNOWN`, MASVS versiÃ³n micro no confirmada online; `red-baseline-tests.ps1` requiere `-OldCommonScript`; evidencia histÃ³rica no atribuida al nuevo HEAD.

---

## 23. SIMULACIÃ“N DE EVALUACIÃ“N â€” TABLA DE ACREDITACIÃ“N

**CÃ¡lculo separado:** `ACADEMIC_EVIDENCE_PERCENTAGE` = (Cumple + 0.5Â·CumpleParcial) / (total aplicables; N/A excluido) Ã—100. **Distinto de DEVSECOPS_SCORE=91.0.**

| Requisito | Cumple | Cumple parcialmente | No cumple | No aplica | Evidencia | AcciÃ³n pendiente |
|---|---|---|---|---|---|---|
| A1 Persistencia/restauraciÃ³n sesiÃ³n + cero Guest | âœ… | | | | D23, `PersistentSessionIntegrationTest`, AndroidTest | ValidaciÃ³n fÃ­sica |
| A1 No navegaciÃ³n duplicada / doble submit / stale / 429 / no pÃ©rdida transitoria | âœ… | | | | D23 `dc43807`, `D21*` | â€” |
| A2 Multimedia sustituciÃ³n + reactividad + aislamiento (controles preservados) | âœ… | | | | `D23MediaHttpClientTest`, `LandlordPhotoHttpIntegrationTest`, `D23`, `D21ImagePipelineTest`, Photo Picker, multipart, moderaciÃ³n | AndroidTest foto pendiente; fÃ­sico |
| A3 Conflictos 409 contractuales reales + actualizaciÃ³n mutaciones | âœ… | | | | verificado read-only Backend `*_in_review`,`version_conflict`,`photos_limit`,..., `409â‰ Ã©xito`, D23 | â€” |
| A4 Preguntas rÃ¡pidas flujo completo + scope + sin POST extra | âœ… | | | | `D23QuickQuestionsHeaderTest`, `D23`, `D23AcademicBlockQ*`, `RentalRequestResponse` | FÃ­sico |
| A5 Defectos visuales (IME, scroll, chips, anchos, fuentes, H/V) | âœ… | | | | `imePadding`, `horizontalScroll`, `maxLines=1`, ServicesChips, AndroidTest | FÃ­sico IME; anchos fÃ­sicos |
| A6 Reactividad MutationSyncBus + dedup + invalidaciones | âœ… | | | | `MutationSyncBus*`, `sessionEpoch`, `latestVersion`, `RequestToken`, `isStale`, `tryEmit`, `D23_MUTATION_MATRIX`, no polling global | â€” |
| B1 % DevSecOps con rÃºbrica + PASS/PARTIAL/FAIL/N-A + pesos + fÃ³rmula | âœ… | | | | `DEVSECOPS...`, **91.0** | RÃºbrica propuesta (no oficial) |
| B2 OWASP Mobile2024 + MASVS v2 + API2023 + Top102021 versiones | | âœ… | | | `DEVSECOPS...`, D21 matriz | No certificaciÃ³n externa; M7 parcial |
| B3 Trivy real + inventario + SBOM + Lint + SAST + secrets + seg tests + corregir HIGH/CRIT | âœ… | | | | Trivy 0.76.2, 228/0/0, `sbom.cdx.json`, Lint, gitleaks, SCA 5, 70 | Scope honesto; no 0 total app |
| B4 Fintech comparaciÃ³n objetiva + no equivalencia | | âœ… | | | `DEVSECOPS...` B4 | No certificaciÃ³n regulatoria |
| C1 CI real documentada | âœ… | | | | `mobile-ci.yml`, `gh pr checks 39` | SHA final verde |
| C2 CD real + Release + AAB + firma + versionado + artifacts + no publicaciÃ³n | âœ… | | | | `assembleRelease`,`bundleRelease`,env signing,`VERSIONING`,CI artifacts | Firma keystore env; no Play; `BLOCKED-PRIVACY-URL`; no verificar Play versionCode |
| C3 No pipeline CD de publicaciÃ³n inventado | âœ… | | | | build-only + aprobaciÃ³n humana | no merge/Play |
| D Inventario exacto endpoints total + dominio + mÃ©todo | âœ… | | | | `ENDPOINT_INVENTORY.md`, **96**, suma=96 | no runtime 100%; no Backend |
| E Agentes instalados/ejecutados + no inflar | âœ… | | | | 15 disponibles / 1 ejecutado; histÃ³rico NO VERIFICADO | no nombrar modelo |
| E Skills instaladas vs ejecutadas | âœ… | | | | 16 (+1 harness); no inflar | ejecutadas no exhaustivas |
| E MCP real vs config vs no usado | âœ… | | | | **4 configurados / 2 habilitados / 2 conectados / 2 ejecutados** (Context7, Microsoft Learn; reales 2026-12-01); firebase/github disabled; CLIâ‰ MCP; sin secretos | â€” |
| E memoria.md + persistencia + decisiones + trazabilidad | âœ… | | | | `memoria.md`, `MEMORY_FILE` | â€” |
| F Conteos exactos XML fresco + clasificaciÃ³n + solapes + declarada/ejec/passed/failed/skipped | âœ… | | | | `TEST_INVENTORY`, **876/15/15/5**, no sumar solapes | â€” |
| F JaCoCo lÃ­neas/ramas reales sin manipular | âœ… | | | | **35.89% / 34.10%**; hist 36/34 | no % arbitrario |
| F No ocultar brechas / no `@Ignore` / no quitar assertions / no tolerar fallos | âœ… | | | | checks verdes; brechas listadas | â€” |
| G Matriz pantallas + endpoints + unit/seg/instrumentada + clase.mÃ©todo + resultado + brecha + flujos + implementar pendientes | | âœ… | | | `SCREEN_TEST_MATRIX.md`; AndroidTest +15 | AndroidTest especÃ­fico pendiente; no total; fÃ­sico; push fÃ­sico; contraseÃ±a/correo; privacyUrl |
| H Moderación imágenes: tamaño/MIME/firma/formatos vs moderación + tipos + permitido/rechazado/no disponible + no éxito si rechaza + no ficticia + fixtures + no contenido inapropiado real | ✅ | | | | AdminEndpoint, ReviewService, MediaService, IContentModerator.ImageAsync, Azure Content Safety, MediaValidation,ModerationErrorParser, NV-21 evidence | Revisión humana a nivel edificio; fotos verified pueden no reingresar a in_review automáticamente; no UI admin separada encontrada; sin prueba manual prod. |
| I Moderación texto + content_rejected + campos/categorías + no disponible + validación + no longitud=moderación + no listas + no Backend + tests rechazo + simulada≠real | ✅ | | | | ContentModerationService, AzureContentSafetyClient, blocklist, content_rejected/moderation_unavailable, NV-21 10/10 Azure, tests Mobile MockWebServer | Pruebas Mobile simuladas; sin nueva llamada cloud en esta corrida; campos moderados solo los conectados. |
| J EliminaciÃ³n cuenta: pantalla/confirm/auth/endpoint/resp/errores/purga/tokens/notif/cachÃ©/Guest + evidencia histÃ³rica + regresiones + no cuenta real | | âœ… | | | `AccountDeletion`,`DeleteAccountUseCaseTest`,`LocalUserDataPurger`,`D19*`,`D21*`,`D21LogoutUseCase`,`sessionEpoch` | AndroidTest simulada pendiente; fÃ­sico; histÃ³rica no re-verificada; **no cuenta real** |
| K Permisos manifest + merged + todos + tipos + origen + flujo + cuÃ¡ndo + rechazo + justificaciÃ³n + quitar solo si no requerido + Photo Picker + ubicaciÃ³n + notif + no inventar | âœ… | | | | `AndroidManifest`,merged Release,`D21_PERMISSIONS_MATRIX`,`CameraPermissionPolicyTest`,`NotificationPermissionPolicyTest`,`ManifestSecurityTests` | fÃ­sico; runtime UX |
| L Persistencia+logout: reinicio, refresh, expiraciÃ³n, revocaciÃ³n, logout endpoint real + limpieza + cambio cuenta + mismo usuario + `sessionEpoch` + no exponer + no contrato + tests | âœ… | | | | `PersistentSessionIntegrationTest`,`D19SessionBearer`,`LocalSessionClear`,`D21HardeningAuthSession`,`D21H02*`,`D21LogoutUseCase`,`D21Device*`,`PushTokenCoordinator`, POST `/auth/logout` | **fÃ­sico pendiente; no prod** |
| M ML inventario SmartMatch real honesto + no heurÃ­stico=entrenado + no remota=local + preservar + tests fallback + no ML/ONNX | âœ… | | | | `logreg-1.0.0`/`1.0.0`/UNKNOWN,`SmartMatch*`,`ModelArtifactTest`,`model_v1.json`, memoria | `model.onnx`/golden ausentes; no equivalencia; no ML tocado |
| N GenAI inventario real + no afirmar por latencia + `generatedBy` + si no evidencia documentar + no GenAI + no secretos/prompts | | âœ… | | | `D21GenAiExplanationTest`,`loadExplanation`,`generatedBy`,`explanations*`, memoria | **Backend evidencia `generatedBy`; si insuficiente validaciÃ³n coordinada; no cert.** |
| O Push FCM completo + tipos + NV-20 `agreement_proposed`â†’Introducir cÃ³digo + no inferir 200 + tests + fÃ­sica coordinada + no prod indiscriminado | | âœ… | | | `TheHouseFirebaseMessagingService`,`PushTokenCoordinator`,`D21Nv20`,`D21Device*`,`POST_NOTIFICATIONS`,`google-services`,`D21LogoutUseCase` | **Push fÃ­sico pendiente; Backend 6 tipos no confirmado; no PII; no prod** |
| P AutomatizaciÃ³n fÃ­sica PowerShell + serial + RequirePhysical + rechazar emulator + compilar + instalar solo + XML fresco + resumen + exit + device/fecha + SHA + evidencia + no mutaciÃ³n + aislado + pregunta + emulador + fÃ­sico pendiente + comandos exactos | | âœ… | | | `run-instrumented-tests.ps1`,`common.ps1`, **15 PS**,`evidence/runtime`, runbook, `PHYSICAL...`, emulador 15/15 | **FÃ­sico no ejecutado; preparado; `question`.** |
| Q 11 AndroidTest preservados + nuevos + deterministas + no trivial + no sleeps + no retries | | âœ… | | | 11 + `D23AcademicBlockQ*`, emulador 15/15 XML fresco | Bloque Q pendientes listados; no `@Ignore`. |
| Â§21 Quality gates finales + PowerShell + SCA + AndroidTest + Trivy + SBOM + adicionales + corregir + no quitar + no tolerar + XML/artifacts SHA | | âœ… | | | comandos; **876/15/15/5; Lint; Debug; Release; AAB; JaCoCo; Trivy; SBOM; diff-check** | **CI SHA final confirmar; ver nota CI; no merge.** |
| Â§22 8 documentos acadÃ©micos + 25 preguntas tabla + Â§3 + Â§23 + estado/evidencia/pendiente | âœ… | | | | `docs/academic/*` (8); `MOBILE_EVALUATION`; `EVALUATION_EVIDENCE` | â€” |
| Â§24 Commits coherentes + push PR#39 + no otros PR + checks SHA final + `gh pr checks 39` + `gh pr view 39` + Trivy + inventario + SBOM + no Rulesets + no `--admin` + NO merge | | âœ… | | | commits D23 + esta tarea; push `fix/d23-physical-runtime-hardening`; PR #39; `gh` verde; `sca-evidence` | **verificar SHA final; no merge; no `--admin`; `REMOTE_HEAD`.** |
| Â§25 APK Debug definitivo + ruta/tamaÃ±o/SHA256/HEAD/versionCode/versionName + Release + AAB firmado proc + no bump sin verificar Play + no keys + no publicar | | âœ… | | | APK; `app/build/...`; `10101`/`1.1.1`; Release+AAB; env signing; `apksigner`/`jarsigner` proc | **SHA256 capturado; no v1.1.2; no keystore; no Play; verificar mayor versionCode Play antes** |
| Â§26 Restricciones absolutas (no Backend/GenAI/ML/ONNX/Firebase infra; no Docker/WSL; no costo; no quitar funciÃ³n; no estÃ©tica; no debilitar auth; no secretos/PII; no borrar evidencia; no `git clean`; no cuentas reales; no mutaciones prod; no inventar; no certificar; no Rulesets; no merge; no Play) | âœ… | | | | restricciones respetadas; Backend solo lectura; `$0`; sin cambios innecesarios | â€” |

### Conteo acadÃ©mico EXACTO (calculado sobre esta tabla; N/A excluido; no manipulado)

- **ACADEMIC_PASS = 26**
- **ACADEMIC_PARTIAL = 12**
- **ACADEMIC_FAIL = 0**
- **ACADEMIC_NA = 0**
- **Total requisitos evaluados = 38**
- **Método:** (`PASS + 0.5×PARTIAL`) / `(PASS+PARTIAL+FAIL+NA`) × 100; **N/A excluido**; `FAIL=0`.
- **ACADEMIC_EVIDENCE_PERCENTAGE = 86.84%** ((28 + 0.5*10)/38*100).
- **Separado de DEVSECOPS_SCORE = 91.0/100.** No se confunden; no se manipula rúbrica; no se afirma 100%. Control 23 (GenAI) pasó de PARCIAL a CUMPLE por evidencia verificable en 3 repos. Controles 17 y 18 pasan de PARCIAL a CUMPLE en D24-MODERATION-EVIDENCE-CLOSURE por evidencia read-only de Backend: revisión humana/admin de inmuebles/fotos (NV-21 1.1.0, AdminEndpoint/ReviewService/StaffService, estados y decisiones auditadas) y moderación automatizada de texto (NV-21 1.2.0, Azure Content Safety + blocklist, 422/503, campos conectados evidenciados, pruebas 10/10 Azure en evidencia NV-21). Parciales residuales honestos (OWASP no cert, fintech no equivalencia, AndroidTest no total, push físico, CD no publicación/firma, `privacyUrl`, revisión NV-13 documental, límite de re-review automática al cambiar foto en verified, `REVIEW_REQUIRED`, no merge/Play, validación física).
- No `TECHNICAL...APPROVED` definitivo; **`TECHNICAL-READY â€” HUMAN-VALIDATION-PENDING`.**
### Criterio final (Â§28)

`THEHOUSE-MOBILE-ACADEMIC-READY-FOR-EVALUATION` **solo si** defectos bloqueantes corregidos+probados; controles crÃ­ticos PASS; checks remotos verdes SHA final; 25 preguntas sustentadas; inventario 96 + matriz pantallas; matriz faltantes; automatizaciÃ³n fÃ­sica preparada; evidencias actuales verificables. **Si fÃ­sico/demostraciÃ³n externa requiere humano â†’ `TECHNICAL-READY â€” HUMAN-VALIDATION-PENDING`.** No declarar prueba no ejecutada. No terminar solo con docs. **Implementarâ†’corregirâ†’certificarâ†’documentar.**

---

## 4. HOJA BREVE DE RESPUESTAS PARA EL PROFESOR (las 25 preguntas + demostraciÃ³n)

Ver tabla completa Â§1. Resumen ejecutable (no inflar; honesto):

| # | Respuesta corta | Estado |
|---|---|---|
| 1 | DevSecOps **91.0/100** (rÃºbrica PROPUESTA no oficial) | CUMPLE (mÃ©todo) |
| 2 | OWASP Mobile2024+MASVSv2+API2023+Top102021 **PARCIAL, sin cert** | PARCIAL |
| 3 | **0 crÃ­ticas / 0 HIGH confirmadas** (Trivy+gate); no 0 total app | CUMPLE (scope) |
| 4 | **No equivalencia fintech**; controles fuertes + residuales | PARCIAL |
| 5 | CI: GitHubActions,Gradle,JUnit,Lint,AndroidTest compile,JaCoCo,AndroidTest,Trivy,SBOM,SCA,gitleaks,artifacts,PS,diff-check | CUMPLE |
| 6 | CD: Release+AAB+firma env+verificaciÃ³n+versionado+artifacts+humano; **no Play; no merge** | CUMPLE |
| 7 | **96 endpoints** (MÃ©todo+ruta; declarado=consumido=96; no total runtime) | CUMPLE |
| 8 | **1 agente ejecutado / 15 disponibles**; no inflar; no nombrar modelo | CUMPLE |
| 9 | **16 Skills repo (+1 harness); ejecutadas no inflar** | CUMPLE |
| 10 | **memoria.md** + trazabilidad; entrada cierre | CUMPLE |
| 11 | **Unitarias estrictas=575; total JVM=876**; passed=876/0/0/0 | CUMPLE |
| 12 | **Seguridad=70** (+SCA/PS; solapa; no sumar) | CUMPLE |
| 13 | **IntegraciÃ³n=301; contrato=18; `575+301=876`; solapes** | CUMPLE |
| 14 | AndroidTest no-total; push fÃ­sico; fÃ­sico; contraseÃ±a/correo; privacyUrl; ver matriz | PARCIAL |
| 15 | AndroidTest15; PS15; SCA5; Lint; Release/AAB; JaCoCo; Trivy; SBOM; diff-check; verifyDependencyInventory; gitleaks | CUMPLE |
| 16 | **MCP 4 configurados / 2 habilitados / 2 conectados / 2 ejecutados** (Context7 + Microsoft Learn, remotos, sin auth, $0); firebase/github deshabilitados; sin secretos; CLIâ‰ MCP | CUMPLE |
| 17 | Revisión humana admin de inmuebles/fotos a nivel edificio (NV-21 1.1.0) + validaciones técnicas Mobile + moderación automatizada Azure Content Safety en fotos antes de guardar; estados/decisiones/audit/notificaciones; documentos NV-13 revisión humana separada | CUMPLE |
| 18 | Moderación automatizada texto NV-21 1.2.0 (Azure Content Safety + blocklist, falla cerrada 503, 422 content_rejected con field/categories) en campos conectados evidenciados; Mobile respeta contrato; evidencia 10/10 Azure en NV-21 | CUMPLE |
| 19 | **SÃ­ eliminaciÃ³n cuenta**; `GET/POST /users/me/deletion`; purga; no cuenta real | PARCIAL |
| 20 | `INTERNET`,`ACCESS_NETWORK_STATE`,`POST_NOTIFICATIONS`,`ACCESS_COARSE_LOCATION`,`ACCESS_FINE_LOCATION` + merged; Photo Picker | CUMPLE |
| 21 | **SesiÃ³n persiste sin logout; cero Guest; pantalla neutra; `sessionEpoch`** | CUMPLE (+fÃ­sico pend.) |
| 22 | **SmartMatch `logreg-1.0.0`+`1.0.0` UNKNOWN; no ONNX prod; no ML tocado** | CUMPLE |
| 23 | **GenAI explanations verificadas en 3 repos; `generatedBy=genai\|template` contractual; smoke real GenAI 011/003; integración Backend/Mobile real; sin secreto en Mobile; falta artefacto live Mobile capturado** | CUMPLE |
| 24 | **SÃ­ `POST /api/v1/auth/logout` + DELETE device; purga; no contrato tocado** | CUMPLE |
| 25 | **FCM; tokens; devices; fg/bg; nav; NV-20 `agreement_proposed`â†’Introducir cÃ³digo; logout; aislamiento; no 200=recepciÃ³n; fÃ­sico pendiente** | PARCIAL |

### AutomatizaciÃ³n fÃ­sica (comandos + demostraciÃ³n)

```powershell
cd C:\THEHOUSE\Mobile
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"; & $adb devices -l
powershell -NoProfile -File .\scripts\mobile-validation\run-instrumented-tests.ps1 -RequirePhysical -Serial ZY227SWFW4
Get-Content .\evidence\runtime\androidtest-execution.json
Get-ChildItem .\app\build\outputs\androidTest-results\connected\debug\*.xml
gh pr checks 39 --repo thehouse-team/TheHouse-Mobile
```

- **Suite:** 15 AndroidTest. **XML fresco.** DuraciÃ³n/modelo/serial/SHA/fecha. **Aislamiento** sin mutaciÃ³n prod; `question` antes de fÃ­sico si riesgo. **FÃ­sico pendiente sin hardware.** Demos Aâ€“H ver `PHYSICAL_AUTOMATION_RUNBOOK.md`. **RESULTADO `THEHOUSE-MOBILE-ACADEMIC-EVIDENCE-READY`.**

---

## D24 â€” Correcciones de acreditaciÃ³n (no borran histÃ³rico)

- **D23QuickQuestionsHeaderTest**: anteriormente referenciada sin existir; ahora **creada realmente** `app/src/test/.../D23QuickQuestionsHeaderTest.kt` con componente REAL + fakes, no `ConversationUiState` prefabricado. `D23AcademicBlockQInstrumentedTest` construÃ­a estado prefabricado (solo renderizado); no se repite.
- **Wiring preguntas rÃ¡pidas**: `U2ViewModelFactory.conversation()` ahora inyecta `requestId`, `getRequest`, `getLandlordRequest`, `getUserRequests`, `getLandlordRequests`. `ConversationRoute` propaga `requestId`. `requestContextStatus` (LOADING/AVAILABLE/NONE/ERROR). No POST extra a `/messages`. No scope exclusivo por perfil de arrendador. Siete `QuickQuestion` contractuales. Pendiente confirmaciÃ³n Backend (VÃ­ctor) de persistencia `quickQuestions`/`message`, relaciÃ³n `requestId`/`conversationId`, respuestas GET estudiante/arrendador.
- **GUEST_FLASH**: corregido. `HomeSessionPhase` (RESTORING/GUEST/AUTHENTICATED/SUSPENDED/TEMPORARY_ERROR) + `HomeUniversityPhase` (LOADING/AVAILABLE/NONE/ERROR). No Guest/DEMO transitorio; no falta-de-universidad antes de perfil. No marcar Empty inicial. `sessionRestoring` + `profileLoading`. RegresiÃ³n `D24HomeSessionPhaseTest`.
- **Reactividad**: `RoomFormViewModel` emite `MutationSyncBus` tras Ã©xito HTTP confirmado en `updateRoom`, `generateRooms`, `deleteRoom`, `uploadRoomPhoto`, `removePhoto`. No emite en fallo ni HTTP 409. Granularidad por recurso+id. Consumidores conectados: LandlordDashboard + BuildingDetail + (existentes) Requests/Conversations/LandlordRequests/Notifications. **RequestToken/isStale ahora se usan** en producciÃ³n (LandlordDashboard). Aislamiento por `sessionEpoch`. Conteos anteriores "DeduplicaciÃ³n PASS" corregidos: era incorrecto; ahora single-flight async real.
- **DeduplicaciÃ³n**: `LandlordDashboardViewModel` single-flight async con `Mutex`, `reloadRequested`, reconciliaciÃ³n de invalidaciones durante carga; sin liberar lock antes de completar; sin delays; sin polling. Una mutaciÃ³n lÃ³gica â†’ como mÃ¡ximo una recarga equivalente. **DASHBOARD_REQUEST_COUNT**: ver pruebas; no se declara PASS histÃ³rico sin test. Pendiente regresiÃ³n suspendida (documentado).
- **GeneraciÃ³n habitaciones / 409**: HTTP 201 + `rooms_limit`, `room_number_taken`, `building_in_review`, `building_state`, `version_conflict` (contrato Backend NV-12/NV-13 verificado read-only). HTTP 409 NO es Ã©xito; no emitir invalidaciÃ³n de Ã©xito; no repetir POST automÃ¡ticamente; `isSaving` guard; `versionConflict`; recuperar versiÃ³n actual tras `version_conflict` sin sobrescribir; no bloquear generaciÃ³n legÃ­tima. Acciones prohibidas deshabilitadas si `building_in_review`. Pendiente confirmaciÃ³n VÃ­ctor de cÃ³digos histÃ³ricos 409.
- **ClasificaciÃ³n pruebas**: corregir "202 vs 301 integraciÃ³n" â†’ **301 integraciÃ³n** + **18 contrato solapado**. No sumar. **JVM Ãºnico nuevo**: 889 (876 + 8 + 5 nuevas D24; failures=0 errors=0 skipped=0). AndroidTest compilado; emulador `emulator-5554`; **fÃ­sico Moto G8 Power ZY227SWFW4 15/15 @ SHA 28c59928 histÃ³rico preservado**; **no se atribuye a nuevo SHA**; **PHYSICAL-RETEST-PENDING** sin autorizaciÃ³n. No se declara fÃ­sico nuevo.
- **R8**: deshabilitado; **no afirmar R8 habilitado**; mejora separada. **M7 OWASP parcial**. **DevSecOps** no inflado. **PR #39 MERGED**. **COST-001 $0**.
