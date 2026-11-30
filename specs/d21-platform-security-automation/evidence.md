# D21 — Evidencia

## Baseline
- `git rev-parse HEAD` = `54ece77747d5f3416bdf189ee1ede597c6a40f8f`
- `gh pr view 36 --json state,mergeCommit` = `MERGED`, mergeCommit `54ece77...`
- Working tree limpio antes de crear la rama.

## Gates ejecutados (salida real)

| Comando | Resultado |
|---|---|
| `.\gradlew.bat clean compileDebugKotlin --no-daemon` | BUILD SUCCESSFUL |
| `.\gradlew.bat compileDebugAndroidTestKotlin --no-daemon` | BUILD SUCCESSFUL |
| `.\gradlew.bat testDebugUnitTest --no-daemon` | BUILD SUCCESSFUL |
| `.\gradlew.bat lintDebug assembleDebugAndroidTest --no-daemon` | BUILD SUCCESSFUL |
| `git diff --check` | exit 0 (verificado antes del commit) |

Conteo real desde `app/build/test-results/testDebugUnitTest/TEST-*.xml` (93 suites): **631 tests, 0 failures, 0 errors**.
Baseline 602 → +29 nuevos (27 D21 device/moderation/coordinator + 2 GenAI).

## Hallazgos corregidos con evidencia

1. `androidTest` no compilaba: 378 errores en 4 archivos. Reescritos con ActivityScenario/Compose reales → `compileDebugAndroidTestKotlin` SUCCESS.
2. `dexBuilderDebugAndroidTest` fallaba por nombre de método con espacios en `LoginScreenInstrumentedTest.kt` → renombrado → `assembleDebugAndroidTest` SUCCESS.
3. `DeviceSyncCoordinator` reintentaba inmediatamente si la red ya estaba online → se exige transición offline→online.
4. FCM token se obtenía pero nunca se enviaba al Backend (`FCM-TOKEN-BLOCKED`) → DeviceApi + coordinador implementados.

## Estado runtime

- `adb` no disponible en el entorno → sin dispositivo físico/emulador.
- `connectedDebugAndroidTest`: **RUNTIME_PENDING**.
- FCM real delivery: **EXTERNAL_BLOCKER** (Backend no expone endpoint de envío; requiere `FIREBASE_SERVICE_ACCOUNT`).
- Eliminación real: **RUNTIME_PENDING** (sin cuenta desechable autorizada).

## ADENDA NV-20 v1.3.0 — evidencia

- PR Backend #103: `MERGED`, head `d23bb3cd63ede2b515c01efd1e1317068ab8f51a`, título «docs(NV-20): 1.3.0 propuesta — 6 avisos nuevos». Documento leído en modo solo lectura (§6.1, §9.1).
- Contrato propuesto ≠ mergeado ≠ productivo: el documento marca 1.3.0 como PROPUESTA pendiente de T09–T12; Backend main expone `Type`/`Kind` como `string`; despliegue de los 6 tipos NO confirmado (`health/live` OK, sin credenciales para bandeja).
- Seis tipos literales extraídos del contrato (no de etiquetas): `agreement_proposed`, `agreement_cancelled`, `review_received`, `review_hidden`, `favorite_unavailable`, `report_resolved`.
- `targetKind` nuevos: `room` (targetId id cuarto → `GET /rooms/{id}`, `RoomDetailRoute`), `none` (bandeja, sin exigir targetId).
- Sin enums estrictos en DTO (`String`), por lo que no hay `SerializationException` por valores futuros; los tipos se mapean a destino tipado con fallback.
- Tests nuevos: 14 (10 compatibilidad NV-20 + 4 room target HTTP). Total 645 / 0 failures / 0 errors (631 + 14).
- Gates tras adenda: `compileDebugKotlin`, `testDebugUnitTest`, `lintDebug`, `assembleDebug`, `assembleDebugAndroidTest` — todos SUCCESS.

---

## ADENDA VISUAL — evidencia (2026-11-27)

Gobernanza corregida por instrucción humana: trabajar sobre la rama existente
`feature/platform-security-automation` y el PR #37 abierto; sin rama nueva, sin PR #38,
sin merge; registrar como adenda visual de D21.

### Verificación previa del PR
- `gh pr view 37 --json number,title,state,baseRefName,headRefName,mergeable,url` =
  `37 | D21 — Platform, Security and Automation | OPEN | main | feature/platform-security-automation | MERGEABLE | https://github.com/thehouse-team/TheHouse-Mobile/pull/37`.
- Rama local sincronizada: `git pull --ff-only origin feature/platform-security-automation` → Already up to date.
- HEAD antes de la adenda: `735a697` (D21 NV-20 v1.3.0).
- Se eliminó el intento preliminar de rama/spec D22: `git branch -D feature/d22-visual-polish-ui` y
  `Remove-Item specs/d22-visual-polish-ui`. No quedan artefactos D22.

### Cambios visuales (solo presentación)
- Home (`HomeScreen.kt`): nuevo composable privado `PublishRentCta` (Surface de acento con
  `primaryContainer`, borde `primary` suave, icono `AddHome` y flecha) ubicado después de
  `SmartMatchPromo` y antes del header "Recomendados para ti"; el CTA secundario original al final
  se eliminó. "Privacidad" pasó de tarjeta `TheHouseCard` a acceso secundario compacto con
  `TheHouseTextAction` + icono, conservando `onOpenPrivacy`. Jerarquía de espaciado global
  `Arrangement.spacedBy(Spacing.lg)`; CTA sin FAB, sin nueva dependencia.
- Favoritos (`FavoritesScreen.kt`): `FavoriteCard` con título `titleLarge` y precio alineado a la
  derecha, ubicación con icono, metadata en `InfoChip`, etiqueta "Demo" como `StatusChip`,
  `HorizontalDivider` antes del CTA "Quitar de favoritos" (mismo `onRemove` / `removing`).
- Conversación (`ConversationScreen.kt`): `LazyColumn` con `spacedBy(Spacing.sm)` y
  `contentPadding`; estado vacío "Aún no hay mensajes" sin nuevo estado de ViewModel; burbujas con
  `padding(vertical = Spacing.xs)`, `widthIn(min = 96.dp, max = 320.dp)`, elevación `Elevations.card`
  del tema y etiqueta `labelMedium`; `HorizontalDivider` sobre el composer; contador
  "N / 1000 caracteres" (mismo valor `text.length`, sin cambiar el límite `take(1000)` del ViewModel);
  `FilledIconButton` con colores primarios explícitos.

### Confirmación de alcance cero funcional
- `git diff --name-only | Where-Object { $_ -match 'ViewModel|Dtos|Repository|UseCase|MainActivity|AndroidManifest|ui/theme|Domain|data/|notification|device/' }`
  → 0 archivos.
- Eventos preservados: `HomeEvent.PublishClicked`, `onOpenPrivacy`,
  `SmartMatchPromo(onClick = onNavigateToSmartMatch)`, `TheHouseSearchBar`,
  `Favorite.onRemove`, `ConversationEvent.ComposerChanged/Send`.
- "Nuevo edificio": NO modificado (pendiente del responsable de Backend).
- Sin Backend/GenAI/ML/ONNX/infra, contratos HTTP, secretos, permisos ni dependencias nuevas. COST-001 `$0`.

### Gates ejecutados (salida real, tras la adenda)
| Comando | Resultado |
|---|---|
| `.\gradlew.bat clean compileDebugKotlin --no-daemon` | BUILD SUCCESSFUL |
| `.\gradlew.bat testDebugUnitTest --no-daemon` | BUILD SUCCESSFUL |
| `.\gradlew.bat lintDebug --no-daemon` | BUILD SUCCESSFUL |
| `.\gradlew.bat assembleDebug --no-daemon` | BUILD SUCCESSFUL |
| `git diff --check` | exit 0 |

Conteo real desde `app/build/test-results/testDebugUnitTest/TEST-*.xml`:
**645 tests, 0 failures, 0 errors** (idéntico al baseline D21; ninguna prueba fue eliminada ni modificada).

### CI remoto del PR #37 (verificado tras push)
- `gh pr checks 37 --watch` → `Android quality gates` **pass** en ambos runs (commit final `2d7dd33`):
  - `https://github.com/thehouse-team/TheHouse-Mobile/actions/runs/46035190075/job/140628693461` (3m28s)
  - `https://github.com/thehouse-team/TheHouse-Mobile/actions/runs/46035185176/job/140628676266` (4m3s)
