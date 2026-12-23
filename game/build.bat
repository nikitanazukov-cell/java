@echo off
cd /d "%~dp0"
javac --release 21 -encoding UTF-8 -d build\game src\*.java
if errorlevel 1 exit /b 1
jar --create --file NightWatch.jar --main-class Main -C build\game . img/converted img/1.jpg img/2.jpg img/4.png img/wooden_house.jpg img/desert_house.jpg img/forest_bg.jpg img/beach.jpg img/shroom_forest.png sfx/wav
if errorlevel 1 exit /b 1
echo NightWatch.jar ready
