@echo off
REM Double-clickable helper: launch the dedicated server in a terminal.
setlocal
cd /d "%~dp0"
echo ======================================================
echo  Project Survival - Launching Dedicated Server
echo ======================================================
echo Working directory: %cd%
echo.
call gradlew.bat runServer
set RC=%ERRORLEVEL%
echo.
echo ======================================================
echo  Server exited with code %RC%
echo ======================================================
echo.
pause
endlocal
exit /b %RC%
