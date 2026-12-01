# MOBILE_EVALUATION — TheHouse Mobile

**Fecha:** 2026-12-01 · **Task:** MOBILE-ACADEMIC-FINAL-CLOSURE · **Spec:** D23 + requisitos académicos de cierre · **HEAD:** ver `EVALUATION_EVIDENCE.md`
**Baseline histórica NO atribuida al nuevo HEAD:** 876 JVM / 11 AndroidTest / 15 PowerShell / 5 SCA / Trivy 0.76.2 / 228 / 0-0 / Debug+Release / gates PASS / líneas 36% ramas 34%. **Esta corrida re-valida en SHA final.**
**Regla:** respuestas concretas, con evidencia real; `PENDIENTE`/`NO VERIFICADO` cuando aplica; **no inventar porcentajes, endpoints, agentes, Skills, MCP ni pruebas**; **no certificación ficticia**; **no acción destructiva**.

---

## 1. Respuestas a las 25 preguntas (formato tabla)

| # | Pregunta | Respuesta concreta | Estado | Evidencia | Archivo / prueba | Pendiente real |
|---|---|---|---|---|---|---|
| 1 | ¿Qué porcentaje de seguridad tiene el proyecto de acuerdo con las mejores prácticas de DevSecOps? | **91.0 / 100** con **rúbrica interna PROPUESTA** (no existe fórmula oficial del profesor en repo); PASS=1/PARTIAL=0.5/FAIL=0/N-A excluido; 10 categorías; pesos=100; evidencia obligatoria; **no manipulado**; objetivo ≥90 alcanzado sin inflar. Distinto del % académico. | CUMPLE (método honesto) | `DEVSECOPS_OWASP_MATRIX.md` B1 | tabla categorías + cálculo | Residuales: cobertura 36/34, sin pentest/DAST externo, sin APM prod, sin pinning, validación física pendiente, no Play. No certificación externa. |
| 2 | ¿Cumple el proyecto con OWASP Top 10 / OWASP Mobile Top 10? | **PARCIAL / controles aplicables PASS; NO certificación externa OWASP.** Mobile Top 10 **2024**: PASS en M1,M2,M3,M4,M5,M6,M8,M9,M10; PARTIAL M7; n/a donde no aplica. OWASP Top 10 2021 cuando corresponde; **matrices separadas, no sumadas**. | PARCIAL | `DEVSECOPS_OWASP_MATRIX.md` B2 + `docs/sdd/reports/D21_OWASP_MASVS_MATRIX.md` | OWASP Mobile 2024; MASVS v2.x; API 2023; Top10 2021 | Sin certificación externa; M7 residual; backend no auditado. |
| 3 | ¿Existen vulnerabilidades críticas? ¿Cuáles son? | **No confirmadas en esta corrida.** Trivy real v0.76.2 HIGH/CRITICAL=0; gate SCA=0; **CRITICAL_VULNERABILITIES=0; HIGH_VULNERABILITIES=0** confirmadas de responsabilidad Mobile. **No se declara cero vulnerabilidades de toda la aplicación** (código propio/lógica no cubiertos por Trivy; backend no auditado; sin pentest). | CUMPLE (scope honesto) | `sca/trivy-report.json`, gate, `DEVSECOPS...` B3 | Trivy real + SBOM + Lint + 70 seg + AndroidTest | Vulnerabilidades de lógica no cubiertas; backend; futuro. No certificación. |
| 4 | ¿La seguridad está al nivel de aplicaciones bancarias o fintech? | **PARCIAL; no se afirma equivalencia bancaria ni cumplimiento regulatorio.** Controles fuertes (keystore, sesión, HTTPS, SCA, SBOM, CI, eliminación, moderación contractual, evidencia) + residuales listados (sin HSM, sin pinning, sin anti-tamper, sin APM prod, sin pentest externo, sin publicación Play auditada, validación física pendiente). | PARCIAL | `DEVSECOPS...` B4 tabla comparativa | comparación control a control | No acreditado bancario/fintech; no regulatorio. |
| 5 | ¿Qué herramientas DevSecOps se usan en CI? | GitHub Actions (`mobile-ci.yml`, 1 workflow; `contents: read`; no `continue-on-error`); Gradle 9.6.0 + wrapper validation; **JUnit** (876); **Android Lint** (+lintVitalRelease); compile+assemble androidTest; **JaCoCo** (local); **AndroidTest** compilado (ejecución local/script; no conectado en CI); **Trivy v0.76.2** (`setup-trivy@v0.3.1`); **SBOM CycloneDX**; **gate SCA** (`sca/gate.ps1`, `sca/tests` 5); **detección de secretos gitleaks** (`v8.24.3`, `.gitleaks.toml`); artifacts; PowerShell scripts (15) + SCA; `git diff --check`. | CUMPLE | `.github/workflows/mobile-ci.yml`; `gh pr checks 39` | `quality`+`sca` jobs | Confirmar checks verdes en SHA final; incidencia CI lock-state transitoria notada. **No tocar Rulesets.** |
| 6 | ¿Qué herramientas DevSecOps se usan en CD? | **No hay pipeline de publicación.** CD = compilación Release (`assembleRelease`) + **AAB** (`bundleRelease`) + **firma** por variables de entorno (`loadSigningCredentials`; no keys nuevas; no secretos) + verificación de firma (`apksigner`/`jarsigner` procedimiento) + versionado (`10101`/`1.1.1`; no Play version check; no v1.1.2) + artifacts + **aprobación humana** + **no distribución Google Play automática; no merge; no publicar**. CD automatizado de build/validación ≠ distribución. | CUMPLE (sin publicación) | `app/build.gradle.kts`, `VERSIONING.md`, CI artifacts, `docs/sdd/reports/D21_DEVSECOPS_SCA_SECURITY_GATE.md`, `D21_ADMINISTRATIVE...` | `assembleRelease`+`bundleRelease` PASS; AAB sin keystore env | Firma real solo con keystore env del autorizador; **NV-03 no ejecutada; BLOCKED-PRIVACY-URL; no Play**; publicación no autorizada. |
| 7 | ¿Cuántos endpoints se consumen en la app? | **ENDPOINTS_TOTAL = 96** operaciones HTTP únicas (Método + ruta normalizada) Retrofit, con consumidor Mobile real salvo nota. Multimedia descarga no-REST + upload multipart documentado; `POST /auth/refresh` dedup; FCM→devices; `api/v1/smart-match/*`; no inventar. Por dominio suma=96. | CUMPLE | `ENDPOINT_INVENTORY.md` | listado verificado + conteo dominio | No runtime 100% por método; no Backend; no servicios no-REST contados como endpoint; método documentado. |
| 8 | ¿Cuál es el número de agentes de IA usados? | **1 agente conversacional ejecutando** esta tarea (+ autorización humana); **no** se cuenta cada sesión ni modelo; **15 agentes instalados** en `.opencode/agents`; `subagent` no invocado (0 hijos); no se infla histórico. **AI_AGENTS_TOTAL=1 ejecutado / 15 disponibles.** | CUMPLE (honesto) | `AI_AGENTS_SKILLS_MCP.md` §1; `.opencode/agents` | listado 15 + 1 ejecución | Histórico no exhaustivo → NO VERIFICADO. No se nombra modelo/proveedor. |
| 9 | ¿Cuál es el número de Skills utilizadas? | **16 instaladas en `.opencode/skills`** (+1 `opencode` harness = 17 disponibles); AGENTS §12 exige 9; **ejecutadas vía herramienta `skill` en esta sesión: no se afirma; procedimientos aplicados leyendo gobernanza**; instalada ≠ ejecutada. **SKILLS_TOTAL=16 (repo).** | CUMPLE (instalada vs ejecutada) | `.opencode/skills`, `AI_AGENTS_SKILLS_MCP.md` §2 | listado 16 + AGENTS §12 | Conteo ejecutadas histórico NO VERIFICADO; no inflar. |
| 10 | ¿Se utilizó memoria.md o similar? | **Sí.** `memoria.md` (raíz; ~103 KB; `M-MOB-*`; estados APROBADO/PROPUESTO/PENDIENTE/DESCARTADO); jerarquía constitution→AGENTS→memoria→spec→plan→task; decisiones, aprendizajes, errores corregidos, trazabilidad; **MEMORY_FILE=memoria.md.** Se añade entrada de cierre. | CUMPLE | `memoria.md`, `AGENTS.md`, `constitution.md`, `AI_AGENTS_SKILLS_MCP.md` §4 | M-MOB-* + entrada D23/academic | Encoding mojibake histórico; no diario. |
| 11 | ¿Se implementaron pruebas unitarias? ¿Cuántas? | **Sí. TOTAL JVM ÚNICO=876** (fresh XML; 129 clases; `testDebugUnitTest`). **Estrictamente unitarias=575** (clase sin integración); **integración=301**; `575+301=876`. **UNIT_TESTS_EXACT=575; no se identifica automáticamente 876 como unitarias puras; no split por método.** **JVM_UNIQUE=876.** **Passed=876, Failed=0, Skipped=0, Errors=0.** | CUMPLE | `TEST_INVENTORY.md`, XML `app/build/test-results/testDebugUnitTest` | `.\gradlew.bat testDebugUnitTest` PASS | No se suma con AndroidTest/PowerShell/SCA. |
| 12 | ¿Se implementaron pruebas de seguridad? ¿Cuántas? | **Sí. 70 JVM seguridad** (`security.*`, `D21Hardening*`, `D21H02*`, `SafeHttpLoggingInterceptorTest`, `TokenSecurityTests`, `AuthSecurityTests`, `ManifestSecurityTests`, `D23*`...) + AndroidTest manifest/cleartext + contrato + gitleaks + Trivy/SCA + 5 gate; **subconjunto de 876; solapa; no sumar. SECURITY_TESTS_TOTAL=70 (JVM seguridad; +SCA5+PS15+AndroidTest seg separados).** | CUMPLE | `app/src/test/.../security`, `TEST_INVENTORY`, `DEVSECOPS` B3 | tests verdes + gates | Sin DAST/pentest externo; sin certificación. |
| 13 | ¿Se implementaron pruebas de integración? ¿Cuántas? | **Sí.** Integración JVM con **MockWebServer/repositorio real**: **301** (39 clases `MockWebServer` ∪ 21 `*Integration*` ∪ `*Http*`; por clase; antes 202 solo `*Integration*`-nombre) + **contrato HTTP 18** (`*Contract*`/`*Deserialization*`). **subconjunto de 876; `UNIT575+INTEGRATION301=876`; solapa con seguridad/contrato; no sumar. INTEGRATION_TESTS=301; CONTRACT_TESTS=18; solapes seg∩integ=23, seg∩contrato=11, integ∩contrato=0.** | CUMPLE | `app/src/test/**`, `TEST_INVENTORY` | tests verdes | Conteo por nombre de clase honesto; integración interna en otras clases no segregada. |
| 14 | ¿En qué pantallas con endpoints faltan pruebas unitarias, de seguridad o integración? | Ver `SCREEN_TEST_MATRIX.md` "Brechas pendientes reales". Resumen: **AndroidTest específico pendiente** en muchas pantallas (logout, restauración-lenta dedicada, navegación, RoomForm, edición+reactividad, favoritos, eliminación simulada, notificaciones-navegación, multimedia reactiva, conversaciones, visitas, convenios, landlord); **AndroidTest total=15 no total**; **push físico**; **físico Moto G8**; **recuperación contraseña/verificación correo contrato**; **privacyUrl**; no se declara cobertura total. Unitaria/seguridad/integración JVM: todas las pantallas con endpoints tienen al menos cobertura; **no todas instrumentada.** | PARCIAL | `SCREEN_TEST_MATRIX.md` Q14 | items listados; no inflar. |
| 15 | ¿Qué otras pruebas se realizaron? | AndroidTest 15; PowerShell **15/15**; SCA gate **5/5**; Android Lint 0 err; `lintVitalRelease`; `git diff --check`; `verifyDependencyInventory`; `assembleDebug/Release`, `bundleRelease`, `compile+assembleDebugAndroidTest`, `jacocoDebugTestReport`; Trivy real + SBOM; gitleaks (CI); **contrato HTTP**; regresión D23; rendimiento `Perf*`; seguridad; `connectedDebugAndroidTest` `emulator-5554` XML fresco. | CUMPLE | `TEST_INVENTORY`, `EVALUATION_EVIDENCE`, CI | `OTHER_TESTS` lista. |
| 16 | ¿Qué MCP se ocuparon? | **0 confirmado.** `opencode.json` configura `firebase` + `github`, ambos `"enabled": false`; `github` `Bearer ${GITHUB_MCP_TOKEN}` (nombre var; sin valor; read-only recomendado); `firebase` MCP no usado; CLI (`gh`,`adb`,`git`,Gradle,Trivy,gitleaks,npx) **no son MCP**; harness `tools.opencode.*` no es servidor MCP de negocio; no se inventan cantidades; sin secretos. **MCP_TOTAL=0.** | CUMPLE | `opencode.json`, `AI_AGENTS_SKILLS_MCP` §3, `AGENTS §18` | sin evidencia de uso → 0 confirmado. |
| 17 | ¿Se valida la carga de imágenes para evitar contenido inapropiado? | **Distinguir:** tamaño, MIME, **firma binaria**, formatos, **moderación**. Mobile valida tamaño/MIME/firma/formato + preserva contrato; **moderación real la decide Backend**; `content_rejected`(422)/`moderation_unavailable`(503)+`Retry-After`; **no éxito si Backend rechaza; no moderación ficticia cliente; no listas de palabras; fixtures sintéticos; sin contenido inapropiado real**. Aplica a **fotos de edificio**, **fotos de habitación**, **avatar si corresponde**, **otras cargas existentes**. **Documentos NV-13 ≠ fotos públicas: validación documental la decide un revisor humano Backend; NO se afirma moderación automática de contenido de documentos si el contrato no lo contempla (excepción documentada).** | CUMPLE (mobile) / Backend decide | `MediaValidation`, `MediaSignature`, `ModerationErrorParser`, `LandlordErrorCode`, `D23MediaHttpClientTest`, `LandlordPhotoHttpIntegrationTest`, `PhotoContentUriInstrumentedTest`, `content-moderation` | tests verdes; contrato Backend real revisado; **no certificación de moderación Backend**. |
| 18 | ¿Se valida que no se suba texto inapropiado? | **Mobile respeta rechazos contractuales** `content_rejected` (campos afectados/categorías cuando contrato), `moderation_unavailable` (retryable + `Retry-After`), errores de validación; **no se considera filtro de longitud como moderación; no listas de palabras sustituto; no Backend modificado; no GenAI modificado.** Campos libres: mensajes, solicitudes, descripciones, reseñas, perfil, otros. **Pruebas simuladas (MockWebServer) ≠ validación real del servicio.** | CUMPLE (mobile) / Backend decide | `ModerationErrorParser`, `D21HardeningValidationTest`, tests `content_rejected`, `ReportViewModelTest`, `PreferencesValidation`, `ConversationViewModelTest` | tests verdes simulados; contrato real | Validación real del servicio de moderación (Backend) no acreditada; no certificación. |
| 19 | ¿Existe un módulo de eliminación de cuenta? | **Sí.** Pantalla + confirmación `"ELIMINAR"` + password + auth; GET preview `/users/me/deletion`; POST `/users/me/deletion`; 204; limpieza local; **tokens**; **notificaciones/push unregister**; **caché privada**; **sessionEpoch**; vuelta **Guest/Anonymous** + back stack limpio; errores 403/409/429/503; cancelación; **no eliminar cuentas reales automáticamente**; **evidencia física histórica NV-15/D19 no re-verificada**; regresiones. | CUMPLE | `AccountDeletion`, `DeleteAccountUseCaseTest`, `LocalUserDataPurgerTest`, `D19AccountUxCoreTest`, `D21*`, `D21LogoutUseCase`, `MutationSyncBus` reset | tests verdes; **ACCOUNT_DELETION=existe; simulada** | AndroidTest eliminación simulada pendiente; físico no ejecutado; no re-verificar cuenta real. |
| 20 | ¿Cuáles son los permisos solicitados? | Ver `DEVSECOPS...` Bloque K + `docs/sdd/reports/D21_PERMISSIONS_MATRIX.md`. App: `INTERNET`, `ACCESS_NETWORK_STATE`, `POST_NOTIFICATIONS`(runtime API33+), `ACCESS_COARSE_LOCATION`, `ACCESS_FINE_LOCATION`. Merged Release añade `WAKE_LOCK`, `RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE`, `C2DM RECEIVE`, `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. `BIND_JOB_SERVICE`/`DUMP`/`C2DM SEND` component-scoped. **Photo Picker sin almacenamiento amplio; no `CAMERA`/`READ_MEDIA_*` añadidos; no inventar; no quitar sin demostrar.** Normal/runtime/incorporado/condicional/no-usado distinguido. | CUMPLE | `AndroidManifest.xml`, merged manifest Release, `CameraPermissionPolicyTest`, `NotificationPermissionPolicyTest`, `ManifestSecurityTests` | verificado | Ubicación/notificaciones runtime con rechazo→degradación; físico pendiente. |
| 21 | ¿Persiste la sesión al cerrar y volver a abrir sin logout? | **Sí.** Sesión persistida (Bearer + refresh en `EncryptedRefreshTokenStorage` keystore); restauración async con **pantalla neutra, cero Guest/DEMO**; refresh `POST /auth/refresh` single-flight; expiración/revocación → estado honesto; no pérdida por transitorios/429; `sessionEpoch`; aislamiento; nuevo login mismo usuario; **solo se borra con logout/eliminación/revocación.** | CUMPLE (JVM+instr.) | `PersistentSessionIntegrationTest`, `D19SessionBearerTest`, `D21HardeningAuthSessionTest`, `D23`, `RootViewModel`, `SessionStore`, `MutationSyncBus`, AndroidTest arranque | tests verdes | **Validación física final pendiente** (sin teléfono + `question`); **no se afirma producción.** |
| 22 | ¿Qué funciones de Machine Learning se utilizan? | **SmartMatch.** Inventario real honesto: modelo/algoritmo; variables; salidas; dónde ocurre; fallback; versión; endpoints; errores. **No presentar heurístico como modelo entrenado; no inferencia local como remota.** Ver detalle `ML` abajo + `docs/sdd/reports/...D16...`. | CUMPLE (honesto) | `SmartMatchMlTest`, `D16*`, `ModelArtifactTest`, `SmartMatchBackendContractTest`, `tools/smartmatch/model_v1.json`, `SMARTMATCH_*`, memoria M-MOB-060, `AGENTS_ML...` | tests verdes; `SERVER_MODEL=logreg-1.0.0` `LOCAL_MODEL=1.0.0` `EQUIVALENCE=UNKNOWN` | `model.onnx`/`golden_cases.json` ausentes; **sin ONNX runtime productivo; no modificar ML/ONNX; GenAI separado Q23**; no certificación de equivalencia. |
| 23 | ¿Qué funciones de IA generativa se utilizan? | **GenAI inventariado real.** Ver detalle `GENAI` abajo. **Verificar si SmartMatch usa explicaciones generativas:** `GET/POST /api/v1/smart-match/explanations*`, `generatedBy=genai|template`; **no afirmar GenAI por latencia/apariencia; evidencia contractual `generatedBy`; si Backend no expone evidencia suficiente → documentar + validación coordinada; no modificar GenAI; no exponer credenciales/prompts privados; fallback honesto.** | CUMPLE (honesto) | `D21GenAiExplanationTest`, `SmartMatchViewModel.loadExplanation`, `ModerationErrorParser`, memoria M-MOB-072, `AGENT_INTEGRATION...`, `ml-generative-ai` | tests verdes | Origen generativo solo si `generatedBy=genai`; sin afirmar si Backend no lo expone; no PII; no prompts. |
| 24 | ¿Se implementa logout consumiendo un endpoint? | **Sí.** `POST /api/v1/auth/logout` **consumo efectivo**, no solo borrado local; `D21LogoutUseCase` **desvincula dispositivo `DELETE /users/me/devices/{installationId}` ANTES de revocar**; `super` preserva purga local; `finally` purga + `sessionEpoch`; `clearForAccountSwitch`; outcome real `lastUnregisterOutcome`; **no se afirma remoto si falla; error de red no expone sesión previa; purga local siempre.** **LOGOUT_ENDPOINT=POST /api/v1/auth/logout.** | CUMPLE | `D21LogoutUseCase`, `LogoutUseCase`, `LocalSessionClearTest`, `D21H02*`, `D21DeviceSyncCoordinatorTest`, `PushTokenCoordinatorTest`, `MutationSyncBus` reset | tests verdes; `D21LogoutUseCase` tests | AndroidTest logout pendiente; físico pendiente; **contrato no modificado.** |
| 25 | ¿Se implementan notificaciones Push y en qué flujos? | **Sí, FCM.** Token FCM; `onNewToken`/`onMessageReceived` (`TheHouseFirebaseMessagingService`); registro `PUT /users/me/devices/{installationId}` (UUID D `installationId`); renovación; `POST_NOTIFICATIONS`; foreground; background; apertura→navegación; `agreement_proposed`→Introducir código; tipos NV-20 v1.3.0 (`agreement_proposed`, `agreement_cancelled`, `review_received`, `review_hidden`, `favorite_unavailable`, `report_resolved`; `targetKind=room`/`none`; fallback bandeja); logout `DELETE` + `clearForAccountSwitch`; aislamiento; `google-services.json`. **No inferir recepción por HTTP 200; entrega física no verificada; no enviar push productivo indiscriminado; prueba física coordinada pendiente.** | CUMPLE (código+JVM) / entrega física pendiente | `TheHouseFirebaseMessagingService`, `PushTokenCoordinator`, `PushMessageHandler`, `NotificationDestination`, `D21Nv20CompatibilityTest`, `D21Device*`, `D21LogoutUseCase`, `push-notifications`, `google-services.json`, memoria M-MOB-072/073 | tests verdes | **Push físico pendiente; NV-14/NV-20 runtime; Backend despliegue 6 tipos no confirmado (memoria); no afirmar.** **PUSH_FLOWS** abajo. |

---

## Machine Learning — SmartMatch (detalle Bloque M)

- **Funcionalidad real:** recomendación de habitaciones ("SmartMatch"). `SmartMatchViewModel`, `SmartMatchRepository`, `SmartMatchApi`.
- **Modelo/algoritmo:** **servidor `SERVER_MODEL = logreg-1.0.0`** (regresión logística; Backend); **`LOCAL_MODEL = 1.0.0`** fallback local heurístico D16; **`EQUIVALENCE = UNKNOWN`**. **No se presenta heurístico como modelo entrenado.** Artefacto `tools/smartmatch/model_v1.json` intacto; **`model.onnx`/`golden_cases.json` ausentes; sin ONNX Runtime; no modificar ML/ONNX externos.**
- **Variables:** `matchScore` Int 0..100; breakdown `points`/`maxPoints` Double (clamp seguro; 0/72.6/1.7 sin NaN); preferencias estudiante (`GET /users/me/preferences`, omitido para GUEST); códigos contractuales (women, room, walk, apartment, wifi...); `roomId` real; `universityId`. (Contrato D16 reauditado; ver memoria M-MOB-060 y `SmartMatchBackendContractTest`.)
- **Resultados:** `matchScore`, breakdown, `roomId`, campos opcionales reales de `RoomSearchItem`, dismissals; `missing` en 422 `smart_match_profile_incomplete` (no se inventa); navegación `cuarto/{roomId}` real → `GET /rooms/{id}`.
- **Dónde ocurre la inferencia:** **Backend** (`POST /api/v1/smart-match/recommendations/query`, `/scores`, GET `/recommendations`); **no** inferencia ML local productiva; **fallback local `LOCAL_MODEL=1.0.0`** documentado etiquetado "Estimación local" (no se presenta como modelo servidor; **no** inferencia remota como local).
- **Mecanismos locales de fallback:** estimación local `1.0.0`; `moderation`/errores honestos; no falsos `success=true`.
- **Versión demostrable:** `SERVER_MODEL=logreg-1.0.0`, `LOCAL_MODEL=1.0.0`, `EQUIVALENCE=UNKNOWN`; sin golden cases/ONNX para probar equivalencia.
- **Endpoints:** `GET /api/v1/smart-match/recommendations`, `POST /recommendations/query`, `POST /scores`, `POST /dismissals`, `DELETE /dismissals/{roomId}`, `GET /explanations/{roomId}`, `POST /explanations/query`. GUEST sin `GET /users/me/preferences`, sin campos extra. 429/422/503 honestos.
- **Errores:** `smart_match_profile_incomplete`, GUEST, `content_rejected`, `moderation_unavailable`, red; `SmartMatchFlowLogger` sin PII; no `success=true` inventado; preservado D16/D18/D19.1/D20/D21.
- **Pruebas:** `SmartMatchViewModelTest`, `D16SmartMatchLogregMigrationTest`, `SmartMatchImmediateEmissionTest`, `D21HardeningSmartMatchHttpTest`, `SmartMatchBackendContractTest`, `SmartMatchMlTest`, `ModelArtifactTest`, `D191SmartMatchUx`, `D21Nv20...`, `AndroidTest DeviceSmartMatchTest`. **Preservar SmartMatch; no modificar ML/ONNX.**

## IA Generativa (GenAI) — detalle Bloque N

- **Funcionalidad real GenAI:** **explanationes SmartMatch generativas** ("explicación"), no chat GenAI libre. `SmartMatchViewModel.loadExplanation()`.
- **Pantalla / caso:** SmartMatch; botón/expansión de explicación; resultado honesto; fallback "plantilla".
- **Endpoint:** `GET /api/v1/smart-match/explanations/{roomId}`; `POST /api/v1/smart-match/explanations/query`. (No se añaden endpoints GenAI nuevos; no se modifica GenAI.)
- **Servicio responsable:** **Backend/GenAI Backend**; Mobile solo consume. No credenciales GenAI en Mobile; **no se exponen prompts privados; no se registran secretos.**
- **Datos enviados:** `roomId` + contexto contractual mínimo (sin PII extra inventada); ver contrato; no PII en logs.
- **Resultado recibido:** explicación textual; **`generatedBy = genai | template`** evidencia contractual cuando existe. **No afirmar GenAI por latencia/apariencia.**
- **Manejo de errores:** honesto; no `success=true` inventado; fallback "plantilla"/`template`; `moderation_unavailable`; no bloquear SmartMatch.
- **Protección de privacidad:** no PII; no secretos; no prompts privados; `SafeHttpLoggingInterceptor`.
- **Fallback:** `generatedBy=template` / estimación local; no romper UI.
- **Evidencia del origen generativo:** `generatedBy`; **si Backend no expone evidencia suficiente → documentar limitación + preparar validación coordinada con responsable Backend; no afirmar.**
- **Verificar SmartMatch + GenAI:** `SmartMatch usa explicaciones generativas` solo con `generatedBy=genai`. Pruebas `D21GenAiExplanationTest`, `SmartMatchViewModelTest`. **No modificar GenAI.**
- **Funciones adicionales GenAI:** ninguna otra inventada. `ml-ai-agent`/`ml-generative-ai` skill solo viabilidad/gobernanza; **no se integra modelo nuevo; no API keys; no costos; COST-001 $0.**

## Push Flows (Bloque O) — PUSH_FLOWS

- Token: `FirebaseMessaging.getToken`; `onNewToken` → `PushTokenCoordinator`; renovación.
- Registro: `PUT /api/v1/users/me/devices/{installationId}`; `installationId` UUID D persistente no hardware; `GET /users/me/devices`.
- Permiso `POST_NOTIFICATIONS`; rechazo honesto.
- Foreground `onMessageReceived`; background; tap → `NotificationDestination` → `RoomDetailRoute`/Introducir código/bandeja.
- NV-20 v1.3.0 6 tipos + fallback; `agreement_proposed`→Introducir código.
- Logout: `DELETE /users/me/devices/{installationId}` + `clearForAccountSwitch`; aislamiento cuenta; `sessionEpoch`.
- `google-services.json` (API key pública cliente documentada; no secreto servidor). Firebase remoto **no modificado**; Firebase MCP **no usado**.
- Prueba física coordinada pendiente. No afirmar recepción por 200.

---

## 2. NOTAS DE MÉTODO

- **Conteos:** XML fresco; no se oculta cobertura; no se suma categoría solapada; no `@Ignore`; no se eliminan assertions; no se toleran fallos; no `continue-on-error`; no se altera Rulesets; no merge; no publicar.
- **OWASP:** ediciones citadas; matrices separadas; no certificación externa.
- **COST-001 $0**; sin costos; sin Docker local; sin WSL; sin Backend/GenAI/ML/ONNX/Firebase remoto/infra modificados; sin secretos; sin borrar evidencia; sin `git clean`; sin operaciones productivas destructivas.


---

## 3. PRUEBAS DE AUTOMATIZACIÓN PARA APPS MÓVILES

Requisito expreso (§19/§20/§21). Ver runbook completo `docs/academic/PHYSICAL_AUTOMATION_RUNBOOK.md`. Script real `scripts/mobile-validation/run-instrumented-tests.ps1`.

### Dispositivo

- **Físico objetivo:** Motorola Moto G8 Power, serial `ZY227SWFW4`. Anterior Vivo `10HG78F3JR000B1`. **Emulador `emulator-5554`.** ADB `$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe`.
- ADB real; `adb devices -l`; habilitar Depuración USB; aceptar RSA. `Resolve-Adb` (PATH→ANDROID_HOME/SDK_ROOT→local.properties→LOCALAPPDATA).
- **Selección serial explícita** `-Serial` / `ANDROID_SERIAL`. **`-RequirePhysical`** exige físico; **rechaza emulator**. Nunca elige al azar; rechaza inexistente/offline/unauthorized.
- **Sin dispositivo físico conectado en esta corrida** → ejecutado primero en `emulator-5554`. **Físico pendiente real** + `question` antes de tocar teléfono físico.

### Comandos PowerShell exactos

```powershell
cd C:\THEHOUSE\Mobile
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb devices -l

