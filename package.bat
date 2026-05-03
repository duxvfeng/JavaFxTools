@echo off
title Package JavaFX Tools
setlocal

echo ========================================
echo Packaging JavaFX Tools
echo ========================================
echo.

echo [WARNING] jpackage with JavaFX is complex.
echo [INFO] For most users, we recommend using Maven's javafx:run instead.
echo.

where jpackage >nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo.
    echo [ERROR] jpackage not found in your JDK.
    echo.
    echo ========================================
    echo Alternative Solution
    echo ========================================
    echo.
    echo Since JavaFX is separate from JDK 17+, jpackage requires:
    echo   1. A custom runtime image with JavaFX modules
    echo   2. OR use jlink + jpackage together
    echo.
    echo For now, use this SIMPLE approach:
    echo.
    echo Step 1: Build the project
    echo         Run: build.bat
    echo.
    echo Step 2: Run the application
    echo         Run: run.bat
    echo         Or:  mvn javafx:run -pl main-app
    echo.
    echo ========================================
    echo Creating a Portable Launcher
    echo ========================================
    echo.
    
    if not exist "dist" mkdir dist
    
    echo @echo off > "dist\Start-JavaFX-Tools.bat"
    echo title JavaFX Tools >> "dist\Start-JavaFX-Tools.bat"
    echo setlocal >> "dist\Start-JavaFX-Tools.bat"
    echo. >> "dist\Start-JavaFX-Tools.bat"
    echo set SCRIPT_DIR=%%~dp0 >> "dist\Start-JavaFX-Tools.bat"
    echo cd /d "%%SCRIPT_DIR%%.." >> "dist\Start-JavaFX-Tools.bat"
    echo. >> "dist\Start-JavaFX-Tools.bat"
    echo echo ======================================== >> "dist\Start-JavaFX-Tools.bat"
    echo echo Starting JavaFX Tools >> "dist\Start-JavaFX-Tools.bat"
    echo echo ======================================== >> "dist\Start-JavaFX-Tools.bat"
    echo. >> "dist\Start-JavaFX-Tools.bat"
    echo mvn javafx:run -pl main-app >> "dist\Start-JavaFX-Tools.bat"
    echo. >> "dist\Start-JavaFX-Tools.bat"
    echo if %%ERRORLEVEL%% neq 0 ( >> "dist\Start-JavaFX-Tools.bat"
    echo     echo. >> "dist\Start-JavaFX-Tools.bat"
    echo     echo [ERROR] Failed to start! >> "dist\Start-JavaFX-Tools.bat"
    echo     echo Please ensure Maven is installed and in PATH. >> "dist\Start-JavaFX-Tools.bat"
    echo     pause >> "dist\Start-JavaFX-Tools.bat"
    echo     exit /b 1 >> "dist\Start-JavaFX-Tools.bat"
    echo ^) >> "dist\Start-JavaFX-Tools.bat"
    
    echo [OK] Created: dist\Start-JavaFX-Tools.bat
    echo.
    echo Note: This launcher still requires Maven and JDK.
    echo       For a truly standalone EXE, you need jpackage with custom runtime.
    echo.
    pause
    exit /b 0
)

echo [INFO] jpackage found.
echo [INFO] Note: jpackage with JavaFX requires additional setup.
echo.
echo [INFO] First, ensure project is built...
call build.bat

if %ERRORLEVEL% neq 0 (
    echo [ERROR] Build failed, cannot package.
    pause
    exit /b 1
)

echo.
echo ========================================
echo Creating jpackage (Experimental)
echo ========================================
echo.
echo Note: This may fail because JavaFX modules are not in JDK.
echo.

if not exist "dist" mkdir dist

set MAIN_JAR=main-app\target\main-app-1.0.0.jar

if not exist "%MAIN_JAR%" (
    echo [ERROR] Main JAR not found: %MAIN_JAR%
    echo Run build.bat first.
    pause
    exit /b 1
)

echo [INFO] Creating application package...
echo.

jpackage ^
    --type app-image ^
    --input "main-app\target" ^
    --main-jar "main-app-1.0.0.jar" ^
    --main-class "com.javafxtools.main.MainApp" ^
    --name "JavaFX Tools" ^
    --app-version "1.0.0" ^
    --vendor "JavaFX Tools Team" ^
    --description "A desktop tool suite with plugin architecture" ^
    --dest "dist"

if %ERRORLEVEL% equ 0 (
    echo.
    echo ========================================
    echo Package created!
    echo ========================================
    echo.
    echo Location: dist\JavaFX Tools\
    echo.
    echo [WARNING] The package may not work because:
    echo   - JavaFX modules are not included in JDK 17+
    echo   - You may need a custom runtime image with JavaFX
    echo.
    echo [INFO] Alternative: Use run.bat or mvn javafx:run -pl main-app
    echo.
) else (
    echo.
    echo [ERROR] jpackage failed.
    echo.
    echo ========================================
    echo Recommended Approach
    echo ========================================
    echo.
    echo For JavaFX applications on JDK 17+:
    echo.
    echo Option 1: Use Maven to run (RECOMMENDED)
    echo   - Run: run.bat
    echo   - Or:  mvn javafx:run -pl main-app
    echo.
    echo Option 2: For a standalone EXE, you need:
    echo   - Use jlink to create a runtime with JavaFX modules
    echo   - Then use jpackage with that runtime
    echo   - This is complex and requires OpenJFX jmods
    echo.
    echo Option 3: Use GluonFX or installers like Inno Setup
    echo.
)

echo.
pause
