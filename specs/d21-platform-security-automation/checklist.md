# D21 — Checklist

- [x] Gobernanza leída (constitution, AGENTS, memoria) y declaración de autorización
- [x] PR #36 verificado MERGED, base `54ece77`, rama creada desde origin/main
- [x] Spec/plan/task creados antes de implementar
- [x] Contratos Backend verificados en solo lectura (devices, moderación, GenAI, delete)
- [x] installationId UUID D persistente (DataStore, Mutex, estable)
- [x] DeviceApi/DTO/Repository/UseCases sin bodies default
- [x] DeviceSyncCoordinator: dedup, guest, rotación, red, logout, cambio de cuenta
- [x] onNewToken → sincronización; DI en AppContainer
- [x] D21LogoutUseCase: DELETE antes de revocar, outcome real, purga always
- [x] Moderación centralizada 422/503 con conservación de texto
- [x] GenAI: explicación bajo demanda con generatedBy honesto, score intacto
- [x] Permiso ACCESS_NETWORK_STATE añadido por uso real
- [x] androidTest reparado (4 archivos reescritos con APIs reales)
- [x] Scripts PowerShell de automatización (5 + common)
- [x] CI: compile/assemble androidTest añadidos sin bajar umbrales
- [x] Matrices OWASP / permisos / plataforma / trazabilidad
- [x] 631 tests / 0 failures / 0 errors
- [x] Gates: compile, unit, lint, assembleDebug, compile androidTest, assemble androidTest
- [ ] `connectedDebugAndroidTest` — sin dispositivo (adb no disponible)
- [ ] FCM real delivery — EXTERNAL_BLOCKER (Backend sin envío / secreto)
- [ ] Eliminación en cuenta desechable — sin autorización de cuenta
- [ ] CI remoto del PR — pendiente de push/PR
- [x] NV-20 §9.1 leído desde PR #103 (solo lectura); 6 tipos literales extraídos
- [x] Contrato propuesto vs mergeado vs productivo distinguido
- [x] DTOs/NotificationType tolerantes (String, sin enum estricto)
- [x] targetKind room + none + desconocido + targetId inválido → bandeja
- [x] Navegación RoomDetailRoute real; sin PropertyDetail ni propertyId
- [x] Push e in-app comparten el mismo resolver centralizado
- [x] Pruebas de 6 tipos, bandeja mixta, 200/404, guest, push y regresiones
- [ ] Despliegue productivo de los 6 tipos - NO CONFIRMADO (runtime pendiente)

## ADENDA VISUAL — checklist (ALCANCE ESTRICTO CORREGIDO)

- [x] Misma rama `feature/platform-security-automation` y PR #37 (sin rama/PR nuevos)
- [x] Cambios no autorizados restaurados desde `735a697` con `git checkout` (sin reset/force push)
- [x] Home: SOLO botón original "Publicar mi renta" movido antes del listado (mismo diseño/callback)
- [x] Home: SOLO tarjeta redundante de Privacidad retirada; disponible en drawer y flujos legales
- [x] Home: espaciados, tipografía, colores, tarjetas, SmartMatchPromo, buscador y header = `735a697`
- [x] Favoritos: SOLO `FavoriteCard` (título, precio, ubicación, distribución, acción quitar)
- [x] Conversación: SOLO burbujas, hora, campo de entrada y botón enviar
- [x] Sin estado vacío nuevo, divisor, chip compartido ni cambio de espaciado general
- [x] Sin tocar Backend/GenAI/ML/ONNX/infra/contratos/DTOs/sesión/navegación/Drawer/MainActivity/theme/componentes compartidos
- [x] Sin mover "Nuevo edificio" (pendiente del responsable de Backend)
- [x] 645 pruebas existentes preservadas
- [x] `git diff 735a697` revisado bloque por bloque: cada cambio justificado por una de las 4 solicitudes
- [x] Gates locales ejecutados (ver evidence.md)
- [ ] CI remoto del PR #37 verificado tras el commit correctivo
- [ ] Validación visual y aprobación humana - PENDIENTE
- [ ] Merge - NO AUTORIZADO (no ejecutar)

## Hotfix regresiones/imágenes (2026-11-27)
- [x] PR #37 verificado OPEN / MERGEABLE / CI SUCCESS antes de implementar.
- [x] Comparación visual 54ece77 vs 735a697 vs 24a0686 vs a71ada3 documentada.
- [x] Favoritos y Conversación restaurados a 735a697; Home con 3 bloques autorizados.
- [x] Causa P0 Publicar demostrada (callback desconectado) y corregida con efecto de navegación.
- [x] thumbnailUrl productivo verificado: relativo, HTTP 200, image/webp.
- [x] URLs relativas resueltas; cliente de imágenes sin Bearer.
- [x] Placeholder TheHouse en null/loading/error; galería compacta sin fotos.
- [x] Etiquetas en español aplicadas sin tocar serialización.
- [x] 657 tests / 0 failures; lint, assemble y androidTest SUCCESS; diff-check exit 0.
- [ ] Validación visual humana y renderizado en dispositivo (RUNTIME_PENDING).
- [ ] Merge de PR #37 (NO AUTORIZADO).

## ADENDA FINAL — cierre técnico y geolocalización (2026-11-27)

