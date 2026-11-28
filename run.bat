@echo off
title EventManager - Lancement
cd /d "%~dp0"
echo ==============================================
echo Demarrage de EventManager...
echo ==============================================
call mvn compile exec:java
pause