- Runs previos del commit `2d915e9` también pass: `46034528657` y `46034538488`.
- `gh pr view 37` tras el push: `OPEN`, `MERGEABLE`, head `feature/platform-security-automation`. Sin merge.

### Pendiente (registro anterior, supersedido por la corrección abajo)
- Validación visual y aprobación humana: PENDIENTE.
- Merge: NO AUTORIZADO / NO EJECUTADO.

---

## CORRECCIÓN POR EXCESO DE ALCANCE (2026-11-27)

El usuario rechazó el primer intento (`24a0686`). Se restauró la base visual aprobada
`735a697` y se reaplicaron SOLO las cuatro solicitudes autorizadas.

### Restauración
- `git checkout 735a697 -- HomeScreen.kt FavoritesScreen.kt ConversationScreen.kt`
  (sin `git reset --hard`, sin force push, sin reescribir historial; la implementación
  funcional D21 de `735a697` permanece intacta).
- Se eliminaron: tarjeta CTA nueva con icono/subtítulo/borde/flecha, cambio de `Spacing.xl`→`lg`,
  acceso de Privacidad rediseñado, `InfoChip`/`StatusChip`/`HorizontalDivider` en Favoritos,
  estado vacío/divisor/`contentPadding`/cambio de espaciado general en Conversación.

### Verificación bloque por bloque contra `735a697`
| Archivo | Bloques modificados | Solicitud que lo justifica |
|---|---|---|
| `HomeScreen.kt` | 1) `TheHouseSecondaryButton("Publicar mi renta")` movido de la cola a antes del listado; 2) tarjeta `TheHouseCard(onClick = onOpenPrivacy)` eliminada | (1) Reubicar Publicar; (2) Retirar Privacidad redundante |
| `FavoritesScreen.kt` | Solo `FavoriteCard`: `titleLarge`, alineación `Top`, `spacedBy(xs)` interno, `spacedBy(md)` externo; precio/ubicación/CTA sin cambios funcionales | (3) Mejorar tarjetas de Favoritos |
| `ConversationScreen.kt` | 4 bloques: etiqueta `labelMedium`, `widthIn(min=96,max=320)` + padding vertical, hora con alpha 0.85, contador `N / 1000`, colores del botón enviar | (4) Mejorar estética de Conversación |

- Todo lo demás de esos archivos es byte-idéntico a `735a697`.
- `PrivacyTip`/`onOpenPrivacy` se conservan en la firma (test estructural `HomeAccountBlockRemovalTest`
  exige `onOpenPrivacy`). Privacidad verificada en `DrawerItemCatalog` (guest + auth),
  `DrawerNavigationCatalog`, `MainActivity` y `AppRoutes.privacy`; drawer NO modificado.
- Sin componentes compartidos, tema global, ViewModels, DTOs, repositorios, casos de uso,
  navegación, FCM, permisos, Backend, GenAI, ML, ONNX ni "Nuevo edificio".
- `git diff --name-only 735a697 -- app/src/main` filtrado por
  `ViewModel|Dtos|Repository|UseCase|MainActivity|AndroidManifest|ui/theme|Domain|data/|notification|device/|components/`
  → **0 archivos**.

### Gates tras la corrección
| Comando | Resultado |
|---|---|
| `.\gradlew.bat compileDebugKotlin --no-daemon` | BUILD SUCCESSFUL |
| `.\gradlew.bat testDebugUnitTest --no-daemon` | BUILD SUCCESSFUL |
| `.\gradlew.bat lintDebug --no-daemon` | BUILD SUCCESSFUL |
| `.\gradlew.bat assembleDebug --no-daemon` | BUILD SUCCESSFUL |
| `git diff --check` | exit 0 |

Conteo real: **645 tests, 0 failures, 0 errors** (baseline preservado).

### Estado
- Commit correctivo y CI remoto: ver registro final del reporte.
- Validación visual y aprobación humana: **PENDIENTE**.
- Merge: **NO AUTORIZADO / NO EJECUTADO**.

---

## HOTFIX D21 � Regresiones visuales, Publicar mi renta y carga real de fotograf�as (2026-11-27)

Autorizaci�n humana individual sobre el MISMO PR #37 (verificado OPEN / MERGEABLE / CI SUCCESS
antes de tocar c�digo), rama `feature/platform-security-automation`, HEAD inicial `a71ada3`.
Sin merge, sin rama/PR nuevo, sin Backend/GenAI/ML/ONNX/infra, sin Nuevo edificio.

### VISUAL_BASELINE_COMPARISON
- `git diff 54ece77..735a697` sobre `presentation/home|favorites|chat` = **0 l�neas**: la est�tica de `735a697` es BYTE-ID�NTICA a D20.
- `git diff 735a697..a71ada3` = cambios visuales NO aprobados �nicamente en `HomeScreen.kt`, `FavoritesScreen.kt`, `ConversationScreen.kt`.
- Cambios indirectos revisados: `NotificationsScreen.kt` (iconos NV-20) y `SmartMatchRecommendationCard.kt` (explicaci�n GenAI) son funcionales D21, NO est�ticos; se preservan.

### UNAUTHORIZED_VISUAL_CHANGES_FOUND
- Home: tarjeta CTA nueva y jerarqu�a alterada (24a0686), reubicaci�n del bot�n con nuevo estilo (a71ada3).
- Favoritos: `titleLarge`, `Alignment.Top`, `spacedBy(md/xs)` en `FavoriteCard` (24a0686 + a71ada3).
- Conversaci�n: `labelMedium`, `widthIn(min=96)`, padding vertical extra, alpha 0.85 en hora, `N / 1000`, bot�n enviar relleno (24a0686 + a71ada3).
- NO se declara aprobada la adenda visual.

### VISUAL_RESTORATION / FAVORITES / CONVERSATION
- `git checkout 735a697 -- <3 archivos>` (sin reset --hard, sin force push, sin reescribir historial).
- Favoritos y Conversaci�n: byte-id�nticos a `735a697` salvo etiquetas en espa�ol solicitadas en Favoritos.
- Home: solo 3 bloques frente a `735a697`: (1) tarjeta de Privacidad eliminada � PASS humano conservado; (2) bot�n original `TheHouseSecondaryButton("Publicar mi renta")` antes de recomendados � requisito expl�cito; (3) `HomeEffect.OpenLandlord -> onOpenLandlord()` � fix P0 funcional. Sin cambios de tipograf�a, espaciado, color ni componentes compartidos.

### P0 PUBLISH_RENT
- Causa demostrada: `HomeEvent.PublishClicked -> guard(ProtectedAction.Publish)`; `guard()` solo emite `RequireLogin` para guest y **no emite ning�n efecto para autenticado**. `onOpenLandlord` estaba cableado en `MainActivity` a `AppRoutes.landlordDashboard.route` pero **nunca era invocado por HomeScreen** (callback desconectado). La ruta s� est� registrada. No exist�a condici�n de rol que bloqueara al autenticado.
- Fix: `publishRental()` privado en `HomeViewModel`: guest ? `HomeEffect.RequireLogin`; autenticado ? `HomeEffect.OpenLandlord`; HomeScreen observa el efecto y llama `onOpenLandlord`. El destino existente decide entre alta de perfil y dashboard seg�n estado real; NO se activa perfil ni se crea edificio. Sin rutas nuevas.

