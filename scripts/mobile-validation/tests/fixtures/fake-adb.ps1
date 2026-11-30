param([string[]]$AdbArgs)
$adbDevices = @(
  "emulator-5554`tdevice`tmodel:sdk_gphone",
  "R58M1234567`tdevice`tmodel:physical_phone",
  "offline-123`toffline`tmodel:offline_dev",
  "unauth-456`tunauthorized`tmodel:unauth_dev"
)
if ($AdbArgs -contains 'devices') { $adbDevices | ForEach-Object { Write-Output $_ }; exit 0 }
exit 0
