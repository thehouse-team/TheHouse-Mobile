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
    $executionError = $null
    try {
        Invoke-Gradle -Tasks @('connectedDebugAndroidTest')
        $result = 'TEST_EXECUTION_PASS'
    } catch {
        $executionError = $_.Exception.Message
        $result = 'TEST_EXECUTION_FAILED'
    }

    # Evidencia REAL incluso si fallan tests: se parsea el resumen HTML de Gradle.
    $summaryPath = Join-Path (Get-RepoRoot) 'app\build\reports\androidTests\connected\debug\index.html'
    $tests = $null; $failures = $null
    if (Test-Path -LiteralPath $summaryPath) {
        $html = Get-Content -LiteralPath $summaryPath -Raw
        $text = $html -replace '<[^>]+>', ' ' -replace '\s+', ' '
        if ($text -match '(\d+)\s+tests\s+(\d+)\s+failures') {
            $tests = [int]$Matches[1]
            $failures = [int]$Matches[2]
        }
    }
    Write-Evidence -Name 'androidtest-execution' -Data ([pscustomobject]@{
        commit = Get-CommitUnderTest
        serial = $device.Serial
        physical = [bool]$device.Physical
        selectedVia = 'ANDROID_SERIAL'
        result = $result
        tests = $tests
        failures = $failures
        error = $executionError
        collectedAtUtc = (Get-Date).ToUniversalTime().ToString('o')
    })
    if ($executionError) { throw $executionError }
    exit 0
} catch {
    Write-Error $_.Exception.Message
    exit 1
}
