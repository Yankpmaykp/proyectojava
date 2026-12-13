@echo off
setlocal
cd /d "%~dp0"
if not exist out\main mkdir out\main
javac -encoding UTF-8 --module-path lib\javafx --add-modules javafx.controls,javafx.fxml -cp "lib\*" -d out\main -sourcepath src src\hoteles\Main.java src\hoteles\util\EjecutorScript.java
if errorlevel 1 (echo Error de compilacion & exit /b 1)
rem persistence.xml debe estar en el classpath, dentro de META-INF
if not exist out\main\META-INF mkdir out\main\META-INF
copy /y src\META-INF\persistence.xml out\main\META-INF\ >nul
rem pantallas FXML y hoja de estilos de la vista JavaFX
if not exist out\main\hoteles\vista\fxml mkdir out\main\hoteles\vista\fxml
copy /y src\hoteles\vista\fxml\*.fxml out\main\hoteles\vista\fxml\ >nul
copy /y src\hoteles\vista\estilo.css out\main\hoteles\vista\ >nul
echo Compilado en out\main
