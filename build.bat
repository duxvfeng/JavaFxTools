@echo off
title Build JavaFX Tools
setlocal enabledelayedexpansion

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

where java >nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Java not found!
    echo Please install JDK 17+ and add to PATH.
    pause
    exit /b 1
)

for /f "tokens=*" %%a in ('java -version 2^>^&1 ^| findstr /i "version"') do (
    set "JAVA_VERSION_LINE=%%a"
    goto :got_java_version
)
:got_java_version
echo [INFO] %JAVA_VERSION_LINE%
echo.

echo ========================================
echo Step 1: Cleaning previous build
echo ========================================
echo.

mvn clean

if %ERRORLEVEL% neq 0 (
    echo [WARNING] Clean command had issues, continuing...
)

echo.
echo ========================================
echo Step 2: Installing to local repository
echo ========================================
echo.
echo [INFO] This will install all modules to your local Maven repository.
echo [INFO] This is required for multi-module projects.
echo.

mvn install -DskipTests

if %ERRORLEVEL% neq 0 (
    echo.
    echo ========================================
    echo [ERROR] Build failed!
    echo ========================================
    echo.
    echo Common solutions:
    echo   1. Check your internet connection
    echo   2. Run clean-cache.bat to clear Maven cache errors
    echo   3. Try: mvn clean install -U -DskipTests
    echo      (The -U flag forces update of snapshots)
    echo.
    pause
    exit /b 1
)

echo.
echo ========================================
echo Step 3: Copying default plugins
echo ========================================
echo.

if not exist "default-plugins" mkdir default-plugins
if not exist "plugins" mkdir plugins

if exist "default-plugins\json-formatter\target\json-formatter-1.0.0.jar" (
    copy /Y "default-plugins\json-formatter\target\json-formatter-1.0.0.jar" "default-plugins\" >nul
    echo [OK] Copied: json-formatter-1.0.0.jar
) else (
    echo [WARNING] JSON formatter JAR not found
)

if exist "default-plugins\sql-formatter\target\sql-formatter-1.0.0.jar" (
    copy /Y "default-plugins\sql-formatter\target\sql-formatter-1.0.0.jar" "default-plugins\" >nul
    echo [OK] Copied: sql-formatter-1.0.0.jar
) else (
    echo [WARNING] SQL formatter JAR not found
)

echo.
echo ========================================
echo Build successful!
echo ========================================
echo.
echo Output locations:
echo   Main App: main-app\target\main-app-1.0.0.jar
echo   JSON Formatter: default-plugins\json-formatter-1.0.0.jar
echo   SQL Formatter: default-plugins\sql-formatter-1.0.0.jar
echo.
echo ========================================
echo Next Steps
echo ========================================
echo.
echo To run the application:
echo   Option 1: Double-click run.bat
echo   Option 2: Run command:  mvn javafx:run -pl main-app
echo   Option 3: In IDE: Run MainApp.java (need JavaFX configured)
echo.
echo Note: 
echo   - JavaFX is NOT included in JDK 17+ (since Java 11)
echo   - Use Maven's javafx:run plugin - it auto-downloads JavaFX
echo   - Default plugins are in: default-plugins\
echo   - External plugins can be placed in: plugins\
echo.
