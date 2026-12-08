@echo off
chcp 65001 >nul
setlocal

set "ROOT_DIR=%~dp0"
set "OUT_DIR=%ROOT_DIR%out\gui"

if not exist "%OUT_DIR%" mkdir "%OUT_DIR%"

dir /s /b "%ROOT_DIR%src\*.java" > "%OUT_DIR%\sources.txt"
javac -encoding UTF-8 -d "%OUT_DIR%" @"%OUT_DIR%\sources.txt"
if errorlevel 1 (
    echo [ERROR] Compile failed for GUI.
    pause
    exit /b 1
)

start "" javaw -cp "%OUT_DIR%" ui.MainFrame
endlocal