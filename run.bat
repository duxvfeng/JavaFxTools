@echo off
title JavaFX Tools - Desktop Tool Suite
setlocal enabledelayedexpansion

set JAVA_HOME=C:\Program Files\Java\jdk-17
set PATH=%JAVA_HOME%\bin;%PATH%

set SCRIPT_DIR=%~dp0
cd /d "%SCRIPT_DIR%"

if not exist "default-plugins" (
    echo [INFO] Creating default-plugins directory...
    mkdir default-plugins
)

if not exist "plugins" (
    echo [INFO] Creating plugins directory...
    mkdir plugins
)

echo ========================================
echo Starting JavaFX Tools
echo ========================================
echo.

where java >nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Java not found!
    echo Please install JDK 17+ and add to PATH.
    pause
    exit /b 1
)

if exist "main-app\target\main-app-1.0.0.jar" (
    echo [INFO] Found built JAR, starting application...
    echo.
    
    set CLASSPATH=main-app\target\main-app-1.0.0.jar
    set CLASSPATH=!CLASSPATH!;main-app\target\lib\*
    set CLASSPATH=!CLASSPATH!;plugin-api\target\classes
    
    java ^
        --module-path "%JAVA_HOME%\jmods" ^
        --add-modules javafx.controls,javafx.fxml,javafx.graphics,javafx.base ^
        --add-opens com.javafxtools.main/com.javafxtools.main=javafx.fxml ^
        --add-opens com.javafxtools.main/com.javafxtools.main.controller=javafx.fxml ^
        --add-opens com.javafxtools.main/com.javafxtools.main.view=javafx.fxml ^
        -cp "!CLASSPATH!" ^
        com.javafxtools.main.MainApp
        
    if %ERRORLEVEL% neq 0 (
        echo.
        echo [WARNING] Running with classpath failed.
        echo [INFO] Trying to run with Maven...
        echo.
        
        where mvn >nul 2>&1
        if %ERRORLEVEL% equ 0 (
            mvn javafx:run -pl main-app
        ) else (
            echo [ERROR] Maven not found either.
            echo Please run build.bat first to build the project.
            pause
        )
    )
) else (
    echo [INFO] Project not built yet.
    echo [INFO] Attempting to build and run...
    echo.
    
    call build.bat
    
    if %ERRORLEVEL% equ 0 (
        echo.
        echo [INFO] Build successful, starting application...
        echo.
        
        set CLASSPATH=main-app\target\main-app-1.0.0.jar
        set CLASSPATH=!CLASSPATH!;main-app\target\lib\*
        set CLASSPATH=!CLASSPATH!;plugin-api\target\classes
        
        java ^
            --module-path "%JAVA_HOME%\jmods" ^
            --add-modules javafx.controls,javafx.fxml,javafx.graphics,javafx.base ^
            --add-opens com.javafxtools.main/com.javafxtools.main=javafx.fxml ^
            --add-opens com.javafxtools.main/com.javafxtools.main.controller=javafx.fxml ^
            --add-opens com.javafxtools.main/com.javafxtools.main.view=javafx.fxml ^
            -cp "!CLASSPATH!" ^
            com.javafxtools.main.MainApp
    ) else (
        echo.
        echo [ERROR] Build failed.
        echo Please check the build errors above.
        pause
    )
)
