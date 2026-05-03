@echo off
title JavaFX Tools - Desktop Tool Suite
setlocal

set JAVA_HOME=C:\Program Files\Java\jdk-17
set PATH=%JAVA_HOME%\bin;%PATH%

set SCRIPT_DIR=%~dp0
cd /d "%SCRIPT_DIR%"

if not exist "default-plugins" (
    echo Creating default-plugins directory...
    mkdir default-plugins
)

if not exist "plugins" (
    echo Creating plugins directory...
    mkdir plugins
)

echo Starting JavaFX Tools...
echo.

if exist "main-app\target\main-app-1.0.0.jar" (
    echo Found built JAR, running with classpath...
    java -cp "main-app\target\main-app-1.0.0.jar;main-app\target\lib\*;plugin-api\target\classes" com.javafxtools.main.MainApp
) else (
    echo Building project first...
    call mvnw.cmd clean package -DskipTests
    if %ERRORLEVEL% equ 0 (
        echo Build successful, starting application...
        java -cp "main-app\target\main-app-1.0.0.jar;main-app\target\lib\*;plugin-api\target\classes" com.javafxtools.main.MainApp
    ) else (
        echo Build failed, attempting to run with Maven...
        mvnw.cmd javafx:run -pl main-app
    )
)

pause
