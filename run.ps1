
$ErrorActionPreference = "Stop"

# Collect all Java source files automatically
$javaFiles = @(
    Get-ChildItem -Path "src" -Filter "*.java" -Recurse |
    ForEach-Object { $_.FullName }
)

if ($javaFiles.Count -eq 0) {
    Write-Host "No Java source files found." -ForegroundColor Red
    exit 1
}

# Create output folder
if (!(Test-Path "out")) {
    New-Item -ItemType Directory -Path "out" | Out-Null
}

Write-Host "Compiling Java files..." -ForegroundColor Cyan

# Compile all Java files in one command
javac `
    --module-path "javafx-sdk\lib" `
    --class-path "lib\mysql-connector-j-26.7.0.jar;out" `
    -d out `
    $javaFiles

if ($LASTEXITCODE -ne 0) {
    Write-Host "Compilation failed. Check the errors above." -ForegroundColor Red
    exit 1
}

Write-Host "Compilation successful. Starting application..." -ForegroundColor Green

java `
    --enable-native-access=javafx.graphics `
    --module-path "javafx-sdk\lib;out" `
    --class-path "lib\mysql-connector-j-26.7.0.jar" `
    --module com.attendanceanalyzer/com.attendanceanalyzer.MainApp
