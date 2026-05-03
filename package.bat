@echo off
title Create Windows Executable for JavaFX Tools
setlocal enabledelayedexpansion

set JAVA_HOME=C:\Program Files\Java\jdk-17
set PATH=%JAVA_HOME%\bin;%PATH%

set SCRIPT_DIR=%~dp0
cd /d "%SCRIPT_DIR%"

echo ========================================
echo Creating Windows Executable Package
echo ========================================
echo.

where jpackage >nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo [ERROR] jpackage not found!
    echo.
    echo jpackage is included in JDK 17 and later.
    echo Please ensure you have a full JDK installed (not just JRE).
    echo.
    echo Current Java:
    where java
    java -version
    echo.
    echo Alternative: Use run.bat to run the JAR directly.
    pause
    exit /b 1
)

echo [INFO] jpackage found.
echo.

echo [INFO] Building project first...
call build.bat

if %ERRORLEVEL% neq 0 (
    echo [ERROR] Build failed, cannot create package.
    pause
    exit /b 1
)

echo.
echo ========================================
echo Creating Application Package
echo ========================================
echo.
echo This may take a few minutes...
echo.

if not exist "dist" mkdir dist

set MODULE_PATH=%JAVA_HOME%\jmods
set APP_MODULES=javafx.controls,javafx.fxml,javafx.graphics,javafx.base,java.sql,java.xml

jpackage ^
    --type app-image ^
    --input "main-app\target" ^
    --main-jar "main-app-1.0.0.jar" ^
    --main-class "com.javafxtools.main.MainApp" ^
    --name "JavaFX Tools" ^
    --app-version "1.0.0" ^
    --vendor "JavaFX Tools Team" ^
    --description "A desktop tool suite with plugin architecture" ^
    --copyright "Copyright (c) 2026" ^
    --dest "dist" ^
    --runtime-image "%JAVA_HOME%" ^
    --java-options "--module-path runtime\lib" ^
    --java-options "--add-modules %APP_MODULES%" ^
    --java-options "--add-opens com.javafxtools.main/com.javafxtools.main=javafx.fxml" ^
    --java-options "--add-opens com.javafxtools.main/com.javafxtools.main.controller=javafx.fxml" ^
    --java-options "--add-opens com.javafxtools.main/com.javafxtools.main.view=javafx.fxml" ^
    --java-options "-Dapp.home=." ^
    --java-options "-Djava.library.path=."

if %ERRORLEVEL% equ 0 (
    echo.
    echo ========================================
    echo Package created successfully!
    echo ========================================
    echo.
    echo [INFO] Output location: dist\JavaFX Tools\
    echo.
    echo [INFO] Copying default plugins to package...
    
    if exist "default-plugins" (
        xcopy /E /I /Y "default-plugins" "dist\JavaFX Tools\default-plugins\" >nul
        echo [OK] Default plugins copied
    )
    
    if not exist "dist\JavaFX Tools\plugins" (
        mkdir "dist\JavaFX Tools\plugins"
        echo [OK] Plugins directory created
    )
    
    echo.
    echo ========================================
    echo Done!
    echo ========================================
    echo.
    echo You can now run the application from:
    echo   dist\JavaFX Tools\JavaFX Tools.exe
    echo.
    echo Note: 
    echo   - Default plugins are in: default-plugins\
    echo   - External plugins can be placed in: plugins\
    echo.
) else (
    echo.
    echo [ERROR] Failed to create package!
    echo.
    echo Note: jpackage packaging can be complex with JavaFX.
    echo.
    echo Alternative solutions:
    echo   1. Use run.bat to run the JAR directly
    echo   2. Use Maven JavaFX plugin: mvn javafx:run -pl main-app
    echo   3. Create a batch file launcher instead
    echo.
    echo Creating alternative launcher...
    
    if not exist "dist" mkdir dist
    
    echo @echo off > "dist\run-JavaFX-Tools.bat"
    echo title JavaFX Tools >> "dist\run-JavaFX-Tools.bat"
    echo setlocal >> "dist\run-JavaFX-Tools.bat"
    echo set SCRIPT_DIR=%%~dp0 >> "dist\run-JavaFX-Tools.bat"
    echo cd /d "%%SCRIPT_DIR%%" >> "dist\run-JavaFX-Tools.bat"
    echo. >> "dist\run-JavaFX-Tools.bat"
    echo if not exist "default-plugins" mkdir default-plugins >> "dist\run-JavaFX-Tools.bat"
    echo if not exist "plugins" mkdir plugins >> "dist\run-JavaFX-Tools.bat"
    echo. >> "dist\run-JavaFX-Tools.bat"
    echo java ^ >> "dist\run-JavaFX-Tools.bat"
    echo     --module-path "%%JAVA_HOME%%\jmods" ^ >> "dist\run-JavaFX-Tools.bat"
    echo     --add-modules javafx.controls,javafx.fxml,javafx.graphics,javafx.base ^ >> "dist\run-JavaFX-Tools.bat"
    echo     --add-opens com.javafxtools.main/com.javafxtools.main=javafx.fxml ^ >> "dist\run-JavaFX-Tools.bat"
    echo     --add-opens com.javafxtools.main/com.javafxtools.main.controller=javafx.fxml ^ >> "dist\run-JavaFX-Tools.bat"
    echo     --add-opens com.javafxtools.main/com.javafxtools.main.view=javafx.fxml ^ >> "dist\run-JavaFX-Tools.bat"
    echo     -jar "main-app-1.0.0.jar" >> "dist\run-JavaFX-Tools.bat"
    echo. >> "dist\run-JavaFX-Tools.bat"
    echo pause >> "dist\run-JavaFX-Tools.bat"
    
    if exist "main-app\target\main-app-1.0.0.jar" (
        copy /Y "main-app\target\main-app-1.0.0.jar" "dist\" >nul
    )
    
    if exist "main-app\target\lib" (
        xcopy /E /I /Y "main-app\target\lib" "dist\lib\" >nul
    )
    
    echo.
    echo [OK] Created alternative launcher at: dist\run-JavaFX-Tools.bat
    echo.
    echo To run: 
    echo   1. Copy all JAR files from target\ to dist\
    echo   2. Copy lib\ directory to dist\lib\
    echo   3. Run dist\run-JavaFX-Tools.bat
    echo.
)

pause
