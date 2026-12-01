# AI_AGENTS_SKILLS_MCP — TheHouse Mobile

**Fecha:** 2026-12-01 · **Task:** MOBILE-ACADEMIC-FINAL-CLOSURE · Bloque E

## Principio de honestidad

Se inventaría lo que hay **evidencia real** de que existe y/o se usó. No se infla conteo. Distinguir **instalado/configurado** vs **ejecutado**. **No se leen configuraciones que contengan secretos** (`opencode.json` revisado sin volcar tokens; `GITHUB_MCP_TOKEN` se referencia por nombre de variable, nunca su valor).

## 1. Agentes de IA

### 1.1 Agentes disponibles (instalados en el repositorio)

Ubicación real: `.opencode/agents/*.md`. **15 agentes** (ficheros verificados):

Implementación / coordinación:
1. `sdd-guardian` — gobernanza SDD, autorización, alcance, trazabilidad.
2. `mobile-architect` — MVVM, Clean Architecture, UDF, lifecycle, modularidad.
3. `compose-ui-agent` — Jetpack Compose, state hoisting, UI State, accesibilidad, semántica, previews.
4. `networking-data-agent` — Retrofit, OkHttp, Kotlin Serialization, Room, DataStore, repositorios.
5. `offline-sync-agent` — offline-first, WorkManager, sincronización, conflictos.
6. `security-devsecops-agent` — seguridad Android, secretos, red, OWASP Mobile, SCA.
7. `testing-quality-agent` — unit/ViewModel/repository/Compose/instrumented/integration/security, cobertura.
8. `release-play-agent` — versionado, AAB, signing, Play, COST-001 (no publica sin autorización).
9. `cicd-agent` — pipeline CI (build/test/lint/artefactos), sin DevSecOps general ni release.
10. `privacy-agent` — privacidad, Data Safety, datos personales, permisos.
11. `notifications-agent` — diseño/gobernanza FCM (no implementa FCM).
12. `ml-ai-agent` — viabilidad/costo/gobernanza ML e IA generativa (no integra modelos).
13. `accessibility-agent` — TalkBack, foco, contraste, tamaños, navegación accesible.
14. `performance-agent` — startup, jank, memoria, batería, tamaño APK/AAB.
15. `evidence-auditor` — verifica evidencia real y trazabilidad.

Clasificación por rol:
- **Agentes de implementación:** ejecutan cambios dentro de spec autorizada (p.ej. `compose-ui-agent`, `networking-data-agent`, `security-devsecops-agent`, `cicd-agent`).
- **Agentes de revisión:** `sdd-guardian`, `evidence-auditor`, `testing-quality-agent`, `security-devsecops-agent`, `mobile-architect`.
- **Agentes auxiliares:** `notifications-agent`, `ml-ai-agent`, `privacy-agent`, `accessibility-agent`, `performance-agent`, `offline-sync-agent`, `release-play-agent` (analizan/proponen; no autorizan).

### 1.2 Agente principal que ejecuta esta tarea

- **Un único agente conversacional** (este asistente) actúa como agente de implementación + revisión en la sesión `D24-FINAL-SECURITY-AND-PROFESSOR-EVALUATION`, con autorización humana explícita del usuario. **No se cuenta cada sesión como agente distinto.** No se invocaron subagentes (`subagent` no usado).

### 1.3 Herramientas conversacionales y modelos LLM (no son agentes independientes)

- **OpenCode** (harness/CLI de agentes; skills `.opencode/skills`, agentes `.opencode/agents`, MCP). Las herramientas `shell/read/write/edit/grep/glob/webfetch/websearch/subagent/skill/question` no son "agentes".
- **Modelo LLM:** el modelo que ejecuta el agente. **No se afirma su nombre/proveedor aquí** (confidencialidad del modelo); no se cuenta como agente adicional.
- **`subagent`** puede crear agentes hijos; **en esta corrida no se invocó `subagent`**, por lo que no hay agentes hijos que contar.

### 1.4 Conteo honesto

- **Agentes instalados:** **15** (`.opencode/agents`).
- **Agentes ejecutados en esta sesión:** **1** (agente principal; sin `subagent`, sin agentes hijos).
- **AI_AGENTS_TOTAL (respuesta a pregunta 8):** se reporta **1 agente ejecutado / 15 disponibles**; **no** se inventa un número histórico de sesiones. La memoria `memoria.md` no registra un conteo exhaustivo de agentes por sesión histórica → **NO VERIFICADO** para sesiones pasadas.

## 2. Skills

Ubicación real: `.opencode/skills/<id>/SKILL.md`. **16 Skills instaladas en el repositorio** (listado verificado de directorios):

`accessibility`, `android-architecture`, `compose-quality`, `content-moderation`, `evidence-generation`, `github-actions-android`, `local-persistence-sync`, `ml-generative-ai`, `mobile-devsecops`, `mobile-security`, `networking`, `privacy-data-safety`, `push-notifications`, `release-play`, `sdd-compliance`, `testing`.

