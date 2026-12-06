@echo off
setlocal
cd /d "%~dp0"
if not exist build mkdir build
javac -sourcepath src --release 17 -encoding UTF-8 -d build src\*.java src\web\*.java
if errorlevel 1 goto done
java -cp build SchoolWeb --open
:done
pause

