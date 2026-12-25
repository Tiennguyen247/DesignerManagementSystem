@echo off
setlocal EnableDelayedExpansion
chcp 65001 >nul
cd /d "%~dp0"

if not exist bin mkdir bin
if exist sources.txt del sources.txt

for /f "delims=" %%f in ('dir /s /b src\*.java') do (
    set "p=%%f"
    set "p=!p:\=/!"
    echo "!p!">>sources.txt
)

javac -encoding UTF-8 -cp "lib\*" -d bin @sources.txt
set "ERR=%errorlevel%"
if exist sources.txt del sources.txt
if not "%ERR%"=="0" (
    echo [ERROR] Compile failed for CLI.
    pause
    exit /b %ERR%
)

java Dfile.encoding=UTF-8 -cp "bin;lib\*" ui.MainConsole
endlocal