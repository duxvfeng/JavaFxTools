@echo off
title Build JavaFX Tools
setlocal enabledelayedexpansion

set JAVA_HOME=C:\Program Files\Java\jdk-17
set PATH=%JAVA_HOME%\bin;%PATH%

set SCRIPT_DIR=%~dp0
cd /d "%SCRIPT_DIR%"

echo ========================================
echo Building JavaFX Tools Project
echo ========================================
echo.

where mvn >nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Maven not found!
    echo Please install Maven and add it to your PATH.
    echo Download: https://maven.apache.org/download.cgi
    pause
    exit /b 1
)

for /f "tokens=*" %%a in ('mvn -v 2^>^&1') do (
    set "MVN_VERSION_LINE=%%a"
    goto :got_mvn_version
)
:got_mvn_version
echo [INFO] Maven: %MVN_VERSION_LINE%

for /f "tokens=*" %%a in ('java -version 2^>^&1 ^| findstr /i "version"') do (
    set "JAVA_VERSION_LINE=%%a"
    goto :got_java_version
)
:got_java_version
echo [INFO] %JAVA_VERSION_LINE%
echo.

echo [INFO] Cleaning previous build...
echo.

mvn clean

if %ERRORLEVEL% neq 0 (
    echo [WARNING] Clean may have errors, continuing...
)

echo.
echo [INFO] Installing project to local repository...
echo This will resolve module dependencies...
echo.

mvn install -DskipTests

if %ERRORLEVEL% neq 0 (
    echo.
    echo [ERROR] Build failed!
    echo.
    echo Common solutions:
    echo   1. Check your internet connection (Maven needs to download dependencies)
    echo   2. Clear Maven cache: delete .m2\repository\com\javafxtools
    echo   3. Try running: mvn clean install -U -DskipTests
    pause
    exit /b 1
)

echo.
echo ========================================
echo Build successful!
echo ========================================
echo.
echo Output locations:
echo   Main App JAR: main-app\target\main-app-1.0.0.jar
echo   JSON Formatter: default-plugins\json-formatter\target\json-formatter-1.0.0.jar
echo   SQL Formatter: default-plugins\sql-formatter\target\sql-formatter-1.0.0.jar
echo.
echo [INFO] Copying default plugins to default-plugins directory...

if not exist "default-plugins" mkdir default-plugins

if exist "default-plugins\json-formatter\target\json-formatter-1.0.0.jar" (
    copy /Y "default-plugins\json-formatter\target\json-formatter-1.0.0.jar" "default-plugins\" >nul
    echo [OK] Copied json-formatter-1.0.0.jar
)

if exist "default-plugins\sql-formatter\target\sql-formatter-1.0.0.jar" (
    copy /Y "default-plugins\sql-formatter\target\sql-formatter-1.0.0.jar" "default-plugins\" >nul
    echo [OK] Copied sql-formatter-1.0.0.jar
)

if not exist "plugins" (
    mkdir plugins
    echo [INFO] Created plugins directory (for external plugins)
)

echo.
echo ========================================
echo Build completed!
echo ========================================
echo.
echo Next steps:
echo   1. Double-click run.bat to start the application
echo   2. Or run: mvn javafx:run -pl main-app
echo   3. Or run: java -jar main-app\target\main-app-1.0.0.jar
echo.
echo Note: Default plugins will be loaded from default-plugins\ directory
echo       External plugins can be placed in plugins\ directory
echo.
