@echo off
setlocal enabledelayedexpansion

rem ============================================================
rem  Windows server build script
rem  Output: desktop\build\install\desktop\
rem          bin\desktop.bat (runnable distribution)
rem  Single Gradle build at the repo root: core source in
rem  server-core\ and assets in assets\ are shared with the
rem  Android build, so one edit feeds both the dist and the APK.
rem ============================================================

set "ROOT=%~dp0"
cd /d "%ROOT%"

rem --- JDK 21 (desktop sourceCompatibility = 21) ---
set "JAVA_HOME=D:\AndroidDependency\.jdks\jdk-21.0.12.1+1"
if not exist "%JAVA_HOME%\bin\java.exe" (
    echo [ERROR] JDK 21 not found: %JAVA_HOME%
    exit /b 1
)
set "PATH=%JAVA_HOME%\bin;%PATH%"

echo [INFO] JAVA_HOME = %JAVA_HOME%
echo [INFO] Building Windows server (:desktop:installDist) ...
echo.

call gradlew.bat :desktop:installDist %*
if errorlevel 1 (
    echo.
    echo [FAIL] Windows server build did not succeed.
    exit /b 1
)

echo.
echo [OK] Distribution generated: %ROOT%desktop\build\install\desktop\
echo [RUN] Set the asset/data dirs before launching, for example:
echo     set "DESKTOP_OPTS=-Dmaple.assets=%ROOT%assets -Dmaple.data=%ROOT%desktop\data"
echo     "%ROOT%desktop\build\install\desktop\bin\desktop.bat"
endlocal