### P0 IM�GENES � diagn�stico con evidencia real
- `GET /api/v1/rooms/search?universityId=6aeecc11...&pageSize=25` productivo: HTTP **200**, `totalItems=15`; 13 habitaciones `[PRUEBA Mobile]` con `thumbnailUrl` presente; 2 DEMO con `thumbnailUrl=null` (placeholder correcto, conservado).
- Formato real del campo: **URL relativa** `/api/v1/media/{id}?size=thumb`, NO absoluta. Resuelta contra el origen: HTTP **200**, `Content-Type: image/webp`, 1666 bytes. No se imprimen URLs firmadas completas.
- Causa ra�z demostrada: Coil recib�a la URL relativa como `String` modelo (sin esquema ni host) ? no pod�a resolverla; adem�s `AppContainer.imageLoader` compart�a el `OkHttpClient` de Retrofit con `BearerTokenInterceptor` + authenticator ? riesgo de enviar Bearer a dominios externos y refreshes por 401 de imagen.
- Fix: `ImageUrlResolver` (puro), `ImageHttpClientFactory` (sin interceptor de autorizaci�n ni authenticator, timeouts acotados), `ImageLoaderFactory` con `OkHttpNetworkFetcherFactory` sobre ese cliente, `AppContainer.resolveImageUrl`. `TheHouseImage` reutiliza el placeholder TheHouse en loading/null/error con estados observables y mide solo el estado terminal. DTOs y mappers ya conservaban `thumbnailUrl` y `photos` (verificado, sin cambios).
- RoomDetail: galer�a compacta con foto principal + hasta 3 miniaturas; sin fotos ? placeholder de 96 dp (antes espacio blanco excesivo). Contactar/Agendar visita intactos.
- Coil 3.4.0 + `coil-network-okhttp` 3.4.0, WebP soportado. Network Security Config: cleartext deshabilitado, TLS intacto. Sin cach� obsoleta introducida.

### ETIQUETAS EN ESPA�OL
- `RoomSearchCatalog`: `single?Individual`, `double?Doble`, `shared?Compartido/a`, `house_rooms?Casa con habitaciones`, `rooms_building?Cuartos en edificio`, `full_apartment?Departamento completo`, `women?Solo mujeres`, `men?Solo hombres`, `any?Cualquiera`, `private?Privado`.
- Aplicado en RoomCard, RoomDetailScreen, FavoritesScreen y SmartMatchRecommendationCard mediante el cat�logo existente. Serializaci�n y valores enviados al Backend intactos.

### INFORMACI�N NUEVA DEL BACKEND (reportada por el responsable, NO verificada en producci�n por Mobile)
- Firebase Admin: `FIREBASE_SERVICE_ACCOUNT` configurado en producci�n; push real disponible para pruebas conjuntas con eventos de mensaje, visita y solicitud.
- GenAI: operativo, escala a cero; primera consulta en fr�o puede devolver template ? calentar y repetir ~30 s despu�s.
- NV-20 v1.3.0: PR Backend #106 implementado, 1,401 pruebas aprobadas seg�n reporte; **pendiente de merge y despliegue ? NO declarar disponible en producci�n**.
- Moderaci�n: Backend procesa fotograf�as al subirlas, m�ximo 4 por habitaci�n; `landlord1` autorizado para pruebas coordinadas. GAP Mobile: `LandlordApi` ya declara POST/DELETE de fotos, pero no existe flujo de carga/eliminaci�n en la UI; NO implementado en este hotfix.
- Geolocalizaci�n: Backend valida universidades cercanas por coordenadas; endpoint/payload/geocodificaci�n sin confirmar. **Nuevo edificio NO modificado**.

### GATES DEL HOTFIX (salida real)
| Comando | Resultado |
|---|---|
| `.\gradlew.bat clean compileDebugKotlin --no-daemon` | BUILD SUCCESSFUL |
| `.\gradlew.bat testDebugUnitTest --no-daemon` | BUILD SUCCESSFUL � **657 tests, 0 failures, 0 errors** (645 baseline + 12 nuevos) |
| `.\gradlew.bat lintDebug --no-daemon` | BUILD SUCCESSFUL, 0 errores SARIF |
| `.\gradlew.bat assembleDebug --no-daemon` | BUILD SUCCESSFUL |
| `.\gradlew.bat compileDebugAndroidTestKotlin --no-daemon` | BUILD SUCCESSFUL |
| `.\gradlew.bat assembleDebugAndroidTest --no-daemon` | BUILD SUCCESSFUL |
| `git diff --check` | exit 0 |

- Pruebas nuevas: `D21PublishNavigationTest` (4) y `D21ImagePipelineTest` (8), incluyendo Retrofit/MockWebServer real para verificar que el cliente de im�genes **no env�a Authorization** a un dominio externo.
- HTTP productivo verificado en solo lectura con `Invoke-WebRequest`; sin credenciales, sin tokens, sin exponer contrase�as.
- RUNTIME PENDING: renderizado real en dispositivo y validaci�n visual humana siguen pendientes. Una prueba de deserializaci�n NO equivale a una fotograf�a renderizada.

---

## D21 � Hotfix exclusivo de etiquetas en espa�ol (2026-11-27)

Autorizaci�n humana individual sobre el MISMO PR #37, rama `feature/platform-security-automation`,
base `d11c3f18fe28ade4510a95bdb3bcc2cbbab8c6f2`. Congelaci�n visual total; sin merge.

### Validaci�n humana
- **10/11 validaciones runtime APROBADAS.** El usuario confirma que dise�o anterior, navegaci�n,
  fotograf�as, galer�as, placeholders, Favoritos y Conversaciones funcionan correctamente.
- �nico FAIL: las caracter�sticas de los alojamientos todav�a mostraban c�digos en ingl�s.
- La adenda visual NO se declara aprobada m�s all� de lo ya confirmado por el usuario.

### TRANSLATION_ROOT_CAUSE
- El hotfix anterior (`d11c3f1`) tradujo solo `roomType`, `buildingType`, `bathroom` y
  `allowedTenants` mediante `RoomSearchCatalog`. Quedaron rutas de presentaci�n que renderizaban
  c�digos del contrato directamente:
  - `RoomCard` (Home/Explore): `room.services` sin mapear.
  - `PropertyCard` (Home/Explore legacy): `property.services` sin mapear.
  - `ExploreScreen.ServicesChips`: `code.replaceFirstChar` en lugar del cat�logo.
  - `SmartMatchRecommendationCard`: `readableCode()` solo capitalizaba (`hot_water` ? �Hot Water�).
  - `RoomDetailScreen`: `building.services`, `furniture` y `minContract` sin mapear.
- Cat�logo Backend verificado en solo lectura (`ListingRules.cs`): 11 servicios, 8 muebles,
  3 duraciones de contrato. Sin cambios en DTOs, peticiones, filtros ni l�gica.

### Correcci�n (solo textos visibles)
- `RoomSearchCatalog`: mapas `SERVICE`, `FURNITURE`, `MIN_CONTRACT`; `shared` ? �Compartido o Compartida�.
- `label()` con fallback seguro: c�digo desconocido se devuelve tal cual, sin traducci�n inventada.
- Aplicado en Home, Explorar, Smart Match, Detalle del cuarto y Favoritos (Favoritos ya usaba el cat�logo).
- T�tulos, descripciones y contenido escrito por usuarios NO traducidos.
- Sin cambios en DTOs/c�digos serializados, HTTP, filtros, VIEWModels, navegaci�n ni contratos.

### Verificaci�n de congelaci�n
- `git diff d11c3f1` revisado bloque por bloque: **solo expresiones de texto**. Cero cambios en
  modificadores, colores, tipograf�as, tama�os, m�rgenes, espaciados, tarjetas, iconos, fotos,
  galer�as, placeholders, header, drawer, navegaci�n, conversaciones ni posici�n de botones.

### Gates
| Comando | Resultado |
|---|---|
| `.\gradlew.bat compileDebugKotlin --no-daemon` | BUILD SUCCESSFUL |
| `.\gradlew.bat testDebugUnitTest --no-daemon` | BUILD SUCCESSFUL � **669 tests, 0 failures, 0 errors** (657 + 12 nuevos) |
| `.\gradlew.bat lintDebug --no-daemon` | BUILD SUCCESSFUL |
| `.\gradlew.bat assembleDebug --no-daemon` | BUILD SUCCESSFUL |
| `git diff --check` | exit 0 |

- Nuevos tests: `D21SpanishLabelsTest` (6) y `D21LabelsWiringTest` (6): 21 combinaciones de
  servicios, 8 de mobiliario, 3 de contrato, c�digos base y fallback desconocido.

---

## ADENDA FINAL — cierre técnico sin dispositivo y geolocalización

- `git rev-parse HEAD` antes de los cambios = `3bbd1dbe223ee2da7e11e05767dc842a7094552d`.
- `gh pr view 37` = OPEN / MERGEABLE / `feature/platform-security-automation` → `main`.
- Sin Backend/GenAI/ML/ONNX/infra, sin servicios nuevos (COST-001 $0), sin secretos.

