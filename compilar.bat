@echo off
setlocal
cd /d "%~dp0"
if not exist out\main mkdir out\main
javac -encoding UTF-8 -cp "lib\*" -d out\main -sourcepath src src\hoteles\Main.java src\hoteles\util\EjecutorScript.java
if errorlevel 1 (echo Error de compilacion & exit /b 1)
rem persistence.xml debe estar en el classpath, dentro de META-INF
if not exist out\main\META-INF mkdir out\main\META-INF
copy /y src\META-INF\persistence.xml out\main\META-INF\ >nul
echo Compilado en out\main
