# ==================================================================
# CareerCompass: PowerShell Build & Run Script
# ==================================================================

Write-Host "==================================================================" -ForegroundColor Cyan
Write-Host "   CAREERCOMPASS: Personalized Career & Education Advisor" -ForegroundColor Yellow
Write-Host "   Compiling & Launching Java Application..." -ForegroundColor Cyan
Write-Host "==================================================================" -ForegroundColor Cyan

if (-not (Test-Path "bin")) {
    New-Item -ItemType Directory -Path "bin" | Out-Null
}

Write-Host "[1/2] Compiling Java Sources..." -ForegroundColor Green
$sources = (Get-ChildItem -Recurse -Filter *.java src).FullName
javac -cp ".;lib/*;lib/mysql-connector-j-8.3.0.jar" -d bin $sources

if ($LASTEXITCODE -ne 0) {
    Write-Host "[ERROR] Compilation failed." -ForegroundColor Red
    exit $LASTEXITCODE
}

Write-Host "[2/2] Launching Web Server on http://localhost:8080 ..." -ForegroundColor Green
Write-Host "------------------------------------------------------------------" -ForegroundColor DarkGray
java -cp "bin;lib/*;lib/mysql-connector-j-8.3.0.jar" com.careercompass.Main