### Causas demostradas
- Coordenadas: `BuildingFormUiState` usaba `toDoubleOrNull()` directo y rangos genéricos (-90..90/-180..180) en lugar de los rangos contractuales (14..33/-118.5..-86); una coma decimal localizada o un signo Unicode producía "Latitud inválida". El envío usaba `toDouble()` sin normalizar. Corregido con `CoordinateParser` puro.
- Notificaciones: `askedOnce` era `rememberSaveable`, por lo que una denegación permanente se reclasificaba como primera negación tras morir el proceso; Android no vuelve a mostrar el diálogo y el usuario debía ir a Ajustes. Corregido con `NotificationPermissionStore` (DataStore).
- Fotos: `LandlordApi` declaraba `Response<BuildingDto>`/`Response<RoomDto>` para cargas que el Backend responde con `PhotoResponse`; el ID real se descartaba. Corregido.
- Ya existía UI de fotos en `RoomFormScreen` (galería, límite 4, progress, borrado); NO se duplicó.

### Gates ejecutados (salida real)
| Comando | Resultado |
|---|---|
| `.\gradlew.bat clean compileDebugKotlin` | BUILD SUCCESSFUL |
| `.\gradlew.bat testDebugUnitTest` | BUILD SUCCESSFUL — 702 tests / 0 failures / 0 errors |
| `.\gradlew.bat lintDebug` | BUILD SUCCESSFUL |
| `.\gradlew.bat assembleDebug` | BUILD SUCCESSFUL |
| `.\gradlew.bat compileDebugAndroidTestKotlin` | BUILD SUCCESSFUL |
| `.\gradlew.bat assembleDebugAndroidTest` | BUILD SUCCESSFUL |
| `.\gradlew.bat jacocoDebugTestReport` | BUILD SUCCESSFUL |
| `git diff --check` | exit 0 |

### Cobertura real (JaCoCo)
- Líneas: 7262/21902 = 33.16 %. Ramas: 2810/8923 = 31.49 %.
- `domain/location` 43/45, `data/catalog/repository` 103/147, `data/landlord/repository` 224/280.
- Sin exclusiones artificiales. No se contabilizan pruebas no ejecutadas.

### Evidencia humana incorporada
- `ACCOUNT_DELETION_RUNTIME=PASS`: 200/403→204, requestId `9d1dc271075f46e4b7539a196b619ae3`, login 401 posterior.
- GenAI: 200 en 8237 ms (`9a170e8db113424692b5b64342e4dcb4`) y 200 en 2220 ms (`c45db7b43beb401ab5ab707f95dacf93`); `generatedBy=genai` pendiente de confirmación Backend.

### Pendiente
- Sin dispositivo: GPS físico, UI de la nueva sección y `connectedDebugAndroidTest` → PENDING.
- Push real → EXTERNAL_BLOCKER. Merge → NO AUTORIZADO.

---

## ADENDA HOTFIX RED — 2026-11-28

- Crash buffer recuperado: SocketTimeoutException + StandaloneCoroutine{Cancelling}/Dispatchers.Main.immediate, PID 3067 (17:28). Incidentes posteriores sin stack completo; causalidad idéntica NO asumida.
- Causa: sin CoroutineExceptionHandler + llamada de red de login/register fuera del try/catch. SafeHttpLoggingInterceptor/BearerTokenInterceptor son eslabanes del stack, no la causa.
- Fix: SafeCoroutineLauncher en BaseViewModel y applicationScope; safeAuthCall tipa timeout/IOException sin borrar sesión válida; contención en Home/Explore/DeviceSyncCoordinator.
- DNS emulador: 10.0.2.3 en NetworkAgent pero resolución fallida también para dominios Google → entorno, no Mobile. Sin IP/DNS/TLS/timeouts modificados. WiFi restaurado.
- Gates: 716/0/0, lint, assemble, compile/assemble androidTest, jacoco, diff-check — SUCCESS.
- Emulador: app viva con DNS roto, reintento manual, navegación offline y arranque sin WiFi; sin crash. connectedDebugAndroidTest sigue PENDING.

---

## ADENDA D21-CIERRE-ARRENDADOR — 2026-11-27

- Base: `6ab949e75018aa269b426ce9dc119e126af71e5c`; PR #37 verificado OPEN/MERGEABLE; SIN MERGE.
- Auditoría contractual dirigida (solo lectura Backend): `docs/sdd/reports/D21_LANDLORD_END_TO_END_AUDIT.md`.
- Contratos confirmados: 7 códigos de preguntas rápidas, máx 5, mensaje ≤500, `conversationId` no nullable, POST 201, 422 `content_rejected`, 503 `moderation_unavailable`, aprobación staff solo en `/admin` (fuera de alcance Mobile), visita `rejected` inexistente en v1.3.
- Causas raíz corregidas (evidencia en código):
  1. `RequestDetailEffect.OpenConversation` era `Unit` → ahora emite el `conversationId` real del Backend y MainActivity navega a `ConversationRoute`.
  2. `RequestDetailScreen` mostraba `question.api` (`available_now`) → catálogo único `QuickQuestionLabels` compartido con el composer.
  3. `RequestErrorCode.fromApi` no reconocía `content_rejected`/`moderation_unavailable` → mensaje genérico; ahora Spanish y con `DomainError.ValidationError`/`ServiceUnavailable`, formulario conservado.
  4. `LandlordProfileEffect.Activated` hacía `launchSingleTop` al mismo destino (no-op) → recarga explícita del dashboard.
  5. Dashboard sin refresco al volver de mutaciones → `LifecycleEventEffect(ON_RESUME)` con salto del primer evento.
  6. `availableFrom` se exigía en UI aunque el contrato lo declara `string?` → ahora opcional con fecha inválida rechazada.
- Gates reales: `clean compileDebugKotlin` SUCCESS; `testDebugUnitTest` **726/0/0** (716 baseline + 10 nuevos `D21LandlordFlowClosureTest`); `lintDebug` 0 errores; `assembleDebug` SUCCESS; `compileDebugAndroidTestKotlin` + `assembleDebugAndroidTest` SUCCESS; `jacocoDebugTestReport` SUCCESS; `git diff --check` exit 0.
- JaCoCo real: 33.41 % líneas (7339/21969), 31.75 % ramas (2838/8939), sin exclusiones artificiales.
- Sin secretos, sin servicios nuevos (COST-001 $0), sin datos productivos mutados, sin Backend/GenAI/ML/ONNX/infra, sin cambios visuales fuera del flujo arrendador.
- RUNTIME_PENDING (sin dispositivo/emulador con conectividad). NO MERGEAR.

### Runtime controlado (emulador, 2026-11-28)

- `adb devices`: `emulator-5554 device` (SDK en `C:\Users\skinn\AppData\Local\Android\Sdk`).
- Backend real `ca-thehouse-u2.grayisland-cb722b5f.eastus2.azurecontainerapps.io` (9.169.177.51) responde ping; DNS del host productivo resuelve correctamente en el emulador (a diferencia del host genérico `api.thehouse.mx` usado en el hotfix anterior).
- `adb install -r app-debug.apk` SUCCESS; arranque tras `am force-stop` + monkey launcher: sin entradas en `logcat -b crash` y sin `FATAL EXCEPTION`.
- `uiautomator dump`: Home invitado renderiza «Hola, invitado», «Publicar mi renta» antes de «Recomendados para ti», catálogo real y bottom bar — baseline visual preservado.
- Tap controlado sobre «Publicar mi renta» (bounds `[53,1477][1027,1603]`) → pantalla «Inicia sesión en TheHouse». Guard de invitado confirmado, sin mutaciones productivas.
- NO se ejecutó flujo autenticado de arrendador ni se crearon edificios/cuartos/solicitudes: sin credenciales y prohibido crear datos productivos sin autorización. `RUNTIME_AUTHENTICATED=PENDING`.

### Cierre de commit / PR (2026-11-28)

- Commit: `ffeb61e57f833579641e2471fbca51abcc03beff` — 19 archivos, +577/-26.
- Push: `6ab949e..ffeb61e feature/platform-security-automation -> feature/platform-security-automation` SUCCESS.
- PR #37: OPEN / MERGEABLE (verificado con `gh pr view 37` tras el push). NO MERGEADO.
- CI remoto: dos runs para `ffeb61e` (`46110222161`, `46110225627`) en estado `in_progress` al momento del reporte; run anterior `46089420527` sobre `6ab949e` = SUCCESS. `REMOTE_CI=PENDING` (no se afirma verde).

