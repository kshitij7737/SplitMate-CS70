@echo off
setlocal
cd /d "%~dp0src"
where javac >nul 2>nul
if errorlevel 1 (
 echo Java JDK not found. Install JDK 17 or newer and add it to PATH.
 pause
 exit /b 1
)
javac *.java
if errorlevel 1 (
 echo Compilation failed.
 pause
 exit /b 1
)
java Main
