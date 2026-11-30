@echo off
setlocal
cd /d "%~dp0src"
javac *.java
if errorlevel 1 (
 echo Compilation failed.
 pause
 exit /b 1
)
java SplitMateTest
pause
