# D21 — SCA real (NV-02 / NV-18)

## Causa raíz del defecto H-02 / Trivy

El workflow anterior ejecutaba `trivy fs --scan-ref=. --severity=HIGH,CRITICAL`
con `exit-code=0`. En el run remoto `46353919541` (job `141633468929`) el log
mostró `[pom] Detecting vulnerabilities...` y **Report Summary vacía**: Trivy no
encontró ningún artefacto Java soportado. `libs.versions.toml`, `build.gradle.kts`
y `settings.gradle.kts` **no son artefactos soportados** por Trivy para Java:
escanearlos no resuelve dependencias transitivas. Un `exit-code=0` en ese
contexto NO es evidencia de cobertura ni de ausencia de vulnerabilidades.

## Documentación oficial consultada

- Trivy, *Java coverage*: https://trivy.dev/latest/docs/coverage/language/java/
  - Artefactos soportados: `JAR/WAR/PAR/EAR`, `pom.xml`, `*gradle.lockfile`, `*.sbt.lock`.
  - `*gradle.lockfile`: vulnerabilidades + SBOM + licencias; sin Internet;
    dependencias de desarrollo **excluidas por defecto** (`--include-dev-deps` para incluirlas).
- Trivy, *Vulnerability scanning*: https://trivy.dev/latest/docs/scanner/vulnerability/
- trivy-action `v0.36.0`: https://github.com/aquasecurity/trivy-action
- Gradle 9.6.0, *Dependency locking*: https://docs.gradle.org/9.6.0/userguide/dependency_locking.html

## Artefacto seleccionado

`app/gradle.lockfile`, generado por Gradle a partir de las configuraciones reales
`releaseRuntimeClasspath` y `debugRuntimeClasspath` (dependencias de producción,
directas y transitivas). No se generó a mano: se resolvió con
`./gradlew :app:resolveScaDependencies --write-locks`.

- `gradle.lockfile` = inventario y entrada del escáner.
- `trivy fs --format cyclonedx` = SBOM CycloneDX derivado del inventario real.
- `trivy fs --format json` = reporte con `Results[].Packages[]`, usado por el gate.

## Separación de dependencias

- **Producción (gate bloqueante):** entradas del lockfile con
  `=debugRuntimeClasspath,releaseRuntimeClasspath` (o una de ellas).
- **Compilación / pruebas (fuera del gate):** Trivy excluye dev dependencies por
  defecto. El workflow no pasa `--include-dev-deps`. Esto se documenta como
  limitación real de cobertura, no se afirma que esas dependencias estén libres
  de vulnerabilidades.

## Gate

`sca/gate.ps1` parsea el JSON de Trivy y aplica la política:

- Bloquea `HIGH` y `CRITICAL` **confirmados** (`FixedVersion` presente) en
  dependencias de producción.
- Sin `continue-on-error`, sin `ignore-unfixed` indiscriminado, sin suppressions.
- Falla si el reporte no existe, es inválido, no contiene paquetes analizados o
  si el escáner falló (reporte de error). Un reporte vacío **nunca** se interpreta
  como "sin vulnerabilidades": debe existir al menos 1 componente analizado.

## Pruebas controladas del gate (sin dependencias vulnerables reales)

Ver `sca/tests/gate-tests.ps1`. Usa fixtures sintéticos en `sca/tests/fixtures/`:

| Caso | Entrada | Resultado esperado |
|---|---|---|
| Reporte limpio y válido | componentes > 0, sin HIGH/CRITICAL | exit 0 |
| Hallazgo HIGH/CRITICAL confirmado | fixture sintético | exit 1 |
| Reporte vacío / sin paquetes | fixture sintético | exit 1 (EMPTY_REPORT) |
| Reporte inexistente | ruta inexistente | exit 1 (MISSING_REPORT) |
| Fallo del escáner | `Results[].Error` | exit 1 (SCANNER_FAILURE) |

No se introduce ninguna dependencia vulnerable en el aplicativo.

## Regeneración del inventario

```powershell
./gradlew.bat :app:resolveScaDependencies --write-locks
./gradlew.bat :app:verifyDependencyInventory
```

Si una dependencia cambia de versión, Gradle falla la resolución hasta que el
lockfile se actualice de forma explícita (LOCK_MODE por defecto).
