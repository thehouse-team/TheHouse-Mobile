# D21 — Compila y ejecuta instrumented tests si hay dispositivo autorizado.
# Nunca borra datos ni desinstala la app.
param([switch]$RequirePhysical, [switch]$CompileOnly)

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
    $device = Assert-OneDevice -Adb $adb -RequirePhysical:$RequirePhysical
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
    Write-Evidence -Name 'androidtest-execution' -Data ([pscustomobject]@{
        commit = Get-CommitUnderTest
        serial = $device.Serial
        physical = [bool]$device.Physical
        selectedVia = 'ANDROID_SERIAL'
        result = $result
        tests = $tests
        failures = $failures
        skipped = $skipped
        xmlFresh = $xmlFresh
        error = $executionError
        collectedAtUtc = (Get-Date).ToUniversalTime().ToString('o')
    })
    if ($executionError) { throw $executionError }
    exit 0
} catch {
    Write-Error $_.Exception.Message
    exit 1
}
