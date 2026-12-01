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

- **Un único agente conversacional** (este asistente) actúa como agente de implementación + revisión en la sesión `MOBILE-ACADEMIC-FINAL-CLOSURE`, con autorización humana explícita del usuario. **No se cuenta cada sesión como agente distinto.**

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
- **Ejecutadas en esta sesión:** no se invocó la herramienta `skill` en esta corrida; el agente aplicó los procedimientos leyendo gobernanza + specs + skills disponibles. **0 ejecutadas vía herramienta `skill` en esta sesión.** Históricamente `memoria.md` registra uso de skills/agentes previos, pero **no un conteo exhaustivo** → **NO VERIFICADO**.
- **SKILLS_TOTAL (pregunta 9):** **16 instaladas** (17 con harness `opencode`); **N ejecutadas = verificar trazas; no inflar.**
## 3. MCP (Model Context Protocol)

Configuración real: `opencode.json`. **Sin secretos.**

Servidores configurados: **2**, ambos `"enabled": false`:

1. `firebase` — `npx -y firebase-tools@latest mcp`; **deshabilitado / no usado** hasta spec FCM autorizada; no se instala ni ejecuta (AGENTS §18).
2. `github` — `https://api.githubcopilot.com/mcp/`; `Authorization: Bearer ${GITHUB_MCP_TOKEN}` (variable de entorno; **nunca** se imprime valor); modo **read-only recomendado**; **deshabilitado** en esta corrida.

- **Servidores MCP realmente utilizados:** **0 confirmado.**
- **Herramientas CLI no se cuentan como MCP:** `gh` CLI, `adb`, `git`, Gradle, **Trivy**, `gitleaks`, `npx`, etc. **no** son servidores MCP. Ver Bloque C en `DEVSECOPS_OWASP_MATRIX.md`.
- Herramientas `tools.opencode.*` (list_mcp_resources/read_mcp_resource/session_*) del harness no equivalen a servidores MCP de negocio; **0 servidores MCP externos conectados** en esta evidencia. Si no hay evidencia suficiente → **NO VERIFICADO / 0 confirmado**.

**MCP_TOTAL = 0 confirmado** (2 configurados deshabilitados). **MCP_NAMES = ninguno activo; configurados deshabilitados: firebase, github.**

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
