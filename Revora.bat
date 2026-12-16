@echo off
title REVORA - Clean Build and Run

cd /d "%~dp0"

echo ==========================================
echo          REVORA PROJECT
echo ==========================================
echo.

echo [1/4] Cleaning previous compiled files...

if exist bin rmdir /s /q bin
mkdir bin

echo Clean completed!
echo.

echo [2/4] Collecting Java source files...

powershell -NoProfile -ExecutionPolicy Bypass -Command "$files = @(Get-ChildItem 'src' -Recurse -Filter '*.java' | ForEach-Object { $_.FullName }); if ($files.Count -eq 0) { Write-Host 'No Java files found!'; exit 1 }; Write-Host ('Found ' + $files.Count + ' Java files.'); & javac -cp 'lib\mysql-connector-j-26.10.0.jar' -d bin $files; exit $LASTEXITCODE"

if errorlevel 1 goto compile_error

echo.
echo [3/4] Compilation successful!
echo.

echo [4/4] Starting REVORA...
echo ==========================================
echo.

java -cp "bin;lib\mysql-connector-j-26.10.0.jar" revora.Main

pause
exit /b

:compile_error
echo.
echo ==========================================
echo       COMPILATION FAILED!
echo ==========================================
echo Previous compiled files were cleared.
echo Please check the errors above.
pause
exit /b