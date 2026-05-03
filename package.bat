@echo off
title Create Windows Executable
setlocal

set JAVA_HOME=C:\Program Files\Java\jdk-17
set PATH=%JAVA_HOME%\bin;%PATH%

set SCRIPT_DIR=%~dp0
cd /d "%SCRIPT_DIR%"

echo Creating Windows executable for JavaFX Tools...
echo.

where jpackage >nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo Error: jpackage not found!
    echo Please ensure you have JDK 17+ installed with jpackage.
    pause
    exit /b 1
)

echo Building project first...
call build.bat
if %ERRORLEVEL% neq 0 (
    echo Build failed, cannot create package.
    pause
    exit /b 1
)

echo.
echo Creating application package...
echo This may take a few minutes...

if not exist "dist" mkdir dist

jpackage ^
    --type app-image ^
    --input "main-app\target" ^
    --main-jar "main-app-1.0.0.jar" ^
    --main-class "com.javafxtools.main.MainApp" ^
    --name "JavaFX Tools" ^
    --app-version "1.0.0" ^
    --vendor "JavaFX Tools Team" ^
    --description "A desktop tool suite with plugin architecture" ^
    --dest "dist" ^
    --java-options "--add-modules javafx.controls,javafx.fxml,javafx.graphics" ^
    --java-options "--add-opens com.javafxtools.main/com.javafxtools.main=javafx.fxml" ^
    --java-options "--add-opens com.javafxtools.main/com.javafxtools.main.controller=javafx.fxml" ^
    --java-options "-Dapp.home=."

if %ERRORLEVEL% equ 0 (
    echo.
    echo Package created successfully!
    echo.
    echo Output location: dist\JavaFX Tools\
    echo.
    echo Copying default plugins to package...
    
    if exist "default-plugins" (
        xcopy /E /I /Y "default-plugins" "dist\JavaFX Tools\default-plugins\"
    )
    
    if not exist "dist\JavaFX Tools\plugins" (
        mkdir "dist\JavaFX Tools\plugins"
    )
    
    echo.
    echo Done!
    echo You can now run the application from: dist\JavaFX Tools\JavaFX Tools.exe
) else (
    echo.
    echo Failed to create package!
    echo Note: jpackage may require additional setup on some systems.
    echo.
    echo Alternative: Use the JAR file directly with run.bat
)

pause