Adicionalmente el harness OpenCode expone la skill `opencode` (no reside en `.opencode/skills`); total disponible = **17**, instaladas en repo = **16**.

- **AGENTS.md §12 obligatorio (9):** `sdd-compliance`, `android-architecture`, `compose-quality`, `networking`, `local-persistence-sync`, `mobile-security`, `mobile-devsecops`, `testing`, `release-play`.
- **Instaladas:** **16** (repo) + 1 harness.
- **Ejecutadas en esta sesión (vía herramienta `skill`):** `evidence-generation` (invocada realmente en esta sesión para cierre de evidencia D24). Otras skills se aplicaron por lectura/procedimiento, pero **no se cuentan como invocadas por herramienta** si no hubo llamada `skill`. Históricamente no hay conteo exhaustivo → **NO VERIFICADO**.
- **SKILLS_TOTAL (pregunta 9):** **16 instaladas** en repo (+1 harness `opencode` = 17 disponibles). **Ejecutadas vía tool en esta sesión: 1 (`evidence-generation`).** No se infla.
## 3. MCP (Model Context Protocol)

### 3.1 Qué es MCP

Model Context Protocol (MCP) es un protocolo abierto para conectar clientes/agentes de IA con servidores que exponen herramientas, recursos, prompts e instrucciones estructuradas. En TheHouse Mobile se usa **solo en el entorno de desarrollo OpenCode** (no se incorpora al APK, no se agrega dependencia productiva Android, no se envían secretos ni datos privados del proyecto).

### 3.2 Configuración real

- **Archivo:** `opencode.json` (raíz, formato OpenCode v2 `mcp.servers`).
- **Fecha de integración/validación:** 2026-12-01.
- **OpenCode:** `v2.0.21`.
- **Validación:** `opencode mcp list` muestra `context7 connected`, `microsoft-learn connected`, `firebase disabled`, `github disabled`.
- **OPENCODE_CONFIG_VALID:** sí (JSON válido, formato v2, sin secretos).

### 3.3 Inventario MCP

| Servidor | Proveedor | URL oficial | Transporte | Auth | Permisos | Costo | Estado |
|---|---|---|---|---|---|---|---|
| `context7` | Upstash / Context7 | https://mcp.context7.com/mcp (docs: https://github.com/upstash/context7) | Remote Streamable HTTP | No requerida para uso básico; API key opcional para rate limits mayores (no usada) | Lectura de documentación/código de ejemplo | $0 | **ENABLED / CONNECTED / EXECUTED** |
| `microsoft-learn` | Microsoft | https://learn.microsoft.com/api/mcp (docs: https://learn.microsoft.com/en-us/training/support/mcp-get-started) | Remote Streamable HTTP | No requerida | Lectura de documentación oficial Microsoft/Azure | $0 | **ENABLED / CONNECTED / EXECUTED** |
| `firebase` | Google/Firebase | local: `npx -y firebase-tools@latest mcp` | Local stdio | Según CLI Firebase (no configurada) | Deshabilitado por gobernanza (AGENTS §18) | $0 | **DISABLED / NOT USED** |
| `github` | GitHub | https://api.githubcopilot.com/mcp/ | Remote HTTP | `Authorization: Bearer ${GITHUB_MCP_TOKEN}` (variable de entorno, **no presente/no usada**) | Read-only recomendado si se habilita | $0 | **DISABLED / NOT USED** |

- **MCP_CONFIGURED_TOTAL:** 4
- **MCP_ENABLED_TOTAL:** 2
- **MCP_CONNECTED_TOTAL:** 2 (verificado por `opencode mcp list`)
- **MCP_EXECUTED_TOTAL:** 2 (herramientas reales ejecutadas en esta sesión)

### 3.4 Ejecuciones reales (evidencia)

#### 3.4.1 Context7

- **Servidor:** `context7`
- **Herramientas MCP invocadas:** `resolve-library-id`, `query-docs` (ejecutadas vía `execute` en OpenCode; llamadas reales, no simuladas).
- **Fecha de ejecución:** 2026-12-01.
- **Consulta 1:** `resolve-library-id` con `libraryName="Retrofit"`, `query="HTTP DELETE request with body using @HTTP hasBody=true annotation in Retrofit"`.
- **Resultado 1 (sanitizado):** resolvió Retrofit a ID Context7 `/lysine-dev/retrofit` (High reputation, Benchmark 65.8, 632 snippets).
- **Consulta 2:** `query-docs` con `libraryId="/square/retrofit"`, `query="How to send HTTP DELETE request with a request body using @HTTP annotation and hasBody=true"`, `language="Kotlin"`.
- **Resultado 2 (sanitizado):** retornó documentación de Retrofit sobre declaraciones `@Body`, métodos HTTP y uso de anotaciones; fuente `github.com/lysine-dev/retrofit/.../declarations.md`. La consulta específica sobre `@HTTP(..., hasBody=true)` no apareció en los snippets top devueltos, pero la ejecución fue real y verificable.
- **Utilidad para TheHouse:** valida el enfoque de documentación para el fix real aplicado en M-MOB-089 (`MfaApi.kt` cambió `@DELETE`+`@Body` inválido por `@HTTP(method="DELETE", path="api/v1/users/me/mfa", hasBody=true)`). Confirma que Context7 puede consultarse para Retrofit/Kotlin/Android desde OpenCode sin credenciales ni costo.

