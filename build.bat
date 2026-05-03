@echo off
title Build JavaFX Tools
setlocal

set JAVA_HOME=C:\Program Files\Java\jdk-17
set PATH=%JAVA_HOME%\bin;%PATH%

set SCRIPT_DIR=%~dp0
cd /d "%SCRIPT_DIR%"

echo Building JavaFX Tools project...
echo.

echo Running Maven clean package...
call mvnw.cmd clean package -DskipTests

if %ERRORLEVEL% equ 0 (
    echo.
    echo Build successful!
    echo.
    echo Output locations:
    echo   Main App: main-app\target\main-app-1.0.0.jar
    echo   JSON Formatter: default-plugins\json-formatter\target\json-formatter-1.0.0.jar
    echo   SQL Formatter: default-plugins\sql-formatter\target\sql-formatter-1.0.0.jar
    echo.
    echo Copying default plugins to default-plugins directory...
    
    if not exist "default-plugins" mkdir default-plugins
    
    if exist "default-plugins\json-formatter\target\json-formatter-1.0.0.jar" (
        copy /Y "default-plugins\json-formatter\target\json-formatter-1.0.0.jar" "default-plugins\"
    )
    
    if exist "default-plugins\sql-formatter\target\sql-formatter-1.0.0.jar" (
        copy /Y "default-plugins\sql-formatter\target\sql-formatter-1.0.0.jar" "default-plugins\"
    )
    
    echo Done!
    echo.
    echo To run the application, double-click run.bat
    echo or run: mvnw.cmd javafx:run -pl main-app
) else (
    echo Build failed!
    echo Please check the error messages above.
)

pause
