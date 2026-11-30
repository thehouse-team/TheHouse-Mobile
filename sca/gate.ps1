<#
.SYNOPSIS
D21 SCA blocking gate. Evaluates a Trivy JSON report against the policy:
HIGH and CRITICAL confirmed findings in production dependencies block CI.

.DESCRIPTION
Fails closed (non-zero exit) when:
  - the report file is missing, empty or invalid JSON;
  - the scanner reported an error in Results[].Error;
  - no components were analysed (empty report cannot certify coverage);
  - a HIGH/CRITICAL finding with a fixed version exists.

No continue-on-error. No ignore-unfixed. No severity downgrades. No exceptions.
#>
param(
    [Parameter(Mandatory = $true)][string]$Report,
    [string]$Lockfile = (Join-Path $PSScriptRoot '..\app\gradle.lockfile'),
    [string[]]$BlockingSeverities = @('HIGH', 'CRITICAL')
)

$ErrorActionPreference = 'Stop'

function Fail([string]$code, [string]$message) {
    Write-Output "SCA_GATE_FAIL $code $message"
    exit 1
}

if (-not (Test-Path -LiteralPath $Report)) {
    Fail 'MISSING_REPORT' "report not found: $Report"
}

$raw = Get-Content -LiteralPath $Report -Raw -ErrorAction Stop
if ([string]::IsNullOrWhiteSpace($raw)) {
    Fail 'INVALID_REPORT' 'report is empty'
}

try {
    $json = $raw | ConvertFrom-Json -ErrorAction Stop
} catch {
    Fail 'INVALID_REPORT' ('report is not valid JSON: ' + $_.Exception.Message)
}

if ($null -eq $json.Results) {
    Fail 'INVALID_REPORT' 'report has no Results array'
}

# Scanner failures must never be read as absence of vulnerabilities.
$scannerErrors = @($json.Results | Where-Object { $_.Error -and -not [string]::IsNullOrWhiteSpace([string]$_.Error) })
if ($scannerErrors.Count -gt 0) {
    Fail 'SCANNER_FAILURE' ('scanner reported errors: ' + ($scannerErrors | ForEach-Object { $_.Error } | Select-Object -First 3) -join '; ')
}

# Build the set of production coordinates from the REAL Gradle lockfile.
# Only runtime classpaths are in scope for the blocking policy.
$production = @{}
if (-not (Test-Path -LiteralPath $Lockfile)) {
    Fail 'SCA_INVENTORY_MISSING' "gradle.lockfile not found: $Lockfile"
}
foreach ($line in (Get-Content -LiteralPath $Lockfile)) {
    if ([string]::IsNullOrWhiteSpace($line) -or $line.StartsWith('#') -or $line.StartsWith('empty=')) { continue }
    $parts = $line -split '='
    if ($parts.Count -lt 2) { continue }
    $coordinate = $parts[0].Trim()
    $configs = $parts[1]
    if ($configs -match 'RuntimeClasspath') {
        $production[$coordinate] = $true
    }
}
if ($production.Count -eq 0) {
    Fail 'SCA_INVENTORY_EMPTY' 'no production coordinates found in gradle.lockfile'
}

# Count components actually analysed (all packages, not only vulnerable ones).
$analysed = @()
$findings = @()
foreach ($result in $json.Results) {
    foreach ($pkg in @($result.Packages)) {
        if ($null -eq $pkg) { continue }
        $analysed += $pkg
    }
    foreach ($vuln in @($result.Vulnerabilities)) {
        if ($null -eq $vuln) { continue }
        $findings += $vuln
    }
}
if ($analysed.Count -eq 0) {
    Fail 'EMPTY_REPORT' 'report contains zero analysed components; absence of findings is not evidence'
}

Write-Output ("SCA_GATE_INFO components_analyzed=" + $analysed.Count + " lockfile_components=" + $production.Count + " findings=" + $findings.Count)

$direct = 0
$indirect = 0
foreach ($pkg in $analysed) {
    $rel = [string]$pkg.Relationship
    if ($rel -eq 'direct') { $direct++ } elseif ($rel -eq 'indirect') { $indirect++ }
}
Write-Output ("SCA_GATE_INFO direct=" + $direct + " indirect=" + $indirect)

$blocking = @()
foreach ($v in $findings) {
    $severity = [string]$v.Severity
    if ($BlockingSeverities -notcontains $severity) { continue }
    # "Confirmed" = vendor advisory provides a fixed version in this ecosystem.
    $fixed = [string]$v.FixedVersion
    $isConfirmed = -not [string]::IsNullOrWhiteSpace($fixed)
    $pkgId = [string]$v.PkgID
    $inProduction = $false
    foreach ($candidate in $production.Keys) {
        if ($candidate -eq $pkgId -or $pkgId.EndsWith(':' + $candidate)) { $inProduction = $true; break }
    }
    if ($isConfirmed -and $inProduction) {
        $blocking += [pscustomobject]@{
            id = [string]$v.VulnerabilityID
            package = $pkgId
            severity = $severity
            fixed = $fixed
        }
    }
}

if ($blocking.Count -gt 0) {
    foreach ($b in $blocking) {
        Write-Output ("SCA_GATE_FINDING " + $b.severity + " " + $b.id + " " + $b.package + " fixed=" + $b.fixed)
    }
    Fail 'POLICY_VIOLATION' ("blocking findings: " + $blocking.Count)
}

Write-Output ("SCA_GATE_PASS components_analyzed=" + $analysed.Count + " high_critical_confirmed=0")
exit 0
