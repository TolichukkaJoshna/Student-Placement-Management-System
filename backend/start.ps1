# Starts the API. If application-local.yml exists, the "local" profile is used for credentials.
$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot
$localFile = Join-Path $PSScriptRoot "src\main\resources\application-local.yml"
if (Test-Path $localFile) {
    Write-Host "Using application-local.yml (profile: local)"
    & .\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
} else {
    Write-Host "No application-local.yml found. Using DB_USERNAME / DB_PASSWORD env vars (or defaults)."
    & .\mvnw.cmd spring-boot:run
}
