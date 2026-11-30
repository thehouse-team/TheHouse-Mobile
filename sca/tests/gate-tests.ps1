<#
.SYNOPSIS
D21 SCA gate negative/positive tests with synthetic fixtures only.
No vulnerable dependency is added to the application.
#>
$ErrorActionPreference = 'Stop'
$gate = Join-Path $PSScriptRoot '..\gate.ps1'
$fixtures = Join-Path $PSScriptRoot 'fixtures'
$lockfile = Join-Path $PSScriptRoot '..\..\app\gradle.lockfile'

$cases = @(
    @{ Name = 'clean-valid'; Report = (Join-Path $fixtures 'clean-valid.json'); Expected = 0 },
    @{ Name = 'high-confirmed'; Report = (Join-Path $fixtures 'high-confirmed.json'); Expected = 1 },
    @{ Name = 'empty-report'; Report = (Join-Path $fixtures 'empty-report.json'); Expected = 1 },
    @{ Name = 'missing-report'; Report = (Join-Path $fixtures 'does-not-exist.json'); Expected = 1 },
    @{ Name = 'scanner-failure'; Report = (Join-Path $fixtures 'scanner-failure.json'); Expected = 1 }
)

$failures = 0
foreach ($case in $cases) {
    $output = & powershell -NoProfile -ExecutionPolicy Bypass -File $gate -Report $case.Report -Lockfile $lockfile 2>&1
    $code = $LASTEXITCODE
    $ok = ($code -eq $case.Expected)
    Write-Output ("SCA_GATE_TEST " + $case.Name + " expected=" + $case.Expected + " actual=" + $code + " " + $(if ($ok) { 'PASS' } else { 'FAIL' }))
    Write-Output ("  " + (($output | Select-Object -First 2) -join ' | '))
    if (-not $ok) { $failures++ }
}

if ($failures -gt 0) {
    Write-Output ("SCA_GATE_TEST_RESULT FAIL failures=" + $failures)
    exit 1
}
Write-Output ("SCA_GATE_TEST_RESULT PASS cases=" + $cases.Count)
exit 0
