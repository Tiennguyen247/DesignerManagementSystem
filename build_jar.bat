@echo off
chcp 65001 >nul
setlocal

set "ROOT_DIR=%~dp0"
set "BUILD_DIR=%ROOT_DIR%out\jar_build"
set "DIST_DIR=%ROOT_DIR%dist"
set "JAR_PATH=%DIST_DIR%\DesignerManagementSystem.jar"

if exist "%BUILD_DIR%" rmdir /s /q "%BUILD_DIR%"
mkdir "%BUILD_DIR%"
if not exist "%DIST_DIR%" mkdir "%DIST_DIR%"

dir /s /b "%ROOT_DIR%src\model\*.java" "%ROOT_DIR%src\service\*.java" "%ROOT_DIR%src\util\*.java" "%ROOT_DIR%src\ui\*.java" > "%BUILD_DIR%\sources.txt"
javac -encoding UTF-8 -d "%BUILD_DIR%" @"%BUILD_DIR%\sources.txt"
if errorlevel 1 (
    echo [ERROR] Compile failed while building JAR.
    pause
    exit /b 1
)

jar cfe "%JAR_PATH%" ui.MainFrame -C "%BUILD_DIR%" .
if errorlevel 1 (
    echo [ERROR] Failed to package JAR.
    pause
    exit /b 1
)

echo [SUCCESS] Built %JAR_PATH%
pause
endlocal