@echo off
setlocal EnableExtensions
cd /d "%~dp0"

set "MOD_VERSION=unknown"
set "MC_VERSION=1.21.11"
if exist "gradle.properties" (
  for /f "usebackq tokens=1,* delims==" %%a in ("gradle.properties") do (
    if /i "%%a"=="mod_version" set "MOD_VERSION=%%b"
    if /i "%%a"=="minecraft_version" set "MC_VERSION=%%b"
  )
)
set "JAR_VERSION=%MOD_VERSION%+%MC_VERSION%-fabric"

echo ========================================
echo ShOverlay Build Script (%MOD_VERSION%)
echo ========================================
echo.

if not exist "gradlew.bat" (
  echo ERROR: gradlew.bat not found. Run this script from the ShOverlay project folder.
  pause
  exit /b 1
)

rem Gradle + Fabric Loom 1.20.2 require Java 25+ to run the build.
rem The mod itself is compiled for Java 21 bytecode (options.release = 21).

set "JAVA_OK="

if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" (
  set "JAVAEXE=%JAVA_HOME%\bin\java.exe"
  call :check
  if defined JAVA_OK goto java_ready
)

rem Fallback: search standard JDK install locations (no user-specific paths)
for /d %%d in ("%ProgramFiles%\Eclipse Adoptium\jdk-25*" "%ProgramFiles%\Java\jdk-25*" "%ProgramFiles%\Microsoft\jdk-25*" "%LOCALAPPDATA%\Programs\Eclipse Adoptium\jdk-25*" "%USERPROFILE%\.jdks\*") do (
  if exist "%%~d\bin\java.exe" (
    set "JAVAEXE=%%~d\bin\java.exe"
    call :check
    if defined JAVA_OK (
      set "JAVA_HOME=%%~d"
      goto java_ready
    )
  )
)

set "JAVAEXE=java"
call :check
if defined JAVA_OK goto java_ready

echo ERROR: Java 25 or newer not found.
echo Install JDK 25 (for example from https://adoptium.net) and set JAVA_HOME to it,
echo or install it to a standard location (Eclipse Adoptium, Microsoft OpenJDK, Java).
pause
exit /b 1

:java_ready
echo [1/2] Java %JAVAMAJOR% - OK
echo [2/2] Building mod with Gradle...
echo.
call gradlew.bat build --console=plain
if errorlevel 1 goto buildfail

echo.
echo Done! Ready mod:
echo %CD%\build\libs\shoverlay-%JAR_VERSION%.jar
echo Sources jar:
echo %CD%\build\libs\shoverlay-%JAR_VERSION%-sources.jar
echo Archive copy:
echo %CD%\versions\%MOD_VERSION%\shoverlay-%JAR_VERSION%.jar
echo %CD%\versions\%MOD_VERSION%\shoverlay-%JAR_VERSION%-sources.jar
echo.
echo Put the jar into your mods folder together with Fabric API for 1.21.11.
pause
exit /b 0

:buildfail
echo.
echo ERROR: Build failed. See logs above.
pause
exit /b 1

:check
rem Reads the major Java version of "%JAVAEXE%" into JAVAMAJOR, sets JAVA_OK if >= 25
set "JAVAMAJOR="
set "VER="
set "VERLINE="
set "VERFILE=%TEMP%\shoverlay_java_version.txt"
if exist "%VERFILE%" del "%VERFILE%" >nul 2>&1
"%JAVAEXE%" -version 2> "%VERFILE%" >nul
if not exist "%VERFILE%" exit /b 0
set /p VERLINE=<"%VERFILE%"
del "%VERFILE%" >nul 2>&1
for /f "tokens=3" %%a in ("%VERLINE%") do set "VER=%%~a"
for /f "tokens=1 delims=." %%m in ("%VER%") do set "JAVAMAJOR=%%m"
if not defined JAVAMAJOR exit /b 0
if %JAVAMAJOR% GEQ 25 set "JAVA_OK=1"
exit /b 0
