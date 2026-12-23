@echo off
cd /d "%~dp0"
call build.bat
if errorlevel 1 goto fail
javac --release 21 -encoding UTF-8 -cp NightWatch.jar -d build\test test\*.java
if errorlevel 1 goto fail
chcp 65001 >nul
java -Dstdout.encoding=UTF-8 -cp "NightWatch.jar;build\test" Checks
if errorlevel 1 goto fail
if "%1"=="" pause
exit /b 0
:fail
echo Tests failed.
if "%1"=="" pause
exit /b 1
