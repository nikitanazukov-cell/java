@echo off
cd /d "%~dp0"
call build.bat
if errorlevel 1 (
    echo Build failed. Install JDK 21 and check PATH.
    pause
    exit /b 1
)
java -jar NightWatch.jar
if errorlevel 1 pause