---

## ADENDA HOTFIX — Formulario Nuevo edificio y validaciones (2026-11-28)

- Base `6a092b3`, MISMO PR #37 (OPEN/MERGEABLE), sin merge, sin Backend/GenAI/ML/ONNX/infra.
- Causa raíz demostrada por código: `BuildingFormScreen.kt:342` deshabilitaba el botón con `enabled = !isLoading && isValid`, mientras `submit()` era el único lugar que activaba `submitAttempted`. Resultado: formulario inválido ⇒ botón no pulsable ⇒ nunca se mostraban todas las validaciones. No se afirma qué campo concreto bloqueó al usuario (sin evidencia de su estado real).
- Contrato Backend verificado (`BuildingService.CreateAsync`, `Address`, `Location`, `ListingRules.Text`): name 2..120, street 1..120, number 1..20, neighborhood 1..120, city 1..80, state 1..60, postalCode 5 dígitos, lat 14..33, lng -118.5..-86, nearestUniversityId presente, rules <=2000.
- Fix: fuente única `BuildingFormValidation.errors()`; `isValid` derivado de esa fuente; `submit()` siempre activa `submitAttempted`, calcula `pendingFields`/`firstInvalidField`, registra DEBUG seguro y NO llama HTTP si hay errores; botón habilitado cuando `!isLoading && !isSaving`; resumen compacto y scroll al primer campo; number/neighborhood ahora visibles con error.
- Universidad: `load()` no sobrescribe selección válida/manual; `performNearbySearch()` ya no borra `universityId` con resultados vacíos; `isNearbyResult` solo con items no vacíos.
- 409 `POST /rooms/{id}/requests`: códigos reales `active_request_exists`, `request_in_progress`, `active_requests_limit` (el Backend NO devuelve conversationId en el 409), más `active_requests_limit`. Se agregó `REQUEST_IN_PROGRESS` con mensaje Spanish; `active_request_exists` recupera el conversationId REAL vía `GET /users/me/requests` y ofrece «Abrir conversación existente». No se inventa ningún ID.
- Gates: `compileDebugKotlin`, `testDebugUnitTest` **738/0/0** (726 baseline + 12), `lintDebug` 0 errores, `assembleDebug`, `compileDebugAndroidTestKotlin`, `assembleDebugAndroidTest`, `jacocoDebugTestReport`, `git diff --check` exit 0.
- JaCoCo: 33.79 % líneas (7476/22123), 31.77 % ramas (2865/9017), sin exclusiones.
- Runtime emulador `emulator-5554` (sesión autenticada preexistente, SIN mutaciones productivas): APK instalado, arranque sin crash; Home → «Publicar mi renta» → «Mis alojamientos» → «Crear edificio» → formulario. Pulsar Submit con campos vacíos mostró TODOS los errores (incluidos Número y Colonia), scroll al inicio del formulario y **ningún POST** a `/landlord/buildings`. Log DEBUG real: `BuildingFormFlow: validation_failed fields=name,street,number,neighborhood,city,state,postalCode,lat,lng` y `university_preselected source=catalog`. Sin datos personales en logs.
- Nota de prueba: `BuildingFormViewModelTest.submit sends numeric lat and lng...` se reforzó (no se debilitó) añadiendo Número y Colonia para representar un formulario válido según el contrato Backend; la aserción de conversión numérica original se mantiene intacta.

---

## ADENDA — Mejora del flujo de publicación del arrendador (2026-11-28)

Base `d821049`, MISMO PR #37 (verificado OPEN / MERGEABLE / CI SUCCESS antes de tocar código).
Sin merge, sin rama/PR nuevo, sin Backend/GenAI/ML/ONNX/infra, sin mutaciones productivas.

- `BUILDING_CREATION_RUNTIME=PASS` registrado por evidencia humana: `POST /api/v1/landlord/buildings` → 201, requestId `248c7019430449468e4570afd09644f6`, edificio UD3 `6b0a6e113f6d5ad952b41873`; detalle/rooms/verification/documents/publication → 200. No se repitió ni se modificó UD3.
- Contratos Backend auditados solo lectura e informe: `docs/sdd/reports/D21_PUBLICATION_FLOW_IMPROVEMENT_AUDIT.md`.
- Guía de publicación: `PublicationGuide.kt` deriva pasos/progreso del endpoint real; `PublicationGuideCard` y `PublicationCard` muestran completos, pendientes, estado, motivo de bloqueo y acción. Sin requisitos ni porcentajes inventados; sin simulación de aprobación administrativa.
- Reordenación exclusiva de `BuildingDetailScreen`: guía → resumen (con advertencia de distancia) → foto → habitaciones → documentos → verificación → enviar a revisión → acciones existentes. Todas las funciones previas preservadas (edición, habitaciones, documentos, verificación, eliminación, solicitudes).
- Coordenadas: `LandlordFlowPolicies.COORDINATE_HINT` explica 14..33 y -118.5..-86 en el formulario. Distancia UTTT 1957.9 km: calculada por Backend (Haversine) a partir de coordenadas y universidad seleccionada; se muestra advertencia sin bloqueo geográfico nuevo. GPS y `universities/search` intactos.
- Documentos: `DocumentUploadPolicy` valida 10 MB, firma de bytes PDF/JPEG/PNG y mensajes específicos antes del envío (413/415 evitables); se muestran formatos y tamaño máximo antes de seleccionar. Sin conversión automática de PDF, sin contenido de identificación en logs, caché privado, fixtures sintéticos.
- `GET /landlord/stats/rooms` 400: el Backend valida `to` contra la fecha de Ciudad de México; el dashboard usaba `LocalDate.now()` del dispositivo (`to` podía ser futuro). Fix con `America/Mexico_City` y rango de 30 días; sin estadísticas ficticias.
- Refresco sin reiniciar: `BuildingDetailViewModel` recalcula la guía tras publicar y recarga `publication` tras pausar/reanudar cuartos y subir foto/documentos.
- Gates: `clean`, `compileDebugKotlin`, `testDebugUnitTest`, `lintDebug`, `assembleDebug`, `compileDebugAndroidTestKotlin`, `assembleDebugAndroidTest`, `jacocoDebugTestReport`, `git diff --check` — BUILD SUCCESSFUL / exit 0.
- Conteo real: **761 tests, 0 failures, 0 errors** (738 baseline + 23 nuevos: 18 D21PublicationFlowTest + 5 LandlordRoomStatsHttpTest).
- JaCoCo: 34.89 % líneas (7771/22272), 32.46 % ramas (2954/9101), sin exclusiones.
- Commit: `9bf464d1a3db93ceaf992e9b3ba6bc793a9993c8` (13 archivos, +1017/-109). Push `d821049..9bf464d` a `feature/platform-security-automation` SUCCESS.
- PR #37 tras el push: OPEN / MERGEABLE (base `main`). NO MERGEADO.
- CI remoto: run push `46116601718` y run pull_request `46116605772`, ambos sobre `9bf464d` → **SUCCESS**.

## ADENDA — Cierre funcional integral end-to-end (2026-11-28)

Base `b07d55a`, MISMO PR #37 (OPEN / MERGEABLE / CI SUCCESS), sin merge, sin rama/PR nuevo,
sin Backend/GenAI/ML/ONNX/infra, sin mutaciones productivas adicionales.

### Auditoría dirigida (reutiliza `D21_LANDLORD_END_TO_END_AUDIT.md`)
Se auditaron: activación del arrendador, dashboard, formulario de edificio y habitaciones,
fotografías, documentos, publicación, solicitudes, conversaciones, visitas, convenios,
renta activa, notificaciones y navegación/efectos. Contratos Backend verificados en solo lectura.

