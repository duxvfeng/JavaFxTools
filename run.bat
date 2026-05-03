@echo off
title JavaFX Tools - Desktop Tool Suite
setlocal

echo ========================================
echo Starting JavaFX Tools
echo ========================================
echo.

set SCRIPT_DIR=%~dp0
cd /d "%SCRIPT_DIR%"

if not exist "default-plugins" mkdir default-plugins
if not exist "plugins" mkdir plugins

where mvn >nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Maven not found!
    echo.
    echo JavaFX is NOT included in JDK 17+ (since Java 11).
    echo You MUST use Maven's javafx:run plugin to run this application.
    echo.
    echo Please install Maven: https://maven.apache.org/download.cgi
    pause
    exit /b 1
)

echo [INFO] Maven found.
echo [INFO] Using javafx:run plugin (auto-downloads JavaFX)
echo.
echo ========================================
echo Important Notes
echo ========================================
echo.
echo - JavaFX is SEPARATE from JDK since Java 11
echo - Maven's javafx:run will auto-download JavaFX dependencies
echo - First run may take a few minutes to download dependencies
echo.
echo ========================================
echo Running Application
echo ========================================
echo.

mvn javafx:run -pl main-app

if %ERRORLEVEL% neq 0 (
    echo.
    echo ========================================
    echo [ERROR] Failed to run application!
    echo ========================================
    echo.
    echo Common solutions:
    echo.
    echo 1. First time run? Dependencies may need to be installed:
    echo    Run: build.bat
    echo    Or:  mvn clean install -DskipTests
    echo.
    echo 2. Maven cache has old errors?
    echo    Run: clean-cache.bat
    echo.
    echo 3. Network issue?
    echo    Check your internet connection (Maven needs to download JavaFX)
    echo.
    pause
    exit /b 1
)
