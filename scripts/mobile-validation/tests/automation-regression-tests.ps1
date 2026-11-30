<#
.SYNOPSIS
D21 — Pruebas deterministas de los dos defectos de automatización móvil.

Defecto 1: Resolve-Adb no interpretaba el escape '\:' de Java Properties.
Defecto 2: Assert-OneDevice no consultaba ANDROID_SERIAL con múltiples dispositivos.

Uso:
  powershell -NoProfile -ExecutionPolicy Bypass -File automation-regression-tests.ps1
  # Para demostrar RED contra la versión anterior:
  powershell -NoProfile -ExecutionPolicy Bypass -File automation-regression-tests.ps1 -CommonScript <ruta>

Todos los fixtures son locales y sintéticos. Sin dispositivos reales, sin secretos,
sin rutas de usuario hardcodeadas y sin mutaciones productivas.
#>
param([string]$CommonScript)

$ErrorActionPreference = 'Stop'
$testDir = $PSScriptRoot
if ([string]::IsNullOrWhiteSpace($CommonScript)) {
    $CommonScript = Join-Path (Split-Path -Parent $testDir) 'common.ps1'
}
. $CommonScript

$script:passed = 0
$script:failed = 0

function Assert-Equal {
    param($Expected, $Actual, [string]$Name)
    if ($Expected -eq $Actual) {
        Write-Host "PASS $Name"
        $script:passed++
    } else {
        Write-Host "FAIL $Name expected='$Expected' actual='$Actual'"
        $script:failed++
    }
}

function Assert-Throws {
    param([string]$Name, [scriptblock]$Action, [string]$Pattern)
    try {
        & $Action | Out-Null
        Write-Host "FAIL $Name (no lanzó excepción)"
        $script:failed++
    } catch {
        if ([string]::IsNullOrEmpty($Pattern) -or $_.Exception.Message -match $Pattern) {
            Write-Host "PASS $Name"
            $script:passed++
        } else {
            Write-Host "FAIL $Name message='$($_.Exception.Message)' no coincide con '$Pattern'"
            $script:failed++
        }
    }
}

# ------------------------------------------------------------------
# Defecto 1: desescapado de Java Properties y resolución de ADB
# ------------------------------------------------------------------

Assert-Equal -Name 'JAVA_PROPERTY_DRIVE_ESCAPE' `
    -Expected 'C:\Users\test\AppData\Local\Android\Sdk' `
    -Actual (ConvertFrom-JavaPropertyValue -Value 'C\:\\Users\\test\\AppData\\Local\\Android\\Sdk')

Assert-Equal -Name 'JAVA_PROPERTY_SPACE_ESCAPE' `
    -Expected 'C:\Program Files\Android\Sdk' `
    -Actual (ConvertFrom-JavaPropertyValue -Value 'C\:\\Program\ Files\\Android\\Sdk')

Assert-Equal -Name 'JAVA_PROPERTY_FORWARD_SLASH' `
    -Expected 'C:/Android/Sdk' `
    -Actual (ConvertFrom-JavaPropertyValue -Value 'C:/Android/Sdk')

Assert-Equal -Name 'JAVA_PROPERTY_EQUALS_ESCAPE' `
    -Expected 'a=b' `
    -Actual (ConvertFrom-JavaPropertyValue -Value 'a\=b')

# Resolución real desde un fixture local con el valor exacto de local.properties.
$fixtureRoot = Join-Path $testDir 'fixtures\sdk-root'
$fixtureSdk = Join-Path $fixtureRoot 'Android\Sdk'
New-Item -ItemType Directory -Path (Join-Path $fixtureSdk 'platform-tools') -Force | Out-Null
$fixtureAdb = Join-Path $fixtureSdk 'platform-tools\adb.exe'
Set-Content -LiteralPath $fixtureAdb -Value 'fixture' -Encoding ASCII

# Valor Java Properties construido sin rutas de usuario: usa el directorio TEMP del sistema.
$escapedRoot = ($fixtureRoot -replace '\\', '\\') -replace ':', '\:'
$tmpProps = Join-Path $testDir 'fixtures\local.properties.test'
Set-Content -LiteralPath $tmpProps -Value ("sdk.dir=$escapedRoot\\Android\\Sdk") -Encoding ASCII

# Resolver con variables de entorno controladas: se reemplaza Get-RepoRoot temporalmente
# mediante un repositorio ficticio con local.properties en la raíz.
$fakeRepo = Join-Path $env:TEMP 'opencode\d21-fixture-repo'
New-Item -ItemType Directory -Path $fakeRepo -Force | Out-Null
Copy-Item -LiteralPath $tmpProps -Destination (Join-Path $fakeRepo 'local.properties') -Force