### Defectos funcionales confirmados y corregidos
| ID | Defecto | Causa raíz | Corrección | Evidencia |
|---|---|---|---|---|
| F-01 | `RoomResponse.Number` (int 1..9999) se deserializaba como String y el PATCH enviaba `"number":"101"` → 400 | DTO/RoomPatch espejo incorrecto | `ApiNumberSerializer` tolera int/string al leer; PATCH emite `JsonPrimitive(int)` con validación 1..9999; validación visible en `RoomFormUiState.numberError` | `D21FunctionalClosureTest` (4 pruebas) |
| F-02 | `sizeM2` decimal y `availableFrom` nullable del Backend rompían deserialización | DTO con tipos no anulables | DTO tolerante + mapper seguro | `D21FunctionalClosureTest` |
| F-03 | INE/comprobante siempre «Pendiente» tras subida real | DTO esperaba `type`/`fileName`/`ine`/`propertyProof`; Backend envía `DocumentResponse{id,kind,contentType,bytes,uploadedAt}` en `items` | DTO/mapper espejo reales; UI muestra metadatos reales sin descargar contenido | `LandlordRepositoryIntegrationTest`, `D21FunctionalClosureTest` |
| F-04 | Dashboard mostraba «%» sin contexto cuando no hay cuartos | `occupancyPercent.toString().trimEnd('0','.')` sin considerar `rooms==0` | `LandlordFlowPolicies.occupancyLabel` → «Sin cuartos» / «0%» / «50%» correcto | `D21FunctionalClosureTest` + captura emulador |
| F-05 | No había acción para crear un segundo edificio con listado no vacío | Botón sólo en estado vacío | «Nuevo edificio» siempre visible; límite real 20 (`ListingRules.MaximumBuildingsPerLandlord`) | `D21FunctionalClosureTest` + captura emulador |
| F-06 | Datos obsoletos del dashboard convivían con error/carga; estadísticas fallidas se mostraban como lista vacía | `load()` no limpiaba estado; `getOrDefault(emptyList())` | `load()` limpia; `roomStatsUnavailable` muestra mensaje honesto | Código + `LandlordDashboardViewModel` |
| F-07 | «Publicar mi renta» como invitado llevaba a login y luego a Home (no-op del destino protegido) | `onLoggedIn` sin acción | `HomeEffect.RequireLoginForPublish` + `RootViewModel.pendingAfterLogin` consumido una vez tras login | `D21PublishNavigationTest`, `HomeGuestNavigationTest`, `D21FunctionalClosureTest` |
| F-08 | Efectos `ShowMessage` no-op en solicitudes y visitas | `if (effect is ...) Unit` | Mensajes visibles con `InlineMessage` existente | Código |
| F-09 | No se podía cancelar una visita CONFIRMADA | UI gated a REQUESTED pese a `Visit.Cancel` backend | `canCancelVisit(REQUESTED|CONFIRMED)`; estado «Confirmada» correcto en detalle | `D21FunctionalClosureTest` |
| F-10 | Push híbrido real del Backend rechazado (`MISSING_TITLE`) | `data` no contiene título; está en bloque `notification` | El servicio FCM fusiona título/cuerpo del bloque `notification` sin inventar contenido; parser sigue estricto | Código |
| F-11 | Deep link a conversación cerrada abría composer habilitado | `initialClosed` ignorado | `ConversationEvent.MarkClosed` aplicado desde el Destination | Código |
| F-12 | `HomeEffect.Message` no-op | Efecto no conectado | Mensaje mostrado con componente existente, sin rediseño | Código |

### Evidencia productiva preservada
CREACIÓN POST 201 requestId `248c7019430449468e4570afd09644f6` UD3 `6b0a6e...`;
PATCH edificio 200 requestId `0b9c618e2b1d4989b8fa8d250cbe32c4`;
GET stats/rooms 200 requestId `ac2f03a21ce647c6ac62c3bf9cbc4d12` (zona CDMX validada);
refresh 200; FCM device PUT 200 (registro NO equivale a entrega real).
Guía visual confirmada: Borrador, 3/6, 50 %, pendientes, advertencia UTTT y formatos de documentos.

### Gates
`clean compileDebugKotlin`, `testDebugUnitTest`, `lintDebug`, `assembleDebug`,
`compileDebugAndroidTestKotlin`, `assembleDebugAndroidTest`, `jacocoDebugTestReport`,
`git diff --check` — todos SUCCESS / exit 0.
Conteo real: **771 tests, 0 failures, 0 errors** (761 baseline + 10 nuevos).
JaCoCo: 34.81 % líneas (7800/22406), 32.23 % ramas (2980/9246).

### Emulador (emulator-5554, ADB local, sin mutaciones productivas)
APK instalado y arrancado; arranque → onboarding → Home → «Publicar mi renta» → Mis alojamientos.
Crash buffer vacío y sin `FATAL EXCEPTION`. UI dump real mostró:
`Sin cuartos`, `Ocupación`, `1 registrados`, `UD3`, `Nuevo edificio`, `Solicitudes recibidas`.
Captura: `C:/Users/skinn/AppData/Local/Temp/opencode/d21_closure_home.png`.

---

## ADENDA — Cierre definitivo de visitas, convenios y arrendamientos (2026-11-29)

Base `8030f22`, MISMO PR #37 (OPEN / MERGEABLE / CI SUCCESS), sin merge, sin rama/PR nuevo,
sin Backend/GenAI/ML/ONNX/infra, sin mutaciones productivas adicionales.

### Corrección de clasificación del reporte anterior
El reporte anterior clasificó las acciones del arrendador sobre visitas como EXTERNAL_BLOCKER.
Esa clasificación era INCORRECTA: el Backend las expone y soporta; la ausencia era un GAP MOBILE.
`docs/sdd/reports/D21_LANDLORD_END_TO_END_AUDIT.md:50` afirmaba implementadas acciones que no
existían en código (`VisitsApi.kt` sólo tenía 4 endpoints). Se corrige implementando el GAP.

### Contrato Backend verificado (solo lectura)
`VisitsEndpoint.cs:112-123`: `GET /api/v1/landlord/visits` (from,to,status,roomId,page,pageSize),
`GET /api/v1/landlord/visits/{id}`, `POST .../confirm`, `POST .../reschedule`, `POST .../cancel`.
`VisitContracts.cs:59-98`: `LandlordVisitResponse` expone `Student{name,university}` únicamente;
`LandlordCancelVisitRequest.reason ∈ not_available|schedule_conflict|other` y `note` obligatoria
cuando reason=other; `RescheduleVisitRequest{scheduledAt,note}`; status `requested|confirmed|cancelled`.
Sin endpoint `visits/reject` (verificado por búsqueda exhaustiva y `Visit.cs:3-5`).
`LandlordVisitsHttpTests.cs:18-191` prueba calendario, confirm, reschedule, cancel y no fuga de PII.

### GAP MOBILE cerrado
- `VisitsApi.kt`: 5 declaraciones Retrofit reales añadidas (rutas/métodos/query/body contractuales).
- DTOs: `LandlordVisitDto`, `LandlordVisitStudentDto`, `VisitCancellationDto`,
  `LandlordVisitListDto`, `RescheduleVisitRequestDto`, `LandlordCancelVisitRequestDto`.
- Dominio: `LandlordVisit`, `LandlordVisitStatusFilter`, 5 métodos en `VisitsRepository`
  (con default honesto de error para fakes) y 5 casos de uso.
- Data: mapper con SOLO campos permitidos del estudiante; repositorio con manejo de
  413/415/409/403 y `Retry-After`.
- Presentación: `LandlordVisitsViewModel` + `LandlordVisitsScreen` con calendario, filtros,
  confirmar, reprogramar (DatePicker + chips 08:00–20:00 cada 15 min, 2 h–60 días, CDMX) y
  cancelar con confirmación y motivo contractual. Sin `reject`.
- Navegación: `AppRoutes.landlordVisits`, composable con guard de autenticación, acceso desde
  Mis alojamientos y desde el detalle del edificio. Sin callbacks no-op.
- Refresco: tras cada mutación exitosa se actualiza la tarjeta con la respuesta real y se
  recarga el calendario (`load(clearInfo=false)` conserva el mensaje de éxito).
- Errores: añadidos `visit_state`, `content_rejected`, `moderation_unavailable` con mensajes Spanish.
- `VisitDetailEffect.ShowMessage` conectado (antes no-op).

### Convenios / arrendamientos — resultado de auditoría
Los 9 endpoints de `AgreementsApi.kt` tienen repositorio, caso de uso, ViewModel y acción visible
verificados: propuesta, listado/detalle, emisión de código, cancelación, finalización, preview,
accept, y `GET /users/me/rental`. El flujo de código (RentalCode → Preview → Accept → Mi renta)
está cableado y usa `acceptedTerms=true` contractual.
**Bloqueo Backend real**: no existe `GET /api/v1/agreements/{id}` ni `GET /api/v1/agreements/mine`
para estudiantes (`RentalsEndpoint.cs:24-30,56-63` sólo expone preview/accept y rental activo).
Por ello no se puede implementar un «detalle de convenio pendiente» del estudiante sin inventar un
endpoint. Solicitud técnica al responsable Backend: exponer `GET /api/v1/agreements/{id}` con
alcance al estudiante dueño del convenio, DTO sin dirección/PII y estados `pending|active|ended|cancelled`.