#### 3.4.2 Microsoft Learn

- **Servidor:** `microsoft-learn`
- **Herramientas MCP invocadas:** `microsoft_docs_search`, `microsoft_docs_fetch` (ejecutadas vía `execute` en OpenCode; llamadas reales).
- **Fecha de ejecución:** 2026-12-01.
- **Consulta:** `microsoft_docs_search` con `query="ASP.NET Core Web API authentication bearer token security best practices mobile app"`.
- **Resultado (sanitizado):** devolvió resultados oficiales Microsoft Learn relevantes, incluyendo "Secure ASP.NET Core Blazor WebAssembly with ASP.NET Core Identity" (`/aspnet/core/blazor/security/webassembly/standalone-with-identity/`), "Configure JWT bearer authentication in ASP.NET Core" y "Authentication and authorization" (.NET MAUI architecture). Se ejecutó `microsoft_docs_fetch` sobre el primer resultado; contenido obtenido en markdown (sección token/cookie authentication, advertencia de seguridad sobre tokens en browser/mobile, recomendación de cookies donde aplique).
- **Utilidad para TheHouse:** aporta referencia oficial Microsoft para decisiones de autenticación Bearer/token en backends .NET/ASP.NET Core consumidos por app móvil; útil para contrastar prácticas de seguridad y para preguntas de evaluación sobre autenticación/seguridad de APIs.

### 3.5 Seguridad y límites

- **Sin secretos en repo:** `opencode.json` no contiene tokens; GitHub MCP usa `${GITHUB_MCP_TOKEN}` por referencia de entorno (no presente/no impreso).
- **Privilegio mínimo:** solo servidores remotos de lectura; GitHub/Firebase deshabilitados.
- **Sin datos sensibles:** consultas MCP no incluyeron secretos, tokens, PII, credenciales ni datos privados del proyecto.
- **Sin cambios productivos:** MCP no modifica APK, Backend, GenAI, infra, Firebase remoto ni código productivo Android.
- **Sin instalaciones globales/Docker/WSL/servicios de pago:** no requeridos.
- **CLI no es MCP:** `gh`, `adb`, `git`, Gradle, Trivy, gitleaks, `npx` no se cuentan como MCP.

**MCP_NAMES (habilitados/ejecutados):** `context7`, `microsoft-learn`. **MCP_NAMES (configurados deshabilitados):** `firebase`, `github`.

## 4. Memoria

- **Ubicación:** `memoria.md` (raíz del repo; ~103 KB). Encoding con mojibake histórico; contenido vigente.
- **Propósito:** memoria técnica persistente de **decisiones**, no diario. Entradas `M-MOB-NNN` con estado `APROBADO/PROPUESTO/PENDIENTE/DESCARTADO`.
- **Jerarquía:** `constitution.md` → `AGENTS.md` → `memoria.md` → spec → plan → task.
- **Decisiones registradas (muestra real):** MVVM/Clean/UDF; Kotlin 2.2.10; Compose M3; manual DI (`AppContainer`+`TheHouseApplication`, sin Hilt/Koin); sesión Bearer + refresh single-flight + `sessionEpoch`; `MutationSyncBus` + `latestVersion` + `RequestToken` + `isStale`; multimedia privada Bearer-only + caché privada off; SmartMatch `logreg-1.0.0` + fallback local; D19.1/D20/D21/D23; NV-*; Firebase MCP deshabilitado; GitHub MCP read-only; COST-001 $0.
- **Aprendizajes / errores corregidos (muestra real):** crash `LandlordProfileViewModel` factory; `RoomDetailRoute` `{roomId}` literal; `RoomApi` default body Retrofit; NPE por `_uiState` tras `init`; falsa `success=true`; `RequestToken`/`isStale` para respuestas obsoletas; `sessionEpoch` reset en logout; 429 tratamiento; Guest flash en restauración; deduplicación Home/polling; **"Semántica real de SharedFlow.tryEmit"**; **"No crear otra implementación de MutationSyncBus"**.
- **Trazabilidad con especificaciones:** entradas `M-MOB-*` enlazan spec/plan/task, gates reales (conteos de pruebas, lint, diff-check), evidencia `specs/*/evidence*`, `evidence/runtime/*`, `docs/sdd/reports/*`.
- **Esta tarea:** al cerrar, se añade entrada de cierre académico (ver `memoria.md`).

## 5. Evidencia

- `.opencode/agents/` (15), `.opencode/skills/` (17), `opencode.json` (2 MCP deshabilitados, sin secretos), `memoria.md`, `AGENTS.md`, `constitution.md`.
- Secretos: **no** se registran tokens; `google-services.json` contiene API key **pública de cliente** Firebase (documentada, no secreto de servidor); firma vía env; `.gitleaks.toml` + CI secret scan.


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

