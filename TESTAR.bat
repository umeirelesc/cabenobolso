@echo off
chcp 65001 > nul
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp "%~dp0CabeNoBolso.jar" cabenobolso.teste.TestesPlanejamento
echo.
pause