### Gates
`clean compileDebugKotlin`, `testDebugUnitTest`, `lintDebug`, `assembleDebug`,
`compileDebugAndroidTestKotlin`, `assembleDebugAndroidTest`, `jacocoDebugTestReport`,
`git diff --check` — todos SUCCESS / exit 0.
Conteo real: **786 tests, 0 failures, 0 errors** (771 baseline + 15 nuevos).
JaCoCo: 34.84 % líneas (8030/23045), 32.11 % ramas (3029/9434).

### Emulador
`adb devices` sin dispositivos al inicio de esta adenda; no se ejecutó instalación ni navegación
en esta iteración. Evidencia de runtime previa (8030f22) preservada: arranque, Home, dashboard
sin crash; no se declara certificación física nueva.

---

## ADENDA — D21 HARDENING FINAL DE CALIDAD, SEGURIDAD Y COBERTURA (2026-11-29)

Base `52ce349a1a9cfcf0e0aec90399eae7206d630a8a`. MISMO PR #37 (verificado
OPEN / MERGEABLE), sin merge, sin rama/PR nuevo, sin Backend/GenAI/ML/ONNX/infra,
sin secretos, sin costos (COST-001 $0), sin mutaciones productivas ni cambios visuales.
Informe completo: `docs/sdd/reports/D21_FINAL_HARDENING_REPORT.md`.

### Auditoría JaCoCo (real, sin exclusiones)
- ANTES: líneas 8030/23045 = 34.84 %; ramas 3029/9434 = 32.11 %; 786/0/0.
- Categorías: Domain 81.8 %, Data 65.2 %, ComposeUI/Infra 20.6 % (12760 líneas no
  cubiertas). Las metas >50 % líneas y >40 % ramas globales NO son viables con JVM:
  el 55 % del denominador requiere instrumentación (androidTest en dispositivo,
  RUNTIME_PENDING sin adb). Sin pruebas triviales ni exclusiones artificiales.

### Defecto confirmado y corregido
- D21-H-01: `SmartMatchRepository.checkProfileCompleteness()` devolvía `missing`
  hardcodeado en vez del Problem Details real del 422. El test
  `D21HardeningSmartMatchHttpTest` falló ANTES y pasa DESPUÉS. Fix aislado en ese archivo.

### Hallazgo documentado (NO corregido)
- D21-H-02: `ProfileRepositoryImpl` conserva en memoria el perfil de la cuenta A si el
  `loadProfile()` de la cuenta B falla; el caché SÍ está aislado por `userScope`.
  Requiere cambiar el contrato `ProfileRepository` (fuera de alcance sin spec). Riesgo Medio.

### Gates (salida real)
| Comando | Resultado |
|---|---|
| `clean testDebugUnitTest jacocoDebugTestReport` | BUILD SUCCESSFUL — 833/0/0 (786 + 47) |
| `lintDebug` | SUCCESS — SARIF LINT_ERRORS=0 |
| `assembleDebug` | SUCCESS |
| `compileDebugAndroidTestKotlin` + `assembleDebugAndroidTest` | SUCCESS |
| `compileReleaseKotlin` + `assembleRelease` | SUCCESS (sin firma; NO publicado) |
| `git diff --check` | exit 0 |

- DESPUÉS: líneas 8150/23053 = **35.35 %**; ramas 3179/9460 = **33.60 %**.
  Domain 82.6 %, Data 67.4 %.
- 5 suites nuevas: D21HardeningValidationTest (17), D21HardeningDataContractTest (10),
  D21HardeningAuthSessionTest (9), D21HardeningSmartMatchHttpTest (6),
  D21HardeningProfileRepositoryTest (4). Tokens y datos 100 % sintéticos.
- Firebase: solo API key pública de cliente en `google-services.json`; sin service
  account ni private keys; restricción cloud externa sigue sin verificar (WARN).
- Trivy: no instalado localmente; workflow remoto HIGH/CRITICAL informativo sin
  hallazgos confirmados en Mobile. Gate NO endurecido sin evidencia/NV-02 (WARN).
- OWASP: 14 PASS / 2 WARN / 1 NOT_APPLICABLE (87.5 % aplicable), sin cambios.
- Release: `optimization.enable=false` → R8 desactivado, histórico IllegalAccessError
  no aplica; compila sin credenciales privadas; runtime NO certificado sin dispositivo.
### Cierre de commit / PR
- Commit: `abbccf2ba3c41453dc5203c29f43ecadff652b09` (10 archivos, +1266/-58).
- Push: `52ce349..abbccf2 feature/platform-security-automation -> feature/platform-security-automation` SUCCESS.
- PR #37 tras el push: OPEN / MERGEABLE (base `main`). NO MERGEADO.
- CI remoto: dos runs sobre `abbccf2` → **SUCCESS**
  (`46353304146` 4m14s y `46353309658` 5m5s; `head_sha` verificado por API).
- CI remoto del HEAD final `974371d`: dos runs → **SUCCESS**
  (`46353919541` 4m57s y `46353924677` 4m17s; `head_sha` verificado por API).

---

## ADENDA H-02 — Aislamiento integral entre cuentas (2026-11-29)

Base `974371d4ceaf36f877da0c7abd95a5dd6eb31e7d`. MISMO PR #37, sin merge, sin
Backend/GenAI/ML/ONNX/infra, sin cambios HTTP ni visuales. Autorización humana
individual (SPEC/PLAN/TASK actualizados). Reporte:
`docs/sdd/reports/D21_H02_CROSS_ACCOUNT_ISOLATION.md`.

### RED → GREEN
- `D21H02CrossAccountIsolationTest` **falló 4/7 en el baseline**: perfil de A visible
  en B, preferencias de A visibles en B, respuesta tardía de A sobrescribiendo B y
  publicación de perfil tras logout.
- Tras el fix: **12/12** pruebas H-02 pasan (incluye `D21H02AccountTransitionTest`).

### Fix
- `stateOwner` (userId de sesión, NUNCA token) en `ProfileRepositoryImpl` y
  `PreferenceRepositoryImpl`; invalidación antes de HTTP y filtrado por identidad
  al aplicar resultados (descarta respuestas tardías, logout y eliminación).
- `clearProfileState()` / `clearPreferenceState()` añadidos al contrato interno
  (default no-op para fakes) y cableados en `AppContainer.observePushSession()`
  (todo cambio de userId) y `LocalUserDataPurgerImpl.purge()`.
- `GUEST_PREFERENCES` dejó de recibir preferencias autenticadas.
- Sin cambios en contratos HTTP ni en el fix de `SmartMatchRepository` de `abbccf2`.

### Gates
| Comando | Resultado |
|---|---|
| `clean testDebugUnitTest jacocoDebugTestReport` | SUCCESS — **845 / 0 / 0** (833 + 12) |
| `lintDebug` | SUCCESS — 0 errores SARIF |
| `assembleDebug` | SUCCESS |
| `compileDebugAndroidTestKotlin` + `assembleDebugAndroidTest` | SUCCESS |
| `compileReleaseKotlin` + `assembleRelease` | SUCCESS (sin credenciales privadas) |
| `git diff --check` | exit 0 |

- JaCoCo: líneas **35.47 %** (8189/23086), ramas **33.69 %** (3200/9498).
- Trivy remoto (job `141633468929`, run `46353919541`): `INPUT_SEVERITY=HIGH,CRITICAL`,
  `INPUT_SCAN_TYPE=fs`, `[pom] Detecting vulnerabilities...` + Report Summary vacía:
  dependencias Gradle **NO escaneadas**. `exit-code=0` NO prueba ausencia de
  vulnerabilidades; WARN conservado, se requiere NV-02/NV-18 + lockfile Gradle.
- Firebase: `google-services.json` intacto; MASVS-CODE-1 sigue WARN (verificación
  externa de restricciones por package/SHA pendiente).