- [x] PR #37 verificado OPEN / MERGEABLE; base visual `3bbd1db` preservada.
- [x] Contratos de fotos y `universities/search` auditados en Backend (solo lectura).
- [x] Photo Picker gestionado por la UI existente de habitaciones (sin duplicar ni rediseñar).
- [x] `PhotoResponseDto` corregido; multipart/DELETE/422/503/413/415/409 probados con MockWebServer.
- [x] Moderación 422/503 conectada a formularios del arrendador con textos en español.
- [x] POST_NOTIFICATIONS: `askedOnce` persistido, una sola solicitud contextual, Ajustes para denegación permanente.
- [x] `CoordinateParser` con coma/Unicode/invisibles/límites/parcial; UI conserva texto original.
- [x] «Usar mi ubicación actual» solo en Ubicación; permiso contextual; sin GPS en background.
- [x] Universidades cercanas: Backend ordena y calcula distancia; sin Haversine local ni IDs inventados.
- [x] JaCoCo sin exclusiones: 33.16 % líneas / 31.49 % ramas.
- [x] 702 tests / 0 failures / 0 errors (669 + 33); 8 gates + cobertura SUCCESS.
- [ ] GPS físico, renderizado y `connectedDebugAndroidTest` — PENDING (sin dispositivo).
- [ ] Merge de PR #37 — NO AUTORIZADO.

## Adenda SCA (2026-11-29)

- [x] Documentación oficial de Trivy consultada; `*gradle.lockfile` seleccionado como artefacto soportado.
- [x] `app/gradle.lockfile` REAL generado con `--write-locks` (228 componentes, no inventado).
- [x] `:app:verifyDependencyInventory` falla si el inventario falta o está vacío.
- [x] Gate HIGH/CRITICAL sin `continue-on-error`, sin `ignore-unfixed` indiscriminado y sin excepciones.
- [x] 5 pruebas controladas del gate con fixtures separados (limpio, HIGH, vacío, inexistente, fallo escáner).
- [x] Regresión H-02 misma cuenta / nueva generación: RED→GREEN; 847/0/0.
- [x] Branch protection consultada en lectura: `main` NO protegida; operación admin documentada.
- [ ] CI remoto del HEAD final con job `sca` SUCCESS y componentes analizados > 0 (pendiente de push).
- [ ] Merge de PR #37 - NO AUTORIZADO.
- [x] CI remoto del HEAD final con job `sca` SUCCESS y 228 componentes analizados (run 46363117145).

## Cierre administrativo (2026-11-30)

- [x] Identidad GitHub y permiso admin verificados por API; repo público, plan free sin cambios.
- [x] Protección clásica 404 NO asumida como ausencia: ruleset activo `Main Protection` identificado y conservado.
- [x] `SCA inventory and blocking gate` agregado como check requerido; `Android quality gates` preservado.
- [x] strict/up-to-date, deletion, non_fast_forward, 1 aprobación y bypass preexistente verificados.
- [x] OWASP: 15 PASS / 1 WARN / 1 NOT_APPLICABLE; 88.24 % total y 93.75 % aplicables por separado.
- [x] DevSecOps 10/10 recalculado con protección efectiva de `main`.
- [x] Runbook operativo y matriz de escenarios pendientes preparados (NO ejecutados).
- [ ] Validación runtime humana (emulador/dispositivo/backend/producción) - PENDIENTE.
- [ ] Merge de PR #37 - NO AUTORIZADO.

## Hotfix automatización (2026-11-30)

- [x] `sdk.dir=C\:\\...` resuelto a ruta Windows válida (RED real reproducido).
- [x] `ANDROID_SERIAL` respetado; múltiples dispositivos sin selección bloquean.
- [x] 15/15 pruebas deterministas; RED→GREEN contra la versión anterior.
- [x] Emulador `emulator-5554` detectado; ADB real resuelto.
- [x] Consumidores verificados: check-device, build-and-install, run-unit-tests, collect-runtime-evidence.
- [ ] connectedDebugAndroidTest 10/10 - NO: 8 PASS / 2 FAIL por Espresso 3.5.1 vs API 37 (fuera de alcance, documentado).
- [ ] Merge de PR #37 - NO AUTORIZADO.

## Hotfix AndroidTest API 37 (2026-11-30)

- [x] Espresso resuelto 3.7.0 stable; fix oficial `getSystemService` documentado.
- [x] RED preservado: 8/10 con 2 `NoSuchMethodException` en HEAD 3783dd2.
- [x] GREEN: 2 pruebas targeted PASS; suite 10/10 en tres ejecuciones consecutivas.
- [x] XML fresco exigido por el script; ningún resultado antiguo certifica una ejecución nueva.
- [x] `Gradle fallÃ³` corregido a ASCII en `Invoke-Gradle`; PS 15/15 PASS.
- [x] Lockfile runtime sin cambios (228); Both CI checks verificados en HEAD final.
- [ ] Certificación en dispositivo físico - PENDIENTE (solo emulador).
- [ ] Merge de PR #37 - NO AUTORIZADO.

## Correcciones de certificación funcional (2026-11-30)

- [x] Selector de fecha con DatePicker; `yyyy-MM-dd` serializado; fecha opcional y limpiable.
- [x] `2026-13-99` rechazado; PATCH envía null en vez de cadena vacía.
- [x] GPS fuera de cobertura conserva coordenadas y muestra mensaje específico; sin búsqueda inválida.
- [x] Respuestas obsoletas de universidad y errores tardíos descartados por generación.
- [x] Mensajes concretos de rechazo de fotografías; optimización local preservada; temporales limpios.
- [x] Logs `enter_screen`/`viewmodel_created` en puntos reales; sin evidencia de duplicación HTTP por recomposición.
- [x] Notificaciones: sin duplicación demostrada; guards/ETag/FCM preservados.
- [x] Evidencia productiva registrada sin repetir mutaciones.
- [ ] Carga de fotos y creación de habitaciones certificadas en producción - PENDIENTE (sin evidencia nueva).
- [ ] Merge de PR #37 - NO AUTORIZADO.
