@echo off
setlocal

set "PROJECT_ROOT=%~dp0"
set "OUTPUT_DIR=%PROJECT_ROOT%artifacts"
set "GRADLE_USER_HOME=%PROJECT_ROOT%.gradle"
set "DEBUG_APK=%PROJECT_ROOT%app\build\outputs\apk\debug\app-debug.apk"
set "RELEASE_APK=%PROJECT_ROOT%app\build\outputs\apk\release\app-release.apk"

if not exist "%PROJECT_ROOT%gradlew.bat" (
    echo ERROR: Gradle wrapper not found.
    exit /b 1
)

if not exist "%OUTPUT_DIR%" mkdir "%OUTPUT_DIR%"

echo Cleaning previous outputs and building debug and release APKs...
call "%PROJECT_ROOT%gradlew.bat" clean assembleDebug assembleRelease
if errorlevel 1 (
    echo ERROR: Gradle build failed.
    exit /b 1
)

call :copy_apk "%DEBUG_APK%" "%OUTPUT_DIR%\DELTAFILES-debug.apk" "debug"
if errorlevel 1 exit /b 1

call :copy_apk "%RELEASE_APK%" "%OUTPUT_DIR%\DELTAFILES-release.apk" "release"
if errorlevel 1 exit /b 1

echo.
echo Build artifacts are ready in:
echo %OUTPUT_DIR%
exit /b 0

:copy_apk
if not exist "%~1" (
    echo ERROR: The %~3 APK was not generated at "%~1".
    exit /b 1
)

if "%~z1"=="0" (
    echo ERROR: The %~3 APK generated at "%~1" is empty.
    exit /b 1
)

copy /Y "%~1" "%~2" >nul
if errorlevel 1 (
    echo ERROR: Could not copy the %~3 APK to the artifacts directory.
    exit /b 1
)

echo %~3: %~2
exit /b 0