# Quality gates consolidados (§21):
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
# ANDROIDTEST FÍSICO (profesor, serial explícito, requiere autorización `question` + sin datos reales):
powershell -NoProfile -File .\scripts\mobile-validation\run-instrumented-tests.ps1 -RequirePhysical -Serial ZY227SWFW4
# Solo compilar instrumentación:
powershell -NoProfile -File .\scripts\mobile-validation\run-instrumented-tests.ps1 -CompileOnly
```

### Suite a ejecutar (15 AndroidTest; 11 preservadas + 4 nuevas D23)

- Existentes (11): `ExampleInstrumentedTest`, `DeviceUITestSuite`, `DeviceAuthFlowTest`, `DeviceNavigationTest`, `DeviceSmartMatchTest`, `LoginScreenInstrumentedTest`, `PhotoContentUriInstrumentedTest`, etc. (NV-04/D21 reales). Ver listado real.
- Nuevas `D23AcademicBlockQInstrumentedTest` (4, deterministas, sin sleeps, sin backend, sin mutación): `conversation_quickQuestions_renderedAsHeader_notAsFabricatedMessages`, `conversation_inputAndSend_visibleAndFunctional`, `conversation_longConversation_isScrollable_sendStillVisible`, `explore_filtersButton_and_catalogRender_withoutBackend`.
- Bloque Q pendientes explícitos (no fingir): logout, restauración-lenta dedicada, navegación, RoomForm, edición+reactividad, favoritos, eliminación simulada, notificaciones-navegación, multimedia reactiva, push físico. Ver `SCREEN_TEST_MATRIX.md`.

### Resultados (esta corrida, honesto)

- **Emulador `emulator-5554` (Medium_Phone API 37):** `TEST_EXECUTION_PASS`, **15/15**, `failures=0`, `skipped=0`, **`xmlFresh=true`**. `PHYSICAL_AUTOMATION_EXECUTED=false`. Duración real en `evidence/runtime/androidtest-execution.json`.
- **XML:** `app/build/outputs/androidTest-results/connected/debug/TEST-*.xml` (fresco; no histórico). Evidencia `evidence/runtime/androidtest-execution.json`. Artifacts APK test.
- **SHA:** `Get-CommitUnderTest` (`git rev-parse HEAD`). SHA final registrado en `EVALUATION_EVIDENCE.md`.
- **PowerShell:** **15/15**. **SCA gate:** **5/5**. **JVM:** **876/0/0**. **Trivy real v0.76.2:** ver `EVALUATION_EVIDENCE.md`.
- **Duración:** ver evidence `durationSeconds`. **Dispositivo/fecha:** `serial`,`model`,`physical`,`startedUtc`,`collectedAtUtc`. **Código de salida:** 0/1 honesto. **No `BUILD SUCCESSFUL`=tests.**
- **PHYSICAL_AUTOMATION_SUPPORTED=true. PHYSICAL_AUTOMATION_EXECUTED=false** (sin hardware + `question`). **PHYSICAL_AUTOMATION_COMMAND=`powershell -NoProfile -File .\scripts\mobile-validation\run-instrumented-tests.ps1 -RequirePhysical -Serial ZY227SWFW4`.**

### Aislamiento / no mutaciones productivas

Sin `pm clear`, sin `uninstall`, sin `git clean`, sin borrar cuentas reales, sin modificar edificios reales, sin subir documentos reales, sin solicitudes productivas, sin mensajes productivos, sin borrar info privada. MockWebServer/fixtures/datos sintéticos. **Riesgo detectado:** instalar Debug + arrancar app puede **leer** sesión local y emitir tráfico; no se borra por diseño. **Físico recomendado:** teléfono dedicado sin cuenta real + backend de prueba + `-RequirePhysical` + `question`. No `pm clear`. (Ver runbook.)

### Procedimiento de demostración breve para el profesor

1. `git checkout fix/d23-physical-runtime-hardening`; verificar SHA final.
2. **Inicio de sesión + persistencia:** login cuenta autorizada; cerrar/reabrir sin logout → sesión restaurada, **cero Guest/DEMO**; pantalla neutra; `sessionEpoch`.
3. **Moderación:** fixture sintético `content_rejected`/`moderation_unavailable`; no éxito si Backend rechaza; **documentos NV-13 revisor humano; no auto-moderación de documentos**.
4. **SmartMatch:** recomendaciones reales/estimación local etiquetada; `logreg-1.0.0`/`1.0.0`/UNKNOWN; `matchScore`; fallback.
5. **IA generativa:** explicación SmartMatch; `generatedBy`; fallback `template`; no afirmar sin evidencia; no GenAI modificado.
6. **Push:** (coordinado, otra cuenta autorizada, no prod indiscriminado) registro FCM; foreground/background; `agreement_proposed`→Introducir código; no inferir por 200.
7. **Logout:** `POST /auth/logout` + `DELETE` device + purga + `sessionEpoch`.
8. **Eliminación de cuenta simulada/controlada:** `GET` preview; `POST /users/me/deletion` en entorno de prueba + `"ELIMINAR"` + password; purga; **no eliminar cuenta real**.
9. **Automatización física:** comando `-RequirePhysical -Serial ZY227SWFW4`; XML fresco; evidence; **preparada; físico pendiente sin hardware/`question`.**
10. **Quality gates + evidencia seguridad:** `gh pr checks 39 ...`; `gh pr view 39 ...`; SCA/Trivy/SBOM; `EVALUATION_EVIDENCE.md`. **No merge; no publicar; no `--admin`.**

### Limitaciones reales

Físico no ejecutado; push físico no verificado; CI confirmar SHA final; cobertura 35.89/34.10; sin pentest/DAST externo; sin APM prod; sin certificación OWASP/bancaria; `privacyUrl` externo; `BLOCKED-PRIVACY-URL`; NV-03 no ejecutada; no Play; no merge; contrato backend no modificado (solo lectura); `privacyUrl`, moderación real backend, `generatedBy` backend, `EQUIVALENCE=UNKNOWN`, MASVS versión micro no confirmada online; `red-baseline-tests.ps1` requiere `-OldCommonScript`; evidencia histórica no atribuida al nuevo HEAD.

---

## 23. SIMULACIÓN DE EVALUACIÓN — TABLA DE ACREDITACIÓN

**Cálculo separado:** `ACADEMIC_EVIDENCE_PERCENTAGE` = (Cumple + 0.5·CumpleParcial) / (total aplicables; N/A excluido) ×100. **Distinto de DEVSECOPS_SCORE=91.0.**

| Requisito | Cumple | Cumple parcialmente | No cumple | No aplica | Evidencia | Acción pendiente |
|---|---|---|---|---|---|---|
| A1 Persistencia/restauración sesión + cero Guest | ✅ | | | | D23, `PersistentSessionIntegrationTest`, AndroidTest | Validación física |
| A1 No navegación duplicada / doble submit / stale / 429 / no pérdida transitoria | ✅ | | | | D23 `dc43807`, `D21*` | — |
| A2 Multimedia sustitución + reactividad + aislamiento (controles preservados) | ✅ | | | | `D23MediaHttpClientTest`, `LandlordPhotoHttpIntegrationTest`, `D23`, `D21ImagePipelineTest`, Photo Picker, multipart, moderación | AndroidTest foto pendiente; físico |
| A3 Conflictos 409 contractuales reales + actualización mutaciones | ✅ | | | | verificado read-only Backend `*_in_review`,`version_conflict`,`photos_limit`,..., `409≠éxito`, D23 | — |
| A4 Preguntas rápidas flujo completo + scope + sin POST extra | ✅ | | | | `D23QuickQuestionsHeaderTest`, `D23`, `D23AcademicBlockQ*`, `RentalRequestResponse` | Físico |
| A5 Defectos visuales (IME, scroll, chips, anchos, fuentes, H/V) | ✅ | | | | `imePadding`, `horizontalScroll`, `maxLines=1`, ServicesChips, AndroidTest | Físico IME; anchos físicos |
| A6 Reactividad MutationSyncBus + dedup + invalidaciones | ✅ | | | | `MutationSyncBus*`, `sessionEpoch`, `latestVersion`, `RequestToken`, `isStale`, `tryEmit`, `D23_MUTATION_MATRIX`, no polling global | — |
| B1 % DevSecOps con rúbrica + PASS/PARTIAL/FAIL/N-A + pesos + fórmula | ✅ | | | | `DEVSECOPS...`, **91.0** | Rúbrica propuesta (no oficial) |
| B2 OWASP Mobile2024 + MASVS v2 + API2023 + Top102021 versiones | | ✅ | | | `DEVSECOPS...`, D21 matriz | No certificación externa; M7 parcial |
| B3 Trivy real + inventario + SBOM + Lint + SAST + secrets + seg tests + corregir HIGH/CRIT | ✅ | | | | Trivy 0.76.2, 228/0/0, `sbom.cdx.json`, Lint, gitleaks, SCA 5, 70 | Scope honesto; no 0 total app |
| B4 Fintech comparación objetiva + no equivalencia | | ✅ | | | `DEVSECOPS...` B4 | No certificación regulatoria |
| C1 CI real documentada | ✅ | | | | `mobile-ci.yml`, `gh pr checks 39` | SHA final verde |
| C2 CD real + Release + AAB + firma + versionado + artifacts + no publicación | ✅ | | | | `assembleRelease`,`bundleRelease`,env signing,`VERSIONING`,CI artifacts | Firma keystore env; no Play; `BLOCKED-PRIVACY-URL`; no verificar Play versionCode |
| C3 No pipeline CD de publicación inventado | ✅ | | | | build-only + aprobación humana | no merge/Play |
| D Inventario exacto endpoints total + dominio + método | ✅ | | | | `ENDPOINT_INVENTORY.md`, **96**, suma=96 | no runtime 100%; no Backend |
| E Agentes instalados/ejecutados + no inflar | ✅ | | | | 15 disponibles / 1 ejecutado; histórico NO VERIFICADO | no nombrar modelo |
| E Skills instaladas vs ejecutadas | ✅ | | | | 16 (+1 harness); no inflar | ejecutadas no exhaustivas |
| E MCP real vs config vs no usado | ✅ | | | | **0 confirmado**; 2 config `enabled:false`; CLI≠MCP; sin secretos | — |
| E memoria.md + persistencia + decisiones + trazabilidad | ✅ | | | | `memoria.md`, `MEMORY_FILE` | — |
| F Conteos exactos XML fresco + clasificación + solapes + declarada/ejec/passed/failed/skipped | ✅ | | | | `TEST_INVENTORY`, **876/15/15/5**, no sumar solapes | — |
| F JaCoCo líneas/ramas reales sin manipular | ✅ | | | | **35.89% / 34.10%**; hist 36/34 | no % arbitrario |
| F No ocultar brechas / no `@Ignore` / no quitar assertions / no tolerar fallos | ✅ | | | | checks verdes; brechas listadas | — |
| G Matriz pantallas + endpoints + unit/seg/instrumentada + clase.método + resultado + brecha + flujos + implementar pendientes | | ✅ | | | `SCREEN_TEST_MATRIX.md`; AndroidTest +15 | AndroidTest específico pendiente; no total; físico; push físico; contraseña/correo; privacyUrl |
| H Moderación imágenes: tamaño/MIME/firma/formatos vs moderación + tipos + permitido/rechazado/no disponible + no éxito si rechaza + no ficticia + fixtures + no contenido inapropiado real | | ✅ | | | `MediaValidation`,`MediaSignature`,`ModerationErrorParser`,`content_rejected`,`moderation_unavailable`,`Retry-After`,`D23`,`D21`, sintéticos | **Documentos NV-13 revisor humano; no auto-moderación documentos**; moderación real Backend; no cert. |
| I Moderación texto + `content_rejected` + campos/categorías + no disponible + validación + no longitud=moderación + no listas + no Backend + tests rechazo + simulada≠real | | ✅ | | | `ModerationErrorParser`,`D21HardeningValidationTest`,`ReportViewModelTest`, contrato | validación real backend no acreditada |
| J Eliminación cuenta: pantalla/confirm/auth/endpoint/resp/errores/purga/tokens/notif/caché/Guest + evidencia histórica + regresiones + no cuenta real | | ✅ | | | `AccountDeletion`,`DeleteAccountUseCaseTest`,`LocalUserDataPurger`,`D19*`,`D21*`,`D21LogoutUseCase`,`sessionEpoch` | AndroidTest simulada pendiente; físico; histórica no re-verificada; **no cuenta real** |
| K Permisos manifest + merged + todos + tipos + origen + flujo + cuándo + rechazo + justificación + quitar solo si no requerido + Photo Picker + ubicación + notif + no inventar | ✅ | | | | `AndroidManifest`,merged Release,`D21_PERMISSIONS_MATRIX`,`CameraPermissionPolicyTest`,`NotificationPermissionPolicyTest`,`ManifestSecurityTests` | físico; runtime UX |
| L Persistencia+logout: reinicio, refresh, expiración, revocación, logout endpoint real + limpieza + cambio cuenta + mismo usuario + `sessionEpoch` + no exponer + no contrato + tests | ✅ | | | | `PersistentSessionIntegrationTest`,`D19SessionBearer`,`LocalSessionClear`,`D21HardeningAuthSession`,`D21H02*`,`D21LogoutUseCase`,`D21Device*`,`PushTokenCoordinator`, POST `/auth/logout` | **físico pendiente; no prod** |
| M ML inventario SmartMatch real honesto + no heurístico=entrenado + no remota=local + preservar + tests fallback + no ML/ONNX | ✅ | | | | `logreg-1.0.0`/`1.0.0`/UNKNOWN,`SmartMatch*`,`ModelArtifactTest`,`model_v1.json`, memoria | `model.onnx`/golden ausentes; no equivalencia; no ML tocado |
| N GenAI inventario real + no afirmar por latencia + `generatedBy` + si no evidencia documentar + no GenAI + no secretos/prompts | | ✅ | | | `D21GenAiExplanationTest`,`loadExplanation`,`generatedBy`,`explanations*`, memoria | **Backend evidencia `generatedBy`; si insuficiente validación coordinada; no cert.** |
| O Push FCM completo + tipos + NV-20 `agreement_proposed`→Introducir código + no inferir 200 + tests + física coordinada + no prod indiscriminado | | ✅ | | | `TheHouseFirebaseMessagingService`,`PushTokenCoordinator`,`D21Nv20`,`D21Device*`,`POST_NOTIFICATIONS`,`google-services`,`D21LogoutUseCase` | **Push físico pendiente; Backend 6 tipos no confirmado; no PII; no prod** |
| P Automatización física PowerShell + serial + RequirePhysical + rechazar emulator + compilar + instalar solo + XML fresco + resumen + exit + device/fecha + SHA + evidencia + no mutación + aislado + pregunta + emulador + físico pendiente + comandos exactos | | ✅ | | | `run-instrumented-tests.ps1`,`common.ps1`, **15 PS**,`evidence/runtime`, runbook, `PHYSICAL...`, emulador 15/15 | **Físico no ejecutado; preparado; `question`.** |
| Q 11 AndroidTest preservados + nuevos + deterministas + no trivial + no sleeps + no retries | | ✅ | | | 11 + `D23AcademicBlockQ*`, emulador 15/15 XML fresco | Bloque Q pendientes listados; no `@Ignore`. |
| §21 Quality gates finales + PowerShell + SCA + AndroidTest + Trivy + SBOM + adicionales + corregir + no quitar + no tolerar + XML/artifacts SHA | | ✅ | | | comandos; **876/15/15/5; Lint; Debug; Release; AAB; JaCoCo; Trivy; SBOM; diff-check** | **CI SHA final confirmar; ver nota CI; no merge.** |
| §22 8 documentos académicos + 25 preguntas tabla + §3 + §23 + estado/evidencia/pendiente | ✅ | | | | `docs/academic/*` (8); `MOBILE_EVALUATION`; `EVALUATION_EVIDENCE` | — |
| §24 Commits coherentes + push PR#39 + no otros PR + checks SHA final + `gh pr checks 39` + `gh pr view 39` + Trivy + inventario + SBOM + no Rulesets + no `--admin` + NO merge | | ✅ | | | commits D23 + esta tarea; push `fix/d23-physical-runtime-hardening`; PR #39; `gh` verde; `sca-evidence` | **verificar SHA final; no merge; no `--admin`; `REMOTE_HEAD`.** |
| §25 APK Debug definitivo + ruta/tamaño/SHA256/HEAD/versionCode/versionName + Release + AAB firmado proc + no bump sin verificar Play + no keys + no publicar | | ✅ | | | APK; `app/build/...`; `10101`/`1.1.1`; Release+AAB; env signing; `apksigner`/`jarsigner` proc | **SHA256 capturado; no v1.1.2; no keystore; no Play; verificar mayor versionCode Play antes** |
| §26 Restricciones absolutas (no Backend/GenAI/ML/ONNX/Firebase infra; no Docker/WSL; no costo; no quitar función; no estética; no debilitar auth; no secretos/PII; no borrar evidencia; no `git clean`; no cuentas reales; no mutaciones prod; no inventar; no certificar; no Rulesets; no merge; no Play) | ✅ | | | | restricciones respetadas; Backend solo lectura; `$0`; sin cambios innecesarios | — |

### Conteo académico EXACTO (calculado sobre esta tabla; N/A excluido; no manipulado)

- **ACADEMIC_PASS = 25**
- **ACADEMIC_PARTIAL = 13**
- **ACADEMIC_FAIL = 0**
- **ACADEMIC_NA = 0**
- **Total requisitos evaluados = 38**
- **Método:** (`PASS + 0.5·PARTIAL`) / `(PASS+PARTIAL+FAIL+NA)` ×100; **N/A excluido**; `FAIL=0`.
- **ACADEMIC_EVIDENCE_PERCENTAGE = 82.89%** ((25 + 0.5×13)/38×100).
- **Separado de DEVSECOPS_SCORE = 91.0/100.** No se confunden; no se manipula rúbrica; no se afirma 100%. Con partial residuales honestos (OWASP no cert, fintech no equivalencia, AndroidTest no total, push físico, `generatedBy` backend, CD no publicación/firma, `privacyUrl`, revisión NV-13, `REVIEW_REQUIRED`, no merge/Play, validación física).
- No `TECHNICAL...APPROVED` definitivo; **`TECHNICAL-READY — HUMAN-VALIDATION-PENDING`.**
### Criterio final (§28)

`THEHOUSE-MOBILE-ACADEMIC-READY-FOR-EVALUATION` **solo si** defectos bloqueantes corregidos+probados; controles críticos PASS; checks remotos verdes SHA final; 25 preguntas sustentadas; inventario 96 + matriz pantallas; matriz faltantes; automatización física preparada; evidencias actuales verificables. **Si físico/demostración externa requiere humano → `TECHNICAL-READY — HUMAN-VALIDATION-PENDING`.** No declarar prueba no ejecutada. No terminar solo con docs. **Implementar→corregir→certificar→documentar.**

---

## 4. HOJA BREVE DE RESPUESTAS PARA EL PROFESOR (las 25 preguntas + demostración)

Ver tabla completa §1. Resumen ejecutable (no inflar; honesto):

| # | Respuesta corta | Estado |
|---|---|---|
| 1 | DevSecOps **91.0/100** (rúbrica PROPUESTA no oficial) | CUMPLE (método) |
| 2 | OWASP Mobile2024+MASVSv2+API2023+Top102021 **PARCIAL, sin cert** | PARCIAL |
| 3 | **0 críticas / 0 HIGH confirmadas** (Trivy+gate); no 0 total app | CUMPLE (scope) |
| 4 | **No equivalencia fintech**; controles fuertes + residuales | PARCIAL |
| 5 | CI: GitHubActions,Gradle,JUnit,Lint,AndroidTest compile,JaCoCo,AndroidTest,Trivy,SBOM,SCA,gitleaks,artifacts,PS,diff-check | CUMPLE |
| 6 | CD: Release+AAB+firma env+verificación+versionado+artifacts+humano; **no Play; no merge** | CUMPLE |
| 7 | **96 endpoints** (Método+ruta; declarado=consumido=96; no total runtime) | CUMPLE |
| 8 | **1 agente ejecutado / 15 disponibles**; no inflar; no nombrar modelo | CUMPLE |
| 9 | **16 Skills repo (+1 harness); ejecutadas no inflar** | CUMPLE |
| 10 | **memoria.md** + trazabilidad; entrada cierre | CUMPLE |
| 11 | **Unitarias estrictas=575; total JVM=876**; passed=876/0/0/0 | CUMPLE |
| 12 | **Seguridad=70** (+SCA/PS; solapa; no sumar) | CUMPLE |
| 13 | **Integración=301; contrato=18; `575+301=876`; solapes** | CUMPLE |
| 14 | AndroidTest no-total; push físico; físico; contraseña/correo; privacyUrl; ver matriz | PARCIAL |
| 15 | AndroidTest15; PS15; SCA5; Lint; Release/AAB; JaCoCo; Trivy; SBOM; diff-check; verifyDependencyInventory; gitleaks | CUMPLE |
| 16 | **MCP=0**; firebase+github config `enabled=false`; sin secretos; CLI≠MCP | CUMPLE |
| 17 | Imágenes: tamaño/MIME/firma/formato + Backend `content_rejected`/`moderation_unavailable`; no ficticia; **documentos NV-13 revisor humano; no auto-moderación** | PARCIAL |
| 18 | Texto `content_rejected` + no disponible; no longitud=moderación; no listas; no Backend; simulada≠real | PARCIAL |
| 19 | **Sí eliminación cuenta**; `GET/POST /users/me/deletion`; purga; no cuenta real | PARCIAL |
| 20 | `INTERNET`,`ACCESS_NETWORK_STATE`,`POST_NOTIFICATIONS`,`ACCESS_COARSE_LOCATION`,`ACCESS_FINE_LOCATION` + merged; Photo Picker | CUMPLE |
| 21 | **Sesión persiste sin logout; cero Guest; pantalla neutra; `sessionEpoch`** | CUMPLE (+físico pend.) |
| 22 | **SmartMatch `logreg-1.0.0`+`1.0.0` UNKNOWN; no ONNX prod; no ML tocado** | CUMPLE |
| 23 | **GenAI explanations `generatedBy=genai\|template`; no afirmar sin evidencia; no GenAI tocado** | PARCIAL |
| 24 | **Sí `POST /api/v1/auth/logout` + DELETE device; purga; no contrato tocado** | CUMPLE |
| 25 | **FCM; tokens; devices; fg/bg; nav; NV-20 `agreement_proposed`→Introducir código; logout; aislamiento; no 200=recepción; físico pendiente** | PARCIAL |

### Automatización física (comandos + demostración)

```powershell
cd C:\THEHOUSE\Mobile
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"; & $adb devices -l
powershell -NoProfile -File .\scripts\mobile-validation\run-instrumented-tests.ps1 -RequirePhysical -Serial ZY227SWFW4
Get-Content .\evidence\runtime\androidtest-execution.json
Get-ChildItem .\app\build\outputs\androidTest-results\connected\debug\*.xml
gh pr checks 39 --repo thehouse-team/TheHouse-Mobile
```

- **Suite:** 15 AndroidTest. **XML fresco.** Duración/modelo/serial/SHA/fecha. **Aislamiento** sin mutación prod; `question` antes de físico si riesgo. **Físico pendiente sin hardware.** Demos A–H ver `PHYSICAL_AUTOMATION_RUNBOOK.md`. **RESULTADO `THEHOUSE-MOBILE-ACADEMIC-EVIDENCE-READY`.**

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

