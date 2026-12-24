@echo off
title Hallowed Helper - RuneLite Dev Launcher (CK8)
cd /d "%~dp0\.."
echo =====================================================================
echo  Hallowed Helper - RuneLite Developer Mode Launcher
echo  Target Character: CK8
echo  NOTE: Authenticate manually through the official Jagex Launcher /
echo        RuneLite Auth panel. No credentials are stored by this plugin.
echo =====================================================================
call gradlew.bat runCk8
pause
