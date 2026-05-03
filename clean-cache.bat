@echo off
title Clean Maven Cache - JavaFX Tools
setlocal

echo ========================================
echo Cleaning Maven Cache for JavaFX Tools
echo ========================================
echo.

echo [INFO] This will clear cached dependency failures.
echo [INFO] Maven sometimes caches "not found" errors for local modules.
echo.

set USER_HOME=%USERPROFILE%
set M2_REPO=%USER_HOME%\.m2\repository\com\javafxtools

if exist "%M2_REPO%" (
    echo [INFO] Found cached JavaFX Tools artifacts in:
    echo        %M2_REPO%
    echo.
    echo [INFO] Deleting cached artifacts...
    rmdir /S /Q "%M2_REPO%"
    echo [OK] Deleted cached artifacts.
) else (
    echo [OK] No cached JavaFX Tools artifacts found.
)

echo.
echo [INFO] Next steps:
echo   1. Run build.bat to rebuild the project
echo   2. Or run: mvn clean install -U -DskipTests
echo   3. The -U flag forces Maven to update dependencies
echo.
echo ========================================
echo Done!
echo ========================================
echo.
