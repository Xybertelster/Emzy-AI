@echo off
REM Minimal gradlew shim for Windows: prefer installed gradle
where gradle >nul 2>&1
if %ERRORLEVEL%==0 (
  gradle %*
) else (
  echo Gradle not found. Please install Gradle from https://gradle.org/install/
  exit /b 1
)
