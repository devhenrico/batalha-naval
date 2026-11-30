@echo off
setlocal
cd /d "%~dp0"
javac --release 25 -version >nul 2>nul
if errorlevel 1 (
  echo Este projeto requer JDK 25 ou superior. Instale-o e verifique o PATH.
  pause
  exit /b 1
)
if exist bin rmdir /s /q bin
mkdir bin
javac -Xlint:-options --release 8 -encoding UTF-8 -d bin src\batalhanaval\*.java
if errorlevel 1 (
  echo Falha na compilacao. Verifique os erros exibidos acima.
  pause
  exit /b 1
)
if exist resources\fonts xcopy resources\fonts bin\fonts\ /E /I /Y >nul
jar cfe BatalhaNaval.jar batalhanaval.Main -C bin .
if errorlevel 1 (
  echo Erro ao gerar o arquivo BatalhaNaval.jar.
  pause
  exit /b 1
)
echo Projeto compilado e executavel BatalhaNaval.jar atualizado.
pause