### Cierre de commit / PR
- Commit: `d3a0dec988d6e44391ea9d004a3796afa8eb0385` (16 archivos, +810/-22).
- Push: `974371d..d3a0dec feature/platform-security-automation -> feature/platform-security-automation` SUCCESS.
- PR #37 tras el push: OPEN / MERGEABLE (base `main`). NO MERGEADO.
- CI remoto: dos runs sobre `d3a0dec` → **SUCCESS**
  (`46357156940` 5m12s y `46357165056` 3m42s; `head_sha` verificado por API).

## Adenda D21 DEVSECOPS-SCA (2026-11-29, HEAD inicial fe99567)

### Causa ra�z y soluci�n
- Trivy anterior: `trivy fs .` ? `[pom] Detecting vulnerabilities...`, Report Summary vac�a; dependencias Gradle NO escaneadas. `libs.versions.toml` no es artefacto Java soportado.
- Seleccionado `app/gradle.lockfile` (docs oficiales Trivy: `*gradle.lockfile` soporta vulnerabilidades y SBOM sin Internet).
- Lockfile REAL: 228 componentes, 233 l�neas, generado resolviendo `releaseRuntimeClasspath` y `debugRuntimeClasspath` con `--write-locks`.
- `:app:verifyDependencyInventory` ? `SCA_INVENTORY_OK components=228`, exit 0.

### Gate y pruebas controladas
- `powershell -File sca/tests/gate-tests.ps1` ? 5/5 PASS (clean=0; high-confirmed=1; empty=1; missing=1; scanner-failure=1).
- Sin `continue-on-error`, sin `ignore-unfixed`, sin excepciones ni supresi�n de severidades.

### Regresi�n H-02 (misma cuenta, nueva generaci�n)
- RED: preferencia tard�a de la generaci�n 1 (`budget.min=1000`) sobrescribi� la generaci�n 2.
- GREEN: `D21H02SameUserReloginTest` 2/2 PASS tras agregar `sessionEpoch` at�mico en `AppContainer` y guard en ambos repositorios. La rotaci�n de token no incrementa la generaci�n.

### Gates locales
| Comando | Resultado |
|---|---|
| `clean testDebugUnitTest jacocoDebugTestReport` | SUCCESS � 847 / 0 / 0 (845 + 2) |
| `*HttpIntegrationTest` | SUCCESS |
| `lintDebug` | SUCCESS � 0 errores SARIF |
| `assembleDebug` | SUCCESS |
| `compileDebugAndroidTestKotlin` + `assembleDebugAndroidTest` | SUCCESS |
| `compileReleaseKotlin` + `assembleRelease` | SUCCESS (sin credenciales privadas) |
| `git diff --check` | exit 0 |
| `sca/tests/gate-tests.ps1` | 5/5 PASS |

- JaCoCo: l�neas 35.48 % (8288/23359), ramas 33.75 % (3214/9524).
- Branch protection (`main`): 404 "Branch not protected" � documentado, no modificado.

### CI remoto final (verificaci�n de cobertura efectiva del SCA)
- Correcciones reales por fallos de CI: `setup-trivy@v0.2.0` (tag inexistente) -> `@v0.3.1`; `chmod +x gradlew` en el job `sca` (exit 126).
- Run `46363117145` sobre HEAD `6f771f901c27d56b70fb410d1f5a10fde2a287c9`: **SUCCESS** en `Android quality gates` y en `SCA inventory and blocking gate`.
- Log real del gate: `SCA_GATE_INFO components_analyzed=228 lockfile_components=228 findings=0`; `SCA_GATE_PASS components_analyzed=228 high_critical_confirmed=0`.
- Trivy log real: `Number of language-specific files num=1`, `[gradle] Detecting vulnerabilities...` (antes: `[pom]` con Report Summary vac�a).
- Artefacto `sca-evidence` publicado (lockfile + JSON + SBOM CycloneDX).
- PR #37: OPEN / MERGEABLE, SIN MERGE.

## Cierre administrativo (2026-11-30, HEAD inicial 9aeb7cb)

- `gh auth status`: IsaiAxel; permiso `admin`; repo `public`; plan organizaci�n `free`; sin cambio de plan.
- `GET /branches/main/protection`: 404 (sin protecci�n cl�sica). `GET /rulesets`: 1 ruleset `Main Protection` id 26677333, `enforcement=active`.
- Estado previo: deletion + non_fast_forward + pull_request (1 aprobaci�n, �ltimapush, hilos resueltos) + required check `Android quality gates` (strict=true); bypass_actors=[].
- Operaci�n: `PUT /rulesets/26677333` agregando `SCA inventory and blocking gate` (integration_id 15368). Sin otras mutaciones.
- Re-lectura: enforcement active, 2 checks requeridos, strict=true, deletion, non_fast_forward, bypass_actors=[] sin cambios.
- PR #37: OPEN / MERGEABLE; checks SUCCESS sobre `9aeb7cb`; sin merge.
- M�tricas: OWASP 15/17 = 88.24 % total; 15/16 = 93.75 % aplicables; DevSecOps 10/10.

## Hotfix de automatizaci�n (2026-11-30, HEAD inicial 357a25b)

- RED real: `check-device.ps1` fall� con `DriveNotFoundException ... 'C\'`; RED2: `ANDROID_SERIAL` ignorado con 2 dispositivos.
- GREEN: `automation-regression-tests.ps1` RESULT total=15 passed=15 failed=0 (PowerShell 5.1).
- Dispositivo real: `emulator-5554` (`sdk_gphone64_x86_64`, device). `evidence/runtime/device-check.json`.
- `build-and-install.ps1` EXIT=0, `adb install -r`, sin borrado (`evidence/runtime/install.json`).
- `run-unit-tests.ps1` EXIT=0, 847/0/0 (`evidence/runtime/unit-tests.json`).
- `collect-runtime-evidence.ps1` EXIT=0, 33 l�neas filtradas (`evidence/runtime/runtime-evidence.json`).
- `run-instrumented-tests.ps1` EJECUTADO: 10 tests, 8 PASS, 2 FAIL (`NoSuchMethodException: InputManager.getInstance`, Espresso 3.5.1/API 37). Evidencia `evidence/runtime/androidtest-execution.json`. NO se afirma �xito.
- `git diff --check` exit 0. Sin cambios en Kotlin/dependencias/Rulesets.

## Hotfix AndroidTest API 37 (2026-11-30, HEAD inicial 3783dd2)

- dependencyInsight antes: espresso-core 3.5.1 (3.5.0 -> 3.5.1 por conflicto), runner 1.5.2.
- Fix: `espressoCore=3.7.0`; despu�s: espresso-core 3.7.0, runner transitivo 1.7.0; `app/gradle.lockfile` sin diff, 228 componentes.
- RED: 10 tests / 2 failures (`InputManager.getInstance`) � `evidence/runtime/androidtest-execution-RED-8of10.json`.
- Targeted 2/2 PASS (XML `TEST-Medium_Phone(AVD) - 17.xml`, 0 failures, 0 skipped).
- Suite completa: 10/10 PASS en tres ejecuciones (10:15, 10:18, 10:20 UTC), `xmlFresh=true`.
- Gates: compileDebugKotlin, testDebugUnitTest 847/0/0, lintDebug, assembleDebug, compile/assemble androidTest, jacoco, diff-check exit 0; PowerShell 15/15 PASS.

## Correcciones de certificaci�n funcional (2026-11-30, HEAD inicial 291ab9b)

- Backend auditado solo lectura: `ListingRules.Date` = `TryParseExact("yyyy-MM-dd")`; `MaximumPhotoBytes=5*1024*1024`.
- RED: regex anterior aceptaba `2026-13-99`; GPS emulador (37.421998333333,-122.084) sobrescrib�a coordenadas; mensaje �nico de foto.
- GREEN: 858/0/0 JVM (847 + 11 nuevos), 10/10 AndroidTest en `emulator-5554` con `xmlFresh=true`, 15/15 PowerShell, 5/5 SCA, lockfile 228 componentes sin diff, lint/assemble/androidTest/jacoco/diff-check SUCCESS.
- Evidencia productiva conservada (sin repetir): visitas/requests/agreements 200, recomendaciones 200 count=20, explicaciones 200, favorite DELETE 204, mensaje 201, read 204, visita 201 (id 6b0d58f4...), solicitud 201 (ids documentados), GETs 200, 409 + recuperaci�n.
