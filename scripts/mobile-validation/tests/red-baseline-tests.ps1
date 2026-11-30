<#
.SYNOPSIS
D21 — Demostración RED de los DOS defectos contra la versión anterior de common.ps1.

Este script NO es una prueba de regresión: es evidencia controlada de que los
defectos existían. Toma la versión previa desde Git (HEAD~ ... o ruta explícita)
y comprueba que:
  1) Resolve-Adb lanza DriveNotFoundException con el sdk.dir real de local.properties;
  2) Assert-OneDevice ignora ANDROID_SERIAL y falla aunque haya selección válida.

Se ejecuta en un proceso hijo con $ErrorActionPreference='Continue' para capturar
la excepción como texto sin detener el harness.
#>
param([Parameter(Mandatory = $true)][string]$OldCommonScript)

$ErrorActionPreference = 'Stop'
$testDir = $PSScriptRoot

# --- RED 1: resolución de ADB -------------------------------------------------
$red1 = @"
`$ErrorActionPreference = 'Continue'
. '$($OldCommonScript -replace "'", "''")'
function Get-RepoRoot { return 'C:\THEHOUSE\Mobile' }
try { Resolve-Adb | Out-Null; 'NO_THROW' } catch { 'THROW: ' + `$_.Exception.Message }
"@
$out1 = & powershell -NoProfile -ExecutionPolicy Bypass -Command $red1 2>&1
$text1 = [string]$out1
if ($text1 -match "unidad con el nombre 'C\\'") {
    Write-Host 'RED1 PASS (defecto reproducido: DriveNotFoundException C\)'
} else {
    Write-Host "RED1 UNEXPECTED: $text1"
}

# --- RED 2: selección por ANDROID_SERIAL --------------------------------------
$fakeAdb = Join-Path $testDir 'fixtures\fake-adb.ps1'
$red2 = @"
`$ErrorActionPreference = 'Continue'
. '$($OldCommonScript -replace "'", "''")'
`$env:ANDROID_SERIAL = 'R58M1234567'
try { Assert-OneDevice -Adb '$($fakeAdb -replace "'", "''")' | Out-Null; 'NO_THROW' } catch { 'THROW: ' + `$_.Exception.Message }
"@
$out2 = & powershell -NoProfile -ExecutionPolicy Bypass -Command $red2 2>&1
$text2 = [string]$out2
if ($text2 -match 'ANDROID_SERIAL' -or $text2 -match 'dispositivo') {
    Write-Host 'RED2 PASS (defecto reproducido: ANDROID_SERIAL ignorado)'
} else {
    Write-Host "RED2 UNEXPECTED: $text2"
}
