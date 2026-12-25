@echo off
setlocal EnableDelayedExpansion
chcp 65001 >nul
cd /d "%~dp0"

if exist bin rmdir /s /q bin
mkdir bin
if not exist dist mkdir dist
if not exist dist\lib mkdir dist\lib
if exist sources.txt del sources.txt

for /f "delims=" %%f in ('dir /s /b src\*.java') do (
    set "p=%%f"
    set "p=!p:\=/!"
    echo "!p!">>sources.txt
)

javac -encoding UTF-8 -cp "lib\*" -d bin @sources.txt
if errorlevel 1 (
    echo [ERROR] Compile failed while building JAR.
    pause
    exit /b 1
)

jar cfm dist\DesignerManagementSystem.jar manifest.txt -C bin .
if errorlevel 1 (
    echo [ERROR] Failed to package JAR.
    pause
    exit /b 1
)

if exist lib\*.jar (
    copy /Y lib\*.jar dist\lib\ >nul
)

echo [SUCCESS] Built dist\DesignerManagementSystem.jar
pause
