# D21 — Compila y ejecuta instrumented tests si hay dispositivo autorizado.
# Nunca borra datos ni desinstala la app.
param(
    [switch]$RequirePhysical,
    [switch]$CompileOnly,
    # Serial explícito del dispositivo autorizado. Si se omite, se usa
    # ANDROID_SERIAL; con varios dispositivos conectados es OBLIGATORIO
    # seleccionar uno (nunca se elige al azar).
    [string]$Serial
)

. (Join-Path $PSScriptRoot 'common.ps1')

try {
    Invoke-Gradle -Tasks @('compileDebugAndroidTestKotlin', 'assembleDebugAndroidTest')
    if ($CompileOnly) {
        Write-Evidence -Name 'androidtest-compile' -Data ([pscustomobject]@{
            commit = Get-CommitUnderTest
            result = 'COMPILATION_PASS'
            execution = 'SKIPPED_COMPILE_ONLY'
        })
        exit 0
    }

    $adb = Resolve-Adb
    # Assert-OneDevice fija ANDROID_SERIAL en ámbito Process: connectedDebugAndroidTest
    # ejecuta sobre el dispositivo autorizado, nunca sobre uno elegido al azar.
    $selectedSerial = if (-not [string]::IsNullOrWhiteSpace($Serial)) { $Serial } else { $env:ANDROID_SERIAL }
    $device = Assert-OneDevice -Adb $adb -RequirePhysical:$RequirePhysical -Serial $selectedSerial
    if ($env:ANDROID_SERIAL -ne $device.Serial) {
        throw 'ANDROID_SERIAL no coincide con el dispositivo autorizado.'
    }
    $startedUtc = (Get-Date).ToUniversalTime()
    $executionError = $null
    try {
        Invoke-Gradle -Tasks @('connectedDebugAndroidTest')
        $result = 'TEST_EXECUTION_PASS'
    } catch {
        $executionError = $_.Exception.Message
        $result = 'TEST_EXECUTION_FAILED'
    }

    # Evidencia REAL incluso si fallan tests. Se lee el XML de instrumentation
    # (fuente canonica) y se exige que su timestamp sea de ESTA ejecucion:
    # un XML antiguo NUNCA certifica una corrida nueva.
    $tests = $null; $failures = $null; $skipped = $null; $xmlFresh = $false
    $xmlPath = Get-ChildItem -LiteralPath (Join-Path (Get-RepoRoot) 'app\build\outputs\androidTest-results\connected\debug') `
        -Filter 'TEST-*.xml' -File -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($xmlPath) {
        [xml]$xml = Get-Content -LiteralPath $xmlPath.FullName -Raw
        $suite = $xml.testsuites
        if ($null -ne $suite -and $null -ne $suite.timestamp) {
            $stamp = [datetime]::Parse($suite.timestamp, [cultureinfo]::InvariantCulture,
                [System.Globalization.DateTimeStyles]::AssumeUniversal -bor [System.Globalization.DateTimeStyles]::AdjustToUniversal)
            if ($stamp -ge $startedUtc.AddSeconds(-2)) {
                $tests = [int]$suite.tests
                $failures = [int]$suite.failures
                $skipped = [int]$suite.skipped
                $xmlFresh = $true
            }
        }
    }
    if (-not $xmlFresh) {
        $result = 'TEST_EXECUTION_FAILED'
        if (-not $executionError) { $executionError = 'STALE_OR_MISSING_INSTRUMENTATION_XML' }
    }
    $finishedUtc = (Get-Date).ToUniversalTime()
    $durationSeconds = [math]::Round(($finishedUtc - $startedUtc).TotalSeconds, 1)
    Write-Evidence -Name 'androidtest-execution' -Data ([pscustomobject]@{
        commit = Get-CommitUnderTest
        serial = $device.Serial
        model = $device.Model
        physical = [bool]$device.Physical
        requirePhysical = [bool]$RequirePhysical
        selectedVia = if (-not [string]::IsNullOrWhiteSpace($Serial)) { 'PARAM_SERIAL' } elseif ($env:ANDROID_SERIAL) { 'ANDROID_SERIAL' } else { 'AUTO_SINGLE_DEVICE' }
        result = $result
        tests = $tests
        failures = $failures
        skipped = $skipped
        xmlFresh = $xmlFresh
        durationSeconds = $durationSeconds
        startedUtc = $startedUtc.ToString('o')
        error = $executionError
        collectedAtUtc = $finishedUtc.ToString('o')
    })
    Write-Host ("RESUMEN AndroidTest: result=$result tests=$tests failures=$failures skipped=$skipped xmlFresh=$xmlFresh " +
        "device=$($device.Serial) model=$($device.Model) physical=$($device.Physical) durationSeconds=$durationSeconds commit=$(Get-CommitUnderTest)")
    if ($executionError) { throw $executionError }
    exit 0
} catch {
    Write-Error $_.Exception.Message
    exit 1
}
