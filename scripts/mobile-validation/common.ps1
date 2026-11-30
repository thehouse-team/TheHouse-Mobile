# D21 — Funciones compartidas para validación móvil.
# Sin secretos, sin rutas hardcodeadas de usuario, sin borrado de datos.

$ErrorActionPreference = 'Stop'

function Get-RepoRoot {
    return (Resolve-Path -LiteralPath (Join-Path $PSScriptRoot '../..')).Path
}

<#
.SYNOPSIS
Desescapa un valor de Java Properties (formato .properties) en una sola pasada.

.DESCRIPTION
Java Properties usa '\' como escape: '\\' -> '\', '\:' -> ':', '\=' -> '=',
'\ ' -> ' ', además de \t \n \r \f. Un reemplazo secuencial simple es incorrecto:
'sdk.dir=C\:\\Users\\...' debe resolverse a 'C:\Users\...' y NO a 'C\:\Users\...'.
Esta función recorre carácter por carácter para evitar doble desescapado.
#>
function ConvertFrom-JavaPropertyValue {
    param([string]$Value)
    if ($null -eq $Value) { return '' }

    $result = New-Object System.Text.StringBuilder
    $i = 0
    while ($i -lt $Value.Length) {
        $ch = $Value[$i]
        if ($ch -ne '\' -or ($i + 1) -ge $Value.Length) {
            [void]$result.Append($ch)
            $i++
            continue
        }

        $next = $Value[$i + 1]
        switch ($next) {
            '\' { [void]$result.Append('\') }
            ':' { [void]$result.Append(':') }
            '=' { [void]$result.Append('=') }
            ' ' { [void]$result.Append(' ') }
            't' { [void]$result.Append("`t") }
            'n' { [void]$result.Append("`n") }
            'r' { [void]$result.Append("`r") }
            'f' { [void]$result.Append("`f") }
            default {
                # Escape desconocido: Java conserva el carácter siguiente.
                [void]$result.Append('\')
                [void]$result.Append($next)
            }
        }
        $i += 2
    }
    return $result.ToString()
}

function Test-AdbExecutable {
    param([string]$Path)
    if ([string]::IsNullOrWhiteSpace($Path)) { return $false }
    try {
        return (Test-Path -LiteralPath $Path -PathType Leaf)
    } catch {
        # Una ruta inválida (unidad inexistente, caracteres ilegales) NO es fatal:
        # simplemente no es un candidato utilizable.
        return $false
    }
}

function Join-SdkPath {
    param([string]$Root, [string]$Child)
    if ([string]::IsNullOrWhiteSpace($Root)) { return $null }
    try {
        return (Join-Path -Path $Root -ChildPath $Child)
    } catch {
        # p. ej. ANDROID_HOME='C\:\invalid': unidad inexistente. Se descarta.
        return $null
    }
}

function Resolve-Adb {
    # 1) ADB disponible en PATH (previo a cualquier lectura de local.properties).
    $cmd = Get-Command adb -ErrorAction SilentlyContinue
    if ($cmd -and -not [string]::IsNullOrWhiteSpace($cmd.Source)) {
        return $cmd.Source
    }

    # 2) Variables de entorno explícitas. Valores inválidos se ignoran y se
    # continúa con el siguiente candidato; no se lanza una excepción prematura.
    $roots = @()
    if (-not [string]::IsNullOrWhiteSpace($env:ANDROID_HOME)) { $roots += $env:ANDROID_HOME }
    if (-not [string]::IsNullOrWhiteSpace($env:ANDROID_SDK_ROOT)) { $roots += $env:ANDROID_SDK_ROOT }
    foreach ($root in $roots) {
        foreach ($sep in @('\', '/')) {
            $candidate = Join-SdkPath -Root $root -Child ("platform-tools${sep}adb.exe")
            if (Test-AdbExecutable -Path $candidate) { return $candidate }
        }
    }

    # 3) local.properties: formato Java Properties. Desescapar antes de usar.
    $localProperties = Join-Path -Path (Get-RepoRoot) -ChildPath 'local.properties'
    if (Test-Path -LiteralPath $localProperties -PathType Leaf) {
        foreach ($line in (Get-Content -LiteralPath $localProperties)) {
            if ($line -match '^sdk\.dir\s*[:=]\s*(.*)$') {
                $raw = $Matches[1]
                $sdk = ConvertFrom-JavaPropertyValue -Value $raw.Trim().Trim('"')
                if (-not [string]::IsNullOrWhiteSpace($sdk)) {
                    foreach ($sep in @('\', '/')) {
                        $candidate = Join-SdkPath -Root $sdk -Child ("platform-tools${sep}adb.exe")
                        if (Test-AdbExecutable -Path $candidate) { return $candidate }
                    }
                }
            }
        }
    }

    # 4) SDK predeterminado bajo LOCALAPPDATA (sin hardcodear usuario).
    if (-not [string]::IsNullOrWhiteSpace($env:LOCALAPPDATA)) {
        $candidate = Join-SdkPath -Root $env:LOCALAPPDATA -Child 'Android\Sdk\platform-tools\adb.exe'
        if (Test-AdbExecutable -Path $candidate) { return $candidate }
    }

    throw 'adb no encontrado. Instale Android SDK platform-tools o defina ANDROID_HOME/ANDROID_SDK_ROOT.'
}

function Get-DeviceInfo {
    param([string]$Adb)

    $output = & $Adb devices -l 2>&1
    if ($LASTEXITCODE -ne 0) { throw 'adb devices falló.' }

    $devices = @()
    foreach ($line in $output) {
        if ($line -notmatch '^(\S+)\s+(device|unauthorized|offline)\b') { continue }
        $serial = $Matches[1]
        $state = $Matches[2]
        $model = if ($line -match '\bmodel:(\S+)') { $Matches[1] } else { 'unknown' }
        $transport = if ($line -match '\btransport_id:(\S+)') { $Matches[1] } else { $null }
        $emulator = $serial -like 'emulator-*'
        $devices += [pscustomobject]@{
            Serial      = $serial
            State       = $state
            Model       = $model
            Emulator    = $emulator
            Physical    = -not $emulator
            TransportId = $transport
            Usable      = ($state -eq 'device')
        }
    }
    return $devices
}

<#
.SYNOPSIS
Selecciona de forma explícita y segura un único dispositivo autorizado.

.DESCRIPTION
- Respeta $env:ANDROID_SERIAL cuando está definido; nunca elige al azar.
- Con múltiples dispositivos y sin ANDROID_SERIAL, falla con indicación clara.
- Rechaza serial inexistente, offline o unauthorized.
- Fija ANDROID_SERIAL en el ámbito Process para que Gradle (connectedAndroidTest)
  y cualquier llamada adb posterior usen exactamente el dispositivo seleccionado.
#>
function Assert-OneDevice {
    param(
        [string]$Adb,
        [switch]$RequirePhysical,
        [string]$Serial = $env:ANDROID_SERIAL
    )

    $all = @(Get-DeviceInfo -Adb $Adb)
    if ($all.Count -eq 0) { throw 'No hay dispositivos conectados.' }

    $usable = @($all | Where-Object { $_.Usable })
    $selectedSerial = $null

    if (-not [string]::IsNullOrWhiteSpace($Serial)) {
        $match = @($all | Where-Object { $_.Serial -eq $Serial })
        if ($match.Count -eq 0) {
            $known = ($all | ForEach-Object { $_.Serial }) -join ', '
            throw "ANDROID_SERIAL='$Serial' no existe entre los dispositivos conectados ($known)."
        }
        $candidate = $match[0]
        if (-not $candidate.Usable) {
            throw "ANDROID_SERIAL='$Serial' no está autorizado (estado='$($candidate.State)')."
        }
        $selectedSerial = $candidate.Serial
    } else {
        if ($usable.Count -eq 0) {
            $states = ($all | ForEach-Object { "$($_.Serial)=$($_.State)" }) -join ', '
            throw "No hay dispositivos autorizados (estado=device). Estados: $states."
        }
        if ($all.Count -gt 1) {
            $known = ($all | ForEach-Object { "$($_.Serial)=$($_.State)" }) -join ', '
            throw "Hay más de un dispositivo conectado ($known). Defina ANDROID_SERIAL para evitar ambigüedad."
        }
        $selectedSerial = $usable[0].Serial
    }

    $device = @($all | Where-Object { $_.Serial -eq $selectedSerial })[0]
    if ($RequirePhysical -and -not $device.Physical) {
        throw "El dispositivo seleccionado '$($device.Serial)' es un emulador; se requiere dispositivo físico."
    }

    # alcance Process: Gradle y adb heredan la selección sin tocar el sistema.
    $env:ANDROID_SERIAL = $device.Serial
    return $device
}

function Get-AdbSerialArgs {
    param([string]$Serial)
    return @('-s', $Serial)
}

function Get-CommitUnderTest {
    $repo = Get-RepoRoot
    return (& git -C $repo rev-parse HEAD).Trim()
}

function Write-Evidence {
    param([string]$Name, [object]$Data)
    $dir = Join-Path -Path (Get-RepoRoot) -ChildPath 'evidence/runtime'
    New-Item -ItemType Directory -Path $dir -Force | Out-Null
    $file = Join-Path -Path $dir -ChildPath ("$Name.json")
    $Data | ConvertTo-Json -Depth 6 | Set-Content -LiteralPath $file -Encoding UTF8
    Write-Host "Evidencia: $file"
}

function Invoke-Gradle {
    param([string[]]$Tasks)
    $repo = Get-RepoRoot
    Push-Location $repo
    try {
        & .\gradlew.bat @Tasks --no-daemon
        # ASCII-only: Windows PowerShell 5.1 can mojibake accented text when
        # propagated through native stderr ("falló" -> "fallÃ³").
        if ($LASTEXITCODE -ne 0) { throw "Gradle failed: $($Tasks -join ' ')" }
    } finally { Pop-Location }
}
