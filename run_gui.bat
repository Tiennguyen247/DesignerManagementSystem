@echo off
chcp 65001 >nul
cd /d "%~dp0"

if not exist "dist\QuanLyTKV.jar" (
    echo Chua tim thay dist\QuanLyTKV.jar. Dang bien dich va dong goi...
    if not exist "out" mkdir out
    if not exist "dist" mkdir dist
    javac -encoding UTF-8 -d out src\model\*.java src\util\*.java src\service\*.java src\ui\*.java
    if errorlevel 1 (
        echo Loi bien dich ma nguon!
        pause
        exit /b 1
    )
    jar cfm dist\QuanLyTKV.jar manifest.txt -C out .
)

java -Dfile.encoding=UTF-8 -jar "dist\QuanLyTKV.jar"
if errorlevel 1 (
    echo Ung dung gap loi khi khoi chay.
    pause
)