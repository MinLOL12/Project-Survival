@echo off
REM Double-clickable helper that runs the Gradle build in a real terminal window.
REM Always open a fresh cmd.exe so Windows doesn't try to launch gradlew as a file.
setlocal
cd /d "%~dp0"
echo ======================================================
echo  Project Survival - Gradle build
echo ======================================================
echo Working directory: %cd%
echo.
echo Available commands:
echo   build         - compile and assemble the mod
echo   runClient     - launch a Minecraft client with the mod
echo   runServer     - launch a dedicated server
echo.
call gradlew.bat %*
set RC=%ERRORLEVEL%
echo.
echo ======================================================
echo  Gradle finished with exit code %RC%
echo ======================================================
echo.
pause
endlocal
exit /b %RC%
