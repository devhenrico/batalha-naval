@echo off
cd /d "%~dp0"
java -jar "BatalhaNaval.jar"
if errorlevel 1 (
  echo.
  echo Nao foi possivel executar. Instale Java 8 ou superior.
  pause
)
