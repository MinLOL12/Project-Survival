@echo off
REM Double-clickable helper: launch the Minecraft client (Fabric runClient) in a terminal.
setlocal
cd /d "%~dp0"
echo ======================================================
echo  Project Survival - Launching Minecraft Client
echo ======================================================
echo Working directory: %cd%
echo.
call gradlew.bat runClient
set RC=%ERRORLEVEL%
echo.
echo ======================================================
echo  Client exited with code %RC%
echo ======================================================
echo.
pause
endlocal
exit /b %RC%
