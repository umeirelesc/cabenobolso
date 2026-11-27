@echo off
REM Use somente se alguem alterar algum arquivo .java (precisa do JDK 11 ou mais novo)
cd /d "%~dp0"
if exist bin rmdir /s /q bin
mkdir bin
javac --release 8 -encoding UTF-8 -d bin -sourcepath src src\cabenobolso\app\Main.java src\cabenobolso\teste\TestesPlanejamento.java
if errorlevel 1 (
  echo.
  echo Erro na compilacao. Veja as mensagens acima.
  pause
  exit /b 1
)
echo Main-Class: cabenobolso.app.Main> manifest.txt
jar cfm CabeNoBolso.jar manifest.txt -C bin .
del manifest.txt
rmdir /s /q bin
echo Pronto! CabeNoBolso.jar atualizado.
pause
