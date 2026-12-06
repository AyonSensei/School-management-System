@echo off
setlocal
cd /d "%~dp0"
where javac >nul 2>nul || (
  echo Java Development Kit 17 or newer is required on PATH.
  pause
  exit /b 1
)
if not exist build mkdir build
javac -sourcepath src --release 17 -encoding UTF-8 -d build src\*.java src\web\*.java
if errorlevel 1 (
  pause
  exit /b 1
)
java -cp build AdminRecovery
pause

