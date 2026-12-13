@echo off
setlocal
cd /d "%~dp0"
chcp 65001 >nul
call "%~dp0compilar.bat" || exit /b 1
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstdin.encoding=UTF-8 --module-path lib\javafx --add-modules javafx.controls,javafx.fxml -cp "out\main;lib\*" hoteles.Main
