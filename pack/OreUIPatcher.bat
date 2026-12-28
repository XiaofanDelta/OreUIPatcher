@echo off
setlocal
chcp 65001 <nul >nul

if not exist "%~dp0OreUIPatcher.jar" (
    echo OreUIPatcher.jar was not found next to this launcher.
    echo Please keep OreUIPatcher.jar and OreUIPatcher.bat in the same folder.
    pause
    exit /b 1
)

where java.exe <nul >nul 2>nul
if errorlevel 1 (
    echo Java was not found. Please install Java 8 and make sure java.exe is in PATH.
    pause
    exit /b 1
)

java -Dfile.encoding=UTF-8 -jar "%~dp0OreUIPatcher.jar" %*
set "EXITCODE=%ERRORLEVEL%"

if "%~1"=="" pause
exit /b %EXITCODE%