$savedHome = $env:ANDROID_HOME
$savedRoot = $env:ANDROID_SDK_ROOT
$savedPath = $env:PATH
try {
    $env:ANDROID_HOME = ''
    $env:ANDROID_SDK_ROOT = ''
    # PATH sin adb: se quita temporalmente el platform-tools real si estuviera.
    $env:PATH = ($env:PATH -split ';' | Where-Object { $_ -notmatch 'platform-tools' }) -join ';'

    # La función usa Get-RepoRoot(); en el fixture se invoca con un directorio de trabajo
    # simulado mediante un script de apoyo que redefine Get-RepoRoot.
    $wrapper = @"
. '$($CommonScript -replace "'", "''")'
function Get-RepoRoot { return '$($fakeRepo -replace "'", "''")' }
Resolve-Adb
"@
    $oldPref2 = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    try {
        $resolved = & powershell -NoProfile -ExecutionPolicy Bypass -Command $wrapper 2>&1
    } finally {
        $ErrorActionPreference = $oldPref2
    }
    Assert-Equal -Name 'RESOLVE_ADB_FROM_LOCAL_PROPERTIES' `
        -Expected $fixtureAdb -Actual ([string]$resolved).Trim()
} finally {
    $env:ANDROID_HOME = $savedHome
    $env:ANDROID_SDK_ROOT = $savedRoot
    $env:PATH = $savedPath
}

# Variables de entorno inválidas / SDK inexistente: no deben lanzar DriveNotFoundException.
$invalidWrapper = @"
. '$($CommonScript -replace "'", "''")'
function Get-RepoRoot { return '$((Join-Path $testDir 'fixtures\empty-repo') -replace "'", "''")' }
Resolve-Adb
"@
New-Item -ItemType Directory -Path (Join-Path $testDir 'fixtures\empty-repo') -Force | Out-Null
$savedHome2 = $env:ANDROID_HOME
$savedRoot2 = $env:ANDROID_SDK_ROOT
$savedPath2 = $env:PATH
try {
    $savedLocalAppData = $env:LOCALAPPDATA
    $env:ANDROID_HOME = 'C\:\invalid'
    $env:ANDROID_SDK_ROOT = 'C\:\invalid'
    $env:LOCALAPPDATA = ''
    $env:PATH = ($env:PATH -split ';' | Where-Object { $_ -notmatch 'platform-tools' }) -join ';'
    $oldPref = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    try {
        $invalidResult = & powershell -NoProfile -ExecutionPolicy Bypass -Command $invalidWrapper 2>&1
    } finally {
        $ErrorActionPreference = $oldPref
    }
    $invalidText = [string]$invalidResult
    $env:LOCALAPPDATA = $savedLocalAppData
    if ($invalidText -match 'adb no encontrado' -and $invalidText -notmatch 'unidad') {
        Write-Host 'PASS INVALID_ENV_DOES_NOT_THROW_DRIVE_ERROR'
        $script:passed++
    } else {
        Write-Host "FAIL INVALID_ENV_DOES_NOT_THROW_DRIVE_ERROR output='$invalidText'"
        $script:failed++
    }
} finally {
    $env:ANDROID_HOME = $savedHome2
    $env:ANDROID_SDK_ROOT = $savedRoot2
    $env:PATH = $savedPath2
}

# ------------------------------------------------------------------
# Defecto 2: selección explícita por ANDROID_SERIAL
# ------------------------------------------------------------------

# Fake ADB: script que responde a 'devices -l' con la lista del fixture.
$fakeAdb = Join-Path $testDir 'fixtures\fake-adb.ps1'
Set-Content -LiteralPath $fakeAdb -Value @'
param([string[]]$AdbArgs)
$adbDevices = @(
  "emulator-5554`tdevice`tmodel:sdk_gphone",
  "R58M1234567`tdevice`tmodel:physical_phone",
  "offline-123`toffline`tmodel:offline_dev",
  "unauth-456`tunauthorized`tmodel:unauth_dev"
)
if ($AdbArgs -contains 'devices') { $adbDevices | ForEach-Object { Write-Output $_ }; exit 0 }
exit 0
'@ -Encoding UTF8

$savedSerial = $env:ANDROID_SERIAL
try {
    $env:ANDROID_SERIAL = ''
    Assert-Throws -Name 'MULTIPLE_DEVICES_WITHOUT_SERIAL' -Pattern 'ANDROID_SERIAL' -Action {
        Assert-OneDevice -Adb $fakeAdb | Out-Null
    } | Out-Null

    $env:ANDROID_SERIAL = 'R58M1234567'
    $selected = Assert-OneDevice -Adb $fakeAdb
    Assert-Equal -Name 'MULTIPLE_DEVICES_WITH_VALID_SERIAL' -Expected 'R58M1234567' -Actual $selected.Serial
    Assert-Equal -Name 'ENV_SERIAL_FIXED' -Expected 'R58M1234567' -Actual $env:ANDROID_SERIAL

    $env:ANDROID_SERIAL = 'emulator-5554'
    Assert-Throws -Name 'REQUIRE_PHYSICAL_WITH_EMULATOR' -Pattern 'emulador' -Action {
        Assert-OneDevice -Adb $fakeAdb -RequirePhysical | Out-Null
    } | Out-Null

    $env:ANDROID_SERIAL = 'R58M1234567'
    $physical = Assert-OneDevice -Adb $fakeAdb -RequirePhysical
    Assert-Equal -Name 'REQUIRE_PHYSICAL_WITH_PHYSICAL' -Expected 'R58M1234567' -Actual $physical.Serial

    $env:ANDROID_SERIAL = 'no-such-serial'
    Assert-Throws -Name 'SERIAL_NOT_FOUND' -Pattern 'no existe' -Action {
        Assert-OneDevice -Adb $fakeAdb | Out-Null
    } | Out-Null

    $env:ANDROID_SERIAL = 'offline-123'
    Assert-Throws -Name 'SERIAL_OFFLINE' -Pattern 'autorizado' -Action {
        Assert-OneDevice -Adb $fakeAdb | Out-Null
    } | Out-Null

    $env:ANDROID_SERIAL = 'unauth-456'
    Assert-Throws -Name 'SERIAL_UNAUTHORIZED' -Pattern 'autorizado' -Action {
        Assert-OneDevice -Adb $fakeAdb | Out-Null
    } | Out-Null

    $argsSerial = Get-AdbSerialArgs -Serial 'emulator-5554'
    Assert-Equal -Name 'ADB_SERIAL_ARGS' -Expected '-s emulator-5554' -Actual ($argsSerial -join ' ')
} finally {
    $env:ANDROID_SERIAL = $savedSerial
}

Write-Host "RESULT total=$($script:passed + $script:failed) passed=$script:passed failed=$script:failed"
if ($script:failed -gt 0) { exit 1 }
exit 0
